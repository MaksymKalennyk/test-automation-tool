// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory.IntegrationRendererFactory;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigAutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.shared.util.ValidatorUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.util.text.Strings;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.util.containers.ContainerUtil;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.text.JTextComponent;
import java.awt.Container;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.ALIAS_ATTR_NAME;
import static com.intellij.openapi.fileEditor.impl.shared.popups.info.InfoPopupUtil.CONFIG_FIELD_CHANGED_KEY;

public class ValidationUtil {

  public static void validateAliasField(JPanel parentPanel, boolean isGeneralAliasField, JTextComponent aliasField, TextFieldValidator validator) {
    Predicate<String> predicate = createAliasValidationPredicate(parentPanel, isGeneralAliasField, aliasField);
    validator.addCustomValidation(predicate, EXISTING_ALIAS_ERROR_MESSAGE, aliasField);
  }

  private static Predicate<String> createAliasValidationPredicate(JPanel parentPanel, boolean isGeneralAliasField, JTextComponent aliasField) {
    return value -> {
      JBCheckBox checkBox = findCheckboxElement(parentPanel);
      if (checkBox == null) {
        return true;
      }
      boolean shouldValidate = (isGeneralAliasField == checkBox.isSelected());
      if (aliasField instanceof ConfigAutocompleteLabeledTextField autocompleteField) {
        Set<String> availableAliases = getAliasesFromSuggestions(autocompleteField);
        return !shouldValidate || isAliasExistsAndNotEmpty(value, availableAliases);
      } else {
        return true;
      }
    };
  }

  private static Set<String> getAliasesFromSuggestions(ConfigAutocompleteLabeledTextField autocompleteField) {
    return autocompleteField.getSuggestionProvider().getSuggestions()
      .stream()
      .map(SuggestionItem::getSuggestion)
      .collect(Collectors.toSet());
  }

  private static JBCheckBox findCheckboxElement(JPanel parentPanel) {
    JComponent checkboxOpt =
      UIUtils.findComponentWithClientProperty(parentPanel, CHANGE_ALL_ALIASES_CHECKBOX_KEY, CHANGE_ALL_ALIASES_CHECKBOX_VALUE);
    if (!(checkboxOpt instanceof JBCheckBox checkBox)) {
      return null;
    }
    return checkBox;
  }

  private static boolean isAliasExistsAndNotEmpty(String userValue, Set<String> availableAliases) {
    boolean isValueEmpty = Strings.isEmptyOrSpaces(userValue);
    if (availableAliases.isEmpty()) {
      return false;
    }
    boolean isAliasExists = availableAliases.contains(userValue);
    return !isValueEmpty && isAliasExists;
  }

  public static void attachCustomValidationForAlias(Node configNode, JTextComponent field, Container generalIntegrationsPanel,
                                                    TextFieldValidator validator, UiTagSelectable tag) {
    Node aliasAttribute = XMLUtil.getNodeAttribute(configNode, ALIAS_ATTR_NAME);
    Predicate<String> supplier = text -> validateAliasField(text, generalIntegrationsPanel, aliasAttribute, tag);
    validator.addCustomValidation(supplier, UNIQUE_ALIS_FIELD_NAME_ERROR, field);
    field.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(@NotNull DocumentEvent e) {
        resetFieldChangedProperties(field);
        IntegrationRendererFactory.revalidateAllLocatorFields(generalIntegrationsPanel);
      }
    });
  }

  private static void resetFieldChangedProperties(JTextComponent field) {
    ValidatorUtil.revalidateComponent(field);
    if (field.getClientProperty(FIELD_OUTLINE_KEY) != null) {
      field.putClientProperty(CONFIG_FIELD_CHANGED_KEY, null);
      field.putClientProperty(FIELD_OUTLINE_KEY, null);
    }
  }

  /**
   * Validates the alias field based on uniqueness, formatting rules, and whether it's a default alias.
   *
   * <p>Performs the following checks:
   * <ul>
   *   <li>Returns {@code false} immediately if field text is empty/whitespace or {@code aliasAttribute} is {@code null}.</li>
   *   <li>Collects existing aliases from the container fields.</li>
   *   <li>Detects duplicate aliases (excluding the current attribute) and multiple default-alias nodes.</li>
   *   <li>Applies the validation function of {@link ValidationRule} ALIAS.</li>
   * </ul>
   *
   */
  public static boolean validateAliasField(String text, Container generalIntegrationsPanel, Node aliasAttribute, UiTagSelectable tag) {
    if (StringUtil.isEmptyOrSpaces(text) || aliasAttribute == null) {
      return false;
    }
    List<String> fileAliases = ContainerUtil.map(
      IntegrationsUiUtil.collectConfigAliasesFromContainer(generalIntegrationsPanel), JTextComponent::getText);
    boolean multipleDefaultNodes = checkForMultipleDefaultAliases(fileAliases, text, tag.getDefaultAliasPrefix());
    boolean isAliasAlreadyPresent = checkForAliasDuplicate(text, fileAliases, aliasAttribute);
    boolean isAliasValidByRule = ValidationRule.ALIAS.getValidationFunction().apply(text);
    return !(isAliasAlreadyPresent || multipleDefaultNodes || !isAliasValidByRule);
  }

  private static boolean checkForMultipleDefaultAliases(List<String> fileAliases, String text, String defaultAliasPrefix) {
    if (!defaultAliasPrefix.equals(text)) {
      return false;
    }
    boolean isDefaultAliasPresent = false;
    for (String fileAlias : fileAliases) {
      if (fileAlias.equals(defaultAliasPrefix)) {
        if (isDefaultAliasPresent) {
          return true;
        }
        isDefaultAliasPresent = true;
      }
    }
    return false;
  }

  private static boolean checkForAliasDuplicate(String text, List<String> fileAliases, Node aliasAttribute) {
    return fileAliases.stream()
      .filter(alias -> alias.equals(text))
      .count() > 1;
  }
}
