// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.generator.context;

import com.intellij.openapi.grid.generator.FieldNames;
import com.intellij.openapi.grid.generator.GeneratorContextFor;

import static com.intellij.openapi.grid.generator.GenerationType.*;

@GeneratorContextFor({
  @FieldNames(value = CONSTANT, firstField = "Value"),
  @FieldNames(value = REGEX, firstField = "Regex"),
  @FieldNames(value = LETTERS, firstField = "String")
})
public class ValueContext extends GenerationContext {

  private final String value;

  public ValueContext(int repeatNumber, String value) {
    super(repeatNumber);
    this.value = value;
  }

  public String getValue() {
    return value;
  }
}
