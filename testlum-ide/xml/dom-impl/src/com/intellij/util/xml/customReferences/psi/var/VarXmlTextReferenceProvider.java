// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.var;

import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReference;
import com.intellij.psi.PsiReferenceProvider;
import com.intellij.psi.xml.XmlToken;
import com.intellij.psi.xml.XmlTokenType;
import com.intellij.util.ProcessingContext;
import com.intellij.util.xml.customReferences.util.var.VarUsageScanner;

/**
 * Provides var references inside XML text content (e.g. <raw/> tag).
 */
public final class VarXmlTextReferenceProvider extends PsiReferenceProvider {

  @Override
  public PsiReference[] getReferencesByElement(final PsiElement element, final ProcessingContext context) {
    if (!(element instanceof XmlToken token) || token.getTokenType() != XmlTokenType.XML_DATA_CHARACTERS) {
      return PsiReference.EMPTY_ARRAY;
    }
    String text = token.getText();
    if (!VarUsageScanner.hasUsage(text)) {
      return PsiReference.EMPTY_ARRAY;
    }
    return VarUsageScanner.scan(token, text, 0);
  }
}