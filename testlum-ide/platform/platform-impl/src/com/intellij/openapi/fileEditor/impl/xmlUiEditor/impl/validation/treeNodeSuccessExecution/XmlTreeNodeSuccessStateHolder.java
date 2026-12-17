// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.treeNodeSuccessExecution;

import java.util.HashMap;
import java.util.Map;

public class XmlTreeNodeSuccessStateHolder {

  private static final Map<String, Map<Integer, StepState>> SUCCESSFUL_STEP_NUMBERS = new HashMap<>();

  public static Map<String, Map<Integer, StepState>> getSuccessfulStepNumbersState() {
    return SUCCESSFUL_STEP_NUMBERS;
  }
}
