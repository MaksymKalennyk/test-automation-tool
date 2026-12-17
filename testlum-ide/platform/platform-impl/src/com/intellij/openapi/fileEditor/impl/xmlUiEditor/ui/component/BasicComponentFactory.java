// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.ui.components.JBRadioButton;
import com.intellij.util.ArrayUtil;

import javax.swing.*;
import java.awt.*;
import java.util.Collection;

public final class BasicComponentFactory {

  public static JLabel label(String text) {
    JLabel l = new JLabel(text);
    l.setOpaque(false);
    return l;
  }
  public static JLabel label(Icon icon) {
    JLabel l = new JLabel(icon);
    l.setOpaque(false);
    return l;
  }

  public static JCheckBox checkBox(String text, boolean selected) {
    JCheckBox cb = new JCheckBox(text, selected);
    cb.setOpaque(false);
    return cb;
  }
  public static JCheckBox checkBox(String text) {
    return checkBox(text, false);
  }

  public static <T> ComboBox<T> comboBox(T[] items) {
    ComboBox<T> cb = new ComboBox<>(items);
    cb.setOpaque(false);
    return cb;
  }
  public static <T> ComboBox<T> comboBox(Collection<T> items) {
    @SuppressWarnings("unchecked")
    T[] arr = items.toArray((T[])ArrayUtil.EMPTY_OBJECT_ARRAY);
    return comboBox(arr);
  }

  public static <T> ComboBox<T> sizedComboBox(T[] items, int widthPx) {
    ComboBox<T> cb = comboBox(items);
    cb.setPreferredSize(new Dimension(widthPx, UIConstant.ATTRIBUTE_FIELD_HEIGHT));
    return cb;
  }

  public static JTextField textField(String value) {
    JTextField tf = new JTextField(value);
    tf.setOpaque(false);
    return tf;
  }
  public static JTextField textField(String value, int widthPx) {
    JTextField tf = textField(value);
    tf.setPreferredSize(new Dimension(widthPx, UIConstant.ATTRIBUTE_FIELD_HEIGHT));
    return tf;
  }

  public static JBRadioButton radioButton(String text) {
    JBRadioButton rb = new JBRadioButton(text);
    rb.setOpaque(false);
    return rb;
  }
  public static JBRadioButton radioButton(String text, boolean selected) {
    JBRadioButton rb = radioButton(text);
    rb.setSelected(selected);
    return rb;
  }

  public static ButtonGroup buttonGroup() {
    return new ButtonGroup();
  }

  public static JButton button(String text) {
    JButton btn = new JButton(text);
    btn.setOpaque(false);
    return btn;
  }

  public static JButton button(Icon icon) {
    JButton btn = new JButton(icon);
    btn.setOpaque(false);
    return btn;
  }

  public static JButton button(String text, Icon icon) {
    JButton btn = new JButton(text, icon);
    btn.setOpaque(false);
    return btn;
  }

  public static JPanel leftFlowPanel() {
    JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
    p.setOpaque(false);
    return p;
  }

  public static JPanel leftFlowPanel(int hgap, int vgap) {
    JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, hgap, vgap));
    p.setOpaque(false);
    return p;
  }

  public static JPanel transparent() {
    JPanel p = new JPanel();
    p.setOpaque(false);
    return p;
  }

  public static JPanel transparent(LayoutManager layout) {
    JPanel p = new JPanel(layout);
    p.setOpaque(false);
    return p;
  }

  public static JPanel centerFlowPanel(int hgap, int vgap) {
    JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, hgap, vgap));
    p.setOpaque(false);
    return p;
  }

  public static JPanel rightFlowPanel(int hgap, int vgap) {
    JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, hgap, vgap));
    p.setOpaque(false);
    return p;
  }
}
