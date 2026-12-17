// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.errorHandler.ErrorHandlerImpl;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.XmlValidatorProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRuleRegistry;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationScheduler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variable.VariationsFileCache;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.AbstractTagRenderer;
import com.intellij.openapi.project.IndexNotReadyException;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.Validator;
import java.util.*;

/**
 * Performs validation of scenarios according to {@code scenario.xsd}
 * and keeps elements of DOM documents which failed validation
 * for their further retrieving and usage by {@link AbstractTagRenderer}
 * <p>
 * <h2>Implementation notes</h2>
 *
 * <h3>Overview</h3>
 * Default {@link Validator} provided by library which implements DOM API (Apache Xerces in our case)
 * is used for performing validation over DOM Document according to XSD schema.
 * Despite validator supports validation for XML provided as any standard API (SAX, StAX, DOM)
 * we use exactly validation over DOM API for simplicity and some useful features, mainly
 * ability to track an element which failed validation. It gives us opportunity to store
 * related to element errors and retrieve them in an easy way in UI. On the contrary,
 * SAX and StAX doesn't provide such possibility, so matching errors to a certain elements
 * requires additional logic (mainly based on position and line number of an error).
 * So technically validation over SAX/StAX is possible, but it will change the whole approach
 * of validation, keeping its results and retrieving them for UI.
 * <p>
 * However, usage of validation over DOM API causes some challenges.
 *
 * <h3>Problem Prerequisites</h3>
 * Since when DOM document is modified programmatically (mostly when new elements are added)
 * created elements differ from the related elements which are created during XML parsing,
 * it makes validation over such modified document work in inappropriate way.
 * <p>
 * The reason is that created elements don't reflect desired state fully, for example they omit
 * {@code namespace} as internal property which causes absence of the {@code localName} property.
 * However, creating them via {@link Document#createElementNS} doesn't really solve the problem
 * so it suggests an idea that some other properties still missing or have improper values.
 * These problems break validation in some way, and validator becomes unable to track elements which caused
 * errors properly or in some cases mistakenly consider an element as invalid in spite of that actually
 * the element is valid.
 * <p>
 * Moreover, it's pretty hard to debug and analyze which problems led to improper validation results
 * because of complexity of DOM document nested structure and limited control over read/write processes
 * for XML. So current implementation uses workaround for mentioned problems.
 *
 * <h3>Workaround Description</h3>
 * Though mentioned problems are applied to DOM document which was modified programmatically (original DOM document),
 * validation works in an absolutely proper way for DOM document which is just parsed from XML and then validated.
 * So the following workaround is used: before performing a validation over document, it's transformed to string
 * and then parsed from it back. Almost the same as writing to the file, but omitting slow IO operations and working
 * with in-memory entities. After this kind of normalization, parsed document is passed to validator for performing
 * validation over it. Then validation is performed and invalid elements are collected with related error messages.
 * <p>
 * However, since elements from normalized DOM document are collected along with its errors, and the rest of system
 * (including UI) operates with elements which belong to original DOM document, it's necessary to match errors from
 * elements of normalized DOM document to elements of original DOM document. To achieve this, nodes from normalized
 * DOM document are compared to nodes from original DOM document and if they're equal (namely their contexts are equal),
 * then elements from original DOM document are kept with found errors. For more details check {@link ErrorHandlerImpl}.
 * <p>
 * The reason why original DOM document cannot be just replaced with normalized DOM document is because change listeners
 * which are set for fields of Attribute Panel use original DOM document for performing any changes to XML, so they will
 * be lost if the DOM document is replaced.
 * <p>
 * <p>
 * Due to specific of implementation invocation of {@link ScenarioXmlValidator#validate} does not make any sense until
 * UI tree (XmlPreviewTree) is built (populated), so the method should be invoked only when a proper state of
 * {@link XmlPreviewFileEditor} is active.
 *
 * @author Serhii Diakonov
 * @see ErrorHandlerImpl
 * @see XMLUtil#areNodesEqual(Node, Node)
 * @see XMLUtil#findEqualNode(Node, Document)
 */
@Service(Service.Level.PROJECT)
public final class ScenarioXmlValidator implements VariationsFileCache.VariationsUpdatedSubscriber {
  private final Map<Document, Set<Node>> invalidNodesMap = new HashMap<>();
  private final Map<Node, String> errorMessageMap = new HashMap<>();
  private final XmlValidationScheduler scheduler = XmlValidationScheduler.getInstance();

  public static ScenarioXmlValidator getInstance() {
    return ActiveProjectHolder.getActiveProject().getService(ScenarioXmlValidator.class);
  }

  /**
   * Performs validation of passed Document according to scenario.xsd
   * and saves invalid elements
   *
   * @param doc
   */
  public void validate(Document doc) {
    Project activeProject = ActiveProjectHolder.getActiveProject();
    FileEditor activeEditor = FileEditorManager.getInstance(activeProject).getSelectedEditor();
    validate(doc, activeEditor);
  }

