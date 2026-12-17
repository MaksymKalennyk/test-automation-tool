// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.var;

import com.intellij.testlum.impl.TestlumNodeNamesBundle;

import java.util.List;

/**
 * Tags that declare a variable via their name="..." attribute.
 */
public final class VarDeclaringTags {

  public static final List<String> TAG_NAMES = List.of(
    TestlumNodeNamesBundle.message("node.var"),
    TestlumNodeNamesBundle.message("node.ai")
  );

  private VarDeclaringTags() {}

  public static boolean isVarDeclaringTag(final String tagName) {
    return TAG_NAMES.contains(tagName);
  }
}