// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util.var;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReference;
import com.intellij.util.xml.customReferences.psi.var.VarReference;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class VarUsageScanner {

  /**
   * Matches each {{identifier}} occurrence. group(1) is the bare identifier.
   */
  public static final Pattern VAR_USAGE_PATTERN = Pattern.compile("\\{\\{\\s*([^{}\\s]+)\\s*}}");

  private VarUsageScanner() {}

  /**
   * Scans text for {{var}} occurrences and builds a {@link VarReference} for each
   *
   * @param host       the PSI element
   * @param text       the text to scan
   * @param baseOffset offset of text
   */
  public static PsiReference[] scan(final PsiElement host, final String text, final int baseOffset) {
    if (!hasUsage(text)) {
      return PsiReference.EMPTY_ARRAY;
    }
    List<PsiReference> references = new ArrayList<>();
    Matcher matcher = VAR_USAGE_PATTERN.matcher(text);
    while (matcher.find()) {
      String identifier = matcher.group(1);
      TextRange range = new TextRange(
        baseOffset + matcher.start(1),
        baseOffset + matcher.end(1));
      references.add(new VarReference(host, range, identifier));
    }
    return references.toArray(PsiReference.EMPTY_ARRAY);
  }

  public static boolean hasUsage(final String text) {
    return text != null && text.contains(CommonSuggestionConstants.DOUBLE_CURLY_BRACES_BEGINNING);
  }
}