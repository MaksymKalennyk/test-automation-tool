// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.PanelUiHelper;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsUiButtonsUtils;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.CapabilitiesPanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.WebPanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.FIELD_HEIGHT;

public class DynamicRowCreator {

  public static void createDetailRow(JBPanel<?> parentPanel, Node parentNode, int index, int staticComponentsCount, LinkedHashMap<JBPanel<?>, JLabel> dynamicRowsMap, JBPanel<?> row, TextFieldValidator VALIDATOR) {
    JLabel minusButton = LocatorsUiButtonsUtils.createMinusButton();
    JLabel plusButton = LocatorsUiButtonsUtils.createPlusButton("Add");

    JBPanel<?> buttonsPanel = PanelUiHelper.createBoxLayoutXAxisPanel();
    buttonsPanel.setMaximumSize(new Dimension(buttonsPanel.getPreferredSize().width, FIELD_HEIGHT));
    buttonsPanel.add(minusButton);
    buttonsPanel.add(Box.createHorizontalStrut(10));
    buttonsPanel.add(plusButton);

    JBPanel<?> fieldRow = PanelUiHelper.createBoxLayoutXAxisPanel();
    fieldRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
    fieldRow.setAlignmentX(Component.LEFT_ALIGNMENT);

    fieldRow.add(row);
    fieldRow.add(Box.createHorizontalStrut(10));
    fieldRow.add(buttonsPanel);
    dynamicRowsMap.put(fieldRow, minusButton);

    plusButton.addMouseListener(
      new CapabilityRowMouseListener(
        UiSettingsConstants.PLUS_BUTTON_KEY,
        parentPanel,
        fieldRow,
        parentNode,
        staticComponentsCount,
        dynamicRowsMap,
        VALIDATOR
      )
    );

    minusButton.addMouseListener(
      new CapabilityRowMouseListener(
        UiSettingsConstants.MINUS_BUTTON_KEY,
        parentPanel,
        fieldRow,
        parentNode,
        staticComponentsCount,
        dynamicRowsMap,
        VALIDATOR
      )
    );

    parentPanel.add(fieldRow, index);
    //parentPanel.add(Box.createVerticalStrut(10), ++index);
    parentPanel.revalidate();
    updateMinusButtonIcons(dynamicRowsMap);
  }

  private static void updateMinusButtonIcons(Map<JBPanel<?>, JLabel> dynamicRowsMap) {
    int size = dynamicRowsMap.size();
    if (size == 0) return;

    boolean isEnabled = (size > 1);
    for (JLabel button : dynamicRowsMap.values()) {
      button.setEnabled(isEnabled);
      button.setVisible(isEnabled);
    }
  }

  private static class CapabilityRowMouseListener extends MouseAdapter {
    private final String action;
    private final JBPanel<?> parentPanel;
    private final JComponent fieldRow;
    private final Node parentNode;
    private final int staticComponentsCount;
    private final LinkedHashMap<JBPanel<?>, JLabel> dynamicRowsMap;
    private final TextFieldValidator VALIDATOR;

    CapabilityRowMouseListener(String action,
                               JBPanel<?> parentPanel,
                               JComponent fieldRow,
                               Node parentNode,
                               int staticComponentsCount,
                               LinkedHashMap<JBPanel<?>, JLabel> dynamicRowsMap,
                               TextFieldValidator VALIDATOR) {
      this.action = action;
      this.parentPanel = parentPanel;
      this.fieldRow = fieldRow;
      this.parentNode = parentNode;
      this.staticComponentsCount = staticComponentsCount;
      this.dynamicRowsMap = dynamicRowsMap;
      this.VALIDATOR = VALIDATOR;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
      switch (action) {
        case UiSettingsConstants.PLUS_BUTTON_KEY -> handlePlus();
        case UiSettingsConstants.MINUS_BUTTON_KEY -> handleMinus();
      }
    }

    private void handlePlus() {
      Node capabilityNode = null;
      JBPanel<?> row;
      String nodeName = "arguments".equals(parentPanel.getName())
                        ? "argument"
                        : TestlumConfigurationTagNamesBundle.message("ui-settings.capability");
      if (parentNode != null) {
        capabilityNode = UiSettingsNodeHelper.createAndAppendNode(parentNode, nodeName);
      }
      row = "arguments".equals(parentPanel.getName())
            ? WebPanelCreator.createArgumentRow(capabilityNode, VALIDATOR)
            : CapabilitiesPanelCreator.createCapabilityRow(capabilityNode, VALIDATOR);

      createDetailRow(
        parentPanel,
        parentNode,
        parentPanel.getComponentCount(),
        staticComponentsCount,
        dynamicRowsMap,
        row,
        VALIDATOR
      );

      refreshPanel();
    }

    private void handleMinus() {
      if (parentPanel.getComponentCount() <= staticComponentsCount + 1) return;

      if (parentNode != null) {
        int currentIndex = UiSettingsUIUtil.findComponentIndex(parentPanel, fieldRow);
        if (currentIndex >= 0) {
          Node capabilityNode = XMLUtil.findElementNodeByIndex(parentNode, currentIndex);
          if (capabilityNode != null) {
            XMLUtil.removeNodeFromParent(capabilityNode);
          }
        }
      }
      parentPanel.remove(fieldRow);
      dynamicRowsMap.remove(fieldRow);

      refreshPanel();
    }

    private void refreshPanel() {
      parentPanel.revalidate();
      parentPanel.repaint();
      updateMinusButtonIcons(dynamicRowsMap);
    }
  }

}
