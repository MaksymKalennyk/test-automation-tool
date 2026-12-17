// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.XmlNodePathBuilder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.collector.IntegrationFileNodesCollector;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.order.XmlTagOrderStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.rename.AliasRenameService;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.rename.dto.AliasRenameRequest;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.OrderedXmlInserter;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.impl.ApiIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigLabeledTextField;
import com.intellij.openapi.fileEditor.impl.shared.util.xml.config.ConfigXmlUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.ValidatorUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.util.text.Strings;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import org.w3c.dom.*;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.INTEGRATION_FIELD_TYPE_KEY;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.ALIAS_FIELD_TYPE_VALUE;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.INTEGRATION_PANEL_TYPE_KEY;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.AUTO_COMMIT_DEFAULT;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.ENABLED_ATTR_NAME;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.ALIAS_ATTR_NAME;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.AUTO_COMMIT_TAG;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.AUTH_TAG;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.HIKARI_TAG;


public class IntegrationsXmlUtil {

  public static String INTEGRATIONS_XMLNS = "http://www.knubisoft.com/testlum/testing/model/global-config";
  public static String INTEGRATIONS_XSI = "http://www.w3.org/2001/XMLSchema-instance";
  public static String INTEGRATIONS_SCHEMA_LOCATION = "http://www.knubisoft.com/testlum/testing/model/global-config global-config.xsd";

  public static final XmlTagOrderStrategy HIKARI_ORDER_STRATEGY = new XmlTagOrderStrategy(List.of(
    "connectionTimeout", "idleTimeout", "maxLifetime", "maximumPoolSize",
    "minimumIdle", "connectionInitSql", "connectionTestQuery", "poolName", "autoCommit"
  ));

  public static Node createNewConfigNode(Node integrationNode, UiTagSelectable tag) {
    Element newConfigNode = integrationNode.getOwnerDocument().createElement(tag.getConfigXmlName());
    integrationNode.appendChild(newConfigNode);
    return newConfigNode;
  }

  public static boolean fetchBooleanOrDefault(Node configNode, String nodeName, boolean defaultValue, boolean isAttribute) {
    boolean isTruncateEnabled = defaultValue;
    if (configNode != null) {
      Node truncateAttr = getNodeOrAttribute(configNode, nodeName, isAttribute);
      if (truncateAttr != null) {
        isTruncateEnabled = isAttribute ?
                            Boolean.parseBoolean(truncateAttr.getNodeValue()) :
                            Boolean.parseBoolean(truncateAttr.getTextContent());
      }
    }
    return isTruncateEnabled;
  }

  private static Node getNodeOrAttribute(Node configNode, String nodeName, boolean isAttribute) {
    Node truncateAttr;
    if (isAttribute) {
      truncateAttr =  XMLUtil.getNodeAttribute(configNode, nodeName);
    } else {
      truncateAttr = XMLUtil.findNodeByName(nodeName, configNode, false);
    }
    return truncateAttr;
  }

  public static void setFieldTextFromAttribute(Node configNode, String attributeName, JTextComponent field,
                                               IntegrationsPreviewFileEditor editor) {
    Node attrNode = XMLUtil.getNodeAttribute(configNode, attributeName);
    if (attrNode != null) {
      field.setText(attrNode.getNodeValue());
    }
    setFieldListenerForAttribute(configNode, attributeName, (ConfigLabeledTextField)field, editor);
  }

  public static void setFieldListenerForAttribute(Node configNode, String attributeName, ConfigLabeledTextField field,
                                                  IntegrationsPreviewFileEditor editor) {
    UIFieldUtil.addChangeListener(field, configNode, injectedValue -> {
      Node liveConfigNode = XmlNodePathBuilder.resolveLiveNode(editor.getDomDocument(), configNode);
      if (liveConfigNode == null) {
        return;
      }
      if (liveConfigNode instanceof Element element) {
        element.setAttribute(attributeName, injectedValue);
      }
    });
  }

  public static void setFieldTextFromNodeValue(Node configNode, String nodeName, ConfigLabeledTextField field) {
    setFieldTextFromNodeValue(configNode, nodeName, field, injectedValue -> {
      Node existingChildNode = XMLUtil.getExistingNode(configNode, nodeName);
      existingChildNode.setTextContent(injectedValue);
    });
  }

  public static void setFieldTextFromNodeValue(Node configNode, String nodeName, ConfigLabeledTextField field, Consumer<String> insertNodeAction) {
    Node childNode = XMLUtil.findNodeByName(nodeName, configNode, false);
    if (childNode != null) {
      field.setText(childNode.getTextContent());
    }
    UIFieldUtil.addChangeListener(field, configNode, injectedValue -> {
      insertNodeAction.accept(injectedValue);
    });
  }

  public static String getAliasFromNode(Node configNode) {
    Node aliasAttr = XMLUtil.getNodeAttribute(configNode, ALIAS_ATTR_NAME);
    if (aliasAttr == null || aliasAttr.getTextContent() == null) {
      return "";
    }
    return aliasAttr.getTextContent();
  }

