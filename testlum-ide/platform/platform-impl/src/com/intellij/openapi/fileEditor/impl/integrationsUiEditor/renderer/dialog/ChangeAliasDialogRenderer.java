// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.dialog;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.AbstractIntegrationRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.hikari.HikariExpandStateService;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.ActionLinkUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsFileUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsUiUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTracker;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceRenamingService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.alias.AliasReferenceFindService;
import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.ValidatorUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBFont;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.nio.file.Path;
import java.util.*;
import java.util.List;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.dialog.DialogUiCreator.getConfigRemoveDialogContentPanel;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.ALIAS_ATTR_NAME;
import static com.intellij.openapi.fileEditor.impl.shared.builder.DialogPanelBuilder.*;
import static com.intellij.openapi.fileEditor.impl.shared.util.UiUtil.createFixedSizeWrapper;

public class ChangeAliasDialogRenderer {

  private TextFieldValidator dialogValidator;
  private Map<JTextComponent, Path> aliasFieldsExtractors;
  private VirtualFile file;
  private final AliasReferenceFindService aliasFindCrossRefService;
  private final CrossReferenceRenamingService renameService;
  private final AbstractIntegrationRenderer integrationRenderer;

  public ChangeAliasDialogRenderer(@NotNull VirtualFile file, @NotNull AbstractIntegrationRenderer integrationRenderer) {
    this.file = file;
    this.aliasFindCrossRefService = AliasReferenceFindService.getInstance(ActiveProjectHolder.getActiveProject());
    this.renameService = CrossReferenceRenamingService.getInstance(ActiveProjectHolder.getActiveProject());
    this.integrationRenderer = integrationRenderer;
  }

  public void showRemoveGeneralIntegrationDialog(final JBPanel<?> generalIntegrationPanel, final UiTagSelectable tag,
                                                 final RestoredPanelStateHolder stateHolder, final IntegrationsPreviewFileEditor editor) {
    if (aliasFindCrossRefService == null) {
      return;
    }
    Element rootElement = editor.getDomDocument().getDocumentElement();
    Optional<Node> integrationNode = Optional.ofNullable(XMLUtil.findNodeByName(tag.getIntegrationXmlName(), rootElement, true));
    if (integrationNode.isEmpty()) {
      return;
    }
    List<Node> configNodes = XMLUtil.findNodesByName(tag.getConfigXmlName(), integrationNode.get(), false);
    int totalUsages = 0;
    for (Node configNode : configNodes) {
      Node aliasAttr = XMLUtil.getNodeAttribute(configNode, ALIAS_ATTR_NAME);
      if (aliasAttr != null) {
        String aliasValue = getAliasFromNodeOrLinkTracker(configNode, aliasAttr);
        if (!StringUtil.isEmptyOrSpaces(aliasValue)) {
          totalUsages += aliasFindCrossRefService.countUsages(CrossReferenceType.INTEGRATION, configNode, file, aliasValue);
        }
      }
    }
    CustomEditorDialog dialog = createRemoveIntegrationsDialog(
      DialogUiCreator.getIntegrationsRemoveDialogContentPanel(totalUsages), INTEGRATION_REMOVE_LABEL);
    if (dialog.showAndGet()) {
      editor.getScheduler().setSuppressPostIndexUpdate(true);
      try {
        for (Node configNode : configNodes) {
          Node aliasAttr = XMLUtil.getNodeAttribute(configNode, ALIAS_ATTR_NAME);
          if (aliasAttr != null) {
            editor.getScheduler().setSuppressPostIndexUpdate(true);
            try {
              String aliasValue = getAliasFromNodeOrLinkTracker(configNode, aliasAttr);
              renameService.rename(CrossReferenceType.INTEGRATION, tag.getConfigXmlName(), aliasValue, "", true);
              aliasFindCrossRefService.markRemoved(CrossReferenceType.INTEGRATION, aliasValue);
            } finally {
              editor.getScheduler().setSuppressPostIndexUpdate(false);
            }
          }
        }
        processPanelRemoving(generalIntegrationPanel, tag, stateHolder, editor);
        editor.flushDocumentWithPsiUpdate();
      } finally {
        editor.getScheduler().setSuppressPostIndexUpdate(false);
      }
    }
  }

