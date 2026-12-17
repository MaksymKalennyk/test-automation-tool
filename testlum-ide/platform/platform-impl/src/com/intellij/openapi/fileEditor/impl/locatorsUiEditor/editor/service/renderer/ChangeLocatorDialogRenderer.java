// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.renderer;

import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.LocatorsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.LocatorChangeService;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.dto.LocatorChangeRecord;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator.LocatorsUiFieldsCreator;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsUiUtils;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsXmlUtil;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsUiButtonsUtils;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceRenamingService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.locator.LocatorReferenceFindService;
import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.ValidatorUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBFont;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Document;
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
import java.util.function.Supplier;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.*;
import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator.LocatorsUiFieldsCreator.createLocatorChangeField;
import static com.intellij.openapi.fileEditor.impl.shared.builder.DialogPanelBuilder.*;
import static com.intellij.openapi.fileEditor.impl.shared.util.UiUtil.createFixedSizeWrapper;

public class ChangeLocatorDialogRenderer {

  private final LocatorEntityPanelRenderer entityPanelRenderer;
  private final CrossReferenceRenamingService renameService;
  private final LocatorReferenceFindService locatorReferenceFindService;

  public ChangeLocatorDialogRenderer(LocatorEntityPanelRenderer entityPanelRenderer) {
    this.entityPanelRenderer = entityPanelRenderer;
    this.renameService = CrossReferenceRenamingService.getInstance(entityPanelRenderer.getProject());
    this.locatorReferenceFindService = LocatorReferenceFindService.getInstance(entityPanelRenderer.getProject());
  }

  public void showRemoveLocatorDialog(JBPanel<?> container, JBPanel<?> locatorPanel, Node locatorNode, boolean isComponentFileType) {
    entityPanelRenderer.processLocatorFieldsPendingChanges();
    String selectedLocatorId = LocatorsXmlUtil.getLocatorIdFromNodeOrLinkTracker((Element)locatorNode, entityPanelRenderer.getFile());
    int usageCount = locatorReferenceFindService
      .countUsages(CrossReferenceType.LOCATOR, locatorNode, entityPanelRenderer.getFile(), selectedLocatorId);
    CustomEditorDialog dialog = createRemoveIntegrationsDialog(getDialogContentPanel(usageCount), REMOVE_LOCATOR_DIALOG_LABEL);
    if (dialog.showAndGet()) {
      showChangeLocatorsDialog(container, locatorPanel, locatorNode, usageCount, selectedLocatorId);
    }
  }

  private void showChangeLocatorsDialog(JBPanel<?> container,
                         JBPanel<?> locatorPanel,
                         Node locatorNode, int usageCount, String selectedLocatorId) {
    TextFieldValidator validator = UiUtil.createNewTextValidator();
    if (usageCount > 0) {
      List<CrossReferenceService.UsageInfo> usages = locatorReferenceFindService
        .findUsages(CrossReferenceType.LOCATOR, locatorNode, entityPanelRenderer.getFile(), selectedLocatorId, "scenarios");
      Map<String, Set<String>> fileLocatorsThatMatches = buildFileLocatorsMap(usages, selectedLocatorId);
      List<Supplier<LocatorChangeRecord>> locatorFieldsExtractors = new ArrayList<>();
      JPanel renameDialogContentPanel = getLocatorsChangeContentPanel(
        selectedLocatorId, locatorFieldsExtractors, fileLocatorsThatMatches, validator);
      CustomEditorDialog renameDialog = createAliasChangeDialog(renameDialogContentPanel, CHANGE_LOCATOR_DIALOG_LABEL, validator);
      if (!renameDialog.showAndGet()) {
        return;
      }
      processRenameViaReferences(selectedLocatorId, locatorFieldsExtractors);
    }
    removeNodeFromLocatorsFile(container, locatorPanel, locatorNode, selectedLocatorId);
    entityPanelRenderer.revalidateAllLocatorFields();
  }

  private static Map<String, Set<String>> buildFileLocatorsMap(List<CrossReferenceService.UsageInfo> usages, String locatorId) {
    Map<String, Set<String>> result = new LinkedHashMap<>();
    for (CrossReferenceService.UsageInfo usage : usages) {
      result.computeIfAbsent(usage.filePath().toString(), k -> new HashSet<>()).add(locatorId);
    }
    return result;
  }

  private void processRenameViaReferences(String oldCompoundLocatorId,
                                          List<Supplier<LocatorChangeRecord>> extractors) {
    Map<Path, String> fileToNewValue = new HashMap<>();
    Set<String> uniqueValues = new HashSet<>();
    for (Supplier<LocatorChangeRecord> supplier : extractors) {
      LocatorChangeRecord record = supplier.get();
      String newValue = record.locatorField().getText();
      if (newValue != null && !newValue.isBlank()) {
        Path filePath = Path.of(record.filePath());
        fileToNewValue.put(filePath, newValue);
        uniqueValues.add(newValue);
      }
    }
    if (fileToNewValue.isEmpty()) {
      return;
    }

    try {
      if (uniqueValues.size() == 1) {
        String newLocatorId = uniqueValues.iterator().next();
        renameService.rename(CrossReferenceType.LOCATOR, oldCompoundLocatorId, newLocatorId, true);
      } else {
        renameService.renameLocatorWithNewValuePerFile(CrossReferenceType.LOCATOR, oldCompoundLocatorId, fileToNewValue);
      }
    } finally {
      entityPanelRenderer.getFileEditor().getScheduler().setSuppressPostIndexUpdate(false);
    }
  }

