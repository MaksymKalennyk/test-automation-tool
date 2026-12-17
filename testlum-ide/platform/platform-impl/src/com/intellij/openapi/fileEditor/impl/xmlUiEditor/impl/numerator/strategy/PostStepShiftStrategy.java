// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.strategy;

import org.w3c.dom.Node;

public interface PostStepShiftStrategy {

  int getPostStepShift(Node node);

}
