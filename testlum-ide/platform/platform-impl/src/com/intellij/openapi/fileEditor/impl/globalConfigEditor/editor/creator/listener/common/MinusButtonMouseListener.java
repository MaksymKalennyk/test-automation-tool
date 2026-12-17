// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.common;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context.GlobalConfigContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.DialogPanelCreator;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.DynamicRowContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.event.ConfigTagsListener;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigFileHelper;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.PanelUiHelper;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.TagSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.enums.NodeType;
import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class MinusButtonMouseListener extends MouseAdapter {

  private final JBPanel<?> row;
  private final JBPanel<?> parent;
  private final int staticCount;
  private final Map<JBPanel<?>, JLabel> rows;
  private final NodeType type;
  private final ParsingService parsingService;
  private final GlobalConfigFileHelper fileHelper;
  private final GlobalConfigContext editorContext;
  private final SuggestionProvider tagSuggestionProvider;

  public MinusButtonMouseListener(final JBPanel<?> row, final JBPanel<?> parent, final int staticCount,
                                  final Map<JBPanel<?>, JLabel> rows, final NodeType type,
                                  final DynamicRowContext rowContext) {
    this.row = row;
    this.parent = parent;
    this.staticCount = staticCount;
    this.rows = rows;
    this.type = type;
    this.parsingService = rowContext.parsingService();
    this.fileHelper = rowContext.fileHelper();
    this.editorContext = rowContext.editorContext();
    this.tagSuggestionProvider = new TagSuggestionProvider(fileHelper);
  }

  @Override
  public void mousePressed(MouseEvent e) {
    // Related to ticket [TBE-2957]
    parent.requestFocusInWindow();
  }

  @Override
  public void mouseClicked(MouseEvent e) {
    // Related to ticket [TBE-2410]
    if (!showRemoveDialogAndWaitResult(type)) {
      return;
    }
    if (parent.getComponentCount() <= staticCount + 1) {
      return;
    }

    int index = PanelUiHelper.findComponentIndex(parent, row);
    if (index < 0) {
      return;
    }

    if (type == NodeType.TAG) {
      removeTagNode(parent, row, rows, index);
      // Related to ticket [TBE-2973]
      revalidateTagFields(parent);
    } else {
      Node envNode = getEnvNode(index);
      Node folderNode = envNode.getAttributes().getNamedItem(TestlumConfigurationTagNamesBundle.message("global.config.env.folder"));
      fileHelper.removeEnvFolder(folderNode.getTextContent());
      fileHelper.refreshEnvConfigs();
      XMLUtil.removeNodeFromParent(envNode);
      parent.remove(row);
      rows.remove(row);
    }

    parent.revalidate();
    parent.repaint();
    PanelUiHelper.updateMinusButtonIcons(rows);
  }

  private void removeTagNode(final JBPanel<?> parent, final JBPanel<?> row,
                             final Map<JBPanel<?>, JLabel> rows, final int index) {

    Node tagParent = XMLUtil.findNodeByName(
      TestlumConfigurationTagNamesBundle.message("global.config.run.scenarios.by.tag"),
      parsingService.getDom().getDocumentElement(),
      false
    );
    Node tagNode = XMLUtil.findElementNodeByIndex(tagParent, index);

    String tagName = tagNode.getAttributes()
      .getNamedItem(TestlumConfigurationTagNamesBundle.message("global.config.name"))
      .getTextContent();

    List<String> scenarios = fileHelper.findAllScenariosWithTag(tagName);
    CustomEditorDialog removeDialog = createRemoveTagDialog(scenarios);

    if (removeDialog.showAndGet()) {
      fileHelper.removeTagFromAllScenarios(tagName);
    } else {
      if (!showReplaceTagDialog(tagName, scenarios)) {
        return;
      }
    }

    parent.remove(row);
    rows.remove(row);
    XMLUtil.removeNodeFromParent(tagNode);
  }

  private CustomEditorDialog createRemoveTagDialog(final List<String> scenarios) {
    return new CustomEditorDialog(
      editorContext.getProject(),
      TestlumConfigurationUiLabelsBundle.message("global.config.button.submit"),
      TestlumConfigurationUiLabelsBundle.message("global.config.replace.tag"),
      TestlumConfigurationUiLabelsBundle.message("global.config.remove.tag"),
      DialogPanelCreator.createRemoveTagPanel(scenarios.size())
    );
  }

  private boolean showReplaceTagDialog(final String tagName, final List<String> scenarios) {
    TextFieldValidator validator = new TextFieldValidator(Disposer.newDisposable());

    JBPanel<?> panel = DialogPanelCreator.createReplaceTagPanel(
      tagName, scenarios, tagSuggestionProvider, validator
    );

    CustomEditorDialog dialog = new CustomEditorDialog(
      editorContext.getProject(),
      TestlumConfigurationUiLabelsBundle.message("global.config.button.submit"),
      TestlumConfigurationUiLabelsBundle.message("global.config.button.cancel"),
      TestlumConfigurationUiLabelsBundle.message("global.config.replace.tag"),
      panel,
      () -> validateScenarioDialog(validator, panel)
    );

    if (!dialog.showAndGet()) {
      return false;
    }

    JComponent scenarioList = UIUtils.findComponentWithClientProperty(
      panel, "ScenariosList.Type", "scenariosLists"
    );

    for (Component c : scenarioList.getComponents()) {
      if (!(c instanceof JBPanel<?> item)) {
        continue;
      }

      JCheckBox cb = (JCheckBox)item.getComponent(0);
      JTextField newTagField = (JTextField)((JPanel)item.getComponent(2)).getComponent(0);

      String fullPath = fileHelper.toFullScenarioPath(cb.getText());
      if (cb.isSelected()) {
        fileHelper.replaceTagInScenario(tagName, newTagField.getText(), fullPath);
        // Related to tickets [TBE-2725] and [TBE-2950]
        fileHelper.updateSettingsTagsHolder(tagName, newTagField.getText());
      }
      else {
        fileHelper.removeTagFromScenario(tagName, Path.of(fullPath));
        fileHelper.updateSettingsTagsHolder(tagName, null);
      }
      ApplicationManager.getApplication().getMessageBus()
        .syncPublisher(ConfigTagsListener.TOPIC)
        .onTagsUpdated();
    }
    return true;
  }

  // Related to ticket [TBE-2410]
  private boolean showRemoveDialogAndWaitResult(final NodeType type) {
    if (type == NodeType.TAG) {
      return true;
    } else {
      CustomEditorDialog dialog = new CustomEditorDialog(
        editorContext.getProject(),
        TestlumConfigurationUiLabelsBundle.message("global.config.button.submit"),
        TestlumConfigurationUiLabelsBundle.message("global.config.button.cancel"),
        TestlumConfigurationUiLabelsBundle.message("global.config.remove.env"),
        DialogPanelCreator.createRemoveEnvPanel()
      );
      return dialog.showAndGet();
    }
  }

  private boolean isAnyScenarioSelected(JPanel panel) {
    JComponent scenariosPanel = UIUtils.findComponentWithClientProperty(panel, "ScenariosPanel.Type", "scenariosPanel");
    if (scenariosPanel != null) {
      for (Component c : scenariosPanel.getComponents()) {
        if (c instanceof JCheckBox cb && cb.isSelected()) {
          return true;
        }
      }
    }

    JComponent scenarioList = UIUtils.findComponentWithClientProperty(panel, "ScenariosList.Type", "scenariosLists");
    if (scenarioList != null) {
      for (Component c : scenarioList.getComponents()) {
        if (c instanceof JBPanel<?> item) {
          JCheckBox cb = (JCheckBox) item.getComponent(0);
          if (cb.isSelected()) {
            return true;
          }
        }
      }
    }

    return false;
  }

  private com.intellij.openapi.ui.ValidationInfo validateScenarioDialog(TextFieldValidator validator, JPanel panel) {
    com.intellij.openapi.ui.ValidationInfo info = validator.validateAll();
    if (info != null) {
      return info;
    }
    if (!isAnyScenarioSelected(panel)) {
      return new com.intellij.openapi.ui.ValidationInfo("", null);
    }
    return null;
  }

  // Related to ticket [TBE-2410]
  private Node getEnvNode(final int index) {
    Node envParent = XMLUtil.findNodeByName(
      TestlumConfigurationTagNamesBundle.message("global.config.environments"),
      parsingService.getDom().getDocumentElement(),
      false
    );

    return XMLUtil.findElementNodeByIndex(envParent, index);
  }

  // Related to ticket [TBE-2973]
  private void revalidateTagFields(final Container container) {
    for (Component c : container.getComponents()) {
      if (c instanceof JTextComponent tc) {
        ComponentValidator.getInstance(tc).ifPresent(ComponentValidator::revalidate);
      } else if (c instanceof Container child) {
        revalidateTagFields(child);
      }
    }
  }
}
