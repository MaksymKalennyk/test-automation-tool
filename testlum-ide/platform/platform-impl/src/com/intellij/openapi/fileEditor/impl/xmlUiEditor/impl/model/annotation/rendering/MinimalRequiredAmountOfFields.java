// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.rendering;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * If element has unbounded occurrence of child tags inside it,
 * this annotation gives a hint for {@code AbstractTagRenderer}
 * how to initialize a proper {@code DynamicFieldContainer}
 * for wrapping its children with a restriction for minimal
 * amount of fields required to have a valid XML structure.
 * {@code value} should be a positive number.
 *
 * @see com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.DynamicFieldContainer
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface MinimalRequiredAmountOfFields {
  int value() default 1;
}
