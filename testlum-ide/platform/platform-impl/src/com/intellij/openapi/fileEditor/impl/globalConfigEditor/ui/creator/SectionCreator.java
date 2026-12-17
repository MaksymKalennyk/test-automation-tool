// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.ui.creator;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context.GlobalConfigTag;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.ui.RoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.control.PanelControl;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.shared.ui.ToggleSwitchButton;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.CONTROL_CLIENT_KEY;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.INTEGRATION_PANEL_TYPE_KEY;

public class SectionCreator {

  public static JBPanel<?> createSection(String title, Node sectionNode, JBPanel<?> content, Document dom,
                                         RestoredPanelStateHolder stateHolder, GlobalConfigTag sectionTag) {
    JBPanel<?> section = createSectionPanel();
    content.setAlignmentX(Component.LEFT_ALIGNMENT);

    JSeparator separator = new JSeparator(SwingConstants.HORIZONTAL);
    separator.setForeground(Color.LIGHT_GRAY);
    separator.setVisible(false);

    JBLabel detailsLabel = ButtonCreator.createDetailsLabel(content, separator, stateHolder, sectionTag);

    JPanel sectionHeader = createHeaderPanel(sectionNode, title, dom, detailsLabel, separator);

    section.add(sectionHeader, BorderLayout.CENTER);
    section.add(content, BorderLayout.SOUTH);

    setActionControlForPanel(content, section, separator, detailsLabel, sectionTag);
    return section;
  }

  private static JBPanel<?> createSectionPanel() {
    JBPanel<?> section = new RoundedPanel(GlobalConfigConstants.SECTION_PANELS_COLOR);
    section.setBorder(JBUI.Borders.empty(10, 10, 10 ,20));
    section.setLayout(new BorderLayout(5, 5));
    section.setOpaque(false);
    section.setAlignmentX(Component.LEFT_ALIGNMENT);
    return section;
  }

  private static JPanel createHeaderPanel(Node sectionNode, String title, Document dom, JBLabel detailsButton, JSeparator separator) {
    JBPanel<?> head = UiPanelUtil.createContentWrapper();
    head.setAlignmentX(Component.LEFT_ALIGNMENT);
    head.add(createLeftPanel(sectionNode, title, dom), BorderLayout.WEST);

    head.add(detailsButton, BorderLayout.EAST);

    JPanel headerPanel = new JPanel();
    headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
    headerPanel.setOpaque(false);
    headerPanel.add(head);
    headerPanel.add(separator);
    return headerPanel;
  }

  private static JBPanel<?> createLeftPanel(Node sectionNode, String title, Document dom) {
    JBPanel<?> leftPanel = new JBPanel<>(new FlowLayout(FlowLayout.LEFT, 10, 10));
    leftPanel.setOpaque(false);
    leftPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

    addRunScenariosByTagComponents(sectionNode, leftPanel);
    if (title.equals(TestlumConfigurationUiLabelsBundle.message("global.config.vault"))) {
      addVaultComponents(sectionNode, leftPanel, dom);
    }

    JBLabel sectionTitle = new JBLabel(title);
    sectionTitle.setFont(sectionTitle.getFont().deriveFont(Font.BOLD, 15f));

    leftPanel.add(sectionTitle);
    return leftPanel;
  }

  private static void addRunScenariosByTagComponents(Node node, JBPanel<?> parentPanel) {
    if (node != null &&
      node.getNodeName().equals(TestlumConfigurationTagNamesBundle.message("global.config.run.scenarios.by.tag"))) {
      Node enabledNode = node.getAttributes().getNamedItem(TestlumConfigurationTagNamesBundle.message("config.enabled"));
      boolean toggleOn = Boolean.parseBoolean(enabledNode.getTextContent());
      JToggleButton toggle = new ToggleSwitchButton(toggleOn);
      toggle.addActionListener(e -> {
        toggle.setSelected(!toggle.isSelected());
        enabledNode.setTextContent(String.valueOf(toggle.isSelected()));
      });
      parentPanel.add(toggle);
    }
  }

  private static void addVaultComponents(Node node, JBPanel<?> parentPanel, Document dom) {
      JToggleButton toggle = ButtonCreator.createButtonForVault(node, dom, parentPanel);
      parentPanel.add(toggle);
  }

  private static void setActionControlForPanel(JBPanel<?> expandPanel, JPanel section,  JSeparator separator, JBLabel expandLinkLabel,
                                               GlobalConfigTag sectionTag) {
    PanelControl control = expand ->
      ButtonCreator.togglePanel(expand, expandPanel, separator,  expandLinkLabel);
    section.putClientProperty(CONTROL_CLIENT_KEY, control);
    section.putClientProperty(INTEGRATION_PANEL_TYPE_KEY, sectionTag);
  }
}
