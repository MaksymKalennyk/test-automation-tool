// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi;

import com.intellij.patterns.PlatformPatterns;
import com.intellij.psi.*;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.util.ProcessingContext;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;

public class XmlCrossReferenceContributor extends PsiReferenceContributor {

  @Override
  public void registerReferenceProviders(final PsiReferenceRegistrar registrar) {
    registrar.registerReferenceProvider(
      PlatformPatterns.psiElement(XmlAttributeValue.class),
      new XmlCrossReferenceProvider()
    );
  }

  private static class XmlCrossReferenceProvider extends PsiReferenceProvider {

    @Override
    public PsiReference[] getReferencesByElement(final PsiElement element, final ProcessingContext context) {
      if (!(element instanceof XmlAttributeValue attrValue)) {
        return PsiReference.EMPTY_ARRAY;
      }
      String value = attrValue.getValue();
      if (value.contains("{{")) {
        return PsiReference.EMPTY_ARRAY;
      }
      for (XmlCrossReferenceType type : XmlCrossReferenceType.allTypes()) {
        if (type.isUsageAttribute(attrValue)) {
          return new PsiReference[]{new XmlCrossReference(attrValue, type)};
        }
      }
      return PsiReference.EMPTY_ARRAY;
    }
  }
}