// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.testlum;

import com.intellij.DynamicBundle;
import com.intellij.ide.IdeDeprecatedMessagesBundle;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public abstract class AbstractTestlumBundle {

  private final DynamicBundle bundle;

  protected AbstractTestlumBundle(@NotNull Class<?> loaderClass, @NotNull String bundlePath) {
    this.bundle = new DynamicBundle(loaderClass, bundlePath);
  }

  public @NotNull @Nls String getMessage(@NotNull String key, @NotNull Object... params) {
    if (bundle.containsKey(key)) {
      return bundle.getMessage(key, params);
    }
    return IdeDeprecatedMessagesBundle.message(key, params);
  }

  public @NotNull Supplier<@Nls String> getMessagePointer(@NotNull String key, @NotNull Object... params) {
    if (bundle.containsKey(key)) {
      return bundle.getLazyMessage(key, params);
    }
    return IdeDeprecatedMessagesBundle.messagePointer(key, params);
  }
}
