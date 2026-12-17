// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.bodyManager.BodyNodeValueManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.expectedManager.ExpectedNodeValueManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.List;

public class ExpectedOrBodyFileProcessor {

  private ExpectedOrBodyFileProcessor() {}

  public static void processEnablingFiles(Node node, XmlPreviewFileEditor fileEditor, JTextField textField) {
    List<FileNameStrategy> strategies = FileNameStrategyHolder.getStrategiesByNode(node);
    for(FileNameStrategy strategy : strategies) {
      NodeNumerator.NodeNumberMetadata metadata = NodeNumerator.tryFindNodeNumberMetadataByHierarchy(node);
      if (metadata != null) {
        FileManagerHelper.processEnablingFile(node, fileEditor.getFile(), strategy);
        ExpectedNodeValueManager.getInstance().updateNodesValues(node);
        BodyNodeValueManager.getInstance().updateNodesValues(node);
        String fileName = strategy.getFileName(metadata.stepNumber());
        textField.setText(fileName);
      }
    }
  }

}
