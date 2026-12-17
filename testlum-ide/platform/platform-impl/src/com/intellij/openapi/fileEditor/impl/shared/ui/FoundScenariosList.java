// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import com.intellij.ui.components.JBList;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class FoundScenariosList extends JBList<String> {

  public FoundScenariosList(List<String> scenarioList) {
    super(scenarioList);
    setEmptyText("No scenarios found");
    setCellRenderer(new ListCellRenderer());
    setSelectionModel(new ListSelectionModel());
    setFocusable(false);
  }

  private class ListCellRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
      JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, false, false);
      label.setBorder(JBUI.Borders.empty(5, 10));
      return label;
    }
  }

  private class ListSelectionModel extends DefaultListSelectionModel {
    @Override public void setSelectionInterval(int i0, int i1) {}

    @Override public void addSelectionInterval(int i0, int i1) {}
  }

}