  public static void processAliasPendingChanges(Container integrationPanel, VirtualFile virtualFile, IntegrationsPreviewFileEditor editor) {
    List<JComponent> aliasFields = UIUtils.findComponentsWithProperty(integrationPanel, INTEGRATION_FIELD_TYPE_KEY, ALIAS_FIELD_TYPE_VALUE);
    for (JComponent component : aliasFields) {
      if (component instanceof JTextComponent field) {
        processSingleAliasPendingChange(field, virtualFile, editor);
      }
    }
  }

  private static void processSingleAliasPendingChange(JTextComponent field, VirtualFile virtualFile, IntegrationsPreviewFileEditor editor) {
    Node node = ((Node)field.getClientProperty("aliasNode"));
    UiTagSelectable tagSelectable = ((UiTagSelectable)field.getClientProperty("aliasTagSelectable"));
    TextFieldValidator validator = ValidatorUtil.createTextFieldValidator();
    AliasRenameService renameService = AliasRenameService.getInstance();
    if (node != null && tagSelectable != null ) {
      renameService.renameAlias(new AliasRenameRequest(field, node, tagSelectable, virtualFile, validator), editor,
                                () -> editor.flushDomToTextSilently());
    }
  }

  public static Consumer<Component> getSwapNodesConsumer(Node integrationNode) {
    return replaceComponent -> {
      if (!(replaceComponent instanceof JComponent replaceJComponent)) {
        return;
      }
      Optional.ofNullable(replaceJComponent.getClientProperty(INTEGRATION_PANEL_TYPE_KEY)).ifPresent(uiPanelType -> {
        UiTagSelectable type = (UiTagSelectable)uiPanelType;
        Node parentNode = integrationNode.getParentNode();
        Node replaceNode = XMLUtil.findNodeByName(type.getIntegrationXmlName(), parentNode, false);
        if (replaceNode != null) {
          ConfigXmlUtil.swapNodes(parentNode, integrationNode, replaceNode);
        }
      });
    };
  }

  public static String getValueFromNode(Node node, String xmlTag, boolean isAttribute) {
    return isAttribute ?
           fetchValueFromAttribute(node, xmlTag) :
           fetchValueFromTag(node, xmlTag, false);
  }

  public static String fetchValueFromAttribute(Node node, String xmlTag) {
    String value = "";
    Node attrNode = XMLUtil.getNodeAttribute(node, xmlTag);
    if (attrNode != null) {
      value = attrNode.getNodeValue();
    }
    return value;
  }

  public static String fetchValueFromTag(Node node, String xmlTag, boolean recursive) {
    String value = "";
    Node childNode = XMLUtil.findNodeByName(xmlTag, node, recursive);
    if (childNode != null) {
      value = childNode.getTextContent();
    }
    return value;
  }

  public static Node getExistingAuthNode(Node configNode) {
    Node authNode = XMLUtil.findNodeByName(AUTH_TAG, configNode, false);
    if (authNode == null) {
      authNode = ApiIntegrationTagModifier.createAuthNode(configNode);
    }
    return authNode;
  }

  public static Consumer<Boolean> getXmlConsumer(Supplier<Node> parentNode, String nodeName, boolean isAttribute) {
    return isAttribute ?
           getAttributeSetConsumer(parentNode, nodeName) :
           getNodeSetConsumer(parentNode, nodeName);
  }

  private static Consumer<Boolean> getNodeSetConsumer(Supplier<Node> parentNode, String nodeName) {
    return isSelected -> XMLUtil.getExistingNode(parentNode.get(), nodeName).setTextContent(String.valueOf(isSelected));
  }

  private static Consumer<Boolean> getAttributeSetConsumer(Supplier<Node> parentNode, String nodeName) {
    return isSelected -> XMLUtil.setAttribute(parentNode.get(), nodeName, String.valueOf(isSelected));
  }

  public static Node getExistingAliasAttr(Node configNode, UiTagSelectable tag) {
    if (configNode instanceof Element element && !element.hasAttribute(ALIAS_ATTR_NAME)) {
      String defaultAliasValue = getNextDefaultAlias(configNode, tag);
      XMLUtil.setAttribute(configNode, ALIAS_ATTR_NAME, defaultAliasValue);
    }
    return XMLUtil.getNodeAttribute(configNode, ALIAS_ATTR_NAME);
  }

  private static String getNextDefaultAlias(Node configNode, UiTagSelectable tag) {
    String defaultAliasPrefix = tag.getDefaultAliasPrefix();
    int defaultNumber = findNumberOfIntegrationsWithDefaultAlias(configNode, tag) + 1;
    return formatDefaultAliasName(defaultAliasPrefix, defaultNumber);
  }

  private static String formatDefaultAliasName(String defaultAliasPrefix, int defaultNumber) {
    String defaultAliasValue = defaultAliasPrefix;
    if (defaultNumber > 0) {
      defaultAliasValue += "_" + defaultNumber;
    }
    return defaultAliasValue;
  }