  private void processPanelRemoving(final JBPanel<?> generalIntegrationPanel,
                                    final UiTagSelectable tag,
                                    final RestoredPanelStateHolder stateHolder,
                                    final IntegrationsPreviewFileEditor editor) {
    HikariExpandStateService service = getHikariPanelService();
    String endFolderName = editor.getFile().getParent().getName();
    service.removeExpandedStateForParticularIntegrationGroup(tag, endFolderName);
    stateHolder.removePanelState(tag);
    Element rootElement = editor.getDomDocument().getDocumentElement();
    Optional.ofNullable(XMLUtil.findNodeByName(tag.getIntegrationXmlName(), rootElement, true))
      .ifPresent(node -> {
        WriteCommandAction.runWriteCommandAction(ActiveProjectHolder.getActiveProject(), () ->
          XMLUtil.removeNodeFromParent(node));
      });
    ActionLinkUtil.getRemoveUiPanelAction(generalIntegrationPanel);
  }

  public void showRemoveAliasConfigDialog(final JBPanel<?> configPanel, final Node configNode, final UiTagSelectable tag,
                                          final RestoredPanelStateHolder stateHolder, final IntegrationsPreviewFileEditor editor) {
    if (aliasFindCrossRefService == null) {
      return;
    }
    Node aliasAttr = XMLUtil.getNodeAttribute(configNode, ALIAS_ATTR_NAME);
    if (aliasAttr == null) {
      return;
    }
    String aliasValue = getAliasFromNodeOrLinkTracker(configNode, aliasAttr);
    int usageCount = aliasFindCrossRefService.countUsages(CrossReferenceType.INTEGRATION, configNode, file, aliasValue);
    CustomEditorDialog dialog = createRemoveIntegrationsDialog(getConfigRemoveDialogContentPanel(usageCount), ALIAS_CHANGE_LABEL);
    if (dialog.showAndGet()) {
      editor.getScheduler().setSuppressPostIndexUpdate(true);
      try {
        Runnable removePanelAction = () -> {
          Node actualConfigNode = IntegrationsXmlUtil.findIntegrationNode(configNode, editor.getDomDocument());
          HikariExpandStateService service = getHikariPanelService();
          String envFolderName = editor.getFile().getParent().getName();
          service.removeExpandedStateForParticularIntegrationInGroup(actualConfigNode, envFolderName);
          IntegrationsUiUtil.removePanelWithNode(configPanel, actualConfigNode, tag, stateHolder, file);
          aliasFindCrossRefService.markRemoved(CrossReferenceType.INTEGRATION, aliasValue);
          editor.flushDocumentWithPsiUpdate();
        };
        if (usageCount > 0) {
          initChangeListData();
          showRenameAliasConfigDialog(configNode, aliasValue, tag, removePanelAction);
        }
        else {
          removePanelAction.run();
        }
      } finally {
        editor.getScheduler().setSuppressPostIndexUpdate(false);
      }
    }
  }

  private void showRenameAliasConfigDialog(Node configNode, String aliasValue, UiTagSelectable tag, Runnable removePanelAction) {
    CustomEditorDialog renameDialog = createAliasRenameDialog(configNode, aliasValue);
    if (renameDialog.showAndGet()) {
      Map<Path, String> fileToNewValue = new HashMap<>();
      aliasFieldsExtractors.forEach((field, path) -> fileToNewValue.put(path, field.getText()));
      CrossReferenceRenamingService.getInstance(ActiveProjectHolder.getActiveProject())
        .renameAliasWithNewValuePerFile(CrossReferenceType.INTEGRATION, tag.getConfigXmlName(), aliasValue, fileToNewValue);
      removePanelAction.run();
    }
  }

  private CustomEditorDialog createAliasRenameDialog(final Node configNode, final String aliasValue) {
    JPanel renameDialogContentPanel = getAliasChangeContentPanel(aliasValue, configNode);
    return createAliasChangeDialog(renameDialogContentPanel, ALIAS_CHANGE_LABEL, dialogValidator);
  }

  private JPanel getAliasChangeContentPanel(String aliasValue, Node configNode) {
    JBPanel<?> generalPanel = UiPanelUtil.createContentWrapper(5, 15);
    JTextComponent aliasNameField = DialogUiCreator.createAliasChangeField(configNode, aliasValue, generalPanel, true, dialogValidator, file);
    aliasNameField.setEnabled(false);
    JPanel headerPanel = createPanelWithAttributeChangeField(aliasNameField, ALIAS_CHANGE_LABEL);
    JBCheckBox checkBox = DialogUiCreator.createChangeAllAliasesCheckbox();
    composeFieldWithCheckbox(generalPanel, headerPanel, checkBox);
    aliasNameField.getDocument().addDocumentListener(new AliasChangeListener(checkBox, aliasNameField));
    JPanel aliasFieldsListPanel = createAliasesChangePanel(checkBox, aliasNameField, aliasValue, configNode, generalPanel);
    return composeAliasesListPanel(generalPanel, aliasFieldsListPanel);
  }

