// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.renderer.builder;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.XmlNodePathBuilder;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.LocatorsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.LocatorChangeService;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.entity.LocatorType;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator.LocatorsUiButtonsCreator;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsUiUtils;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.ui.*;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.ValidatorUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.*;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.*;
import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator.LocatorsUiPanelsCreator.createLocatorsControlsPanel;
import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.CONFIG_SUBPANEL_COLOR;
import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.FIELD_HEIGHT;
import static com.intellij.openapi.fileEditor.impl.shared.popups.info.InfoPopupUtil.CONFIG_FIELD_CHANGED_KEY;
import static com.intellij.openapi.fileEditor.impl.shared.util.UiUtil.createFixedSizeWrapper;

public class EntityPanelBuilder {

  public static JLabel createShowLocatorsIcon(Supplier<? extends JPanel> showAllPanelSupplier, Runnable anotherMouseClickCallable) {
    JLabel showLocatorsIcon = new JLabel();
    showLocatorsIcon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    showLocatorsIcon.setToolTipText("View scenarios");
    showLocatorsIcon.setOpaque(false);
    showLocatorsIcon.setFocusable(true);
    showLocatorsIcon.setAlignmentY(Component.CENTER_ALIGNMENT);
    showLocatorsIcon.setIcon(AllIcons.Testlum.Icons.Show_all);
    showLocatorsIcon.addMouseListener(getShowLocatorMouseListener(showAllPanelSupplier, anotherMouseClickCallable));
    return showLocatorsIcon;
  }