  private void removeNodeFromLocatorsFile(JBPanel<?> container, JBPanel<?> locatorPanel, Node locatorNode, String fullLocatorId) {
    Node actualLocatorNode = locatorNode;
    if (fullLocatorId != null) {
      actualLocatorNode = findActualLocatorNode(locatorNode, fullLocatorId);
    }
    if (LocatorChangeService.processLocatorRemoving(container, locatorPanel, actualLocatorNode, entityPanelRenderer.getFile())) {
      return;
    }
    locatorReferenceFindService.markRemoved(CrossReferenceType.LOCATOR, fullLocatorId);
    entityPanelRenderer.getFileEditor().flushDocumentWithPsiUpdate();
    entityPanelRenderer.resetPanelHighlighting(locatorPanel);
    SwingUtilities.invokeLater(() -> {
      LocatorsUiButtonsUtils.updateRemoveButtonVisibility(container);
      entityPanelRenderer.updateMainPanel();
    });
  }

  private Node findActualLocatorNode(Node locatorNode, String fullLocatorId) {
    Document document = entityPanelRenderer.getFileEditor().getDomDocument();
    if (document == null || document.getDocumentElement() == null) {
      return locatorNode;
    }
    Node locatorsNode = XMLUtil.findNodeByName(LOCATORS_NODE_NAME, document.getDocumentElement(), false);
    if (locatorsNode == null) {
      return locatorNode;
    }
    String locatorName = LocatorsUiUtils.getPureLocatorName(fullLocatorId);
    return XMLUtil.getChildElements(locatorsNode).stream()
      .filter(node -> {
        Node locatorIdAttr = XMLUtil.getNodeAttribute(node, LOCATOR_ID_ATTRIBUTE);
        return locatorIdAttr != null && locatorName.equals(locatorIdAttr.getTextContent());
      })
      .findFirst()
      .map(Node.class::cast)
      .orElse(locatorNode);
  }

  private JPanel getDialogContentPanel(int locatorUsedFiles) {
    JBLabel titleLabel = DialogFieldCreator.createTitleLabel();
    JBLabel descriptionLabel = DialogFieldCreator.createDescriptionLabel(locatorUsedFiles);
    return composeAttributeUsagePanel(titleLabel, descriptionLabel);
  }

  private JPanel getLocatorsChangeContentPanel(String locatorId, List<Supplier<LocatorChangeRecord>> newLocatorFieldsMap,
                                               Map<String, Set<String>> filesLocators, TextFieldValidator validator) {
    LocatorsPreviewFileEditor editor = entityPanelRenderer.getFileEditor();
    JTextComponent locatorNameFile = createLocatorChangeField(locatorId, editor.getDomDocument(), editor.getFile());
    locatorNameFile.setEnabled(false);
    JPanel headerPanel = createPanelWithAttributeChangeField(locatorNameFile, CHANGE_LOCATOR_DIALOG_LABEL);
    JBCheckBox checkBox = DialogFieldCreator.createChangeAllLocatorsCheckbox();
    JBPanel<?> generalPanel = composeFieldWithCheckbox(headerPanel, checkBox);
    LocatorsUiUtils.validateLocatorNameField(generalPanel, true, locatorNameFile, validator);
    locatorNameFile.getDocument()
      .addDocumentListener(addLocatorNameFieldChangeListener(newLocatorFieldsMap, checkBox, locatorNameFile));
    LocatorChangeRowRecord locatorChangeRowRecord = new LocatorChangeRowRecord(
      generalPanel, locatorId, new ArrayList<>(), filesLocators, newLocatorFieldsMap, validator);
    JPanel locatorsListPanel = createLocatorsChangePanel(locatorChangeRowRecord, checkBox, locatorNameFile);
    return composeAliasesListPanel(generalPanel, locatorsListPanel);
  }

  private static DocumentAdapter addLocatorNameFieldChangeListener(List<Supplier<LocatorChangeRecord>> newLocatorFieldsMap,
                                                      JBCheckBox checkBox,
                                                      JTextComponent locatorNameFile) {
    return new DocumentAdapter() {
      @Override
      protected void textChanged(@NotNull DocumentEvent e) {
        if (checkBox.isSelected()) {
          newLocatorFieldsMap.stream()
            .map(Supplier::get)
            .forEach(locatorChangeRecord -> {
              JTextComponent locatorField = locatorChangeRecord.locatorField();
              UiUtil.processTextSettingsWithDisabledProvider(locatorField, locatorNameFile.getText());
            });
        }
      }
    };
  }

