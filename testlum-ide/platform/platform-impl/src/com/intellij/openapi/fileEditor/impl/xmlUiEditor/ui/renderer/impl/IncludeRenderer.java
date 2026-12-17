// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

public class IncludeRenderer extends DefaultTagRenderer {

  @Override
  protected void handleNodeValueUpdate(Node node, String name, String value, Tag<?> tag) {
    super.handleNodeValueUpdate(node, name, value, tag);
    if (name.equals(TestlumAttributeNamesBundle.message("attribute.scenario"))) {
      Document document = fileEditor.getDOMDocument();
      Element rootXmlNode = document.getDocumentElement();
      NodeNumerator.numerateNodes(rootXmlNode, fileEditor);
    }
  }
}
