// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigDialogUtil;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.PanelUiHelper;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.TagSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.ui.RoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigAutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.SearchTextField;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.List;
import java.util.Map;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.LABEL_HEIGHT;

public class DialogPanelCreator {

  public static JBPanel<?> createTagUsagePanel(String tagName, List<String> scenarios) {
    JBPanel<?> panel = PanelUiHelper.createBaseGridBagPanel();
    GridBagConstraints gbc = GlobalConfigDialogUtil.createDefaultGridBagConstraints();

    GlobalConfigDialogUtil.addTitleLabel(panel, gbc, "global.config.tag.usage", 13f);
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, UiConstants.FIELD_SPACING);

    GlobalConfigDialogUtil.addTagNamePanel(panel, gbc, tagName);
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, UiConstants.FIELD_SPACING);

    JBPanel<?> scenariosPanel = GlobalConfigDialogUtil.createScenarioLabelsPanel(scenarios);
    JScrollPane scrollPane = GlobalConfigDialogUtil.createScrollPane(scenariosPanel, GlobalConfigConstants.DIALOG_SCROLL_PANE_SIZE);

    JBPanel<?> wrapper = new RoundedPanel(GlobalConfigConstants.DIALOG_TAG_USAGE_PANEL_COLOR);
    wrapper.add(scrollPane);

    GlobalConfigDialogUtil.addComponent(panel, gbc, wrapper);

    return panel;
  }

  public static JBPanel<?> createAddNewTagPanel(List<String> allScenarios, TextFieldValidator VALIDATOR, List<String> existingTags) {
    JBPanel<?> panel = PanelUiHelper.createBaseGridBagPanel();
    GridBagConstraints gbc = GlobalConfigDialogUtil.createDefaultGridBagConstraints();

    GlobalConfigDialogUtil.addTitleLabel(panel, gbc, "global.config.add.new.tag", 16f);
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, 20);

    JTextComponent tagNameTextField = GlobalConfigDialogUtil.createTagNameTextField(VALIDATOR, existingTags);
    GlobalConfigDialogUtil.addComponent(panel, gbc, UiUtil.createFixedSizeWrapper(tagNameTextField, 50));
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, 20);

    JCheckBox selectAll = new JCheckBox(TestlumConfigurationUiLabelsBundle.message("global.config.dialog.select.all"));
    JBPanel<?> assignPanel = GlobalConfigDialogUtil.createAssignScenariosHeader(selectAll);
    GlobalConfigDialogUtil.addComponent(panel, gbc, assignPanel);
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, UiConstants.FIELD_SPACING);

    SearchTextField searchField = GlobalConfigDialogUtil.createSearchField();
    GlobalConfigDialogUtil.addComponent(panel, gbc, searchField);
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, UiConstants.FIELD_SPACING);

    Map<JBPanel<?>, List<JCheckBox>> scenarioCheckboxMap = GlobalConfigDialogUtil.createScenarioCheckboxMap(allScenarios);
    JBPanel<?> container = scenarioCheckboxMap.keySet().iterator().next();
    container.putClientProperty(GlobalConfigConstants.DIALOG_TYPE_PROPERTY_KEY, GlobalConfigConstants.ADD_NEW_TAG_DIALOG_PROPERTY_VALUE);
    List<JCheckBox> checkBoxes = scenarioCheckboxMap.get(container);

    GlobalConfigDialogUtil.connectSelectAllForAddNewTagPanel(selectAll, container, checkBoxes);
    GlobalConfigDialogUtil.addFilterToSearchField(searchField, container, checkBoxes, selectAll);
    JScrollPane scrollPane = GlobalConfigDialogUtil.createScrollPane(container, GlobalConfigConstants.DIALOG_COMPONENTS_SIZE);
    GlobalConfigDialogUtil.addComponent(panel, gbc, scrollPane);

    container.putClientProperty("ScenariosPanel.Type", "scenariosPanel");
    return panel;
  }

  public static JBPanel<?> createRemoveTagPanel(int scenariosCount) {
    JLabel title = GlobalConfigDialogUtil.styledLabel(
      TestlumConfigurationUiLabelsBundle.message("global.config.remove.tag"),
      20f,
      true
    );

    JLabel warning = new JLabel(String.format(
      GlobalConfigConstants.TAG_USAGE_WARNING_MESSAGE_FORMAT,
      GlobalConfigConstants.WARNING_MESSAGE_WIDTH,
      scenariosCount
    ));
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    warning.setAlignmentX(Component.CENTER_ALIGNMENT);
    return GlobalConfigDialogUtil.composeRemovePanel(title, warning);
  }

  public static JBPanel<?> createReplaceTagPanel(
    String tagName,
    List<String> scenarios,
    SuggestionProvider tagSuggestionProvider,
    TextFieldValidator VALIDATOR
  ) {

    JBPanel<?> panel = PanelUiHelper.createBaseGridBagPanel();
    GridBagConstraints gbc = GlobalConfigDialogUtil.createDefaultGridBagConstraints();

    GlobalConfigDialogUtil.addTitleLabel(panel, gbc, "global.config.replace.tag.dialog", 16f);
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, 20);

    JTextComponent tagToReplaceField = new ConfigFieldBuilder().
      createField("Tag to replace", tagName)
      .build();
    tagToReplaceField.setEnabled(false);
    tagToReplaceField.setToolTipText("This tag will be replaced");
    ((TagSuggestionProvider) tagSuggestionProvider).setExcludedTag(tagToReplaceField.getText());

    GlobalConfigDialogUtil.addComponent(panel, gbc, UiUtil.createFixedSizeWrapper(tagToReplaceField, 50));
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, UiConstants.FIELD_SPACING);

    JTextComponent replacementTagField = new ConfigFieldBuilder()
      .createAutocompleteField(
        "Replacement tag",
        "",
        tagSuggestionProvider
      )
      .build();

    ((ConfigAutocompleteLabeledTextField) replacementTagField).markLabelAsRequired();
    JLabel replacementTagLabel = ((ConfigAutocompleteLabeledTextField) replacementTagField).getLabelComponent();
    replacementTagLabel.setForeground(Color.LIGHT_GRAY);
    replacementTagLabel.setBounds(12, 0, replacementTagLabel.getPreferredSize().width + 10, LABEL_HEIGHT);

    JComponent testInputWrapper = UiUtil.createFixedSizeWrapper(replacementTagField, 50);
    testInputWrapper.setVisible(false);
    GlobalConfigDialogUtil.addComponent(panel, gbc, testInputWrapper);

    JCheckBox selectAll = new JCheckBox(TestlumConfigurationUiLabelsBundle.message("global.config.dialog.change.all"));
    JBPanel<?> header = GlobalConfigDialogUtil.createReplacePanelHeader(selectAll);
    GlobalConfigDialogUtil.addComponent(panel, gbc, header);
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, UiConstants.FIELD_SPACING);

    SearchTextField searchField = GlobalConfigDialogUtil.createSearchField();
    GlobalConfigDialogUtil.addComponent(panel, gbc, searchField);
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, UiConstants.FIELD_SPACING);

    Map<JBPanel<?>, List<JBPanel<?>>> itemMap = GlobalConfigDialogUtil.createScenarioItemMap(scenarios, tagSuggestionProvider, VALIDATOR);
    JBPanel<?> container = itemMap.keySet().iterator().next();
    container.putClientProperty(GlobalConfigConstants.DIALOG_TYPE_PROPERTY_KEY, GlobalConfigConstants.REPLACE_TAG_DIALOG_PROPERTY_VALUE);
    List<JBPanel<?>> itemList = itemMap.get(container);

    GlobalConfigDialogUtil.addFilterToSearchField(searchField, container, itemList, selectAll);

    JScrollPane scrollPane = GlobalConfigDialogUtil.createScrollPane(container, GlobalConfigConstants.DIALOG_COMPONENTS_SIZE);
    GlobalConfigDialogUtil.addComponent(panel, gbc, scrollPane);

    Component verticalGlue = Box.createVerticalGlue();
    gbc.weighty = 1.0;
    gbc.fill = GridBagConstraints.BOTH;

    GlobalConfigDialogUtil.addComponent(panel, gbc, verticalGlue);

    replacementTagField.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(@NotNull DocumentEvent e) {
        for (JBPanel<?> p : itemList) {
          for (Component panelComp :  p.getComponents()) {
            if (panelComp instanceof JPanel wrapper) {
              AutocompleteLabeledTextField textField =
                ((AutocompleteLabeledTextField) wrapper.getComponent(0));
              textField.setText(replacementTagField.getText());
            }
          }
        }
      }
    });

    VALIDATOR.addCheckboxWithOptionsValidation(selectAll, replacementTagField,
                                               TestlumConfigurationUiLabelsBundle.message("global.config.replace.tag.error"),
                                               tagSuggestionProvider.getSuggestions()
                                                 .stream()
                                                 .map(itemS -> {
                                                   return itemS.getSuggestion();
                                                 })
                                                 .toList());

    GlobalConfigDialogUtil.connectSelectAllForReplaceTagPanel(selectAll, container, itemList);
    selectAll.addItemListener(e -> {
      testInputWrapper.setVisible(selectAll.isSelected());
      VALIDATOR.enableValidation(replacementTagField, selectAll.isSelected());
      for (JBPanel<?> p : itemList) {
        for (Component panelComp :  p.getComponents()) {
          if (panelComp instanceof JPanel wrapper) {
            ConfigAutocompleteLabeledTextField textField = (ConfigAutocompleteLabeledTextField)  wrapper.getComponent(0);
            textField.setEnabled(!selectAll.isSelected());
            textField.enableSuggestionProvider(AggregatedSuggestionProvider.Keys.GLOBAL_CONFIG_TAG_SUGGESTION_PROVIDER, !selectAll.isSelected());
            VALIDATOR.enableValidation(textField, !selectAll.isSelected());
          }
        }
      }

      panel.revalidate();
      panel.repaint();
      SwingUtilities.getWindowAncestor(panel).pack();

      SwingUtilities.invokeLater(() -> {
        panel.revalidate();
        panel.repaint();
        SwingUtilities.getWindowAncestor(panel).pack();
      });
    });
    return panel;
  }

  public static JBPanel<?> createAddNewEnvPanel(List<String> existingEnvs, TextFieldValidator validator) {
    JBPanel<?> panel = PanelUiHelper.createBaseGridBagPanel();
    panel.setPreferredSize(GlobalConfigConstants.DIALOG_COMPONENTS_SIZE);

    GridBagConstraints gbc = GlobalConfigDialogUtil.createDefaultGridBagConstraints();

    GlobalConfigDialogUtil.addTitleLabel(panel, gbc, "global.config.environments.new", 16f);
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, 15);

    JBPanel<?> envRow = GlobalConfigDialogUtil.createEnvNameThreadsRow(existingEnvs, validator);
    GlobalConfigDialogUtil.addComponent(panel, gbc, envRow);
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, 20);

    GlobalConfigDialogUtil.addComponent(panel, gbc,
                                        new JLabel(TestlumConfigurationUiLabelsBundle.message("global.config.environments.copy.from")));
    GlobalConfigDialogUtil.addVerticalSpace(panel, gbc, 20);

    JScrollPane scrollPane = GlobalConfigDialogUtil.createScrollPane(GlobalConfigDialogUtil.createEnvRadioButtonsGroup(existingEnvs),
                                                                     GlobalConfigConstants.DIALOG_SCROLL_PANE_SIZE);
    GlobalConfigDialogUtil.addComponent(panel, gbc, scrollPane);

    return panel;
  }

  public static JBPanel<?> createRemoveEnvPanel() {
    JLabel title = GlobalConfigDialogUtil.styledLabel(
      TestlumConfigurationUiLabelsBundle.message("global.config.remove.env"),
      20f,
      true
    );
    JLabel warning = new JBLabel(TestlumConfigurationUiLabelsBundle.message("global.config.remove.env.message"));
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    warning.setAlignmentX(Component.CENTER_ALIGNMENT);

    return GlobalConfigDialogUtil.composeRemovePanel(title, warning);
  }
}

