package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Node;

public class WebVarRenderer extends VarRenderer {

  @Override
  public Tag<?> getTag() {
    return TagHolder.getTags().get("webVar");
  }

  @Override
  protected void renderSubTag(Node newNode, XmlPreviewFileEditor fileEditor) {
    String nodeName = newNode.getNodeName();

    if (TestlumNodeNamesBundle.message("node.cookie").equals(nodeName)
        || TestlumNodeNamesBundle.message("node.url").equals(nodeName)
        || TestlumNodeNamesBundle.message("node.alert").equals(nodeName)) {
      inputPanel.removeAll();
      scheduleUIRefresh(inputPanel);
      return;
    }

    super.renderSubTag(newNode, fileEditor);
  }
}