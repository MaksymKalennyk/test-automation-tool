// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.generator.context;

import com.intellij.openapi.grid.generator.FieldNames;
import com.intellij.openapi.grid.generator.GeneratorContextFor;

import static com.intellij.openapi.grid.generator.GenerationType.*;

@GeneratorContextFor({
  @FieldNames(FIRST_NAME), @FieldNames(LAST_NAME), @FieldNames(FULL_NAME), @FieldNames(USERNAME),
  @FieldNames(EMAIL), @FieldNames(EMAIL_INVALID), @FieldNames(PHONE_NUMBER), @FieldNames(PHONE_NUMBER_INVALID),
  @FieldNames(STATE), @FieldNames(CITY), @FieldNames(STREET), @FieldNames(FULL_ADDRESS), @FieldNames(BIRTHDAY),
  @FieldNames(BOOLEAN), @FieldNames(VALID_ID), @FieldNames(INVALID_ID), @FieldNames(LOREM_WORD),
  @FieldNames(LOREM_PARAGRAPH), @FieldNames(LOREM_CHARACTER), @FieldNames(LOREM_CHARACTERS),
  @FieldNames(LOREM_STRING), @FieldNames(DIGIT), @FieldNames(RANDOM_NUMBER)
})
public class GenerationContext {

  private final int repeatNumber;

  public GenerationContext(int repeatNumber) {
    this.repeatNumber = repeatNumber;
  }

  public int getRepeatNumber() {
    return repeatNumber;
  }
}
