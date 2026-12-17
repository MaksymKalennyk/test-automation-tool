// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils;

import com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.UiSelectable;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractStepGenerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.ExpandUnderneathPanel;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Enumeration;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.CUSTOM_ERROR_KEY;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils.checkComponentByType;

public class SubPanelBuilder {

  private final AbstractStepGenerator stepGenerator;

  public SubPanelBuilder(AbstractStepGenerator stepGenerator) {
    this.stepGenerator = stepGenerator;
  }

  public <E extends Enum<E> & UiSelectable> JPanel buildCollapsedSubPanel(E labelValue, FormData data, JPanel contentWrapper) {
    JPanel collapsedPanel = createWizardStepSubPanel();
    createSubPanelLabel(labelValue, collapsedPanel);
    JPanel deleteButtonPanel = createDeleteButtonPanel(contentWrapper, collapsedPanel, () -> stepGenerator.getRemoveConfigAction().accept(data));
    if (deleteButtonPanel != null) {
      collapsedPanel.add(deleteButtonPanel, BorderLayout.EAST);
    }
    addClickListenerToExpandPanel(data, contentWrapper, collapsedPanel);
    return collapsedPanel;
  }

  public <E extends Enum<E> & UiSelectable> void createSubPanelLabel(E labelValue, JPanel collapsedPanel) {
    JLabel label = new JLabel(labelValue.getUiLabel()) {
      @Override
      protected void paintComponent(Graphics g) {
        setForeground(stepGenerator.isStepCompleted() ? new Color(110, 143, 106) : new Color(255, 255, 255));
        super.paintComponent(g);
      }
    };
    label.setIcon(labelValue.getIcon());
    label.setIconTextGap(8);
    label.setFont(GeneralWizardConstants.ARIAL_PLAIN_MEDIUM_FONT);
    collapsedPanel.add(label, BorderLayout.WEST);
  }

  /**
   * Section that is responsible for creating fields for specific config
   * type selected by user.
   *
   * For example, to create field "region" if user has selected DynamoDB
   */
  public void createTypeSpecificFieldsPanel(FormData data, Consumer<String> typeConsumer, Predicate<String> checkForDataType,
                                            ButtonGroup buttonGroup, GridBagConstraints gbc, ExpandUnderneathPanel panel) {
    GridBagConstraints gbcForSpecificFields = new GridBagConstraints();
    JPanel typeSpecificPanel = createSpecificFieldsPanel(gbcForSpecificFields);
    gbcForSpecificFields.gridy = gbc.gridy;
    Enumeration<AbstractButton> buttons = buttonGroup.getElements();
    while (buttons.hasMoreElements()) {
      JToggleButton button = (JToggleButton)buttons.nextElement();
      ActionListener getSpecificFieldsButtonListener = e -> {
        typeConsumer.accept(button.getText());
        gbc.gridy -= gbcForSpecificFields.gridy;
        stepGenerator.addTypeSpecificFields(gbcForSpecificFields, data, typeSpecificPanel, panel);
        gbc.gridy += gbcForSpecificFields.gridy;
      };
      button.addActionListener(getSpecificFieldsButtonListener);
      if (checkForDataType.test(button.getText())) {
        button.setSelected(true);
        stepGenerator.addTypeSpecificFields(gbcForSpecificFields, data, typeSpecificPanel, panel);
      }
    }
    gbc.gridy += gbcForSpecificFields.gridy;
    panel.add(typeSpecificPanel, gbc);
  }

  public void addClickListenerToExpandPanel(FormData data,
                                            JPanel contentWrapper,
                                            JPanel collapsedPanel) {
    collapsedPanel.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        List<JPanel> contentWrappers = stepGenerator.getContentWrappers();
        boolean anotherExpanded = ContainerUtil.exists(contentWrappers, wrapper -> {
          if (wrapper == contentWrapper || wrapper.getComponentCount() == 0) {
            return false;
          }
          Component content = wrapper.getComponent(0);
          return checkComponentByType(content, ExpandUnderneathPanel.class);
        });
        if (anotherExpanded || stepGenerator.isStepCompleted()) {
          return;
        }
        contentWrapper.removeAll();
        contentWrapper.putClientProperty(CUSTOM_ERROR_KEY, null);
        JPanel expanded = stepGenerator.buildExpandedContent(data);
        contentWrapper.add(expanded, BorderLayout.CENTER);
        stepGenerator.updateComponent(contentWrapper);
        stepGenerator.updateButtonsForWrappers();
      }
    });
  }

  public JPanel createDeleteButtonPanel(JPanel contentWrapper,
                                        JPanel collapsedPanel,
                                        Runnable removeAction) {
    JButton deleteButton = CustomWizardButtonsFactory.createDeleteButton(stepGenerator.getContentWrappers(), collapsedPanel, stepGenerator);
    deleteButton.addActionListener(getRemoveButtonListener(() -> contentWrapper, null, removeAction));
    JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
    rightPanel.setOpaque(false);
    rightPanel.add(deleteButton);
    return rightPanel;
  }

  public ActionListener getRemoveButtonListener(Supplier<? extends Container> contentWrapperSupplier, ExpandUnderneathPanel panel, Runnable removeAction) {
    return e -> {
      int confirm = JOptionPane.showConfirmDialog(
        stepGenerator.getExpandedConfigPanel(),
        WizardUiBundle.message("buttons.remove.question"),
        WizardUiBundle.message("buttons.remove.confirm"),
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE
      );
      if (confirm == JOptionPane.YES_OPTION) {
        Container contentWrapper = contentWrapperSupplier.get();
        removeAction.run();
        if (panel != null) {
          stepGenerator.getValidator().removeValidatorsFromPanelsFields(panel);
        }
        stepGenerator.getExpandedConfigPanel().remove(contentWrapper);
        stepGenerator.getContentWrappers().remove(contentWrapper);
        stepGenerator.updateButtonsForWrappers();
        stepGenerator.updateComponent(stepGenerator.getExpandedConfigPanel());
      }
    };
  }
}
