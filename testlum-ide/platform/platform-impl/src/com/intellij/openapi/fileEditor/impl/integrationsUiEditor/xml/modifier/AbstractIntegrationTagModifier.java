// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.XmlNodePathBuilder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigLabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.util.text.Strings;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.util.Arrays;
import java.util.function.Consumer;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.*;

public abstract class AbstractIntegrationTagModifier<T extends Enum<T> & UiTagSelectable> {

  public static final String XMLNS = "xmlns";
  public static final String XSI = "xmlns:xsi";
  public static final String SCHEMA_LOCATION = "xsi:schemaLocation";

  protected T integrationTagType;
  protected IntegrationsPreviewFileEditor editor;
  private final OrderedXmlInserter inserter;

  protected AbstractIntegrationTagModifier(T integrationTagType, IntegrationsPreviewFileEditor editor) {
    this.integrationTagType = integrationTagType;
    this.editor = editor;
    this.inserter = new OrderedXmlInserter(integrationTagType);
  }

  protected Node getExistingRootIntegrationNode() {
    Element rootElement = editor.getDomDocument().getDocumentElement();
    if (rootElement == null) {
      rootElement = createIntegrationsRootNode();
    }
    return rootElement;
  }

  private Element createIntegrationsRootNode() {
    Element integrationsNode = editor.getDomDocument().createElement(INTEGRATIONS_ROOT_NAME);
    integrationsNode.setAttribute(XMLNS, IntegrationsXmlUtil.INTEGRATIONS_XMLNS);
    integrationsNode.setAttribute(XSI, IntegrationsXmlUtil.INTEGRATIONS_XSI);
    integrationsNode.setAttribute(SCHEMA_LOCATION, IntegrationsXmlUtil.INTEGRATIONS_SCHEMA_LOCATION);
    editor.getDomDocument().appendChild(integrationsNode);
    return integrationsNode;
  }

  public Node getExistingIntegrationTagNode() {
    Node rootNode = getExistingRootIntegrationNode();
    Node integrationNode = XMLUtil.findNodeByName(integrationTagType.getIntegrationXmlName(), rootNode, false);
    if (integrationNode == null) {
      integrationNode = editor.getDomDocument().createElement(integrationTagType.getIntegrationXmlName());
      XMLUtil.insertNodeBeforeComment(editor.getDomDocument(), (Element)integrationNode);
    }
    return integrationNode;
  }

  public Node createConfigNode() {
    Node integrationTagNode = getExistingIntegrationTagNode();
    return IntegrationsXmlUtil.createNewConfigNode(integrationTagNode, integrationTagType);
  }

  public void flushDocumentWithPsiUpdate() {
    editor.flushDocumentWithPsiUpdate();
  }

  public static void getExistingEnabledAttribute(Node configNode) {
    if (XMLUtil.getNodeAttribute(configNode, ENABLED_ATTR_NAME) == null) {
      XMLUtil.setAttribute(configNode, ENABLED_ATTR_NAME, ENABLED_DEFAULT_VALUE);
    }
  }

  public void insertNodeInOrder(Node configNode, String nodeName, ConfigLabeledTextField field, boolean deleteIfEmpty) {
    insertNodeWithInserter(configNode, nodeName, field, inserter, deleteIfEmpty);
  }

  private void insertNodeWithInserter(Node configNode, String nodeName, ConfigLabeledTextField field, OrderedXmlInserter customInserter,
                                      boolean deleteIfEmpty, Consumer<String> ... additionalActions) {
    UIFieldUtil.addChangeListener(field, configNode, injectedValue -> {
      Node liveConfigNode = XmlNodePathBuilder.resolveLiveNode(editor.getDomDocument(), configNode);
      if (liveConfigNode == null) {
        return;
      }
      Arrays.stream(additionalActions).forEach(action -> action.accept(injectedValue));
      Element targetNode = (Element)XMLUtil.findNodeByName(nodeName, liveConfigNode, false);
      if (targetNode == null) {
        targetNode = liveConfigNode.getOwnerDocument().createElement(nodeName);
        customInserter.insert(liveConfigNode, targetNode);
      }
      if (deleteIfEmpty && Strings.isEmptyOrSpaces(injectedValue)) {
        XMLUtil.removeNodeFromParent(targetNode);
      } else {
        targetNode.setTextContent(injectedValue);
      }
    });
  }

  public IntegrationsPreviewFileEditor getEditor() {
    return editor;
  }
}
