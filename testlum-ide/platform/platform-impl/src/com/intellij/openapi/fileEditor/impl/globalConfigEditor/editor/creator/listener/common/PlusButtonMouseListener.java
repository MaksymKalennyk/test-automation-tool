// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.common;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context.GlobalConfigContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.DialogPanelCreator;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.DynamicRowContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.DynamicRowCreator;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.NodeCreator;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigFileHelper;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.NodeHelper;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.PanelUiHelper;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.enums.NodeType;
import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.ConfigComponentValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class PlusButtonMouseListener extends MouseAdapter {

  private final JBPanel<?> rowPanel;
  private final JBPanel<?> parent;
  private final int staticCount;
  private final Map<JBPanel<?>, JLabel> rows;
  private final NodeType type;
  private final ParsingService parsingService;
  private final GlobalConfigFileHelper fileHelper;
  private final GlobalConfigContext editorContext;
  private final DynamicRowCreator rowCreator;

  public PlusButtonMouseListener(final JBPanel<?> rowPanel, final JBPanel<?> parent, final int staticCount,
                                 final Map<JBPanel<?>, JLabel> rows, final NodeType type,
                                 final DynamicRowContext rowContext, final DynamicRowCreator rowCreator) {
    this.rowPanel = rowPanel;
    this.parent = parent;
    this.staticCount = staticCount;
    this.rows = rows;
    this.type = type;
    this.parsingService = rowContext.parsingService();
    this.fileHelper = rowContext.fileHelper();
    this.editorContext = rowContext.editorContext();
    this.rowCreator = rowCreator;
  }

  @Override
  public void mousePressed(MouseEvent e) {
    // Related to ticket [TBE-2957]
    parent.requestFocusInWindow();
  }

  @Override
  public void mouseClicked(MouseEvent e) {
    int index = PanelUiHelper.findComponentIndex(parent, rowPanel);
    if (index < 0) {
      return;
    }

    if (type == NodeType.TAG) {
      processAddTag(index, parent, staticCount, rows, type);
    } else {
      processAddEnv(index, parent, staticCount, rows, type);
    }
  }

  private void processAddEnv(final int index, final JBPanel<?> parent, final int staticCount,
                             final Map<JBPanel<?>, JLabel> rows, final NodeType type) {

    TextFieldValidator validator = createValidatorWithMargin();
    JBPanel<?> dialogPanel = DialogPanelCreator.createAddNewEnvPanel(
      fileHelper.findAllEnvRelativePaths(),
      validator
    );
    CustomEditorDialog dialog = createAddNewEnvDialog(dialogPanel, validator);
    if (!dialog.showAndGet()) {
      return;
    }
    String selectedEnv = extractSelectedEnv(dialogPanel);
    String newEnvName = extractTextField(dialogPanel, "envName");
    String threads = extractTextField(dialogPanel, "envThreads");

    Node newEnvNode = NodeCreator.createNewEnvNode(newEnvName, threads, parsingService.getDom());

    fileHelper.copyEnvironment(selectedEnv, newEnvName);
    fileHelper.refreshEnvConfigs();
    rowCreator.createOrPutDynamicRow(newEnvNode, parent, index + 1, staticCount, rows, type);

    parent.revalidate();
    parent.repaint();
    PanelUiHelper.updateMinusButtonIcons(rows);
    flushChangedAndUpdate();
  }

  private void flushChangedAndUpdate() {
    editorContext.getEditor().flushDomToTextSilently();
    if (parsingService.getDom() != null) {
      editorContext.getEditor().updateUiPanel();
    }
  }

  private static TextFieldValidator createValidatorWithMargin() {
    // Related to ticket [TBE-2406] and [TBE-2950]
    Disposable validatorDisposable = Disposer.newDisposable();
    return new TextFieldValidator(validatorDisposable) {
      @Override
      public void createCustomValidator(Supplier<ValidationInfo> validationSupplier, JTextComponent component) {
        new ConfigComponentValidator(validatorDisposable, 40, 11)
          .withValidator(validationSupplier)
          .installOn(component)
          .revalidate();
      }
    };
  }

  private void processAddTag(final int index, final JBPanel<?> parent, final int staticCount,
                             final Map<JBPanel<?>, JLabel> rows, final NodeType type) {
    TextFieldValidator validator = new TextFieldValidator(Disposer.newDisposable());

    JPanel dialogPanel = DialogPanelCreator.createAddNewTagPanel(
      fileHelper.findAllScenariosRelativePaths(), validator,
      NodeHelper.getAllTagNames(parsingService.getDom().getDocumentElement()));

    CustomEditorDialog dialog = createAddNewTagDialog(dialogPanel, validator);
    if (!dialog.showAndGet()) {
      return;
    }

    String newTagName = extractTextField(dialogPanel, "tagName");
    if (newTagName == null) {
      return;
    }

    List<String> selectedScenarios = extractSelectedScenarios(dialogPanel);
    Node newTagNode = NodeCreator.createNewTagNode(newTagName, parsingService.getDom());

    rowCreator.createOrPutDynamicRow(newTagNode, parent, index + 1, staticCount, rows, type);
    if (!selectedScenarios.isEmpty()) {
      fileHelper.addNewTagToScenarios(newTagName, selectedScenarios);
    }
    // Related to ticket [TBE-2725]
    fileHelper.updateSettingsTagsHolder(null, newTagName);
    // Related to ticket [TBE-2408]
    fileHelper.refreshScenarios();

    parent.revalidate();
    parent.repaint();
    PanelUiHelper.updateMinusButtonIcons(rows);
  }

  private CustomEditorDialog createAddNewTagDialog(final JPanel dialogPanel, final TextFieldValidator validator) {
    // Partially related to ticket [TBE-2407] and [TBE-239]
    return new CustomEditorDialog(
      editorContext.getProject(),
      TestlumConfigurationUiLabelsBundle.message("global.config.button.submit"),
      TestlumConfigurationUiLabelsBundle.message("global.config.button.cancel"),
      TestlumConfigurationUiLabelsBundle.message("global.config.add.new.tag"),
      dialogPanel,
      () -> validateScenarioDialog(validator, dialogPanel));
  }

  private CustomEditorDialog createAddNewEnvDialog(final JPanel dialogPanel, final TextFieldValidator validator) {
    return new CustomEditorDialog(
      editorContext.getProject(),
      TestlumConfigurationUiLabelsBundle.message("global.config.button.submit"),
      TestlumConfigurationUiLabelsBundle.message("global.config.button.cancel"),
      TestlumConfigurationUiLabelsBundle.message("global.config.add.new.env"),
      dialogPanel,
      validator::validateAll);
  }

  private List<String> extractSelectedScenarios(final JPanel panel) {
    List<String> list = new ArrayList<>();
    JComponent scenariosPanel = UIUtils.findComponentWithClientProperty(
      panel, "ScenariosPanel.Type", "scenariosPanel"
    );
    if (scenariosPanel == null) {
      return list;
    }

    for (Component c : scenariosPanel.getComponents()) {
      if (c instanceof JCheckBox cb && cb.isSelected()) {
        list.add(formatScenarioName(cb));
      }
    }
    return list;
  }

  private static String formatScenarioName(final JCheckBox cb) {
    return String.format(ActiveProjectHolder.getResourcePath() + GlobalConfigConstants.SCENARIOS_PATH_FORMAT, cb.getText());
  }

  private String extractTextField(final JComponent panel, final String key) {
    JComponent c = UIUtils.findComponentWithClientProperty(panel, "TextField.Type", key);
    return (c instanceof JTextField f) ? f.getText() : null;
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
    //if (!isAnyScenarioSelected(panel)) {
    //  return new com.intellij.openapi.ui.ValidationInfo("", null);
    //}
    return null;
  }

  private String extractSelectedEnv(final JComponent panel) {
    JComponent group = UIUtils.findComponentWithClientProperty(panel, "RadioButtonGroup.Type", "envOptions");
    if (group == null) {
      return null;
    }
    ButtonGroup bg = (ButtonGroup)group.getClientProperty("buttonGroup");
    for (Enumeration<AbstractButton> e = bg.getElements(); e.hasMoreElements(); ) {
      AbstractButton b = e.nextElement();
      if (b.isSelected()) {
        return b.getText();
      }
    }
    return null;
  }
}
