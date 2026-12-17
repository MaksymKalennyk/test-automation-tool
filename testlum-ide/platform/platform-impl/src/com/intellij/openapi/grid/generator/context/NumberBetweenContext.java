// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.generator.context;

import com.intellij.openapi.grid.generator.FieldNames;
import com.intellij.openapi.grid.generator.GeneratorContextFor;

import static com.intellij.openapi.grid.generator.GenerationType.*;

@GeneratorContextFor({
  @FieldNames(value = PASSWORD, firstField = "Minimum length", secondField = "Maximum length"),
  @FieldNames(value = DATE_BETWEEN, firstField = "From", secondField = "To"),
  @FieldNames(value = BIRTHDAY_BETWEEN, firstField = "Min age", secondField = "Max age"),
  @FieldNames(value = LOREM_CHARACTERS_BETWEEN, firstField = "Minimum length", secondField = "Maximum length"),
  @FieldNames(value = NUMBER_BETWEEN, firstField = "Min", secondField = "Max"),
  @FieldNames(value = NUMBER_DOUBLE, firstField = "Min", secondField = "Max")
})
public class NumberBetweenContext<T> extends GenerationContext {

  private final T start;
  private final T end;

  public NumberBetweenContext(int repeatNumber, T start, T end) {
    super(repeatNumber);
    this.start = start;
    this.end = end;
  }

  public T getStart() {
    return start;
  }

  public T getEnd() {
    return end;
  }
}
