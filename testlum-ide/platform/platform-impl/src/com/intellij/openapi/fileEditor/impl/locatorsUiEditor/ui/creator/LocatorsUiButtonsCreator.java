// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator;

import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.Map;
import java.util.stream.IntStream;

public class LocatorsUiButtonsCreator {

  public static int getCurrentFieldIndex(JPanel parentPanel, LocatorsUiButtonsCreator.ClickContextHolder contextHolder) {
    return IntStream.range(0, parentPanel.getComponentCount())
      .filter(i -> parentPanel.getComponent(i) == contextHolder.getFieldRow())
      .findFirst().orElse(-1);
  }

  public static class ClickContextHolder {

    private int staticComponentsCount;
    private JPanel parentPanel;
    private JPanel fieldRow;
    private Node locatorTypeNode;
    private Map<JBPanel<?>, JLabel> dynamicRowsMap;

    public ClickContextHolder(int staticComponentsCount, JPanel parentPanel, Node locatorTypeNode, Map<JBPanel<?>, JLabel> dynamicRowsMap) {
      this.staticComponentsCount = staticComponentsCount;
      this.parentPanel = parentPanel;
      this.locatorTypeNode = locatorTypeNode;
      this.dynamicRowsMap = dynamicRowsMap;
    }

    public void setFieldRow(JPanel fieldRow) {
      this.fieldRow = fieldRow;
    }

    public int getStaticComponentsCount() {
      return staticComponentsCount;
    }

    public JPanel getParentPanel() {
      return parentPanel;
    }

    public JPanel getFieldRow() {
      return fieldRow;
    }

    public Node getLocatorTypeNode() {
      return locatorTypeNode;
    }

    public Map<JBPanel<?>, JLabel> getDynamicRowsMap() {
      return dynamicRowsMap;
    }
  }
}
