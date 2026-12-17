// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.util;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.bodyManager.BodyNodeValueManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.expectedManager.ExpectedNodeValueManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.vfs.VfsUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class InitialExpectedFileCreator {

  private static final String EXPECTED_FILE_FORMAT = "expected_%d.json";
  private static final byte[] EMPTY_JSON_BINARY = "{}".getBytes(StandardCharsets.UTF_8);

  public static String createInitialExpectedFileAfterUiSelection(final InitialExpectedData initialExpectedData) {
    VirtualFile dirWithScenario = initialExpectedData.previewFileEditor.getFile().getParent();
    NodeNumerator.NodeNumberMetadata metadata = NodeNumerator.getNodeNumberMetadata(initialExpectedData.parentNode);
    int currentNodeNumber = metadata.stepNumber();
    String expectedFileName = String.format(EXPECTED_FILE_FORMAT, currentNodeNumber);
    VirtualFile expectedFile = VfsUtil.refreshAndFindChild(dirWithScenario, expectedFileName);
    if (expectedFile == null) {
      ExpectedNodeValueManager.getInstance().updateNodesValues(initialExpectedData.parentNode);
      BodyNodeValueManager.getInstance().updateNodesValues(initialExpectedData.parentNode);
      initialExpectedData.fileTextField.setText(expectedFileName);
      createExpectedFile(dirWithScenario, expectedFileName);
    }
    appendFileAttributeToResponseNode(expectedFileName, initialExpectedData.responseNode);
    return expectedFileName;
  }


  private static void createExpectedFile(final VirtualFile dirWithScenario, final String expectedFileName) {
    ApplicationManager.getApplication().runWriteAction(() -> {
      try {
        VirtualFile createdVirtualFile = dirWithScenario.createChildData(InitialExpectedFileCreator.class, expectedFileName);
        createdVirtualFile.setBinaryContent(EMPTY_JSON_BINARY);
        VfsUtil.markDirtyAndRefresh(false, false, false, dirWithScenario);
      }
      catch (IOException ignored) {
        System.err.println("Issues during creation of expected file " + expectedFileName);
      }
    });
  }

  private static void appendFileAttributeToResponseNode(final String expectedFileName, final Element responseNode) {
    responseNode.setAttribute(TestlumNodeNamesBundle.message("node.file"), expectedFileName);
  }

  public record InitialExpectedData(XmlPreviewFileEditor previewFileEditor,
                                    Node parentNode,
                                    LabeledTextField fileTextField,
                                    Element responseNode) {
  }
}
