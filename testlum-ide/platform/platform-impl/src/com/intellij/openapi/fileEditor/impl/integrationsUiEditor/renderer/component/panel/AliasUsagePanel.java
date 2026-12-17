// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.panel;

import com.intellij.openapi.fileEditor.impl.shared.ui.FoundScenariosList;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBList;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.ALIAS_LABEL;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.ALL_ALIASES_USAGE_LABEL;
import static com.intellij.openapi.fileEditor.impl.shared.util.UiUtil.createFixedSizeWrapper;

public final class AliasUsagePanel extends JPanel {

  private final String aliasValue;
  private final List<String> scenarioList;
  private final GridBagConstraints gbc;

  public AliasUsagePanel(String aliasValue, List<String> scenarioList) {
    this.aliasValue = aliasValue;
    this.scenarioList = scenarioList;

    setLayout(new GridBagLayout());
    setBorder(JBUI.Borders.empty(10, 20));

    this.gbc = new GridBagConstraints();
    addAliasUsageTitle();
    addAliasField();
    addListWithUsages();

  }

  private void addAliasUsageTitle() {
    JBLabel titleLabel = new JBLabel(ALL_ALIASES_USAGE_LABEL);
    titleLabel.setFont(JBUI.Fonts.label(18).asBold());
    titleLabel.setForeground(UIUtil.getLabelForeground());
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 1;
    gbc.insets = JBUI.insetsBottom(15);
    gbc.anchor = GridBagConstraints.CENTER;
    add(titleLabel, gbc);
  }

  private void addAliasField() {
    JBTextField aliasField = new JBTextField();
    aliasField.setText(aliasValue);
    aliasField.setEditable(false);
    aliasField.setEnabled(false);
    aliasField.getEmptyText().setText(ALIAS_LABEL);
    gbc.gridy = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    gbc.insets = JBUI.insetsBottom(10);
    add(createFixedSizeWrapper(aliasField, 50), gbc);
  }

  private void addListWithUsages() {
    JBList<String> list = new FoundScenariosList(scenarioList);
    JBScrollPane scrollPane = new JBScrollPane(list);
    scrollPane.setPreferredSize(new Dimension(400, 200));
    gbc.gridy = 2;
    gbc.weighty = 1.0;
    gbc.fill = GridBagConstraints.BOTH;
    gbc.insets = JBUI.emptyInsets();
    add(scrollPane, gbc);
  }



}
