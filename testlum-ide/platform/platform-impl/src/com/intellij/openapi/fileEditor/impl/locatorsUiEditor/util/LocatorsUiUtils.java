// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util;

import com.intellij.openapi.fileEditor.impl.shared.dnd.ReorderListener;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigAutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigurationsListPanel;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.util.text.Strings;
import com.intellij.ui.components.JBCheckBox;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.Component;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.LOCATOR_RENAME_ALL_CHECKBOX_VALUE;
import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.LOCATOR_RENAME_DIALOG_COMPONENT_KEY;

public class LocatorsUiUtils {

  public static void validateLocatorNameField(JPanel parentPanel,
                                              boolean isGeneralLocatorNameField,
                                              JTextComponent locatorNameField,
                                              TextFieldValidator validator) {
    JComponent checkboxOpt = UIUtils.findComponentWithClientProperty(
      parentPanel, LOCATOR_RENAME_DIALOG_COMPONENT_KEY, LOCATOR_RENAME_ALL_CHECKBOX_VALUE);
    if (!(checkboxOpt instanceof JBCheckBox checkBox)) {
      return;
    }
    Predicate<String> predicate = value -> {
      boolean shouldValidate = (isGeneralLocatorNameField == checkBox.isSelected());
      if (locatorNameField instanceof ConfigAutocompleteLabeledTextField autocompleteField) {
        Set<String> availableLocators = fetchAvailableLocatorsFromSuggestions(autocompleteField);
        return !shouldValidate || isLocatorExistsAndNotEmpty(value, availableLocators);
      } else {
        return true;
      }
    };
    validator.addCustomValidation(predicate, "Provide existing locator", locatorNameField);
  }

  private static Set<String> fetchAvailableLocatorsFromSuggestions(ConfigAutocompleteLabeledTextField autocompleteField) {
    return autocompleteField.getSuggestionProvider().getSuggestions().stream()
      .map(SuggestionItem::getSuggestion)
      .collect(Collectors.toSet());
  }

  public static boolean isLocatorExistsAndNotEmpty(String userValue, Set<String> availableLocators) {
    boolean isValueEmpty = Strings.isEmptyOrSpaces(userValue);
    if (availableLocators.isEmpty()) {
      return false;
    }
    boolean isLocatorExists = availableLocators.contains(userValue);
    return !isValueEmpty && isLocatorExists;
  }

  public static String getLocatorDir(String locatorId) {
    if (locatorId.contains(".")) {
      return locatorId.substring(0, locatorId.indexOf("."));
    } else {
      return null;
    }
  }

  public static String getPureLocatorName(String locatorId) {
    if (locatorId.contains(".")) {
      return locatorId.substring(locatorId.indexOf(".") + 1);
    } else {
      return locatorId;
    }
  }

  public static void addCustomValidationOnSuggestionItems(JTextComponent field, TextFieldValidator validator) {
    if (field instanceof ConfigAutocompleteLabeledTextField autocompleteField) {
      Predicate<String> predicate = value -> {
        Set<String> availableLocatorFiles = fetchAvailableLocatorsFromSuggestions(autocompleteField);
        return isLocatorExistsAndNotEmpty(value, availableLocatorFiles);
      };
      validator.addCustomValidation(predicate, "Provide existing locator file", field);
    }
  }


  public static void setMouseReorderListener(ConfigurationsListPanel allIntegrationsCentralPanel,
                                             ConfigRoundedPanel generalIntegrationWrapperPanel,
                                             Consumer<Component> switchNodesConsumer) {
    ReorderListener reorderListener = new ReorderListener(generalIntegrationWrapperPanel, allIntegrationsCentralPanel, switchNodesConsumer);
    generalIntegrationWrapperPanel.addMouseListener(reorderListener);
    generalIntegrationWrapperPanel.addMouseMotionListener(reorderListener);
  }

  public static List<JTextComponent> findLocatorFieldsOfPanel(final ConfigurationsListPanel locatorsContainerPanel) {
    List<JComponent> locatorPanels = UIUtils.findComponentsWithProperty(locatorsContainerPanel, "locatorIdField");
    return locatorPanels.stream()
      .map(locatorPanel -> (JTextComponent)locatorPanel.getClientProperty("locatorIdField"))
      .toList();
  }
}
