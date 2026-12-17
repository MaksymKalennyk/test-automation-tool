// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.builder;

import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedPanel;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.Centerizer;
import com.intellij.util.ui.JBFont;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.shared.util.UiUtil.createFixedSizeWrapper;

public class DialogPanelBuilder {

  public static CustomEditorDialog createRemoveIntegrationsDialog(JPanel removeConfirmationPanel, String title) {
    return new CustomEditorDialog(ActiveProjectHolder.getActiveProject(),
                                  "Submit",
                                  "Cancel",
                                  title,
                                  removeConfirmationPanel);
  }

  public static CustomEditorDialog createAliasChangeDialog(JPanel renameDialogContentPanel, String title, TextFieldValidator validator) {
    return new CustomEditorDialog(
      ActiveProjectHolder.getActiveProject(),
      "Submit",
      "Cancel",
      title,
      renameDialogContentPanel,
      validator::validateAll
    );
  }

  public static JPanel createAttributeChangeDialogContentPanel() {
    JPanel contentPanel = new JPanel();
    contentPanel.setMinimumSize(new Dimension(400, 0));
    contentPanel.setLayout(new BorderLayout(5, 5));
    contentPanel.setBorder(JBUI.Borders.empty(20, 10));
    return contentPanel;
  }

  public static JPanel createAttributesListPanel() {
    JPanel locatorsListPanel = new RoundedPanel(25, JBColor.background().darker());
    locatorsListPanel.setOpaque(false);
    locatorsListPanel.setLayout(new BoxLayout(locatorsListPanel, BoxLayout.Y_AXIS));
    locatorsListPanel.setBorder(JBUI.Borders.empty(15, 10, 5, 10));
    locatorsListPanel.setBackground(JBColor.background().darker());
    return locatorsListPanel;
  }

  public static void createNewAttributeLabel(JPanel headerPanel, String title) {
    JBLabel enterNewAttributeLabel = new JBLabel(title);
    enterNewAttributeLabel.setFont(JBFont.label().deriveFont(Font.BOLD, 18f));
    enterNewAttributeLabel.setHorizontalAlignment(SwingConstants.CENTER);
    headerPanel.add(enterNewAttributeLabel, BorderLayout.NORTH);
  }

  public static JPanel composeAttributeUsagePanel(JBLabel titleLabel, JBLabel descriptionLabel) {
    JPanel contentPanel = new PanelBuilder()
      .createYAxisPanel()
      .withBorder(JBUI.Borders.empty(20, 30))
      .buildPanel();
    contentPanel.add(titleLabel);
    contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
    contentPanel.add(descriptionLabel);
    return contentPanel;
  }

  public static JPanel createPanelWithAttributeChangeField(JTextComponent locatorNameFile, String title) {
    JPanel headerPanel = UiPanelUtil.createContentWrapper(10, Centerizer.TYPE.VERTICAL);
    createNewAttributeLabel(headerPanel, title);
    headerPanel.add(createFixedSizeWrapper(locatorNameFile, 50), BorderLayout.CENTER);
    return headerPanel;
  }

  public static void composeFieldWithCheckbox(JPanel generalPanel, JPanel headerPanel, JBCheckBox checkBox) {
    generalPanel.add(headerPanel, BorderLayout.NORTH);
    JBPanel<?> wrapper = UiSettingsUIUtil.createBorderWestWrapper(checkBox);
    generalPanel.add(wrapper, BorderLayout.CENTER);
  }

  public static JBPanel<?> composeFieldWithCheckbox(JPanel headerPanel, JBCheckBox checkBox) {
    JBPanel<?> generalPanel = UiPanelUtil.createContentWrapper(5, 15);
    composeFieldWithCheckbox(generalPanel, headerPanel, checkBox);
    return generalPanel;
  }

  public static JPanel composeAliasesListPanel(JBPanel<?> generalPanel, JPanel locatorsListPanel) {
    JPanel contentPanel = createAttributeChangeDialogContentPanel();
    contentPanel.add(generalPanel, BorderLayout.NORTH);
    contentPanel.add(new JBScrollPane(locatorsListPanel), BorderLayout.CENTER);
    return contentPanel;
  }

}
