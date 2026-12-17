// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util;

import com.intellij.openapi.vfs.VirtualFile;

import java.util.regex.Pattern;

public final class CustomIndexUtil {

  public static final String PAGES_DIR = "locators/pages";
  public static final String COMPONENT_DIR = "locators/component";
  public static final Pattern LOCATOR_PATTERN = Pattern.compile("<locator\\s[^>]*locatorId=\"([^\"]+)\"", Pattern.DOTALL);
  public static final Pattern INCLUDE_PATTERN = Pattern.compile("<include\\s[^>]*component=\"([^\"]+)\"", Pattern.DOTALL);

  public static String getFileNameWithoutExtension(VirtualFile file) {
    String name = file.getName();
    int dot = name.lastIndexOf('.');
    return dot > 0 ? name.substring(0, dot) : name;
  }

  public static String[] splitCompoundLocator(final String compoundLocator) {
    int dot = compoundLocator.indexOf('.');
    if (dot <= 0 || dot >= compoundLocator.length() - 1) {
      return null;
    }
    return new String[]{
      compoundLocator.substring(0, dot),
      compoundLocator.substring(dot + 1)
    };
  }

}
