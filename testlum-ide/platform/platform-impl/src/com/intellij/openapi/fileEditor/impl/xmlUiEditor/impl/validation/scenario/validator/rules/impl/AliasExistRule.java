// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.alias.AliasReferenceFindService;
import com.intellij.openapi.fileEditor.impl.shared.util.xml.scenario.AliasRelatedXmlUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.AbstractXmlTreeEventHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ValidationResultsListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.util.ValidationRulesAliasUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.IndexNotReadyException;
import com.intellij.openapi.project.Project;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.concurrency.AppExecutorUtil;
import com.intellij.util.indexing.DumbModeAccessType;
import com.intellij.util.indexing.FileBasedIndex;
import org.w3c.dom.Element;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Attr;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

public class AliasExistRule implements XmlValidationRule {

  private static final String ALIAS_IS_NOT_PRESENT_ERROR_MESSAGE = "Provided alias is not present as integration";

  private static final Map<String, Function<Element, String>> FETCH_INTEGRATION_TYPE_FUNCTIONS_FOR_TAGS = Map.of(
    TestlumNodeNamesBundle.message("node.migrate"), targetTag
            -> ValidationRulesAliasUtil.getCorrectIntegrationTagForMigrate(targetTag),
    TestlumNodeNamesBundle.message("node.var.sql"), targetTag
            -> ValidationRulesAliasUtil.getCorrectIntegrationTagForSqlVar(targetTag)
  );

  @Override
  public void validate(final Document doc, final Document normalizedDocument,
                       final Map<Document, Set<Node>> invalidNodesByDoc, final Map<Node, String> errorMessageByNode) {
    if (doc == null) {
      return;
    }

    List<PendingValidation> pendingValidation = findTagsToValidate(doc);
    if (pendingValidation.isEmpty()) {
      return;
    }

    runValidatingAliasWithIndexInBackground(doc, invalidNodesByDoc, errorMessageByNode, pendingValidation);
  }

  /**
   * Identifies and collects tags that need to be validated for an alias rule.
   * For each identified node, a {@code PendingValidation} instance is created, containing the target element
   * and the integration type tag to validate against.
   */
  private List<PendingValidation> findTagsToValidate(Document doc) {
    List<PendingValidation> pendingValidation = new ArrayList<>();
    for (String tagName : AliasRelatedXmlUtil.getScenarioTagsWithAliasList()) {
      NodeList configNodes = doc.getElementsByTagName(tagName);
      for (int i = 0; i < configNodes.getLength(); i++) {
        Element targetTag = (Element) configNodes.item(i);
        pendingValidation.add(new PendingValidation(targetTag, getIntegrationTypeTagToValidateAgainst(tagName, targetTag)));
      }
    }
    return pendingValidation;
  }

  /**
   * Runs a validation process for alias rules on the provided document in a background thread.
   * <p>
   * Why in a background thread?
   * We're always calling {@link ScenarioXmlValidator#validate} from EDT thread - for example
   * when adding a new node to the tree with {@link AbstractXmlTreeEventHandler#validateDomDocument}.
   * But indexing (that's used inside {@link AliasReferenceFindService#getAllIdentifiersForScenarioTag})
   * it the background task. So, there is no guarantee that this indexing will be finished before
   * {@link ScenarioXmlValidator#validate} is called from EDT thread.
   * <p>
   * So, we've extracted this validation process from EDT thread and run it in a background thread
   * with {@code inSmartMode(project)}: the action does not start until indexing has finished.
   */
  private void runValidatingAliasWithIndexInBackground(final Document doc,
                                                       final Map<Document, Set<Node>> invalidNodesByDoc,
                                                       final Map<Node, String> errorMessageByNode,
                                                       final List<PendingValidation> pendingValidation) {
    Project project = ActiveProjectHolder.getActiveProject();
    ReadAction.nonBlocking(() -> {
        try {
          List<Element> invalidAliasNodes = new ArrayList<>();
          for (PendingValidation validation : pendingValidation) {
            if (!aliasExistAsIntegrationType(validation.integrationTypeTag(), validation.targetTag())) {
              invalidAliasNodes.add(validation.targetTag());
            }
          }
          return invalidAliasNodes;
        } catch (IndexNotReadyException e) {
          System.err.println("[IndexNotReadyException]: Index is not ready yet. Retrying validation in background");
          e.printStackTrace();
          DumbService.getInstance(project).runWhenSmart(
            () -> runValidatingAliasWithIndexInBackground(doc, invalidNodesByDoc, errorMessageByNode, pendingValidation));
          return null;
        }
      })
      .inSmartMode(project)
      .expireWhen(project::isDisposed)
      .coalesceBy(AliasExistRule.class, doc)
      .finishOnUiThread(ModalityState.defaultModalityState(), invalid -> {
        if (invalid == null) {
          return;
        }
        for (Element targetTag : invalid) {
          addValidationError(doc, targetTag, invalidNodesByDoc, errorMessageByNode, ALIAS_IS_NOT_PRESENT_ERROR_MESSAGE);
        }
        if (!invalid.isEmpty()) {
          notifyOnScenarioValidationCompleted(doc);
        }
      })
      .submit(AppExecutorUtil.getAppExecutorService());
  }

  private static void notifyOnScenarioValidationCompleted(final Document doc) {
    ActiveProjectHolder.getActiveProject().getMessageBus()
      .syncPublisher(ValidationResultsListener.TOPIC)
      .validationCompleted(doc);
  }

  private String getIntegrationTypeTagToValidateAgainst(final String tagName, final Element targetTag) {
    if (FETCH_INTEGRATION_TYPE_FUNCTIONS_FOR_TAGS.containsKey(targetTag.getTagName())) {
      return FETCH_INTEGRATION_TYPE_FUNCTIONS_FOR_TAGS.get(targetTag.getTagName()).apply(targetTag);
    }
    return tagName;
  }

  private boolean aliasExistAsIntegrationType(final String integrationTypeTag, final Element targetTag) {
    AliasReferenceFindService service = AliasReferenceFindService.getInstance(ActiveProjectHolder.getActiveProject());
    return FileBasedIndex.getInstance().ignoreDumbMode(
      DumbModeAccessType.RAW_INDEX_DATA_ACCEPTABLE,
      () -> service.getAllIdentifiersForScenarioTag(CrossReferenceType.INTEGRATION, integrationTypeTag)
        .stream().anyMatch(isAliasValidPredicate(targetTag))
    );
  }

  private static Predicate<String> isAliasValidPredicate(final Element targetTag) {
    return alias -> {
      Attr aliasAttr = targetTag.getAttributeNode(TestlumAttributeNamesBundle.message("attribute.alias"));
      return aliasAttr != null ? aliasAttr.getTextContent().equals(alias) : alias.equals("DEFAULT");
    };
  }

  private record PendingValidation(Element targetTag, String integrationTypeTag) {}
}
