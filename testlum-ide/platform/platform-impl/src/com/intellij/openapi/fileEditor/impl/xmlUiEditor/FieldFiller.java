// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledSpinner;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public class FieldFiller {

  private static final Map<Class<? extends JComponent>, BiConsumer<JComponent, Node>> fieldPopulators = new HashMap<>() {{
    put(LabeledTextField.class, populateTextField());
    put(AutocompleteLabeledTextField.class, populateTextField());
    put(LabeledSpinner.class, populateSpinnerField());
  }};

  /**
   * Sets values from XML node elements to fields of different types
   *
   * @param map Map of relations of nodes to fields which represents them
   */
  public static void populateFields(Map<? extends JComponent, Node> map) {
    map.forEach((field, node) -> fieldPopulators.get(field.getClass()).accept(field, node));
  }

  private static @NotNull BiConsumer<JComponent, Node> populateTextField() {
    return (field, node) -> {
      if (node != null) {
        ((JTextField)field).setText(node.getTextContent());
      }
    };
  }

  //todo use generics to avoid casting
  private static @NotNull BiConsumer<JComponent, Node> populateSpinnerField() {
    return (field, node) -> {
      if (node != null) {
        String content = node.getTextContent();
        try {
          if (content != null && !content.isEmpty()) {
            ((JSpinner)field).setValue(Integer.parseInt(content));
            return;
          }
        }
        catch (IllegalArgumentException e) {
          System.err.println(e.getMessage());
        }
      }
      ((JSpinner)field).setValue(0);
    };
  }
}