  private JPanel createAliasesChangePanel(JBCheckBox checkBox, JTextComponent aliasField,
                                          String aliasName, Node configNode, JBPanel<?> generalPanel) {
    JPanel aliasesListPanel = createAliasesChangeList(configNode, aliasName, generalPanel);
    checkBox.addItemListener(e -> {
      boolean isSelected = (e.getStateChange() == ItemEvent.SELECTED);
      processChangeAllCheckboxAction(aliasField, aliasesListPanel, isSelected);
    });
    return aliasesListPanel;
  }

  private void processChangeAllCheckboxAction(JTextComponent aliasField, JPanel aliasesListPanel, boolean isSelected) {
    aliasField.setEnabled(isSelected);
    UiPanelUtil.enablePanel(aliasesListPanel, !isSelected);
    if (isSelected) {
      aliasFieldsExtractors.forEach((aliasFieldKey, path) ->
        UiUtil.processTextSettingsWithDisabledProvider(aliasFieldKey, aliasField.getText()));
    }
    revalidateTextComponents(aliasField);
  }

  private void revalidateTextComponents(JTextComponent aliasField) {
    ValidatorUtil.revalidateComponent(aliasField);
    for (JTextComponent aliasFieldKey : aliasFieldsExtractors.keySet()) {
      ValidatorUtil.revalidateComponent(aliasFieldKey);
    }
  }

  private JPanel createAliasesChangeList(Node configNode, String aliasName, JBPanel<?> generalPanel) {
    JPanel aliasesListPanel = createAttributesListPanel();
    aliasFindCrossRefService.findUsageFiles(CrossReferenceType.INTEGRATION, configNode, file, aliasName).forEach(path -> {
      JPanel panel = createNewAliasPanel(configNode, path, aliasName, generalPanel);
      aliasesListPanel.add(panel);
      aliasesListPanel.add(Box.createVerticalStrut(10));
    });
    SwingUtilities.invokeLater(() -> UiUtil.updatePanel(aliasesListPanel));
    return aliasesListPanel;
  }

  private JPanel createNewAliasPanel(Node configNode, Path filePath, String aliasName, JBPanel<?> generalPanel) {
    JBLabel fileLabel = createFileLabel(filePath);
    JComponent fieldWrapper = createAliasField(configNode, filePath, aliasName, generalPanel);
    return com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil.createWrapperPanel(fileLabel, fieldWrapper);
  }

  private static JBLabel createFileLabel(Path filePath) {
    JBLabel fileLabel = new JBLabel(IntegrationsFileUtil.getFileNameFromPath(filePath));
    fileLabel.setFont(JBFont.label().deriveFont(Font.PLAIN, 14f));
    return fileLabel;
  }

  private JComponent createAliasField(Node configNode, Path filePath, String aliasName, JBPanel<?> generalPanel) {
    JTextComponent aliasNameField = DialogUiCreator.createAliasChangeField(configNode, aliasName, generalPanel, false, dialogValidator, file);
    aliasFieldsExtractors.put(aliasNameField, filePath);
    return createFixedSizeWrapper(aliasNameField, 50, JBColor.background().darker());
  }

  private void initChangeListData() {
    this.dialogValidator = ValidatorUtil.createTextFieldValidator();
    this.aliasFieldsExtractors = new HashMap<>();
  }

  private static HikariExpandStateService getHikariPanelService() {
    return ActiveProjectHolder.getActiveProject().getService(HikariExpandStateService.class);
  }

  private String getAliasFromNodeOrLinkTracker(final Node configNode, final Node aliasAttr) {
    String aliasValue = aliasAttr.getTextContent();
    if (StringUtil.isEmptyOrSpaces(aliasValue)) {
      aliasValue = LinkTracker.getInstance(ActiveProjectHolder.getActiveProject()).findLinkFor(file, configNode);
    }
    return aliasValue;
  }

  public AbstractIntegrationRenderer getIntegrationRenderer() {
    return integrationRenderer;
  }

  private class AliasChangeListener extends DocumentAdapter {

    private final JBCheckBox checkBox;
    private final JTextComponent aliasCommonField;

    private AliasChangeListener(JBCheckBox checkBox, JTextComponent aliasCommonField) {
      this.checkBox = checkBox;
      this.aliasCommonField = aliasCommonField;
    }

    @Override
    protected void textChanged(@NotNull DocumentEvent e) {
      if (checkBox.isSelected()) {
        aliasFieldsExtractors.forEach((individualAliasField, path) ->
          UiUtil.processTextSettingsWithDisabledProvider(individualAliasField, aliasCommonField.getText()));
      }
    }
  }
}