  private static int findNumberOfIntegrationsWithDefaultAlias(Node configNode, UiTagSelectable tag) {
    if (configNode.getParentNode() == null || tag == null || Strings.isEmptyOrSpaces(tag.getDefaultAliasPrefix())) {
      return 0;
    }
    List<String> defaultAliases = findDefaultAliases(configNode, tag);
    return defaultAliases.isEmpty() ? -1 : getMaximumNumberOfDefaultAlias(defaultAliases, tag.getDefaultAliasPrefix());
  }

  private static Integer getMaximumNumberOfDefaultAlias(List<String> defaultAliases, String defaultAliasPrefix) {
    return defaultAliases.stream()
      .map(alias -> getDefaultAliasNumber(alias, defaultAliasPrefix))
      .filter(Objects::nonNull)
      .max(Integer::compare)
      .orElse(0);
  }

  private static List<String> findDefaultAliases(Node configNode, UiTagSelectable tag) {
    return IntegrationFileNodesCollector.collectConfigAliasesFromSpecificDocument(tag, configNode.getOwnerDocument()).stream()
      .filter(alias -> isDefaultAlias(alias, tag.getDefaultAliasPrefix()))
      .toList();
  }

  private static boolean isDefaultAlias(String alias, String defaultAliasPrefix) {
    return getDefaultAliasNumber(alias, defaultAliasPrefix) != null;
  }

  private static Integer getDefaultAliasNumber(String alias, String defaultAliasPrefix) {
    if (alias.equals(defaultAliasPrefix)) {
      return 0;
    }
    String numberedAliasPrefix = defaultAliasPrefix + "_";
    if (!alias.startsWith(numberedAliasPrefix)) {
      return null;
    }
    try {
      return Integer.parseInt(alias.substring(numberedAliasPrefix.length()));
    } catch (NumberFormatException e) {
      return null;
    }
  }

  public static void setHikariNodeWithValueInOrder(Node configNode, String propertyName, String injectedValue,
                                                   OrderedXmlInserter inserter, IntegrationsPreviewFileEditor editor) {
    Node liveConfigNode = XmlNodePathBuilder.resolveLiveNode(editor.getDomDocument(), configNode);
    if (liveConfigNode == null) {
      return;
    }
    Node hikariNode = getExistingHikariNode(liveConfigNode);
    Element targetNode = (Element)XMLUtil.findNodeByName(propertyName, hikariNode, false);
    if (targetNode == null) {
      targetNode = hikariNode.getOwnerDocument().createElement(propertyName);
      inserter.insert(hikariNode, targetNode);
    }
    targetNode.setTextContent(injectedValue);
  }

  private static Node getExistingHikariNode(Node configNode) {
    Node hikariNode = XMLUtil.getExistingNode(configNode, HIKARI_TAG);
    if (XMLUtil.findNodeByName(AUTO_COMMIT_TAG, hikariNode, false) == null) {
      Node autoCommitNode = XMLUtil.getExistingNode(hikariNode, AUTO_COMMIT_TAG);
      autoCommitNode.setTextContent(AUTO_COMMIT_DEFAULT);
    }
    return hikariNode;
  }

  public static boolean getEnabledAttributeValue(Node configNode) {
    Node enabledAttr = XMLUtil.getNodeAttribute(configNode, ENABLED_ATTR_NAME);
    return Boolean.parseBoolean(enabledAttr.getNodeValue());
  }

  public static String getAliasFromConfigNode(Node configNode) {
    if (configNode instanceof Element element) {
      return element.getAttribute(TestlumAttributeNamesBundle.message("attribute.alias"));
    }
    return null;
  }

  public static void addNewNode(Document document, String tagName, String value, Node node) {
    Element newNode = document.createElement(tagName);
    newNode.setTextContent(value);
    node.appendChild(newNode);
  }

  public static Node findIntegrationNode(Node configNode, Document actualDocument) {
    Node parentIntegrationNode = configNode.getParentNode();
    int nodeIndex = XMLUtil.findNodeIndex(parentIntegrationNode, configNode);
    Node actualParentIntegrationNode = XMLUtil.findNodeByName(parentIntegrationNode.getNodeName(), actualDocument.getDocumentElement(), false);
    if (actualParentIntegrationNode == null) {
      return configNode;
    }
    Node actualConfigNode = XMLUtil.findElementNodeByIndex(actualParentIntegrationNode, nodeIndex);
    if (actualConfigNode == null) {
      return configNode;
    }
    String targetAlias = configNode.getAttributes().getNamedItem(ALIAS_ATTR_NAME).getTextContent();
    String actualAlias = actualConfigNode.getAttributes().getNamedItem(ALIAS_ATTR_NAME).getTextContent();
    if (Objects.equals(targetAlias, actualAlias)) {
      return actualConfigNode;
    }
    return configNode;
  }
}
