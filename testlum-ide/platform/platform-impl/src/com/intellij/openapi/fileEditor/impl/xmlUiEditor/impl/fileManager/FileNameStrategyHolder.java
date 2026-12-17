// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.bodyManager.BodyFileNameStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.expectedManager.ExpectedFileNameStrategy;
import org.w3c.dom.Node;

import java.util.ArrayList;
import java.util.List;

public class FileNameStrategyHolder {
  private static final List<FileNameStrategy> STRATEGIES = new ArrayList<>() {{
    add(new BodyFileNameStrategy());
    add(new ExpectedFileNameStrategy());
  }};

  public static List<FileNameStrategy> getStrategiesByNode(Node node) {
    return STRATEGIES.stream()
      .filter(s -> s.isStrategySuitableForNode(node))
      .toList();
  }
}
