// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.var;

import com.intellij.openapi.util.TextRange;
import com.intellij.psi.ElementManipulators;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReference;
import com.intellij.psi.PsiReferenceProvider;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.util.ProcessingContext;
import com.intellij.util.xml.customReferences.util.var.VarUsageScanner;

public final class VarXmlAttributeReferenceProvider extends PsiReferenceProvider {

  @Override
  public PsiReference[] getReferencesByElement(final PsiElement element, final ProcessingContext context) {
    if (!(element instanceof XmlAttributeValue attrValue)) {
      return PsiReference.EMPTY_ARRAY;
    }
    if (attrValue.getParent() instanceof XmlAttribute attribute
        && BareVarUsageAttributes.isBareUsageAttribute(attribute)) {
      return createBareUsageReference(attrValue);
    }
    String value = attrValue.getValue();
    if (!VarUsageScanner.hasUsage(value)) {
      return PsiReference.EMPTY_ARRAY;
    }
    int valueStartInElement = attrValue.getText().indexOf(value);
    if (valueStartInElement < 0) {
      valueStartInElement = 1;
    }
    return VarUsageScanner.scan(attrValue, value, valueStartInElement);
  }

  private static PsiReference[] createBareUsageReference(final XmlAttributeValue attrValue) {
    String value = attrValue.getValue();
    if (value.isBlank()) {
      return PsiReference.EMPTY_ARRAY;
    }
    TextRange valueRange = ElementManipulators.getValueTextRange(attrValue);
    return new PsiReference[]{ new VarReference(attrValue, valueRange, value) };
  }
}