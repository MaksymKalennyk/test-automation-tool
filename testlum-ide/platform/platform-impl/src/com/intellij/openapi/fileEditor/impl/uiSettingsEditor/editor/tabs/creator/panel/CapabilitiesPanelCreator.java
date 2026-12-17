// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.DynamicRowCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.PanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.MobileConfigTabCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.NativeConfigTabCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsFieldUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;

public class CapabilitiesPanelCreator {

  public static JBPanel<?> capabilityChoosingPanel(Node deviceNode, TextFieldValidator VALIDATOR){
    JBPanel<?> chosenCapabilityPanel = UiPanelUtil.createEmptyRowPanel();

    JPanel currentCapabilityPanel;
    Node currentCapabilityNode = UiSettingsNodeHelper.findExistingCapability(deviceNode);
    String currentCapabilityName = currentCapabilityNode == null ?
                                   TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.appium") : currentCapabilityNode.getNodeName();
    if (currentCapabilityNode == null || currentCapabilityNode.getNodeName()
      .equals(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.appium"))) {
      currentCapabilityPanel = createAppiumCapabilitiesPanel(deviceNode, VALIDATOR);
    } else {
      currentCapabilityPanel = createBrowserStackCapabilitiesPanel(deviceNode, VALIDATOR);
    }
    chosenCapabilityPanel.add(currentCapabilityPanel);

    JComponent capabilityChoosingCombobox =
      UiSettingsUIUtil.createCapabilitiesComboBox(deviceNode, chosenCapabilityPanel, currentCapabilityName, VALIDATOR);

    JBPanel<?> capabilityPanel = UiPanelUtil.createEmptyRowPanel();

    UiSettingsUIUtil.addComponentWithVerticalStrut(capabilityPanel, capabilityChoosingCombobox);
    capabilityPanel.add(chosenCapabilityPanel);

    return UiSettingsUIUtil.createBorderWestWrapper(capabilityPanel);
  }

  public static JBPanel<?> createAppiumCapabilitiesPanel(Node deviceNode, TextFieldValidator VALIDATOR){
    String deviceSection = UiSettingsNodeHelper.determineDeviceSection(deviceNode);
    return deviceSection.equals(TestlumConfigurationTagNamesBundle.message("ui-settings.mobilebrowser"))
           ? MobileConfigTabCreator.createAppiumCapabilitiesPanel(deviceNode, VALIDATOR)
           : NativeConfigTabCreator.createAppiumCapabilitiesPanel(deviceNode, VALIDATOR);
  }

  public static JBPanel<?> createBrowserStackCapabilitiesPanel(Node deviceNode, TextFieldValidator VALIDATOR){
    String deviceSection = UiSettingsNodeHelper.determineDeviceSection(deviceNode);
    return deviceSection.equals(TestlumConfigurationTagNamesBundle.message("ui-settings.mobilebrowser"))
           ? MobileConfigTabCreator.createBrowserStackCapabilitiesPanel(deviceNode, VALIDATOR)
           : NativeConfigTabCreator.createBrowserStackCapabilitiesPanel(deviceNode, VALIDATOR);
  }

  public static JBPanel<?> otherCapabilitiesPanel(Node deviceNode, JPanel configurationsListPanel, TextFieldValidator VALIDATOR) {
    JBPanel<?> capabilitiesListPanel = PanelCreator.createBoxLayoutYAxisLeftAlignmentPanel();
    capabilitiesListPanel.setOpaque(false);

    Node capabilitiesNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities"), deviceNode, false);
    LinkedHashMap<JBPanel<?>, JLabel> capabilitiesMap = new LinkedHashMap<>();
    JBPanel<?> capabilitiesButton = UiSettingsUIUtil.createToggleButtonForCapabilities(deviceNode, capabilitiesNode, capabilitiesListPanel, capabilitiesMap, configurationsListPanel, VALIDATOR);
    capabilitiesButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    if (capabilitiesNode != null) {
      fillRowsFromExistingCapabilities(capabilitiesListPanel, capabilitiesNode, capabilitiesMap, VALIDATOR);
      if (XMLUtil.getChildElements(capabilitiesNode).isEmpty()) {
        Node capabilityNode = UiSettingsNodeHelper.createAndAppendNode(capabilitiesNode, "capability");
        JBPanel<?> capabilityRow = createCapabilityRow(capabilityNode, VALIDATOR);
        DynamicRowCreator.createDetailRow(capabilitiesListPanel, capabilityNode, 0, 0, capabilitiesMap, capabilityRow, VALIDATOR);
      }
    }

    JBPanel<?> otherCapabilitiesPanel = PanelCreator.createBoxLayoutYAxisLeftAlignmentPanel();
    otherCapabilitiesPanel.setOpaque(false);
    otherCapabilitiesPanel.add(capabilitiesButton);
    otherCapabilitiesPanel.add(capabilitiesListPanel);
    JBPanel<?> wrapper = UiSettingsUIUtil.createBorderWestWrapper(otherCapabilitiesPanel);
    wrapper.setOpaque(false);
    wrapper.putClientProperty("Capabilities", "Panel");
    wrapper.putClientProperty("Capabilities.Map", capabilitiesMap);
    wrapper.putClientProperty("Capabilities.List", capabilitiesListPanel);
    return wrapper;
  }

  public static void fillRowsFromExistingCapabilities(JBPanel<?> capabilitiesPanel,
                                                      Node capabilitiesNode,
                                                      LinkedHashMap<JBPanel<?>, JLabel> capabilitiesMap,
                                                      TextFieldValidator VALIDATOR) {
    NodeList capabilitiesList = capabilitiesNode.getChildNodes();
    for (int i = 0, c = 0; i < capabilitiesList.getLength(); i++) {
      Node childNode = capabilitiesList.item(i);
      if (childNode.getNodeType() == Node.ELEMENT_NODE
          || childNode.getNodeName().equals(TestlumConfigurationTagNamesBundle.message("ui-settings.capability"))) {
        JBPanel<?> capabilityRow = createCapabilityRow(childNode, VALIDATOR);
        DynamicRowCreator.createDetailRow(capabilitiesPanel, capabilitiesNode, c++, 0, capabilitiesMap, capabilityRow, VALIDATOR);
      }
    }
  }

  public static JBPanel<?> createCapabilityRow(Node capabilityNode, TextFieldValidator VALIDATOR) {
    Node nameNode = null;
    Node valueNode = null;
    if (capabilityNode != null) {
      nameNode = UiSettingsNodeHelper.findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capability.name"), capabilityNode, "");
      valueNode = UiSettingsNodeHelper.findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capability.value"), capabilityNode, "");
    }

    JComponent capabilityName = UiSettingsFieldUtil.configFieldSized(nameNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.capability.name"), 270, VALIDATOR, ValidationRule.NOT_EMPTY);
    JComponent capabilityValue = UiSettingsFieldUtil.configFieldSized(valueNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.capability.value"), 270, VALIDATOR, ValidationRule.NOT_EMPTY);

    JBPanel<?> capabilityRow = PanelCreator.createHorizontalRow(capabilityName, capabilityValue);
    capabilityRow.setOpaque(false);
    capabilityRow.putClientProperty("name", UiSettingsUIUtil.getConfigFieldFromWrapper(capabilityName));
    capabilityRow.putClientProperty("value", UiSettingsUIUtil.getConfigFieldFromWrapper(capabilityValue));
    return capabilityRow;
  }
}
