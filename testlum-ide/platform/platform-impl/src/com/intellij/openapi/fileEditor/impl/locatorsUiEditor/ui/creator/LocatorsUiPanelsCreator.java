// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator;

import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.renderer.builder.EntityPanelBuilder;
import com.intellij.openapi.fileEditor.impl.shared.builder.PanelBuilder;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigurationsListPanel;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.*;
import static com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldCreator.addConfigField;
import static com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldCreator.addConfigTextArea;
import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.*;

public class LocatorsUiPanelsCreator {

  public static ConfigurationsListPanel initLocatorsContainerPanel() {
    ConfigurationsListPanel panel = new ConfigurationsListPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setOpaque(false);
    panel.putClientProperty(LOCATORS_PANEL_KEY, LOCATORS_PANEL_VALUE);
    return panel;
  }

  public static ConfigRoundedPanel createConfiguredLocatorPanel(Node locatorNode) {
    ConfigRoundedPanel locatorPanel = EntityPanelBuilder.createRoundedLocatorSubpanel();
    locatorPanel.putClientProperty(LOCATORS_PANEL_KEY, SPECIFIC_LOCATOR_PANEL_VALUE);
    locatorPanel.putClientProperty(LOCATORS_PANEL_NODE_KEY, locatorNode);
    return locatorPanel;
  }

  public static JBPanel<?> createDetailsPanel(Node detailsNode, TextFieldValidator validator) {
    JBPanel<?> generalInfoPanel = new JBPanel<>();
    generalInfoPanel.setLayout(new BoxLayout(generalInfoPanel, BoxLayout.Y_AXIS));
    generalInfoPanel.setBackground(CONFIG_SUBPANEL_COLOR);
    generalInfoPanel.add(Box.createVerticalStrut(5));
    generalInfoPanel.setBorder(new RoundedLineBorder(Color.GRAY, 1, 15));
    if (detailsNode == null) {
      return generalInfoPanel;

    }
    addConfigField(generalInfoPanel, detailsNode,
                   TestlumConfigurationUiLabelsBundle.message("locators.details.name"),
                   TestlumConfigurationTagNamesBundle.message("locators.details.name"),
                   validator,
                   ValidationRule.NOT_EMPTY);
    addConfigField(generalInfoPanel, detailsNode,
                   TestlumConfigurationUiLabelsBundle.message("locators.details.url"),
                   TestlumConfigurationTagNamesBundle.message("locators.details.url"),
                   validator,
                   ValidationRule.NOT_EMPTY, ValidationRule.SOFT_URL_WITH_ANY_SYMBOLS);
    addConfigTextArea(generalInfoPanel, detailsNode,
                      TestlumConfigurationUiLabelsBundle.message("locators.details.description"),
                      TestlumConfigurationTagNamesBundle.message("locators.details.description"),
                      X2_DEFAULT_FIELD_WIDTH,
                      CONFIG_TEXT_AREA_HEIGHT,
                      validator,
                      ValidationRule.NOT_EMPTY, ValidationRule.MIN_TEN_SYMBOLS);
    generalInfoPanel.add(Box.createVerticalStrut(20));
    return generalInfoPanel;
  }

  public static JBPanel<?> createOptionalPanel(Consumer<JBPanel<?>> optionalPanelConsumer) {
    JBPanel<?> optionalPanel = new PanelBuilder().createYAxisPanel().buildPanel();
    optionalPanel.setLayout(new BoxLayout(optionalPanel, BoxLayout.Y_AXIS));
    optionalPanel.setBackground(CONFIG_SUBPANEL_COLOR);
    optionalPanel.add(Box.createVerticalStrut(1));
    optionalPanel.setBorder(new RoundedLineBorder(Color.GRAY, 1, 15));
    createIncludeLabel(optionalPanel);
    optionalPanel.add(Box.createVerticalStrut(20));
    JBPanel<?> rowsPanel = new PanelBuilder()
      .createYAxisPanel()
      .withOpaque(false)
      .withLeftAlignment()
      .buildPanel();
    optionalPanelConsumer.accept(rowsPanel);
    optionalPanel.add(rowsPanel);
    return optionalPanel;
  }

  private static void createIncludeLabel(JBPanel<?> optionalPanel) {
    JLabel label = new JLabel(INCLUDE_SUBPANEL_TEMPLATE);
    label.setFont(UIUtil.getLabelFont().deriveFont(Font.BOLD, 18f));
    Box labelBox = Box.createHorizontalBox();
    labelBox.add(label);
    labelBox.add(Box.createHorizontalGlue());
    labelBox.setAlignmentX(Component.LEFT_ALIGNMENT);
    optionalPanel.add(Box.createVerticalStrut(10));
    optionalPanel.add(labelBox);
  }

  public static JBPanel<?> createLocatorsMainPanel() {
    return new PanelBuilder()
      .createYAxisPanel()
      .withOpaque(false)
      .withVisibility(false)
      .withLeftAlignment()
      .withVerticalPadding(10)
      .buildPanel();
  }

  public static JBPanel<?> createLocatorsControlsPanel() {
    return new PanelBuilder()
      .createXAxisPanel()
      .withOpaque(false)
      .withBorder(JBUI.Borders.emptyRight(5))
      .withCenterAlignment()
      .buildPanel();
  }
}
