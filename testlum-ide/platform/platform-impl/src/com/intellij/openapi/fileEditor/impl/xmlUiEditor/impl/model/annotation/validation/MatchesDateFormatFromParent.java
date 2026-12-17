// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface MatchesDateFormatFromParent {
  String errorMsg() default "Date format does not match parent definition";
  String parentFormatAttribute() default "format";
  String defaultFormat() default "yyyy-MM-dd HH:mm:ss";
  boolean allowVar() default true;
}
