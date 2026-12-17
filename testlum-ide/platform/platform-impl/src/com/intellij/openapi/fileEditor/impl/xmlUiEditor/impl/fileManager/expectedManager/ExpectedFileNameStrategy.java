// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.expectedManager;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.FileNameStrategy;
import org.w3c.dom.Node;

public class ExpectedFileNameStrategy implements FileNameStrategy {
  @Override
  public String getFileName(int stepNumber) {
    return ExpectedFileUtil.getFormattedExpectedFileName(stepNumber);
  }

  @Override
  public boolean isStrategySuitableForNode(Node node) {
    return !ExpectedFileUtil.getNodesContainingExpectedFile(node).isEmpty();
  }
}
