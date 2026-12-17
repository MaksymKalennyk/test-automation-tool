// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.testingEndpoints;

import com.intellij.icons.AllIcons;
import com.intellij.ide.authentication.userIdentifier.ClientUUIDManager;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBFont;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class TestingEndpointPanelCreator {

  private final TestingEndpointsFunctionsHolder testingFunctionsHolder;

  public TestingEndpointPanelCreator() {
    testingFunctionsHolder = new TestingEndpointsFunctionsHolder();
  }

  public JBScrollPane createMainScrollPane() {
    JPanel mainPanel = new JPanel();
    mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
    mainPanel.setBorder(JBUI.Borders.empty(10));

    JBPanel<?> labelWrapperPanel = createFunctionLabel();
    mainPanel.add(labelWrapperPanel);

    addFunctionPanels(mainPanel);
    mainPanel.add(Box.createVerticalGlue());

    JBScrollPane scrollPane = new JBScrollPane(mainPanel);
    scrollPane.setBorder(JBUI.Borders.empty());

    return scrollPane;
  }

  private JBPanel<?> createFunctionLabel() {
    JBLabel clientUuidLabel = new JBLabel("Client UUID: " + ClientUUIDManager.getClientUuid());
    clientUuidLabel.setFont(JBFont.h4());
    JBPanel<?> labelWrapperPanel = new JBPanel<>();
    labelWrapperPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
    labelWrapperPanel.add(clientUuidLabel);
    return labelWrapperPanel;
  }

  private void addFunctionPanels(JPanel mainPanel) {
    addNewFunctionPanel(mainPanel, TestingEndpointsFunctionsHolder.TestingFunction.REMOVE_TRIAL);
    addNewFunctionPanel(mainPanel, TestingEndpointsFunctionsHolder.TestingFunction.UPDATE_TRIAL);
  }

  private void addNewFunctionPanel(JPanel mainPanel, TestingEndpointsFunctionsHolder.TestingFunction testingFunction) {
    testingFunctionsHolder.getFunctionPanelCreator(testingFunction).ifPresent(creator -> {
      JPanel accordion = createAccordion(testingFunction.getLabel(), creator.createMainPanel());
      mainPanel.add(accordion);
      mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
    });
  }

  private JPanel createAccordion(String title, JPanel contentPanel) {
    JPanel accordionPanel = new JPanel(new BorderLayout());
    accordionPanel.setBorder(new CompoundBorder(
      JBUI.Borders.empty(10),
      new RoundedLineBorder(JBUI.CurrentTheme.CustomFrameDecorations.separatorForeground(), 1, 15))
    );
    contentPanel.setVisible(false);
    JPanel headerPanel = createHeaderPanel(title, contentPanel, accordionPanel);
    UiPanelUtil.composeWrapperPanel(accordionPanel, headerPanel, contentPanel);
    accordionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, accordionPanel.getPreferredSize().height));
    return accordionPanel;
  }

  private JPanel createHeaderPanel(String title, JPanel contentPanel, JPanel accordionPanel) {
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(JBUI.CurrentTheme.CustomFrameDecorations.mainToolbarBackground(true));
    headerPanel.setBorder(JBUI.Borders.empty(5, 10));
    headerPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    JBLabel titleLabel = createTitleLabel(title, headerPanel);
    headerPanel.addMouseListener(setExpandMouseListener(contentPanel, accordionPanel, titleLabel));
    return headerPanel;
  }

  private JBLabel createTitleLabel(String title, JPanel headerPanel) {
    JBLabel titleLabel = new JBLabel(title);
    titleLabel.setIcon(AllIcons.Toolbar.Collapse);
    titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD));
    headerPanel.add(titleLabel, BorderLayout.WEST);
    return titleLabel;
  }

  private MouseAdapter setExpandMouseListener(final JPanel contentPanel, final JPanel accordionPanel, final JBLabel titleLabel) {
    return new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        boolean isVisible = contentPanel.isVisible();
        contentPanel.setVisible(!isVisible);
        titleLabel.setIcon(isVisible ? AllIcons.Toolbar.Collapse : AllIcons.Toolbar.Expand);

        accordionPanel.revalidate();
        accordionPanel.repaint();
      }
    };
  }
}
