// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.UiSelectable;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractStepGenerator;
import com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents.ButtonsGroupWrapLayout;
import com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents.RoundedButtonBorder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.ExpandUnderneathPanel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.WizardStepPanel;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.*;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.addRow;

public class CustomWizardButtonsFactory {

  public static JButton createConfigDoneButton() {
    return createConfigButton(DONE_BASE_COLOR, DONE_HOVER_COLOR, WizardUiBundle.message("buttons.done.label"), WizardUiBundle.message("buttons.done.tip"));
  }

  public static JButton createConfigChangeButton(Color background) {
    return createConfigButton(background, DONE_HOVER_COLOR, WizardUiBundle.message("buttons.change.label"), WizardUiBundle.message("buttons.change.tip"));
  }

  public static JButton createSaveButton(String label, String tip) {
    return createConfigButton(SAVE_BASE_COLOR, SAVE_HOVER_COLOR, label, tip);
  }

  public static JButton createRemoveButton(Color background, String label, String tip) {
    return createConfigButton(background, DONE_HOVER_COLOR, label, tip);
  }

  public static JButton createAddButton(ActionListener actionListener, String label, String tip) {
    JButton addButton = new JButton(label);
    addButton.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
    addButton.setHorizontalTextPosition(SwingConstants.LEFT);
    addButton.setIconTextGap(10);
    addButton.setIcon(AllIcons.Testlum.Icons.Plus_icon_white);
    addButton.setToolTipText(tip);
    addButton.setFont(GeneralWizardConstants.INTEL_PLAIN_MEDIUM_FONT);
    addButton.setForeground(Color.WHITE);
    addButton.setBackground(new Color(70, 73, 74));
    addButton.setFocusPainted(false);
    addButton.setContentAreaFilled(false);
    addButton.setBorderPainted(false);
    addButton.setOpaque(false);
    addButton.addActionListener(actionListener);
    return addButton;
  }

  public static JToggleButton createConfigTypeButton(String type, Icon icon) {
    JToggleButton button = new JToggleButton(type, icon);

    button.setFont(GeneralWizardConstants.ARIAL_PLAIN_LARGE_FONT);
    button.setPreferredSize(null);
    button.setForeground(new Color(240, 240, 240));
    button.setBackground(new Color(50, 53, 57));
    button.setFocusable(false);
    button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
    button.setHorizontalAlignment(SwingConstants.LEFT);
    button.setHorizontalTextPosition(SwingConstants.RIGHT);
    button.setIconTextGap(15);
    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

    button.setBorder(new RoundedButtonBorder(12, new Color(80, 80, 80), 2));
    button.setContentAreaFilled(false);
    button.setOpaque(true);

    button.addChangeListener(e -> {
      if (button.isSelected()) {
        button.setBackground(new Color(70, 75, 85));
        button.setBorder(new RoundedButtonBorder(12, new Color(120, 160, 255), 2));
      } else {
        button.setBackground(new Color(50, 53, 57));
        button.setBorder(new RoundedButtonBorder(12, new Color(80, 80, 80), 2));
      }
    });
    return button;
  }

  public static JButton createConfigButton(Color baseColor, Color hoverColor, String label, String toolTipText) {
    final int fadeSteps = 15;
    final int fadeDelay = 15;

    final float[] current = baseColor.getRGBComponents(null);
    final float[] target = new float[4];
    final float[] step = new float[4];

    JButton doneButton = new JButton(label) {
      private Color currentColor = baseColor;
      private Timer fadeTimer;

      @Override
      protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(currentColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(getText(), x, y);

        g2.dispose();
      }

      @Override
      protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(DONE_HOVER_COLOR);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.dispose();
      }

      private void animateTo(Color newColor) {
        float[] newRGB = newColor.getRGBComponents(null);
        for (int i = 0; i < 4; i++) {
          target[i] = newRGB[i];
          step[i] = (target[i] - current[i]) / fadeSteps;
        }
        if (fadeTimer != null && fadeTimer.isRunning()){
          fadeTimer.stop();
        }
        fadeTimer = new Timer(fadeDelay, new ActionListener() {
          int ticks = 0;
          @Override
          public void actionPerformed(ActionEvent e) {
            if (ticks++ >= fadeSteps) {
              ((Timer) e.getSource()).stop();
              System.arraycopy(target, 0, current, 0, 4);
              currentColor = new Color(target[0], target[1], target[2], target[3]);
              repaint();
              return;
            }
            for (int i = 0; i < 4; i++) {
              current[i] += step[i];
            }
            currentColor = new Color(current[0], current[1], current[2], current[3]);
            repaint();
          }
        });
        fadeTimer.start();
      }

      {
        currentColor = baseColor;
        addMouseListener(new MouseAdapter() {
          @Override
          public void mouseEntered(MouseEvent e) {
            animateTo(hoverColor);
          }

          @Override
          public void mouseExited(MouseEvent e) {
            animateTo(baseColor);
          }
        });
      }
    };

