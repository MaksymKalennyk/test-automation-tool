// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.generator.context;

import com.intellij.openapi.grid.generator.FieldNames;
import com.intellij.openapi.grid.generator.GeneratorContextFor;

import static com.intellij.openapi.grid.generator.GenerationType.*;

@GeneratorContextFor({
  @FieldNames(value = FUTURE_DATE, firstField = "At most"),
  @FieldNames(value = PAST_DATE, firstField = "At most"),
  @FieldNames(value = LOREM_WORDS, firstField = "Number of words"),
  @FieldNames(value = LOREM_PARAGRAPHS, firstField = "Number of paragraphs"),
  @FieldNames(value = LOREM_CHARACTERS_NUMBER, firstField = "Fixed number of characters"),
  @FieldNames(value = LOREM_STRING_NUMBER, firstField = "Number of letters"),
  @FieldNames(value = DIGIT_NUMBER, firstField = "Count")
})
public class SingleNumberContext extends GenerationContext {

  private final int number;

  public SingleNumberContext(int repeatNumber, int number) {
    super(repeatNumber);
    this.number = number;
  }

  public int getNumber() {
    return number;
  }
}
