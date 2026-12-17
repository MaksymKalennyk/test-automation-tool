// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.numeration;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.strategy.PostStepShiftStrategy;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Represents post-processing numeration logic
 *
 * @see NodeNumerator
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
public @interface PostStepShift {

  Class<? extends PostStepShiftStrategy> strategy();

}
