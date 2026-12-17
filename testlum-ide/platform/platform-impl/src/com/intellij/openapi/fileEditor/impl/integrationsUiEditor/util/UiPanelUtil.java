// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.shared.control.PanelControl;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.CreateFieldContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiToggleCreator;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.ui.ToggleSwitchButton;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import java.util.List;
import java.util.Optional;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiPanelCreator.CONFIG_SUBPANEL_COLOR;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.INTEGRATION_PANEL_VALUE;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.TRUNCATE_ATTR_NAME;

public class UiPanelUtil {

  public static ConfigRoundedPanel createConfigRoundedPanel() {
    ConfigRoundedPanel integrationPanelWrapper = new ConfigRoundedPanel(new BorderLayout(0, 0), 15, 15, CONFIG_SUBPANEL_COLOR);
    integrationPanelWrapper.setBackground(SUBPANEL_BG_COLOR);
    integrationPanelWrapper.putClientProperty(GENERAL_INTEGRATION_PANEL_TYPE_KEY, INTEGRATION_PANEL_VALUE);
    setHighlightBorder(new RoundedLineBorder(Color.GRAY, 1, 15), integrationPanelWrapper);
    return integrationPanelWrapper;
  }

  public static JBPanel<?> createListPanelWithBottomPadding() {
    JBPanel<?> panel = new JBPanel<>();
    panel.setOpaque(false);
    panel.setBorder(JBUI.Borders.empty(15, 5));
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    return panel;
  }

  public static JBPanel<?> createRow(Component... components) {
    JBPanel<?> rowWrapper = new JBPanel<>(new BorderLayout());
    rowWrapper.setOpaque(false);

    JBPanel<?> row = new JBPanel<>(new GridBagLayout());
    row.setOpaque(false);
    for (Component component : components) {
      if (component == null) {
        continue;
      }
      row.add(component);
      row.add(Box.createHorizontalStrut(15));
    }

    rowWrapper.add(row, BorderLayout.WEST);

    return rowWrapper;
  }

  public static void toggleGeneralPanel(JComponent generalIntegrationPanel, boolean expand) {
    JComponent controlPanel = UIUtils.findComponentPropertyRecursively(generalIntegrationPanel, CONTROL_CLIENT_KEY);
    if (controlPanel != null) {
      Object controlProp = controlPanel.getClientProperty(CONTROL_CLIENT_KEY);
      if (controlProp instanceof PanelControl control) {
        control.togglePanel(expand);
      }
    }
  }

  public static void highlightAddedPanel(JBPanel<?> generalIntegrationPanel, JBPanel<?> newIntegrationPanel) {
    SwingUtilities.invokeLater(() -> {
      Container scrollPane = SwingUtilities.getAncestorOfClass(JBScrollPane.class, generalIntegrationPanel);
      if (scrollPane != null) {
        scrollPane.revalidate();
        scrollPane.repaint();
        newIntegrationPanel.scrollRectToVisible(newIntegrationPanel.getBounds());
        flashBorder(INFO_BORDER, newIntegrationPanel, scrollPane, true);
      }
    });
  }

  public static void flashBorder(Border coloredBorder, JComponent component, Component mainScrollPane, boolean temporarily) {
    Border originalBorder = component.getBorder();
    setHighlightBorder(coloredBorder, component);
    if (temporarily) {
      setResetBorderTimer(component, mainScrollPane, originalBorder);
    }
  }

  private static void setResetBorderTimer(JComponent component, Component mainScrollPane, Border originalBorder) {
    Timer timer = new Timer(1500, e -> {
      component.setBorder(originalBorder);
      mainScrollPane.revalidate();
      mainScrollPane.repaint();
    });
    timer.setRepeats(false);
    timer.start();
  }

  private static void setHighlightBorder(Border coloredBorder, JComponent component) {
    CompoundBorder highlightBorder = new CompoundBorder(
      JBUI.Borders.emptyBottom(15),
      coloredBorder
    );
    component.setBorder(highlightBorder);
  }

  public static JBPanel<?> createPanelWithTruncateToggle(JBPanel<?> integrationPanel, Node configNode, IntegrationsPreviewFileEditor editor) {
    JBPanel<?> additionIntegrationRow = new JBPanel<>(new BorderLayout(5, 0));
    additionIntegrationRow.setOpaque(false);
    JBPanel<?> newRow = new JBPanel<>(new GridBagLayout());
    newRow.setOpaque(false);
    addTruncateToggle(newRow, configNode, editor);
    additionIntegrationRow.add(newRow, BorderLayout.WEST);
    integrationPanel.add(additionIntegrationRow);
    return additionIntegrationRow;
  }

  public static void addTruncateToggle(JBPanel<?> panel, Node configNode, IntegrationsPreviewFileEditor editor) {
    boolean isTruncateEnabled = IntegrationsXmlUtil.fetchBooleanOrDefault(configNode, TRUNCATE_ATTR_NAME, false, true);
    ToggleSwitchButton truncateCheckbox = new ToggleSwitchButton(isTruncateEnabled);
    CreateFieldContext context = new CreateFieldContext(configNode, null, TRUNCATE_ATTR_NAME, true);
    UiToggleCreator.addListenerOnToggleButton(context, truncateCheckbox, editor);
    JBLabel truncateCheckboxLabel = new JBLabel(TRUNCATE_LABEL);
    panel.add(createRow(truncateCheckbox, truncateCheckboxLabel));
    panel.add(Box.createVerticalStrut(15));
  }

  public static JBPanel<?> createEmptyRowPanel() {
    JBPanel<?> expandedIntegrationPanel = new JBPanel<>();
    expandedIntegrationPanel.setOpaque(false);
    expandedIntegrationPanel.setLayout(new BoxLayout(expandedIntegrationPanel, BoxLayout.Y_AXIS));
    return expandedIntegrationPanel;
  }

  public static List<JComponent> findGeneralIntegrationPanelByProperty(JComponent component) {
    return UIUtils.findComponentsWithProperty(component, GENERAL_INTEGRATION_PANEL_TYPE_KEY, INTEGRATION_PANEL_VALUE);
  }

  public static Optional<JComponent> findIntegrationPanel(JBPanel<?> integrationsListPanel, UiTagSelectable tag) {
    return Optional.ofNullable(UIUtils.findComponentWithClientProperty(integrationsListPanel, INTEGRATION_PANEL_TYPE_KEY, tag));
  }

  public static Optional<JComponent> findIntegrationsListPanel(JBPanel<?> generalIntegrationPanel) {
    return Optional.ofNullable(
      UIUtils.findComponentWithClientProperty(generalIntegrationPanel, GENERAL_INTEGRATION_PANEL_TYPE_KEY, INTEGRATION_LIST_PANEL_VALUE));
  }

  public static void composeWrapperPanel(JPanel wrapperPanel, JComponent northComponent, JComponent centerComponent) {
    wrapperPanel.add(northComponent, BorderLayout.NORTH);
    wrapperPanel.add(centerComponent, BorderLayout.CENTER);
  }

  public static JPanel createWrapperPanel(JComponent northComponent, JComponent centerComponent) {
    JPanel wrapperPanel = com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil.createContentWrapper(5, 5);
    composeWrapperPanel(wrapperPanel, northComponent, centerComponent);
    return wrapperPanel;
  }

  public static JPanel createLeftAlignmentPanel() {
    JPanel testlumAccountPanelButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    testlumAccountPanelButtons.setOpaque(false);
    testlumAccountPanelButtons.setAlignmentX(Component.LEFT_ALIGNMENT);
    return testlumAccountPanelButtons;
  }
}