  private JPanel createLocatorsChangePanel(LocatorChangeRowRecord locatorChangeRowRecord,
                                           JBCheckBox checkBox,
                                           JTextComponent locatorNameFile) {
    JPanel locatorsListPanel = createLocatorsChangeList(locatorChangeRowRecord);
    checkBox.addItemListener(e -> {
      boolean isSelected = (e.getStateChange() == ItemEvent.SELECTED);
      locatorNameFile.setEnabled(isSelected);
      UiPanelUtil.enablePanel(locatorsListPanel, !isSelected);
      if (isSelected) {
        locatorChangeRowRecord.locatorFieldsList().forEach(locatorField ->
          UiUtil.processTextSettingsWithDisabledProvider(locatorField, locatorNameFile.getText()));
      }
      ValidatorUtil.revalidateComponent(locatorNameFile);
      locatorChangeRowRecord.locatorFieldsList().forEach(ValidatorUtil::revalidateComponent);
    });
    return locatorsListPanel;
  }

  private JPanel createLocatorsChangeList(LocatorChangeRowRecord locatorChangeRowRecord) {
    JPanel locatorsListPanel = createAttributesListPanel();
    locatorChangeRowRecord.fileLocatorsThatMatch().keySet().forEach(filePath -> {
      JPanel panel = createNewLocatorNamePanel(locatorChangeRowRecord, filePath);
      locatorsListPanel.add(panel);
      locatorsListPanel.add(Box.createVerticalStrut(10));
    });
    SwingUtilities.invokeLater(() -> UiUtil.updatePanel(locatorsListPanel));
    return locatorsListPanel;
  }

  private JPanel createNewLocatorNamePanel(LocatorChangeRowRecord locatorChangeRowRecord, String filePath) {
    JPanel panel = DialogFieldCreator.createPanelWithFileNameLabel(filePath);
    LocatorsPreviewFileEditor editor = entityPanelRenderer.getFileEditor();
    DialogFieldCreator.addFileFieldToPanel(locatorChangeRowRecord, filePath, panel, editor.getDomDocument(), editor.getFile());
    return panel;
  }

  private static class DialogFieldCreator {

    static JBLabel createTitleLabel() {
      JBLabel titleLabel = new JBLabel("Remove locator?");
      titleLabel.setFont(JBFont.label().deriveFont(Font.BOLD, 20f));
      titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
      titleLabel.setOpaque(false);
      return titleLabel;
    }
     
    static JBLabel createDescriptionLabel(int locatorUsedFiles) {
      String descText = locatorUsedFiles > 0 ?
                        String.format(FOUND_LOCATORS_MESSAGE_TEMPLATE, locatorUsedFiles) :
                        NOT_FOUND_LOCATORS_MESSAGE_TEMPLATE;
      JBLabel descriptionLabel = new JBLabel(descText);
      descriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
      descriptionLabel.setOpaque(false);
      return descriptionLabel;
    }

    static JBCheckBox createChangeAllLocatorsCheckbox() {
      JBCheckBox checkBox = new JBCheckBox(CHANGE_ALL_LOCATORS_CHECKBOX_LABEL);
      checkBox.putClientProperty(LOCATOR_RENAME_DIALOG_COMPONENT_KEY, LOCATOR_RENAME_ALL_CHECKBOX_VALUE);
      checkBox.setFont(JBFont.label().deriveFont(Font.PLAIN, 14f));
      return checkBox;
    }

    static JPanel createPanelWithFileNameLabel(String filePath) {
      JPanel panel = UiPanelUtil.createContentWrapper(5, 5);
      JBLabel fileLabel = getFileLabel(filePath);

      fileLabel.setFont(JBFont.label().deriveFont(Font.PLAIN, 14f));
      panel.add(fileLabel, BorderLayout.NORTH);
      return panel;
    }

    private static JBLabel getFileLabel(String filePath) {
      Path path = Path.of(filePath);
      for (int i = 0; i < path.getNameCount(); i++) {
        if ("scenarios".equals(path.getName(i).toString())) {
          Path relative = path.subpath(i + 1, path.getNameCount());
          return new JBLabel(relative.toString());
        }
      }
      return new JBLabel(path.getFileName().toString());
    }

    static void addFileFieldToPanel(LocatorChangeRowRecord changeRowRecord, String scenarioFilePath,
                                    JPanel fileChangePanel, Document document, VirtualFile locatorsFile) {
      JTextComponent newLocatorNameField = LocatorsUiFieldsCreator.createNewLocatorNameField(changeRowRecord, document, locatorsFile);
      changeRowRecord.newLocatorFieldsMap().add(
        () -> new LocatorChangeRecord(newLocatorNameField, scenarioFilePath, changeRowRecord.fileLocatorsThatMatch().get(scenarioFilePath)));
      fileChangePanel.add(createFixedSizeWrapper(newLocatorNameField, 50, JBColor.background().darker()), BorderLayout.CENTER);
    }
  }

  public record LocatorChangeRowRecord(JPanel generalPanel, String locatorId, List<JTextComponent> locatorFieldsList,
                                       Map<String, Set<String>> fileLocatorsThatMatch, List<Supplier<LocatorChangeRecord>> newLocatorFieldsMap,
                                       TextFieldValidator validator) {}
}
