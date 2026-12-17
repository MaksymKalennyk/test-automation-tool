// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractStepGenerator;
import com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents.PanelTitleIconLabel;
import com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents.TriangleIconLabel;
import javax.swing.*;
import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.*;

public class StepGeneratorPanelFactory {

  private static final int PANEL_HEIGHT = 70;
  private static final int PANEL_WIDTH = 300;

  private final AbstractStepGenerator stepGenerator;

  public StepGeneratorPanelFactory(AbstractStepGenerator stepGenerator) {
    this.stepGenerator = stepGenerator;
  }

  public JPanel createStepPanel(String tagName) {
    JPanel stepPanel = createStepPanel();
    SpringLayout stepPanelSpringLayout = (SpringLayout)stepPanel.getLayout();
    JPanel componentMainRectangle = createMainRectanglePanel(stepPanel, stepPanelSpringLayout);
    JPanel stepPanelRightPanel = createRightPanel(stepPanel, stepPanelSpringLayout, componentMainRectangle);
    createTriangleIcon(stepPanel, stepPanelSpringLayout, componentMainRectangle, stepPanelRightPanel);
    createPanelTitle(tagName, stepPanel, stepPanelSpringLayout, componentMainRectangle);
    return stepPanel;
  }

  private static JPanel createStepPanel() {
    JPanel stepPanel = new JPanel();
    stepPanel.setOpaque(false);
    stepPanel.setLayout(new SpringLayout());
    stepPanel.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
    return stepPanel;
  }

  private static JPanel createRightPanel(JPanel stepPanel, SpringLayout stepPanelSpringLayout, JPanel componentMainRectangle) {
    JPanel stepPanelRightPanel = new JPanel();
    stepPanelRightPanel.setLayout(new SpringLayout());
    stepPanelRightPanel.setPreferredSize(new Dimension(35, PANEL_HEIGHT));
    stepPanelRightPanel.setOpaque(false);
    stepPanel.add(stepPanelRightPanel);
    stepPanelSpringLayout.putConstraint(SpringLayout.NORTH, stepPanelRightPanel, 0, SpringLayout.NORTH, componentMainRectangle);
    stepPanelSpringLayout.putConstraint(SpringLayout.SOUTH, stepPanelRightPanel, 0, SpringLayout.SOUTH, componentMainRectangle);
    stepPanelSpringLayout.putConstraint(SpringLayout.EAST, stepPanelRightPanel, 0, SpringLayout.EAST, componentMainRectangle);
    return stepPanelRightPanel;
  }

  private static JPanel createMainRectanglePanel(JPanel stepPanel, SpringLayout stepPanelSpringLayout) {
    JPanel componentMainRectangle = new JPanel();
    componentMainRectangle.setOpaque(false);
    stepPanel.add(componentMainRectangle);
    stepPanelSpringLayout.putConstraint(SpringLayout.NORTH, componentMainRectangle, 10, SpringLayout.NORTH, stepPanel);
    stepPanelSpringLayout.putConstraint(SpringLayout.WEST, componentMainRectangle, 0, SpringLayout.WEST, stepPanel);
    stepPanelSpringLayout.putConstraint(SpringLayout.SOUTH, componentMainRectangle, -8, SpringLayout.SOUTH, stepPanel);
    stepPanelSpringLayout.putConstraint(SpringLayout.EAST, componentMainRectangle, 0, SpringLayout.EAST, stepPanel);
    return componentMainRectangle;
  }

  private void createTriangleIcon(JPanel stepPanel,
                                           SpringLayout stepPanelSpringLayout,
                                           JPanel componentMainRectangle,
                                           JPanel stepPanelRightPanel) {
    JLabel triangleIcon = new TriangleIconLabel(stepGenerator);
    Dimension triangleIconSize = triangleIcon.getPreferredSize();
    stepPanel.add(triangleIcon);
    triangleIcon.setBounds(PANEL_WIDTH - triangleIconSize.width * 2, XML_NODE_HEIGHT / 4 - triangleIconSize.height / 2 + XML_NODE_GAP,
                           triangleIconSize.width, triangleIconSize.height);
    stepPanelSpringLayout.putConstraint(SpringLayout.NORTH, triangleIcon, 0, SpringLayout.NORTH, componentMainRectangle);
    stepPanelSpringLayout.putConstraint(SpringLayout.SOUTH, triangleIcon, 0, SpringLayout.SOUTH, componentMainRectangle);
    stepPanelSpringLayout.putConstraint(SpringLayout.EAST, triangleIcon, 0, SpringLayout.WEST, stepPanelRightPanel);
  }

  private void createPanelTitle(String tagName, JPanel stepPanel, SpringLayout stepPanelSpringLayout, JPanel componentMainRectangle) {
    JLabel stepPanelTitle = new PanelTitleIconLabel(stepGenerator, tagName);
    stepPanelTitle.putClientProperty("WizardPanel_mainPanelComponent", "label");
    stepPanelTitle.setIconTextGap(10);
    Dimension titleSize = stepPanelTitle.getPreferredSize();
    int titleY = XML_NODE_HEIGHT / 4 - titleSize.height / 2 + XML_NODE_GAP;
    stepPanel.add(stepPanelTitle);
    stepPanelTitle.setBounds(XML_NODE_X, titleY, titleSize.width, titleSize.height);
    stepPanelSpringLayout.putConstraint(SpringLayout.NORTH, stepPanelTitle, 0, SpringLayout.NORTH, componentMainRectangle);
    stepPanelSpringLayout.putConstraint(SpringLayout.SOUTH, stepPanelTitle, 0, SpringLayout.SOUTH, componentMainRectangle);
    stepPanelSpringLayout.putConstraint(SpringLayout.WEST, stepPanelTitle, 20, SpringLayout.WEST, componentMainRectangle);
  }
}
