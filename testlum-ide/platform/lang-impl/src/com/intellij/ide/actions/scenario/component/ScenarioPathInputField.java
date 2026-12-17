// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.scenario.component;

import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBTextField;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScenarioPathInputField extends JBTextField {

  private static final String HELPER_TEXT = "Directory path (e.g. login/positive)";
  private boolean showHelper = true;
  private static final Pattern PATH_PATTERN = Pattern.compile("^(/?[a-zA-Z0-9_-]+(/([a-zA-Z0-9_-]+))*)?$");

  public ScenarioPathInputField() {
    setFont(new Font("Arial", Font.PLAIN, 18));
    setForeground(JBColor.GRAY);
    setOpaque(false);
    setBorder(BorderFactory.createEmptyBorder(1, 5, 1, 2));

    addFocusListener(new InputFocusListener());
    getDocument().addDocumentListener(new InputDocumentListener());

    setPreferredSize(new Dimension(500, 40));
    setMaximumSize(new Dimension(500, 40));
    setMinimumSize(new Dimension(500, 40));
  }

  public boolean isValidPath() {
    String input = getText().trim();
    if (input.equals(HELPER_TEXT) || input.isEmpty()) {
      return false;
    }
    Matcher matcher = PATH_PATTERN.matcher(input);
    return matcher.matches();
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    g2.setColor(JBColor.WHITE);
    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

    super.paintComponent(g2);

    if (showHelper && !hasFocus()) {
      g2.setColor(JBColor.GRAY);
      g2.setFont(getFont().deriveFont(Font.ITALIC));
      Insets insets = getInsets();
      g2.drawString(HELPER_TEXT, insets.left, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
    }

    g2.dispose();
  }

  @Override
  protected void paintBorder(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    if (!isValidPath() && !getText().isEmpty() && !getText().equals(HELPER_TEXT)) {
      g2.setColor(JBColor.RED);
    } else {
      g2.setColor(JBColor.BLACK);
    }

    g2.setStroke(new BasicStroke(2));
    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
    g2.dispose();
  }

  private class InputFocusListener extends FocusAdapter {

    @Override
    public void focusGained(FocusEvent e) {
      if (getText().equals(HELPER_TEXT)) {
        setText("");
        setForeground(JBColor.BLACK);
      }
    }

    @Override
    public void focusLost(FocusEvent e) {
      if (getText().isEmpty()) {
        setForeground(JBColor.BLACK);
      }
    }

  }

  private class InputDocumentListener implements DocumentListener {

    @Override
    public void insertUpdate(DocumentEvent e) { updateHelper(); }

    @Override
    public void removeUpdate(DocumentEvent e) { updateHelper(); }

    @Override
    public void changedUpdate(DocumentEvent e) { updateHelper(); }

    private void updateHelper() {
      showHelper = getText().isEmpty() || getText().equals(HELPER_TEXT);
      repaint();
    }

  }

}


