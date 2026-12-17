// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import org.w3c.dom.Element;

import javax.swing.*;
import java.util.Arrays;

public class RedisRenderer extends DefaultTagRenderer {

  @Override
  protected void createAttributeFields(JPanel panel, Element xmlTreeNode) {
    super.createAttributeFields(panel, xmlTreeNode);
    super.addAllOptionalAttributeFieldsToDropDownSection(panel);
    LabeledTextField fileField = findLabeledTextFieldByName(panel, "File*");
    if (fileField != null) {
      fileField.setEditable(false);
      fileField.setFocusable(false);
    }
  }

  private LabeledTextField findLabeledTextFieldByName(JPanel panel, String targetName) {
    return Arrays.stream(panel.getComponents())
      .filter(component -> component instanceof LabeledTextField)
      .map(component -> (LabeledTextField) component)
      .filter(field -> targetName.equals(field.getName()))
      .findFirst()
      .orElse(null);
  }

}