// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator;

import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.renderer.ChangeLocatorDialogRenderer;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.suggestion.LocatorsIdSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsUiUtils;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.vfs.VirtualFile;
import org.w3c.dom.Document;

import javax.swing.text.JTextComponent;

public class LocatorsUiFieldsCreator {

  public static JTextComponent createNewLocatorNameField(
    ChangeLocatorDialogRenderer.LocatorChangeRowRecord locatorChangeRowRecord, Document document, VirtualFile file) {
    JTextComponent newLocatorNameField = createLocatorChangeField(locatorChangeRowRecord.locatorId(), document, file);
    LocatorsUiUtils.validateLocatorNameField(locatorChangeRowRecord.generalPanel(), false,
                                             newLocatorNameField, locatorChangeRowRecord.validator());
    locatorChangeRowRecord.locatorFieldsList().add(newLocatorNameField);
    return newLocatorNameField;
  }

  public static JTextComponent createLocatorChangeField(String selectedLocatorId, Document document, VirtualFile file) {
    LocatorsIdSuggestionProvider locatorsSuggestionProvider =
      new LocatorsIdSuggestionProvider(ActiveProjectHolder.getActiveProject());
    locatorsSuggestionProvider.init(file, document, selectedLocatorId);
    return new ConfigFieldBuilder()
      .createAutocompleteField(TestlumConfigurationUiLabelsBundle.message("locators.entities.field.change.name"), null, locatorsSuggestionProvider)
      .build();
  }

}
