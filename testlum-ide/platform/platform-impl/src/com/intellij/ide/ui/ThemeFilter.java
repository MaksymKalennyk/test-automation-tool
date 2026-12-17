// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.ui;

import com.intellij.openapi.options.Scheme;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

public final class ThemeFilter {
  public static boolean isExcluded(@NotNull String name) {
    return name.contains("Light") || name.contains("Default") || name.contains("Darcula");
  }

  public static boolean isExcluded(@NotNull Scheme scheme) {
    return isExcluded(scheme.getName()) || isExcluded(scheme.getDisplayName());
  }

  public static boolean isExcluded(@NotNull UIManager.LookAndFeelInfo laf) {
    return isExcluded(laf.getName());
  }
}