  private static MouseAdapter getShowLocatorMouseListener(Supplier<? extends JPanel> showAllPanelSupplier,
                                                                   Runnable anotherMouseClickCallable) {
    return new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        anotherMouseClickCallable.run();
        SwingUtilities.invokeLater(() -> {
          new CustomEditorDialog(
            ActiveProjectHolder.getActiveProject(),
            "OK",
            null,
            "Scenarios where locator is used",
            showAllPanelSupplier.get()
          ).showAndGet();
        });
      }
    };
  }

  public static JPanel createAllLocatorUsagesPanel(String selectedLocatorId, Set<String> scenarioList) {
    JPanel mainPanel = new JPanel(new GridBagLayout());
    mainPanel.setBorder(JBUI.Borders.empty(10, 20));
    GridBagConstraints gbc = new GridBagConstraints();
    addChangeLocatorTitle(gbc, mainPanel);
    addLocatorField(selectedLocatorId, gbc, mainPanel);
    addListWithChangeFields(scenarioList, gbc, mainPanel);
    return mainPanel;
  }

  private static void addListWithChangeFields(Set<String> scenarioList, GridBagConstraints gbc, JPanel mainPanel) {
    JBList<String> list = new FoundScenariosList(new ArrayList<>(scenarioList));
    JBScrollPane scrollPane = new JBScrollPane(list);
    scrollPane.setPreferredSize(new Dimension(400, 200));
    gbc.gridy = 2;
    gbc.weighty = 1.0;
    gbc.fill = GridBagConstraints.BOTH;
    gbc.insets = JBUI.emptyInsets();
    mainPanel.add(scrollPane, gbc);
  }

  private static void addLocatorField(String selectedLocatorId, GridBagConstraints gbc, JPanel mainPanel) {
    JBLabel locatorLabel = new JBLabel(selectedLocatorId == null ? "Locator ID" : selectedLocatorId);
    locatorLabel.setOpaque(false);
    locatorLabel.setBorder(JBUI.Borders.compound(
      new RoundedLineBorder(Color.GRAY, 1, 15),
      JBUI.Borders.emptyLeft(12)
    ));
    locatorLabel.setForeground(JBColor.namedColor("Label.foreground", JBColor.WHITE));
    gbc.gridy = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    gbc.insets = JBUI.insetsBottom(10);
    mainPanel.add(createFixedSizeWrapper(locatorLabel, 50), gbc);
  }

  private static void addChangeLocatorTitle(GridBagConstraints gbc, JPanel mainPanel) {
    JBLabel titleLabel = new JBLabel(CHANGE_LOCATOR_TITLE);
    titleLabel.setFont(JBUI.Fonts.label(18).asBold());
    titleLabel.setForeground(UIUtil.getLabelForeground());
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 1;
    gbc.insets = JBUI.insetsBottom(15);
    gbc.anchor = GridBagConstraints.CENTER;
    mainPanel.add(titleLabel, gbc);
  }

  public static int checkFoxBoxFiller(int currentIndex, JPanel parentPanel) {
    if (currentIndex > 0 && parentPanel.getComponent(currentIndex - 1) instanceof Box.Filler) {
      parentPanel.remove(currentIndex - 1);
      currentIndex--;
    }
    return currentIndex;
  }

  public static JBPanel<?> createLocatorTypeButtonsPanel() {
    JBPanel<?> buttonsPanel = new JBPanel<>();
    buttonsPanel.setBorder(JBUI.Borders.empty(7, 0, 0, 0));
    buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.X_AXIS));
    buttonsPanel.setOpaque(false);
    buttonsPanel.setMaximumSize(new Dimension(buttonsPanel.getPreferredSize().width, FIELD_HEIGHT));
    return buttonsPanel;
  }

  public static JTextComponent createValueField(Node node, TextFieldValidator validator, LocatorsPreviewFileEditor editor) {
    JTextComponent field = new ConfigFieldBuilder()
      .createField(TestlumConfigurationUiLabelsBundle.message("locators.locators.value"), node.getTextContent())
      .withValidation(validator, ValidationRule.NOT_EMPTY)
      .build();
    UiUtil.addDocumentListenerWithLiveNodeResolving(field, () -> {
      Node liveNode = XmlNodePathBuilder.resolveLiveNode(editor.getDomDocument(), node);
      if (liveNode == null) {
        return node;
      }
      return liveNode;
    });
    return field;
  }

  public static JBPanel<?> buildLocatorDetailsPanelWithButtons(JLabel minusButton, JLabel plusButton) {
    JBPanel<?> buttonsPanel = createLocatorTypeButtonsPanel();
    buttonsPanel.add(minusButton);
    buttonsPanel.add(Box.createHorizontalStrut(10));
    buttonsPanel.add(plusButton);
    return buttonsPanel;
  }

  public static void attachTypeDropdownListener(JComboBox<String> typeDropdown,
                                                LocatorsUiButtonsCreator.ClickContextHolder clickContextHolder,
                                                ObjIntConsumer<LocatorsUiButtonsCreator.ClickContextHolder> createNewRowMethod,
                                                LocatorsPreviewFileEditor editor) {
    typeDropdown.addItemListener(e -> {
      if (e.getStateChange() == ItemEvent.SELECTED) {
        String selectedItem = (String)e.getItem();
        LocatorType selectedType = LocatorType.findByUiLabel(selectedItem);
        Node locatorTypeNode =  clickContextHolder.getLocatorTypeNode();
        Node liveLocatorTypeNode = XmlNodePathBuilder.resolveLiveNode(editor.getDomDocument(), locatorTypeNode);
        if (liveLocatorTypeNode == null) {
          return;
        }
        if (!selectedType.getTagName().equals(liveLocatorTypeNode.getNodeName())) {
          LocatorChangeService.switchLocatorType(selectedType, liveLocatorTypeNode, clickContextHolder, createNewRowMethod);
        }
      }
    });
  }

  public static JComboBox<String> createLocatorTypeDropdown(Node locatorTypeNode, JBPanel<?> fieldRow) {
    String[] getTypeOptions = EnumSet.allOf(LocatorType.class).stream()
      .map(l -> l.getUiLabel())
      .toArray(String[]::new);
    JComboBox<String> typeDropdown = new ConfigComboBox(getTypeOptions);
    typeDropdown.setSelectedItem(LocatorType.findByTagName(locatorTypeNode.getNodeName()).getUiLabel());
    JComponent dropdownContainer = createFixedSizeWrapper(typeDropdown, 150, 45);
    dropdownContainer.setBorder(JBUI.Borders.emptyTop(8));
    fieldRow.add(dropdownContainer);
    return typeDropdown;
  }

  public static JBPanel<?> composeLocatorControlsPanel(JLabel showLocatorsIcon,
                                                       ActionLink currentToggleLink,
                                                       JBLabel currentRemoveLink) {
    JBPanel<?> locatorControlsPanel = createLocatorsControlsPanel();
    locatorControlsPanel.add(Box.createHorizontalStrut(15));
    locatorControlsPanel.add(showLocatorsIcon);
    locatorControlsPanel.add(Box.createHorizontalStrut(20));
    locatorControlsPanel.add(currentToggleLink);
    locatorControlsPanel.add(Box.createHorizontalStrut(15));
    locatorControlsPanel.add(currentRemoveLink);
    return locatorControlsPanel;
  }

  public static void attachCustomValidationForLocatorId(final JTextComponent field, final ConfigurationsListPanel locatorsContainerPanel,
                                                        final TextFieldValidator validator) {
    Predicate<String> supplier = text -> {
      if (StringUtil.isEmptyOrSpaces(text)) {
        return false;
      }
      if (!ValidationRule.LOCATOR.getValidationFunction().apply(text)) {
        return false;
      }
      return !duplicateOfLocatorPresent(text, field, locatorsContainerPanel);
    };
    validator.addCustomValidation(supplier, UNIQUE_FIELD_NAME_ERROR, field);
    setListenerForOutlineReset(field);
  }

  private static boolean duplicateOfLocatorPresent(String text, JTextComponent currentField, ConfigurationsListPanel locatorsContainerPanel) {
    for (JTextComponent otherLocatorField : LocatorsUiUtils.findLocatorFieldsOfPanel(locatorsContainerPanel)) {
      if (otherLocatorField == currentField) {
        continue;
      }
      if (text.equals(otherLocatorField.getText())) {
        return true;
      }
    }
    return false;
  }

  private static void setListenerForOutlineReset(JTextComponent field) {
    field.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(@NotNull DocumentEvent e) {
        ValidatorUtil.revalidateComponent(field);
        if (field.getClientProperty("JComponent.outline") != null) {
          field.putClientProperty(CONFIG_FIELD_CHANGED_KEY, null);
          field.putClientProperty("JComponent.outline", null);
        }
      }
    });
  }

  public static JBPanel<?> createExtendableLocatorTypeField(Node locatorTypeNode, TextFieldValidator validator, LocatorsPreviewFileEditor editor) {
    JTextComponent valueField = createValueField(locatorTypeNode, validator, editor);
    return UiUtil.createExtendableWrapper(valueField, 45, CONFIG_SUBPANEL_COLOR);
  }

  public static ConfigRoundedPanel createRoundedLocatorSubpanel() {
    int bottomOffset = 10;
    ConfigRoundedPanel locatorPanel = new ConfigRoundedPanel(bottomOffset, 15, CONFIG_SUBPANEL_COLOR);
    locatorPanel.setLayout(new BoxLayout(locatorPanel, BoxLayout.Y_AXIS));
    locatorPanel.setOpaque(false);
    locatorPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    locatorPanel.setBorder(JBUI.Borders.empty(10, 10, 10 + bottomOffset, 10));
    return locatorPanel;
  }

  public static int addStrutForNewRow(JPanel parentPanel, int index) {
    if (index > 0) {
      parentPanel.add(Box.createVerticalStrut(15), index);
      index++;
    }
    return index;
  }
}
