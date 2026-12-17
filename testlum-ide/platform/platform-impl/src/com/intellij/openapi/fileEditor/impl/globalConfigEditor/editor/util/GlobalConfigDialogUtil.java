// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.ui.RoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.ui.SearchTextField;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.*;
import java.util.List;

public class GlobalConfigDialogUtil {

  public static JBPanel<?> composeRemovePanel(JLabel title, JLabel warning) {
    JBPanel<?> removePanel = new JBPanel<>();
    removePanel.setLayout(new BoxLayout(removePanel, BoxLayout.Y_AXIS));
    removePanel.setBorder(JBUI.Borders.empty(20, 30));

    removePanel.add(title);
    removePanel.add(Box.createRigidArea(new Dimension(0, 15)));
    removePanel.add(warning);
    return removePanel;
  }

  public static void addComponent(JPanel panel, GridBagConstraints gbc, Component component) {
    gbc.gridy++;
    panel.add(component, gbc);
  }

  public static void addVerticalSpace(JPanel panel, GridBagConstraints gbc, int height) {
    addComponent(panel, gbc, Box.createVerticalStrut(height));
  }

  public static void addTitleLabel(JPanel panel, GridBagConstraints gbc, String key, float size) {
    JLabel label = styledLabel(
      TestlumConfigurationUiLabelsBundle.message(key),
      size,
      true
    );
    addComponent(panel, gbc, label);
  }

  public static JLabel styledLabel(String text, float fontSize, boolean bold) {
    JLabel label = new JLabel(text, SwingConstants.CENTER);
    label.setForeground(Color.WHITE);
    label.setFont(label.getFont().deriveFont(bold ? Font.BOLD : Font.PLAIN, fontSize));
    return label;
  }

  public static JTextComponent createTagNameTextField(TextFieldValidator VALIDATOR, List<String> existingTags) {
    JTextComponent field = new ConfigFieldBuilder()
      .createField(TestlumConfigurationUiLabelsBundle.message("global.config.tag.name.default"), "")
      .requiredField()
      .build();

    VALIDATOR.addCustomValidation(s -> ValidationRule.NOT_EMPTY.getValidationFunction().apply(field.getText())
                                       && !existingTags.contains(field.getText()),
                                  GlobalConfigConstants.TAG_NAME_VALIDATION_MESSAGE,
                                  field);
    field.putClientProperty("TextField.Type", "tagName");
    return field;
  }

  public static void addTagNamePanel(JPanel parent, GridBagConstraints gbc, String tagName) {
    JBPanel<?> tagNamePanel = new RoundedPanel(GlobalConfigConstants.DIALOG_TAG_NAME_PANEL_COLOR);
    tagNamePanel.setLayout(new FlowLayout(FlowLayout.LEFT));
    tagNamePanel.setBorder(JBUI.Borders.compound(
      new RoundedLineBorder(Color.GRAY, 1, 15),
      JBUI.Borders.emptyLeft(1)
    ));

    JBLabel label = new JBLabel(tagName);
    label.setForeground(Color.WHITE);
    tagNamePanel.add(label);

    addComponent(parent, gbc, tagNamePanel);
  }

  public static JBPanel<?> createScenarioLabelsPanel(List<String> scenarios) {
    JBPanel<?> panel = new RoundedPanel(GlobalConfigConstants.DIALOG_TAG_USAGE_PANEL_COLOR);
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setOpaque(false);

    for (String s : scenarios) {
      JBLabel lbl = new JBLabel(s);
      lbl.setForeground(Color.WHITE);
      panel.add(lbl);
      panel.add(Box.createVerticalStrut(UiConstants.FIELD_SPACING));
    }
    return panel;
  }

  public static JBPanel<?> createAssignScenariosHeader(JCheckBox selectAll) {
    JBPanel<?> header = new JBPanel<>(new BorderLayout());

    JLabel label = new JLabel(TestlumConfigurationUiLabelsBundle.message("global.config.assign.to.scenarios"));
    label.setForeground(Color.WHITE);

    selectAll.setForeground(Color.WHITE);

    header.add(label, BorderLayout.WEST);
    header.add(selectAll, BorderLayout.EAST);

    return header;
  }

