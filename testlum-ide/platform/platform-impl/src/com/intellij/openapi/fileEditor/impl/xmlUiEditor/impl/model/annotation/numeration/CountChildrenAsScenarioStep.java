// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.numeration;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks all child tags of annotated tag's model to be included to scenario step numeration
 *
 * @see NodeNumerator
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
public @interface CountChildrenAsScenarioStep {
  boolean excludeItself() default false;
}
