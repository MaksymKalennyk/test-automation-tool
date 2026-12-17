// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.dialog;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.suggestion.IntegrationsSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.ValidationUtil;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBFont;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;

import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.NOT_FOUND_ALIASES_MESSAGE_TEMPLATE;
import static com.intellij.openapi.fileEditor.impl.shared.builder.DialogPanelBuilder.composeAttributeUsagePanel;

public class DialogUiCreator {

  public static JPanel getIntegrationsRemoveDialogContentPanel(int aliasUsedFiles) {
    return getEntryDialogPanel(aliasUsedFiles, REMOVE_INTEGRATIONS_INIT_MESSAGE,
                               FOUND_INTEGRATIONS_MESSAGE_TEMPLATE, NOT_FOUND_INTEGRATIONS_MESSAGE_TEMPLATE);
  }

  public static JPanel getConfigRemoveDialogContentPanel(int aliasUsedFiles) {
    return getEntryDialogPanel(aliasUsedFiles, REMOVE_CONFIGURATION_INIT_MESSAGE,
                               FOUND_ALIASES_MESSAGE_TEMPLATE, NOT_FOUND_ALIASES_MESSAGE_TEMPLATE);
  }

  private static JPanel getEntryDialogPanel(int aliasUsedFiles, String title, String foundMessage, String notFoundMessage) {
    JBLabel titleLabel = createTitleLabel(title);
    JBLabel descriptionLabel = createDescriptionLabel(aliasUsedFiles, foundMessage, notFoundMessage);
    return composeAttributeUsagePanel(titleLabel, descriptionLabel);
  }

  private static JBLabel createTitleLabel(String title) {
    JBLabel titleLabel = new JBLabel(title);
    titleLabel.setFont(JBFont.label().deriveFont(Font.BOLD, 20f));
    titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    titleLabel.setOpaque(false);
    return titleLabel;
  }

  private static JBLabel createDescriptionLabel(int configUsedFiles, String usageConfigMessage, String noUsageConfigMessage) {
    String descText = configUsedFiles > 0 ?
                      String.format(usageConfigMessage, configUsedFiles) :
                      noUsageConfigMessage;
    JBLabel descriptionLabel = new JBLabel(descText);
    descriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    descriptionLabel.setOpaque(false);
    return descriptionLabel;
  }

  public static JBCheckBox createChangeAllAliasesCheckbox() {
    JBCheckBox checkBox = new JBCheckBox(CHANGE_ALL_ALIASES_LABEL);
    checkBox.putClientProperty(CHANGE_ALL_ALIASES_CHECKBOX_KEY, CHANGE_ALL_ALIASES_CHECKBOX_VALUE);
    checkBox.setFont(JBFont.label().deriveFont(Font.PLAIN, 14f));
    return checkBox;
  }

  public static JTextComponent createAliasChangeField(Node configNode, String aliasName, JBPanel<?> generalPanel,
                                                      boolean isGeneralField, TextFieldValidator validator, VirtualFile file) {
    IntegrationsSuggestionProvider provider = new IntegrationsSuggestionProvider();
    provider.init(configNode, file, aliasName);
    JTextComponent field = new ConfigFieldBuilder()
      .createAutocompleteField(ALIAS_LABEL, null, provider)
      .build();
    ValidationUtil.validateAliasField(generalPanel, isGeneralField, field, validator);
    return field;
  }

}
