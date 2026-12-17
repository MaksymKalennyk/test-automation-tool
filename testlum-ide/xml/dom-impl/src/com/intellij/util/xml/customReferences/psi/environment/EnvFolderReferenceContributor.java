// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.environment;

import com.intellij.patterns.XmlPatterns;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReference;
import com.intellij.psi.PsiReferenceContributor;
import com.intellij.psi.PsiReferenceProvider;
import com.intellij.psi.PsiReferenceRegistrar;
import com.intellij.psi.ElementManipulators;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.openapi.util.TextRange;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.ProcessingContext;
import com.intellij.util.xml.customReferences.util.env.EnvReferenceFileUtil;
import org.jetbrains.annotations.NotNull;

/**
 * Registers EnvFolderReference for XML attributes that refer to env folders.
 */
public class EnvFolderReferenceContributor extends PsiReferenceContributor {

  @Override
  public void registerReferenceProviders(@NotNull PsiReferenceRegistrar registrar) {
      String envTagName = TestlumNodeNamesBundle.message("node.env");
      String folderAttrName = TestlumAttributeNamesBundle.message("attribute.folder");
      registrar.registerReferenceProvider(
        XmlPatterns.xmlAttributeValue()
          .withParent(
            XmlPatterns.xmlAttribute(folderAttrName)
              .withParent(XmlPatterns.xmlTag().withName(envTagName))
          ),
        new EnvFolderReferenceProvider()
      );
  }

  private static class EnvFolderReferenceProvider extends PsiReferenceProvider {

    @Override
    public PsiReference[] getReferencesByElement(final PsiElement element, final ProcessingContext context) {
      if (!(element instanceof XmlAttributeValue)) {
        return PsiReference.EMPTY_ARRAY;
      }
      XmlAttributeValue attrValue = (XmlAttributeValue) element;
      if (!EnvReferenceFileUtil.isFileDirectlyUnderResources(attrValue.getContainingFile())) {
        return PsiReference.EMPTY_ARRAY;
      }
      String folderName = attrValue.getValue();
      if (folderName.isEmpty()) {
        return PsiReference.EMPTY_ARRAY;
      }
      TextRange textRange = ElementManipulators.getValueTextRange(attrValue);
      return new PsiReference[]{ new EnvFolderReference(attrValue, textRange, folderName) };
    }
  }
}