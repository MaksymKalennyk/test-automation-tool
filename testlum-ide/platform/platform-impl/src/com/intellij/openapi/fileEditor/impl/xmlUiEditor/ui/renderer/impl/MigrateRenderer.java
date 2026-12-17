// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.alias.AliasReferenceFindService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.integrations.IntegrationsXmlHelper;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox;
import com.intellij.openapi.project.Project;
import org.w3c.dom.Element;

import javax.swing.JPanel;
import java.awt.Component;
import java.awt.event.ItemEvent;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

public class MigrateRenderer extends DefaultTagRenderer {

  private static final String ALIAS_FIELD_NAME = "Alias*";
  private static final String DB_NAME_FIELD_NAME = "Name*";

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    super.createSubTagFields(panel, xmlTreeNode);

    AutocompleteLabeledTextField aliasField = findAliasField(panel);
    LabeledComboBox dbTypeComboBox = findDbNameField(panel);
    Project project = ActiveProjectHolder.getActiveProject();

    if (aliasField != null && dbTypeComboBox != null) {
      updateAliasField(aliasField, dbTypeComboBox.getItem(), project, fileEditor);

      dbTypeComboBox.addItemListener(e -> {
        if (e.getStateChange() == ItemEvent.SELECTED) {
          String selectedDbType = (String) e.getItem();
          updateAliasField(aliasField, selectedDbType, project, fileEditor);
        }
      });
    }
  }

  private static AutocompleteLabeledTextField findAliasField(final JPanel panel) {
    for (Component component : panel.getComponents()) {
      if (component instanceof AutocompleteLabeledTextField field) {
        if (ALIAS_FIELD_NAME.equals(field.getName())) {
          return field;
        }
      }
    }
    return null;
  }

  private static LabeledComboBox findDbNameField(final JPanel panel) {
    for (Component component : panel.getComponents()) {
      if (component instanceof LabeledComboBox comboBox) {
        if (DB_NAME_FIELD_NAME.equals(comboBox.getName())) {
          return comboBox;
        }
      }
    }
    return null;
  }

  private static void updateAliasField(final AutocompleteLabeledTextField aliasField, final String dbType,
                                       final Project project, final XmlPreviewFileEditor fileEditor) {
    String normalizedDbType = normalizeDbType(dbType);
    Optional<String> alias = IntegrationsXmlHelper.getAliasValueFromIntegration(normalizedDbType, project);
    aliasField.setText(alias.orElse("DEFAULT"));
    updateValidationForAliasField(aliasField, normalizedDbType, fileEditor);
  }

  private static void updateValidationForAliasField(final AutocompleteLabeledTextField aliasField,
                                                    final String normalizedDbType,
                                                    final XmlPreviewFileEditor fileEditor) {
    Predicate<String> validationPredicate = text -> {
      AliasReferenceFindService crossReferenceService = AliasReferenceFindService.getInstance(ActiveProjectHolder.getActiveProject());
      return crossReferenceService.getAllIdentifiersForScenarioTag(
        CrossReferenceType.INTEGRATION, normalizedDbType).contains(text);
    };
    UIFieldUtil.replaceValidationAttachedAsProperty(aliasField, validationPredicate, "Alias is not present as integration", fileEditor);
  }

  private static String normalizeDbType(final String dbType) {
    String lowerCase = dbType.toLowerCase(Locale.ROOT);
    return "mongodb".equals(lowerCase) ? "mongo" : lowerCase;
  }
}
