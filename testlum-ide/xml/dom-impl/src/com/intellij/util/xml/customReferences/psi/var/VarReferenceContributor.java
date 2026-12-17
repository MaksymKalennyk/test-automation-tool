// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.var;


import com.intellij.json.psi.JsonStringLiteral;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.psi.PsiReferenceContributor;
import com.intellij.psi.PsiReferenceRegistrar;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlText;
import com.intellij.psi.xml.XmlTokenType;

public final class VarReferenceContributor extends PsiReferenceContributor {

  @Override
  public void registerReferenceProviders(final PsiReferenceRegistrar registrar) {
    registrar.registerReferenceProvider(
      PlatformPatterns.psiElement(XmlAttributeValue.class),
      new VarXmlAttributeReferenceProvider());

    registrar.registerReferenceProvider(
      PlatformPatterns.psiElement(XmlTokenType.XML_DATA_CHARACTERS)
        .withParent(PlatformPatterns.psiElement(XmlText.class)),
      new VarXmlTextReferenceProvider());

    registrar.registerReferenceProvider(
      PlatformPatterns.psiElement(JsonStringLiteral.class),
      new VarJsonReferenceProvider());
  }
}
