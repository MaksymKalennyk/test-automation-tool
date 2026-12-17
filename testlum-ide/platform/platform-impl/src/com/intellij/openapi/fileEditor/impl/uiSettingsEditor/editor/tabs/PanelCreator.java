// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.OrderedXmlInserter;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.util.*;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.SavedXmlNodesHolder;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.service.UiSettingsService;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.mobile.ConnectionTypeActionListener;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.DevicePanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.WebPanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsFieldUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsXmlUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBRadioButton;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import java.util.Optional;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.CONFIG_SUBPANEL_COLOR;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.*;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.NodeOrderingUtil.WEB_GENERAL_ORDER_STRATEGY;

public class PanelCreator {

  private static final OrderedXmlInserter generalConfigurationNodesInserter = new OrderedXmlInserter(WEB_GENERAL_ORDER_STRATEGY);

  public static JPanel createGeneralConfigsPanel(String title, Node node, TextFieldValidator VALIDATOR, UiSettingsService service) {
    JPanel content;
    if (title.equals(TestlumConfigurationUiLabelsBundle.message("ui-settings.native"))) {
      content = createGeneralConfigs(title, node,  VALIDATOR, service);
    } else {
      content = generalConfigsWithBaseURL(title, node, VALIDATOR, service);
    }

    JPanel wrapper = new ConfigRoundedPanel(new BorderLayout(), 0, 15, CONFIG_SUBPANEL_COLOR);
    wrapper.add(Box.createVerticalStrut(5));
    wrapper.setBorder(new RoundedLineBorder(Color.GRAY, 1, 15));
    wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

    wrapper.add(content, BorderLayout.WEST);
    return wrapper;
  }

  private static JPanel generalConfigsWithBaseURL(String title, Node parentNode, TextFieldValidator VALIDATOR, UiSettingsService service) {
    JPanel generalConfigs = createGeneralConfigs(title, parentNode, VALIDATOR, service);

    Node baseUrlNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.base-url"), parentNode,
                                                             BASE_URL_DEFAULT, generalConfigurationNodesInserter);
    JComponent urlField = UiSettingsFieldUtil.configFieldSized(baseUrlNode,
                                                               TestlumConfigurationUiLabelsBundle.message("ui-settings.url"),
                                                               StringUtils.EMPTY,
                                                               350, 50,
                                                               CONFIG_SUBPANEL_COLOR,
                                                               VALIDATOR,
                                                               ValidationRule.NOT_EMPTY, ValidationRule.STRICT_URL);
    urlField.setAlignmentX(Component.LEFT_ALIGNMENT);

