// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.OrderedXmlInserter;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigComboBox;
import com.intellij.openapi.fileEditor.impl.shared.ui.ToggleSwitchButton;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.DynamicRowCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.PanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsFieldUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;

import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.NodeOrderingUtil.WEB_GENERAL_ORDER_STRATEGY;

public class WebPanelCreator {

  private static final OrderedXmlInserter generalConfigurationNodesInserter = new OrderedXmlInserter(WEB_GENERAL_ORDER_STRATEGY);

  public static JPanel createAutoHealingSection(Node parentNode) {
    Node autoHealingNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.autoHealing"),
                                                                 parentNode, "", generalConfigurationNodesInserter);
    Node enabledAttr = UiSettingsNodeHelper.findBooleanAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("config.enabled"), autoHealingNode);
    Node modeAttr = UiSettingsNodeHelper.findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.mode"), autoHealingNode,
                                                               TestlumConfigurationTagNamesBundle.message("ui-settings.soft"));

    JPanel autoHealingPanel = new JPanel();
    autoHealingPanel.setLayout(new BoxLayout(autoHealingPanel, BoxLayout.Y_AXIS));
    autoHealingPanel.setOpaque(false);
    autoHealingPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    autoHealingPanel.setBorder(JBUI.Borders.emptyTop(10));

    ConfigComboBox modeCombo = new ConfigComboBox(new String[]{
      TestlumConfigurationTagNamesBundle.message("ui-settings.soft"),
      TestlumConfigurationTagNamesBundle.message("ui-settings.persistent")
    });
    modeCombo.setSelectedItem(modeAttr.getTextContent());
    modeCombo.addActionListener(e -> modeAttr.setTextContent((String) modeCombo.getSelectedItem()));

    JBPanel<?> modeWrapper = new JBPanel<>(new FlowLayout(FlowLayout.LEFT, 0, 0));
    modeWrapper.setBorder(JBUI.Borders.emptyTop(10));
    modeWrapper.setOpaque(false);
    modeWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
    modeWrapper.add(new JBLabel("Mode"));
    modeWrapper.add(Box.createHorizontalStrut(25));
    modeWrapper.add(modeCombo);

    JPanel togglePanel = createAutoHealingButton(enabledAttr, modeWrapper);
    togglePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    autoHealingPanel.add(togglePanel);
    autoHealingPanel.add(Box.createVerticalStrut(5));
    autoHealingPanel.add(modeWrapper);

    return autoHealingPanel;
  }

  public static JPanel createAutoHealingButton(Node node, JPanel expandedPanel) {

    boolean autoHealingEnabled = Boolean.parseBoolean(node != null
                                                      && StringUtils.isNotBlank(node.getTextContent()) ? node.getTextContent() : "false");
    JToggleButton button = new ToggleSwitchButton(autoHealingEnabled);
    expandedPanel.setVisible(autoHealingEnabled);
    if (node != null) {
      node.setTextContent(String.valueOf(button.isSelected()));
    }
    button.addActionListener(e -> {
      button.setSelected(!button.isSelected());
      expandedPanel.setVisible(button.isSelected());
      if (node != null) {
        node.setTextContent(String.valueOf(button.isSelected()));
      }
      expandedPanel.getParent().revalidate();
      expandedPanel.getParent().repaint();
    });

    JBPanel<?> buttonWithLabel =  UiSettingsUIUtil.composePanelWithToggle(button);
    buttonWithLabel.add(new JBLabel("Auto Healing"));
    return buttonWithLabel;
  }

  public static JBPanel<?> createBrowsersHeadPanel(String title, JSeparator separator, JButton detailsButton) {
    JLabel browsersLabel = UiSettingsUIUtil.boldLabel(title);
    JPanel spacer = new JPanel();
    spacer.setPreferredSize(new Dimension(10, 50));
    spacer.setOpaque(false);

    JBPanel<?> headPanel = new JBPanel<>(new BorderLayout());
    headPanel.setOpaque(false);

    headPanel.add(browsersLabel, BorderLayout.WEST);
    headPanel.add(detailsButton, BorderLayout.EAST);
    headPanel.add(spacer, BorderLayout.CENTER);
    headPanel.add(separator, BorderLayout.SOUTH);
    return headPanel;
  }

  public static JBPanel<?> argumentsPanel(Node browserNode, String browserName, JPanel configurationsListPanel, TextFieldValidator VALIDATOR) {
    JBPanel<?> argumentsListPanel = PanelCreator.createBoxLayoutYAxisLeftAlignmentPanel();
    argumentsListPanel.setOpaque(false);
    argumentsListPanel.setName("arguments");

    Node argumentsNode = XMLUtil.findNodeByName(browserName + "OptionsArguments", browserNode, false);
    LinkedHashMap<JBPanel<?>, JLabel> argumentsMap = new LinkedHashMap<>();
    JBPanel<?> argumentsButton = UiSettingsUIUtil.createToggleButtonForArguments(browserNode, argumentsNode, argumentsListPanel, argumentsMap, configurationsListPanel, VALIDATOR);
    argumentsButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    if (argumentsNode != null) {
      fillRowsFromExistingArguments(argumentsListPanel, argumentsNode, argumentsMap, VALIDATOR);
      if (XMLUtil.getChildElements(argumentsNode).isEmpty()) {
        Node argumentNode = UiSettingsNodeHelper.createAndAppendNode(argumentsNode, "argument");
        JBPanel<?> argumentRow = createArgumentRow(argumentNode, VALIDATOR);
        DynamicRowCreator.createDetailRow(argumentsListPanel, argumentsNode, 0, 0, argumentsMap, argumentRow, VALIDATOR);
      }
    }

    JBPanel<?> argumentsPanel = PanelCreator.createBoxLayoutYAxisLeftAlignmentPanel();
    argumentsPanel.setOpaque(false);
    argumentsPanel.add(argumentsButton);
    argumentsPanel.add(argumentsListPanel);
    JBPanel<?> wrapper = UiSettingsUIUtil.createBorderWestWrapper(argumentsPanel);
    wrapper.setOpaque(false);
    wrapper.putClientProperty("Arguments", "Panel");
    wrapper.putClientProperty("Arguments.Map", argumentsMap);
    wrapper.putClientProperty("Arguments.List",  argumentsListPanel);
    return wrapper;
  }

  public static void fillRowsFromExistingArguments(JBPanel<?> argumentsPanel,
                                                   Node argumentsNode,
                                                   LinkedHashMap<JBPanel<?>, JLabel> argumentsMap,
                                                   TextFieldValidator VALIDATOR) {
    NodeList argumentsList = argumentsNode.getChildNodes();
    for (int i = 0, c = 0; i < argumentsList.getLength(); i++) {
      Node childNode = argumentsList.item(i);
      if (childNode.getNodeType() == Node.ELEMENT_NODE
          || childNode.getNodeName().equals("argument")) {
        JBPanel<?> capabilityRow = createArgumentRow(childNode, VALIDATOR);
        capabilityRow.setOpaque(false);
        DynamicRowCreator.createDetailRow(argumentsPanel, argumentsNode, c++, 0, argumentsMap, capabilityRow, VALIDATOR);
      }
    }
  }

  public static JBPanel<?> createArgumentRow(Node argumentNode, TextFieldValidator VALIDATOR) {
    JComponent argumentField = UiSettingsFieldUtil.configFieldSized(argumentNode, "Argument", 310, VALIDATOR, ValidationRule.NOT_EMPTY);
    JBPanel<?> argumentRow = PanelCreator.createHorizontalRow(argumentField, new JBLabel());
    argumentRow.setOpaque(false);
    argumentRow.putClientProperty("value",  UiSettingsUIUtil.getConfigFieldFromWrapper(argumentField));
    return argumentRow;
  }
}
