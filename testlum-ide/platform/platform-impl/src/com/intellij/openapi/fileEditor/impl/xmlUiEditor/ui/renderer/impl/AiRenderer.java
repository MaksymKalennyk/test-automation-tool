// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Attribute;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.util.VarFieldProcessor;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;

public class AiRenderer extends DefaultTagRenderer {

  private VarFieldProcessor varFieldProcessor;

  @Override
  public void init(XmlPreviewFileEditor editor) {
    super.init(editor);
    this.varFieldProcessor = new VarFieldProcessor(fileEditor);
  }

  @Override
  protected Component createFieldFromAttribute(final JPanel panel, final Attribute<?> attr, final Node node,
                                               final Tag<?> tag) {
    String name = attr.getName();
    String labelName = formatFieldName(name, attr.isRequired());
    if (TestlumAttributeNamesBundle.message("attribute.variable.name").equals(name)) {
      return varFieldProcessor.createVariableNameField(node, labelName, name, getTag());
    } else {
      return super.createFieldFromAttribute(panel, attr, node, tag);
    }
  }
}