    generalConfigs.add(urlField, URL_FIELD_INDEX);
    generalConfigs.add(Box.createVerticalStrut(15), URL_FIELD_STRUT_INDEX);
    return generalConfigs;
  }

  private static JPanel createGeneralConfigs(String title, Node parentNode, TextFieldValidator VALIDATOR, UiSettingsService service) {
    Node enabledNode = UiSettingsNodeHelper.findBooleanAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("config.enabled"),  parentNode);
    Node browserSettingsNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.settings"), parentNode, false);

    Node takeScreenshotNode;
    Node elementAutowaitNode;

    if (browserSettingsNode != null) {
      takeScreenshotNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.take-screenshots"),
                                                                 browserSettingsNode, generalConfigurationNodesInserter);
      elementAutowaitNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.element-autowait"),
                                                                  browserSettingsNode, generalConfigurationNodesInserter);
    } else {
      takeScreenshotNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.take-screenshots"), parentNode, generalConfigurationNodesInserter);
      elementAutowaitNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.element-autowait"), parentNode, generalConfigurationNodesInserter);
    }

    Node takeScreenshotEnabledNode = UiSettingsNodeHelper.findBooleanAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("config.enabled"), takeScreenshotNode);
    Node autowaitSeconds = UiSettingsNodeHelper.findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.element-autowait.seconds"), elementAutowaitNode, UiSettingsConstants.ELEMENT_AUTOWAIT_SECONDS_DEFAULT);
    JPanel enabled = UiSettingsUIUtil.createEnabledConfigurationButtonPanel(title, enabledNode);
    enabled.setAlignmentX(Component.LEFT_ALIGNMENT);
    JPanel takeScreenshot = UiSettingsUIUtil.createToggleButtonWithLabel(TestlumConfigurationUiLabelsBundle.message("ui-settings.take-screenshots"), takeScreenshotEnabledNode);
    takeScreenshot.setAlignmentX(Component.LEFT_ALIGNMENT);
    JComponent autowaitField = UiSettingsFieldUtil.configFieldSized(autowaitSeconds,
                                                                    TestlumConfigurationUiLabelsBundle.message("ui-settings.element-autowait"),
                                                                    StringUtils.EMPTY,
                                                                    250, 50,
                                                                    CONFIG_SUBPANEL_COLOR,
                                                                    VALIDATOR,
                                                                    ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER);
    autowaitField.setAlignmentX(Component.LEFT_ALIGNMENT);

    JPanel generalConfigs = new JPanel();
    generalConfigs.setLayout(new BoxLayout(generalConfigs, BoxLayout.Y_AXIS));
    generalConfigs.setOpaque(false);
    generalConfigs.setBorder(JBUI.Borders.empty(15, 10));

    generalConfigs.add(enabled);
    generalConfigs.add(Box.createVerticalStrut(15));
    generalConfigs.add(takeScreenshot);
    generalConfigs.add(Box.createVerticalStrut(15));
    generalConfigs.add(autowaitField);
    if (title.equals(TestlumConfigurationUiLabelsBundle.message("ui-settings.webconfig"))) {
      generalConfigs.add(Box.createVerticalStrut(10));
      generalConfigs.add(WebPanelCreator.createAutoHealingSection(parentNode));
    }

    setupEnabledButtonListener(enabled, enabledNode, parentNode, service);

    return generalConfigs;
  }

  private static void setupEnabledButtonListener(JPanel enabledPanel, Node enabledNode, Node configNode, UiSettingsService service) {
    JToggleButton enabledButton = UIUtil.findComponentOfType(enabledPanel, JToggleButton.class);
    if (enabledButton == null) {
      return;
    }
    if (!enabledButton.isSelected() && !UiSettingsXmlUtil.isConfigNodeValid(configNode) && configNode.getParentNode() != null) {
      XMLUtil.removeNodeFromParent(configNode);
      service.getEditorContext().getSavedXmlNodesHolder().saveNodeInNodeHolder(configNode);
    }
    enabledButton.addActionListener(e -> {
      enabledButton.setSelected(!enabledButton.isSelected());
      enabledNode.setTextContent(String.valueOf(enabledButton.isSelected()));
      processSwitchingConfigurationState(enabledButton.isSelected(), configNode, service);
    });
  }

  private static void processSwitchingConfigurationState(boolean isEnabled, Node configNode, UiSettingsService service) {
    Document document = service.getParsingService().getDom();
    String nodeName = configNode.getNodeName();
    SavedXmlNodesHolder xmlNodesHolder = service.getEditorContext().getSavedXmlNodesHolder();
    Optional<Node> foundNodeInXml = Optional.ofNullable(XMLUtil.findNodeByName(nodeName, document.getDocumentElement(), false));
    configNode = foundNodeInXml.isPresent() ? foundNodeInXml.get() : xmlNodesHolder.getSavedNode(configNode).orElse(configNode);
    Node enabledNode = UiSettingsNodeHelper.findBooleanAttributeOrCreate(
      TestlumConfigurationTagNamesBundle.message("config.enabled"), configNode);
    enabledNode.setTextContent(String.valueOf(isEnabled));
    if (UiSettingsXmlUtil.isConfigNodeValid(configNode)) {
      if (configNode.getParentNode() == null || foundNodeInXml.isEmpty()) {
        importConfigNodeToDocument(configNode, service, xmlNodesHolder, document);
      }
    } else {
      processInvalidNodeOnToggle(isEnabled, configNode, service, xmlNodesHolder, document);
    }
  }

  private static void processInvalidNodeOnToggle(final boolean isEnabled, final Node configNode, final UiSettingsService service,
                                                 final SavedXmlNodesHolder xmlNodesHolder, final Document document) {
    if (!isEnabled) {
      if (configNode.getParentNode() != null) {
        XMLUtil.removeNodeFromParent(configNode);
        xmlNodesHolder.saveNodeInNodeHolder(configNode);
      }
    } else {
      importConfigNodeToDocument(configNode, service, xmlNodesHolder, document);
    }
  }

  private static void importConfigNodeToDocument(final Node configNode, final UiSettingsService service,
                                                 final SavedXmlNodesHolder xmlNodesHolder, final Document document) {
    xmlNodesHolder.saveNodeInNodeHolder(UiSettingsXmlUtil.importConfigNode(document, configNode));
    service.getUiSettingsFileEditor().writeDOMDocument();
    service.initView();
  }

  public static JBPanel<?> createConfigContent(Node configNode, String title, UiSettingsService service) {
    Document domDocument = service.getParsingService().getDom();
    Node effectiveNode = configNode;
    if (effectiveNode == null) {
      String tag = title.equals(TestlumConfigurationUiLabelsBundle.message("ui-settings.native"))
                   ? TestlumConfigurationTagNamesBundle.message("ui-settings.native")
                   : TestlumConfigurationTagNamesBundle.message("ui-settings.mobilebrowser");

      effectiveNode = domDocument.createElement(tag);
    }
    JBPanel<?> deviceListPanel = DevicePanelCreator.createDeviceListPanel();
    DevicePanelCreator.fillDevicesFromExisting(effectiveNode, deviceListPanel, service);

    JPanel devicePanel = DevicePanelCreator.createDevicePanel(deviceListPanel, service);
    devicePanel.putClientProperty("deviceListPanel", deviceListPanel);
    devicePanel.putClientProperty("configNode", effectiveNode);
    devicePanel.putClientProperty("domDocument", domDocument);

    JBPanel<?> configPanel = new JBPanel<>();
    configPanel.setLayout(new BoxLayout(configPanel, BoxLayout.Y_AXIS));
    configPanel.setOpaque(false);
    configPanel.setBorder(JBUI.Borders.empty(10, 0));

    Disposable disposable = Disposer.newDisposable();
    TextFieldValidator VALIDATOR = new TextFieldValidator(disposable);

    UiSettingsUIUtil.addComponentWithVerticalStrut(configPanel, createGeneralConfigsPanel(title, effectiveNode, VALIDATOR, service), 20);
    UiSettingsUIUtil.addComponentWithVerticalStrut(configPanel, createConnectionPanel(effectiveNode, VALIDATOR), 20);
    configPanel.add(devicePanel);
    return configPanel;
  }

  public static JPanel createConnectionPanel(Node configTabNode, TextFieldValidator VALIDATOR) {
    Node connectionNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.connection"),
                                                                configTabNode, generalConfigurationNodesInserter);

    JBPanel<?> panelForUrl = new JBPanel<>();
    panelForUrl.setLayout(new BoxLayout(panelForUrl, BoxLayout.X_AXIS));
    panelForUrl.setBackground(CONFIG_SUBPANEL_COLOR);
    panelForUrl.setOpaque(false);
    panelForUrl.setAlignmentX(Component.LEFT_ALIGNMENT);

    JBPanel<?> radioButtonsPanel = new JBPanel<>();
    radioButtonsPanel.setLayout(new BoxLayout(radioButtonsPanel, BoxLayout.Y_AXIS));
    radioButtonsPanel.setOpaque(false);

    JBRadioButton appium = new JBRadioButton(TestlumConfigurationUiLabelsBundle.message("ui-settings.capabilities.appium.server"));
    appium.setOpaque(false);
    appium.setAlignmentX(Component.LEFT_ALIGNMENT);
    JBRadioButton browserStack = new JBRadioButton(TestlumConfigurationUiLabelsBundle.message("ui-settings.capabilities.browserstack"));
    browserStack.setOpaque(false);
    browserStack.setAlignmentX(Component.LEFT_ALIGNMENT);

    ButtonGroup group = new ButtonGroup();
    group.add(appium);
    group.add(browserStack);

    appium.addActionListener(
      new ConnectionTypeActionListener(
        APPIUM_KEY,
        connectionNode,
        panelForUrl,
        radioButtonsPanel,
        VALIDATOR
      )
    );

    browserStack.addActionListener(
      new ConnectionTypeActionListener(
        BROWSERSTACK_KEY,
        connectionNode,
        panelForUrl,
        radioButtonsPanel,
        VALIDATOR
      )
    );

    radioButtonsPanel.add(Box.createVerticalStrut(10));
    radioButtonsPanel.add(appium);
    radioButtonsPanel.add(Box.createVerticalStrut(10));
    radioButtonsPanel.add(browserStack);
    radioButtonsPanel.add(Box.createVerticalStrut(10));
    radioButtonsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JSeparator separator = UiSettingsUIUtil.createSeparator();
    separator.setAlignmentX(Component.LEFT_ALIGNMENT);

    JBPanel<?> connectionPanel = new ConfigRoundedPanel(0, 15, CONFIG_SUBPANEL_COLOR);
    RoundedLineBorder roundedBorder = new RoundedLineBorder(Color.GRAY, 1, 15);
    connectionPanel.setBorder(new CompoundBorder(roundedBorder, JBUI.Borders.empty(10)));
    connectionPanel.setLayout(new BoxLayout(connectionPanel, BoxLayout.Y_AXIS));
    connectionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    connectionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, connectionPanel.getPreferredSize().height));

    UiSettingsUIUtil.addComponentWithVerticalStrut(connectionPanel,
                                                   UiSettingsUIUtil.boldLabel(TestlumConfigurationUiLabelsBundle.message("ui-settings.connection")));
    UiSettingsUIUtil.addComponentWithVerticalStrut(connectionPanel, separator);
    connectionPanel.add(radioButtonsPanel);
    connectionPanel.add(panelForUrl);

    processSelectedConnection(connectionNode, appium, browserStack, panelForUrl, VALIDATOR, radioButtonsPanel);

    return UiSettingsUIUtil.createBorderNorthWrapper(connectionPanel);
  }

  private static void processSelectedConnection(Node connectionNode, JRadioButton appium, JRadioButton browserStack, JBPanel<?> panelForUrl, TextFieldValidator VALIDATOR,
                                                JBPanel<?> radioButtonsPanel) {
    if (XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.browser-stack"), connectionNode, false) != null) {
      browserStack.setSelected(true);
      radioButtonsPanel.putClientProperty(UiSettingsConstants.BROWSERSTACK_LOGIN_PROPERTY_KEY, true);
      UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.browser-stack"), connectionNode);
    } else {
      appium.setSelected(true);

      Node appiumNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.appium.server"), connectionNode);
      Node appiumServerUrlNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.appium.server-url"), appiumNode, UiSettingsConstants.APPIUM_SERVER_URL_DEFAULT_VALUE);

      JComponent appiumServerURLField = createAppiumUrlField(appiumServerUrlNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.capabilities.appium.server.url"),
                                                             VALIDATOR);
      panelForUrl.add(appiumServerURLField);
      panelForUrl.putClientProperty("AppiumServer.URLField", UiSettingsUIUtil.getConfigFieldFromWrapper(appiumServerURLField));
    }
  }

  private static JComponent createAppiumUrlField(Node node, String label, TextFieldValidator VALIDATOR) {
    return UiSettingsFieldUtil.configFieldSized(node, label, UiSettingsConstants.APPIUM_SERVER_URL_DEFAULT_VALUE,
                                                250, 50, CONFIG_SUBPANEL_COLOR, VALIDATOR,
                                                ValidationRule.NOT_EMPTY, ValidationRule.STRICT_URL);
  }

  public static JBPanel<?> createBoxLayoutYAxisLeftAlignmentPanel() {
    JBPanel<?> panel = new JBPanel<>();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
    panel.setAlignmentX(Component.LEFT_ALIGNMENT);
    return panel;
  }

  public static JBPanel<?> createHorizontalRow(JComponent rightComponent, JComponent leftComponent) {
    JBPanel<?> horizontalRow = new JBPanel<>();
    horizontalRow.setLayout(new BoxLayout(horizontalRow, BoxLayout.X_AXIS));

    UiSettingsUIUtil.addComponentWithHorizontalStrut(horizontalRow, rightComponent, 20);
    horizontalRow.add(leftComponent);
    return horizontalRow;
  }

}
