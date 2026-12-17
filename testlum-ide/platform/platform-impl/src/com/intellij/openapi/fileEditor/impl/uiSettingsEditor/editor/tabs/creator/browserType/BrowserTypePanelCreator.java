// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.browserType;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.BrowserTypeContext;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.enums.BrowserType;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.browser.BrowserFieldCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsXmlUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsFieldUtil.configFieldAttributeSized;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsFieldUtil.configFieldSized;

public class BrowserTypePanelCreator {

  // ELEMENT_NODE (1): Represents an element (e.g., <tag>).
  // ATTRIBUTE_NODE (2): Represents an attribute of an element.
  // TEXT_NODE (3): Represents the actual text content of a node.
  // COMMENT_NODE (8): Represents a comment (e.g., <!-- comment -->).
  // DOCUMENT_NODE (9): Represents the entire document (the root of the document tree).
  private static final short TEXT_CONTENT_NODE_TYPE_CODE = 3;

  public static JBPanel<?> createBrowserTypesPanel(Node browserNode) {
    Node browserTypeNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.type"), browserNode, false);
    if (browserTypeNode == null) {
      browserTypeNode = UiSettingsXmlUtil.createDefaultBrowserTypeNode(browserNode);
    }
    Node selectedBrowserType = null;
    NodeList browserTypeChildNodes = browserTypeNode.getChildNodes();
    for (int i = 0; i < browserTypeChildNodes.getLength(); i++) {
      if (browserTypeChildNodes.item(i).getNodeType() != TEXT_CONTENT_NODE_TYPE_CODE) {
        selectedBrowserType = browserTypeChildNodes.item(i);
      }
    }
    if (selectedBrowserType == null) {
      selectedBrowserType = UiSettingsXmlUtil.createDefaultLocalBrowserNode(browserTypeNode);
    }

    BrowserTypeContext browserTypeContext = new BrowserTypeContext();
    Map<BrowserType, Function<Node, JBPanel<?>>> browserCreationMap = browserTypesCreationMap(browserTypeContext.getFieldsMap(),
                                                                                                                 browserTypeContext.getButtonsMap());
    JBPanel<?> browserTypeConfigPanel = UiSettingsUIUtil.comboBoxPanelsWrapper();

    BrowserType type = BrowserType.fromNodeName(selectedBrowserType.getNodeName());
    JBPanel<?> browserConfigPanel = browserCreationMap.get(type).apply(selectedBrowserType);
    browserTypeConfigPanel.add(browserConfigPanel);

    JComponent browserTypeComboBox = UiSettingsUIUtil.createBrowserTypeComboBox(browserTypeNode, browserCreationMap, browserTypeConfigPanel,
                                                                                selectedBrowserType.getNodeName(), browserTypeContext);
    JBPanel<?> browserTypesPanel = UiPanelUtil.createYAxisOpaquePanel();

    browserTypesPanel.add(browserTypeComboBox);
    browserTypesPanel.add(Box.createVerticalStrut(15));
    browserTypesPanel.add(browserTypeConfigPanel);
    browserTypesPanel.add(Box.createVerticalStrut(10));

    browserTypesPanel.putClientProperty("BrowserTypes", "Panel.DEFAULT");
    browserTypesPanel.putClientProperty("BrowserTypes.Context", browserTypeContext);
    return UiSettingsUIUtil.createBorderWestWrapper(browserTypesPanel);
  }

  public static Map<BrowserType, Function<Node, JBPanel<?>>> browserTypesCreationMap(Map<String, JTextComponent> fieldsMap, Map<String, JToggleButton> buttonsMap) {
    Map<BrowserType, Function<Node, JBPanel<?>>> browserCreationMap = new HashMap<>();
    browserCreationMap.put(BrowserType.LOCAL_BROWSER, (node -> createLocalBrowserPanel(node, fieldsMap)));
    browserCreationMap.put(BrowserType.BROWSER_STACK, (node -> createBrowserStackPanel(node, fieldsMap)));
    browserCreationMap.put(BrowserType.REMOTE_BROWSER, (node -> createRemoteBrowserPanel(node, fieldsMap)));
    browserCreationMap.put(BrowserType.BROWSER_IN_DOCKER,  (node -> createBrowserInDockerPanel(node, fieldsMap, buttonsMap)));
    return browserCreationMap;
  }