    doneButton.setFont(INTEL_PLAIN_MEDIUM_FONT);
    doneButton.setContentAreaFilled(false);
    doneButton.setFocusPainted(false);
    doneButton.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
    doneButton.setCursor(HAND_CURSOR);
    doneButton.setToolTipText(toolTipText);
    doneButton.setUI(new BasicButtonUI());

    return doneButton;
  }

  public static JButton createDeleteButton(java.util.List<JPanel> contentWrappers, JPanel collapsedPanel, AbstractStepGenerator stepGenerator) {
    return createDeleteButton(contentWrappers, collapsedPanel, stepGenerator, null);
  }

  public static JButton createDeleteButton(java.util.List<JPanel> contentWrappers,
                                           JPanel collapsedPanel,
                                           AbstractStepGenerator stepGenerator,
                                           String customTip) {
    JButton deleteButton = new JButton("-");
    if (collapsedPanel instanceof WizardStepPanel wizardStepPanel) {
      wizardStepPanel.setDeleteButton(deleteButton);
    }
    String tip = customTip != null ? customTip : WizardUiBundle.message("buttons.delete.tip");
    deleteButton.setToolTipText(tip);
    deleteButton.setFont(GeneralWizardConstants.ARIAL_BOLD_LARGE_FONT);
    deleteButton.setForeground(new Color(220, 80, 80));
    deleteButton.setBackground(new Color(70, 73, 74));
    deleteButton.setFocusPainted(false);
    deleteButton.setContentAreaFilled(false);
    deleteButton.setBorderPainted(false);
    deleteButton.setOpaque(false);
    deleteButton.setPreferredSize(new Dimension(28, 28));

    deleteButton.setUI(new BasicButtonUI() {
      @Override
      public void paint(Graphics g, JComponent c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        ButtonModel model = ((AbstractButton) c).getModel();

        if (stepGenerator.isStepCompleted()) {
          c.setEnabled(false);
        }

        boolean onlyOneLeft = contentWrappers.size() <= 1 || stepGenerator.isStepCompleted();
        deleteButton.setEnabled(!onlyOneLeft);
        deleteButton.setVisible(deleteButton.isEnabled());
        boolean enabled = c.isEnabled();
        Color bg = enabled
                   ? (model.isRollover() ? new Color(150, 60, 60) : new Color(70, 73, 74))
                   : new Color(63, 63, 63);

        Color fg = enabled ? new Color(220, 80, 80) : new Color(170, 170, 170);

        g2.setColor(bg);
        g2.fillOval(0, 0, c.getWidth(), c.getHeight());

        g2.setColor(fg);
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(1, 1, c.getWidth() - 3, c.getHeight() - 3);

        g2.setFont(c.getFont());
        FontMetrics fm = g2.getFontMetrics();
        String text = "-";
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getAscent();
        g2.setColor(fg);
        g2.drawString(text, (c.getWidth() - textWidth) / 2, (c.getHeight() + textHeight) / 2 - 2);

        g2.dispose();
      }
    });
    return deleteButton;
  }

  public static <E extends Enum<E> & UiSelectable> ButtonGroup createTypeButtonsGroup(Class<E> enumClass, GridBagConstraints gbc, ExpandUnderneathPanel panel) {
    JPanel selectorPanel = new JPanel(new ButtonsGroupWrapLayout(FlowLayout.LEFT, 12, 12));
    selectorPanel.setOpaque(false);
    ButtonGroup group = new ButtonGroup();
    for (E type : enumClass.getEnumConstants()) {
      JToggleButton button = CustomWizardButtonsFactory.createConfigTypeButton(type.getUiLabel(), type.getIcon());
      group.add(button);
      selectorPanel.add(button);
    }
    addRow(gbc);
    panel.add(selectorPanel, gbc, 1);
    return group;
  }
}
