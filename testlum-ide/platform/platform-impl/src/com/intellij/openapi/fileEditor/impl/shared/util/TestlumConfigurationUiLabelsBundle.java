// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.util;

import com.intellij.testlum.AbstractTestlumBundle;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.PropertyKey;

import java.util.function.Supplier;

public class TestlumConfigurationUiLabelsBundle {

  public static final @NonNls String BUNDLE = "messages.TestlumConfigurationUiLabelsBundle";

  private static final AbstractTestlumBundle INSTANCE = new AbstractTestlumBundle(TestlumConfigurationUiLabelsBundle.class, BUNDLE) {
  };

  private TestlumConfigurationUiLabelsBundle() { }

  public static @NotNull @Nls String message(@NotNull @PropertyKey(resourceBundle = BUNDLE) String key, @NotNull Object... params) {
    return INSTANCE.getMessage(key, params);
  }

  public static @NotNull Supplier<@Nls String> messagePointer(@NotNull @PropertyKey(resourceBundle = BUNDLE) String key,
                                                              @NotNull Object... params) {
    return INSTANCE.getMessagePointer(key, params);
  }

}
