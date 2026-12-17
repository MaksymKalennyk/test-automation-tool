// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.navigation;

import com.intellij.find.findUsages.FindUsagesHandler;
import com.intellij.find.findUsages.FindUsagesHandlerFactory;
import com.intellij.psi.PsiElement;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.util.xml.customReferences.index.XmlDeclarationIndexUtil;

public class XmlCrossReferenceFindUsagesHandlerFactory extends FindUsagesHandlerFactory {

  @Override
  public boolean canFindUsages(final PsiElement element) {
    if (!(element instanceof XmlAttributeValue attrValue)) {
      return false;
    }
    return XmlDeclarationIndexUtil.detectDeclarationType(attrValue) != null;
  }

  @Override
  public FindUsagesHandler createFindUsagesHandler(final PsiElement element, final boolean forHighlightUsages) {
    if (!(element instanceof XmlAttributeValue)) {
      return null;
    }
    return new FindUsagesHandler(element) {};
  }
}