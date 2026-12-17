// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.generator.context;

import com.intellij.openapi.grid.generator.FieldNames;
import com.intellij.openapi.grid.generator.GenerationType;
import com.intellij.openapi.grid.generator.GeneratorContextFor;
import com.intellij.util.containers.ContainerUtil;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class ContextMappingHolder {

  private static final FieldNames[] commonContextTypes = GenerationContext.class.getDeclaredAnnotation(GeneratorContextFor.class).value();
  private static final FieldNames[] numberBetweenContextTypes = NumberBetweenContext.class.getDeclaredAnnotation(GeneratorContextFor.class).value();
  private static final FieldNames[] singleNumberContextTypes = SingleNumberContext.class.getDeclaredAnnotation(GeneratorContextFor.class).value();
  private static final FieldNames[] valueContextTypes = ValueContext.class.getDeclaredAnnotation(GeneratorContextFor.class).value();

  private static final Map<FieldNames, Class<? extends GenerationContext>> contextTypes = new HashMap<>();

  static {
    Arrays.stream(commonContextTypes).forEach(gType -> contextTypes.put(gType, GenerationContext.class));
    Arrays.stream(numberBetweenContextTypes).forEach(gType -> contextTypes.put(gType, NumberBetweenContext.class));
    Arrays.stream(singleNumberContextTypes).forEach(gType -> contextTypes.put(gType, SingleNumberContext.class));
    Arrays.stream(valueContextTypes).forEach(gType -> contextTypes.put(gType, ValueContext.class));
  }

  public static FieldNames getTypeData(GenerationType type) {
    return ContainerUtil.find(contextTypes.keySet(), gType -> gType.value().equals(type));
  }

  public static Class<? extends GenerationContext> getContextType(FieldNames fieldNameAnno) {
    return contextTypes.get(fieldNameAnno);
  }
}