  public void validate(Document doc, FileEditor activeEditor) {
    if (!scheduler.isDisposed()) {
      scheduler.cancelAll();
      scheduler.schedule(() -> doValidate(doc, activeEditor), XmlValidationScheduler.VALIDATION_CALL_TIMEOUT_MS);
    } else {
      doValidate(doc, activeEditor);
    }
  }

  private void doValidate(Document doc, FileEditor activeEditor) {
    try {
      invalidNodesMap.putIfAbsent(doc, new HashSet<>());
      reset(doc, false);

      Project activeProject = ActiveProjectHolder.getActiveProject();
      if(!activeProject.isDisposed()) {
        Validator validator = activeProject.getService(XmlValidatorProvider.class).getValidator();
        if (activeEditor instanceof XmlPreviewFileEditor xmlPreviewFileEditor) {
          Map<DefaultMutableTreeNode, Element> uiNodeToXmlNodeMap = xmlPreviewFileEditor.getUiNodeToDocumentNodeMap();
          validator.setErrorHandler(new ErrorHandlerImpl(validator, invalidNodesMap, errorMessageMap, doc, uiNodeToXmlNodeMap));
          String xml = DOMUtil.formatDocumentAsString(doc, true);
          if (xml != null) {
            Document normalizedDocument = DOMUtil.parseStringIntoDocument(xml);
            validator.validate(new DOMSource(normalizedDocument));
            XmlValidationRuleRegistry ruleRegistry = new XmlValidationRuleRegistry(activeProject, xmlPreviewFileEditor);
            for (XmlValidationRule rule : ruleRegistry.getRules()) {
              try {
                rule.validate(doc, normalizedDocument, invalidNodesMap, errorMessageMap);
              } catch (IndexNotReadyException e) {
                System.err.println("[IndexNotReadyException]: Index is not ready yet, skipping validation rule: "
                                   + rule.getClass().getSimpleName());
                continue;
              }
            }
          }
        }
      }
    }
    catch (Exception e) {
      e.printStackTrace();
      Messages.showErrorDialog("Error happened during XML validation: " + e.getMessage(), "XML Validation Error");
    } finally {
      ActiveProjectHolder.getActiveProject().getMessageBus()
        .syncPublisher(ValidationResultsListener.TOPIC)
        .validationCompleted(doc);
    }
  }

  @Override
  public void variationsUpdated(String fileName) {
    ApplicationManager.getApplication().invokeLater(() -> {
      Project activeProject = ActiveProjectHolder.getActiveProject();
      FileEditor activeEditor = FileEditorManager.getInstance(activeProject).getSelectedEditor();
      if (activeEditor instanceof XmlPreviewFileEditor xmlPreviewFileEditor) {
        getInstance().validate(xmlPreviewFileEditor.getDOMDocument());
      }
    });
  }

  private void clearErrorMessageMapByDocument(Document doc) {
    Iterator<Map.Entry<Node, String>> iterator = errorMessageMap.entrySet().iterator();
    while (iterator.hasNext()) {
      Map.Entry<Node, String> entry = iterator.next();
      Node key = entry.getKey();
      if (key == null || (key.getOwnerDocument() != null && key.getOwnerDocument().equals(doc))) {
        iterator.remove();
      }
    }
  }

  /**
   * Checks if node of DOM document passed validation successfully
   *
   * @param element
   * @return true if Element is valid, false if Element or any of its children is invalid
   */
  public boolean isNodeValid(Element element) {
    if (element == null) {
      return false;
    }
    Document doc = element.getOwnerDocument();
    if (invalidNodesMap.containsKey(doc)) {
      if (invalidNodesMap.get(doc).contains(element)) {
        return false;
      }
      for (Element child : XMLUtil.getChildElements(element)) {
        if (!isNodeValid(child)) {
          return false;
        }
      }
    }
    return true;
  }

  public Map<Node, String> getErrorMessageMap() {
    return errorMessageMap;
  }

  /**
   * Resets state of invalid nodes used by {@link AbstractTagRenderer} for specified {@code document}
   *
   * @param document  Document for which a reset of its invalid nodes state should be performed
   * @param fullReset Specifies that {@code document} is no more valid and should be removed.
   *                  Should be {@code true} before replacing a reference to {@code document},
   *                  for example when scenario is read from XML file so new reference is created
   *                  for {@code document} and an old reference is no more valid, so it should be
   *                  removed from map
   */
  public void reset(Document document, boolean fullReset) {
    if (fullReset) {
      invalidNodesMap.remove(document);
    }
    else {
      Set<Node> nodes = invalidNodesMap.get(document);
      if (nodes != null) {
        nodes.clear();
      }
    }
    clearErrorMessageMapByDocument(document);
  }

  public Map<Document, Set<Node>> getInvalidNodesMap(){
    return invalidNodesMap;
  }
}