  public static Map<JBPanel<?>, List<JCheckBox>> createScenarioCheckboxMap(List<String> options) {
    Map<JBPanel<?>, List<JCheckBox>> scenarioCheckboxMap = new HashMap<>();
    JBPanel<?> container = new JBPanel<>();
    container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));

    List<JCheckBox> checkBoxes = new ArrayList<>();

    for (String scenario : options) {
      JCheckBox cb = new JCheckBox(scenario);
      cb.setOpaque(false);
      cb.setAlignmentX(Component.LEFT_ALIGNMENT);
      cb.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

      checkBoxes.add(cb);
      container.add(cb);
    }

    scenarioCheckboxMap.put(container, checkBoxes);
    return scenarioCheckboxMap;
  }

  public static SearchTextField createSearchField() {
    SearchTextField sf = new SearchTextField(false);
    int searchFieldHeight = 35;
    if (UiUtil.checkSystemFont()) {
      searchFieldHeight+=10;
    }
    sf.setPreferredSize(new Dimension(1, searchFieldHeight));
    sf.setMaximumSize(new Dimension(Integer.MAX_VALUE, searchFieldHeight));
    return sf;
  }

  public static void addFilterToSearchField(
    SearchTextField search,
    JPanel container,
    List<? extends Component> items,
    JCheckBox selectAll
  ) {
    search.addDocumentListener(new SearchFilterListener(search, container, items, selectAll));
  }

  public static String extractTextFromComponent(Component c) {
    if (c instanceof JCheckBox j) return j.getText();
    if (c instanceof JPanel p && p.getComponentCount() > 0 && p.getComponent(0) instanceof JCheckBox cb)
      return cb.getText();
    return "";
  }

  public static JBPanel<?> createReplacePanelHeader(JCheckBox selectAll) {
    JBPanel<?> header = new JBPanel<>(new BorderLayout());
    header.setBorder(JBUI.Borders.empty(10, 0,0,0));

    JLabel label = new JLabel(TestlumConfigurationUiLabelsBundle.message("global.config.replace.tag.label"));
    label.setForeground(Color.WHITE);

    selectAll.setForeground(Color.WHITE);

    header.add(label, BorderLayout.WEST);
    header.add(selectAll, BorderLayout.EAST);
    return header;
  }

  public static Map<JBPanel<?>, List<JBPanel<?>>> createScenarioItemMap(
    List<String> scenarios,
    SuggestionProvider provider,
    TextFieldValidator validator
  ) {
    Map<JBPanel<?>, List<JBPanel<?>>> scenarioItemMap = new HashMap<>();
    JBPanel<?> container = new RoundedPanel(GlobalConfigConstants.DIALOG_PANEL_COLOR);
    container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
    container.setBorder(JBUI.Borders.empty(20, 20));

    List<JBPanel<?>> items = new ArrayList<>();

    for (String scenario : scenarios) {
      JBPanel<?> item = createScenarioItemPanel(scenario, provider, validator);
      items.add(item);

      container.add(item);
      container.add(Box.createVerticalStrut(20));
    }

    scenarioItemMap.put(container, items);

    container.putClientProperty("ScenariosList.Type", "scenariosLists");
    return scenarioItemMap;
  }

  public static JBPanel<?> createScenarioItemPanel(
    String scenario,
    SuggestionProvider provider,
    TextFieldValidator validator
  ) {
    JBPanel<?> item = new JBPanel<>();
    item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
    item.setOpaque(false);

    JCheckBox cb = new JCheckBox(" " + scenario);
    cb.setOpaque(false);
    cb.setAlignmentX(Component.LEFT_ALIGNMENT);

    JTextComponent newTagField = new ConfigFieldBuilder()
      .createAutocompleteField(
        TestlumConfigurationUiLabelsBundle.message("global.config.tag.name.default"),
        "",
        provider
      )
      .build();

    validator.addCheckboxWithOptionsValidation(
      cb, newTagField,
      TestlumConfigurationUiLabelsBundle.message("global.config.replace.tag.error"),
      provider.getSuggestions()
        .stream()
        .map(itemS -> {
          return itemS.getSuggestion();
        })
        .toList()
    );

    JComponent wrapper = UiUtil.createFixedSizeWrapper(
      newTagField,
      GlobalConfigConstants.REPLACE_TAG_TEXT_FIELD_SIZE,
      GlobalConfigConstants.DIALOG_PANEL_COLOR
    );

    wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

    item.add(cb);
    item.add(Box.createVerticalStrut(5));
    item.add(wrapper);
    item.add(Box.createVerticalStrut(UiConstants.FIELD_SPACING));

    return item;
  }

  public static void connectSelectAllForAddNewTagPanel(JCheckBox selectAll,
                                                        JPanel container,
                                                        List<JCheckBox> items
  ) {
    selectAll.addActionListener(e -> {
      boolean select = selectAll.isSelected();

      for (Component comp : container.getComponents()) {
        if (comp instanceof JCheckBox checkBox) {
          checkBox.setSelected(select);
        }
      }
    });
  }

  public static void connectSelectAllForReplaceTagPanel(JCheckBox selectAll,
                                                        JPanel container,
                                                        List<JBPanel<?>> items
  ) {
    selectAll.addActionListener(e -> {
      boolean select = selectAll.isSelected();

      for (Component comp : container.getComponents()) {
        if (comp instanceof JBPanel<?> panel) {
          JCheckBox cb = (JCheckBox) panel.getComponent(0);
          cb.setSelected(select);
        }
      }
    });
  }

  public static JBPanel<?> createEnvNameThreadsRow(List<String> existingEnvs, TextFieldValidator validator) {
    JTextComponent folderNameField = new ConfigFieldBuilder()
      .createField(TestlumConfigurationUiLabelsBundle.message("global.config.environments.folder"), "")
      .requiredField()
      .build();

    JTextComponent threadsField = new ConfigFieldBuilder()
      .createField(TestlumConfigurationUiLabelsBundle.message("global.config.environments.threads"), "1")
      .requiredField()
      .build();

    validator.addCustomValidation(s -> ValidationRule.FOLDER_NAME.getValidationFunction().apply(folderNameField.getText())
                                       && !existingEnvs.contains(folderNameField.getText()),
                                  GlobalConfigConstants.ENV_FOLDER_VALIDATION_MESSAGE_DETAILED,
                                  folderNameField);

    validator.addCustomValidation(s -> ValidationRule.NOT_EMPTY.getValidationFunction().apply(threadsField.getText())
                                       && ValidationRule.NOT_NEGATIVE_NUMBER.getValidationFunction().apply(threadsField.getText()),
                                  ValidationRule.NOT_NEGATIVE_NUMBER.getErrorMessage(),
                                  threadsField);

    folderNameField.putClientProperty("TextField.Type", "envName");
    threadsField.putClientProperty("TextField.Type", "envThreads");

    JBPanel<?> row = new JBPanel<>();
    row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
    row.setAlignmentX(Component.LEFT_ALIGNMENT);

    row.add(UiUtil.createFixedSizeWrapper(folderNameField, 50));
    row.add(Box.createHorizontalStrut(20));
    row.add(UiUtil.createFixedSizeWrapper(threadsField, 75, 50));
    return row;
  }

  public static JBPanel<?> createEnvRadioButtonsGroup(List<String> envs) {
    JBPanel<?> group = new JBPanel<>();
    group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));

    ButtonGroup buttonGroup = new ButtonGroup();

    for (String env : envs) {
      JRadioButton rb = new JRadioButton(env);
      rb.setAlignmentX(Component.LEFT_ALIGNMENT);
      buttonGroup.add(rb);

      group.add(rb);
      group.add(Box.createVerticalStrut(15));
    }

    group.putClientProperty("buttonGroup", buttonGroup);
    group.putClientProperty("RadioButtonGroup.Type", "envOptions");

    return group;
  }

  public static GridBagConstraints createDefaultGridBagConstraints() {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.anchor = GridBagConstraints.CENTER;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    gbc.weighty = 0.0;
    return gbc;
  }

  public static RoundedLineBorder getRoundedBorder(Color color) {
    return new RoundedLineBorder(color, 10, 1);
  }


  public static JScrollPane createScrollPane(JComponent component, Dimension size) {
    JScrollPane scrollPane = new JBScrollPane(component);
    scrollPane.setMinimumSize(size);
    scrollPane.setPreferredSize(size);
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);
    scrollPane.setBorder(null);
    scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
    return scrollPane;
  }

  private static class SearchFilterListener implements DocumentListener {
    private final SearchTextField search;
    private final JPanel container;
    private final List<? extends Component> items;
    private final JCheckBox selectAll;

    public SearchFilterListener(SearchTextField search, JPanel container, List<? extends Component> items, JCheckBox selectAll) {
      this.search = search;
      this.container = container;
      this.items = items;
      this.selectAll = selectAll;
    }

    private void filter() {
      String searchQuery = search.getText().trim().toLowerCase(Locale.ROOT);
      container.removeAll();

      for (Component c : items) {
        String text = extractTextFromComponent(c).toLowerCase(Locale.ROOT);
        if (text.contains(searchQuery)) {
          container.add(c);
        }
      }

      container.revalidate();
      container.repaint();
    }

    @Override
    public void insertUpdate(DocumentEvent e) { filter(); }
    @Override
    public void removeUpdate(DocumentEvent e) { filter(); }
    @Override
    public void changedUpdate(DocumentEvent e) { filter(); }
  }
}