  public static JBPanel<?> createLocalBrowserPanel(Node localBrowserNode, Map<String, JTextComponent> fieldsMap) {
    Disposable disposable = Disposer.newDisposable();
    TextFieldValidator VALIDATOR = new TextFieldValidator(disposable);

    JBPanel<?> localBrowserPanel = UiPanelUtil.createContentWrapper();
    localBrowserPanel.setBorder(JBUI.Borders.empty(5, 0));

    JComponent driverVersionField = configFieldAttributeSized(localBrowserNode, TestlumConfigurationTagNamesBundle.message("ui-settings.local-browser.driver-version"), false, TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.driver-version"), VALIDATOR);
    localBrowserPanel.add(driverVersionField, BorderLayout.CENTER);

    fieldsMap.put("driverVersion", UiSettingsUIUtil.getConfigFieldFromWrapper(driverVersionField));
    return localBrowserPanel;
  }

  public static JBPanel<?> createBrowserStackPanel(Node browseStackNode, Map<String, JTextComponent> fieldsMap) {
    Node browserVersion = UiSettingsNodeHelper.findAttributeOrCreate(
      TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack.browser-version"), browseStackNode, StringUtils.EMPTY);
    Node os = UiSettingsNodeHelper.findAttributeOrCreate(
      TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack.os"), browseStackNode, StringUtils.EMPTY);
    Node osVersion = UiSettingsNodeHelper.findAttributeOrCreate(
      TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack.os-version"), browseStackNode, StringUtils.EMPTY);

    Disposable disposable = Disposer.newDisposable();
    TextFieldValidator VALIDATOR = new TextFieldValidator(disposable);

    JBPanel<?> browserStackPanel = new JBPanel<>();
    browserStackPanel.setOpaque(false);
    browserStackPanel.setLayout(new BoxLayout(browserStackPanel, BoxLayout.Y_AXIS));

    JComponent browserVersionField = configFieldSized(browserVersion, TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.version"),
                                                      VALIDATOR, ValidationRule.NOT_EMPTY);
    JComponent browserOsField = configFieldSized(os, TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.os"), VALIDATOR, ValidationRule.NOT_EMPTY);
    JComponent osVersionField = configFieldSized(osVersion, TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.os.version"), VALIDATOR, ValidationRule.NOT_EMPTY);

    browserStackPanel.add(Box.createVerticalStrut(5));
    UiSettingsUIUtil.addComponentWithVerticalStrut(browserStackPanel, browserVersionField);
    UiSettingsUIUtil.addComponentWithVerticalStrut(browserStackPanel, browserOsField);
    browserStackPanel.add(osVersionField);

    fieldsMap.put("browserVersion", UiSettingsUIUtil.getConfigFieldFromWrapper(browserVersionField));
    fieldsMap.put("os", UiSettingsUIUtil.getConfigFieldFromWrapper(browserOsField));
    fieldsMap.put("osVersion",  UiSettingsUIUtil.getConfigFieldFromWrapper(osVersionField));
    return browserStackPanel;
  }

  public static JBPanel<?> createRemoteBrowserPanel(Node remoteBrowserNode, Map<String, JTextComponent> fieldsMap) {
    Disposable disposable = Disposer.newDisposable();
    TextFieldValidator VALIDATOR = new TextFieldValidator(disposable);

    Node browserVersionNode = UiSettingsNodeHelper.findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack.browser-version"), remoteBrowserNode, StringUtils.EMPTY);
    Node remoteBrowserUrlNode = UiSettingsNodeHelper.findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.remote-browser.remote-browser-url"), remoteBrowserNode, StringUtils.EMPTY);

    JBPanel<?> remoteBrowserPanel = com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil.createEmptyRowPanel();
    JComponent browserVersionField = configFieldSized(browserVersionNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.version"), VALIDATOR, ValidationRule.NOT_EMPTY);
    JComponent remoteBrowserUrlField = configFieldSized(remoteBrowserUrlNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.remote-browser.url"),
                                                        VALIDATOR, ValidationRule.NOT_EMPTY, ValidationRule.STRICT_URL);

    remoteBrowserPanel.add(Box.createVerticalStrut(5));
    UiSettingsUIUtil.addComponentWithVerticalStrut(remoteBrowserPanel, browserVersionField);
    remoteBrowserPanel.add(remoteBrowserUrlField);

    fieldsMap.put("browserVersion",  UiSettingsUIUtil.getConfigFieldFromWrapper(browserVersionField));
    fieldsMap.put("remoteBrowserURL",  UiSettingsUIUtil.getConfigFieldFromWrapper(remoteBrowserUrlField));
    return remoteBrowserPanel;
  }

  public static JBPanel<?> createBrowserInDockerPanel(Node browserInDockerNode, Map<String, JTextComponent> fieldsMap, Map<String, JToggleButton> buttonsMap) {
    Disposable disposable = Disposer.newDisposable();
    TextFieldValidator VALIDATOR = new TextFieldValidator(disposable);

    JBPanel<?> browserInDockerPanel = new JBPanel<>(new GridBagLayout());
    browserInDockerPanel.setOpaque(false);
    browserInDockerPanel.add(Box.createVerticalStrut(10));

    Node browserVersionNode = UiSettingsNodeHelper.findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser-in-docker.version"), browserInDockerNode, StringUtils.EMPTY);

    Node enableVNCNode =
      UiSettingsNodeHelper.findBooleanAttributeOrCreate(
        TestlumConfigurationTagNamesBundle.message("ui-settings.browser-in-docker.enable-vnc"),
        browserInDockerNode
      );

    JComponent browserVersion = configFieldSized(browserVersionNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.version"), VALIDATOR, ValidationRule.NOT_EMPTY);
    JComponent dockerNetwork = configFieldAttributeSized(browserInDockerNode, TestlumConfigurationTagNamesBundle.message("ui-settings.browser-in-docker.network"), false, TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.docker-network"), VALIDATOR);

    JBPanel<?> outputFolderPanelWrapper = new JBPanel();
    JComponent outputFolder = BrowserFieldCreator.createOutputFolderFields(browserInDockerNode);
    outputFolderPanelWrapper.add(outputFolder);

    JTextComponent outputFolderField = UiSettingsUIUtil.getConfigFieldFromWrapper(outputFolder);
    JBPanel<?> screenRecordingButton = BrowserFieldCreator.createEnableScreenRecordingToggle(browserInDockerNode, outputFolder);
    JToggleButton screenRecordingToggle = UiSettingsUIUtil.getToggleButtonFromWrapper(screenRecordingButton);

    BrowserFieldCreator.setOutputFolderValidator(screenRecordingToggle, outputFolderField, VALIDATOR);

    JBPanel<?> enableVNCButton = UiSettingsUIUtil.createToggleButtonWithLabel(TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.vnc"), enableVNCNode);
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.NONE;
    gbc.weightx = 0;
    browserInDockerPanel.add(browserVersion, gbc);
    gbc.gridx++;
    gbc.weightx = 1;
    gbc.insets = new Insets(10, 0, 0, 10);
    browserInDockerPanel.add(enableVNCButton, gbc);
    gbc.gridx = 0;
    gbc.gridy++;
    gbc.weightx = 0;
    browserInDockerPanel.add(dockerNetwork, gbc);
    gbc.gridx++;
    gbc.weightx = 1;
    browserInDockerPanel.add(screenRecordingButton, gbc);
    gbc.gridx = 0;
    gbc.gridy++;
    gbc.weightx = 0;
    browserInDockerPanel.add(outputFolder, gbc);

    fieldsMap.put("browserVersion", UiSettingsUIUtil.getConfigFieldFromWrapper(browserVersion));
    fieldsMap.put("dockerNetwork", UiSettingsUIUtil.getConfigFieldFromWrapper(dockerNetwork));
    fieldsMap.put("outputFolder", UiSettingsUIUtil.getConfigFieldFromWrapper(outputFolder));

    buttonsMap.put("enableVNC", UiSettingsUIUtil.getToggleButtonFromWrapper(enableVNCButton));
    buttonsMap.put("screenRecording", UiSettingsUIUtil.getToggleButtonFromWrapper(screenRecordingButton));
    return browserInDockerPanel;
  }

}
