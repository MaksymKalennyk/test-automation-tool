// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.multipartFile;

import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.patterns.XmlPatterns;
import com.intellij.psi.*;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.ProcessingContext;
import com.intellij.util.xml.customReferences.util.multipartFile.MultipartFileReferenceUtil;

/**
 * Registers {@link MultipartFileReference} for the fileName attribute of
 * <file /> elements nested in <multipart />.
 */
public final class MultipartFileReferenceContributor extends PsiReferenceContributor {

  private static final String MULTIPART_TAG = TestlumNodeNamesBundle.message("node.multipart");
  private static final String FILE_TAG = TestlumNodeNamesBundle.message("node.file");
  private static final String FILE_NAME_ATTR = TestlumAttributeNamesBundle.message("attribute.fileName");

  @Override
  public void registerReferenceProviders(final PsiReferenceRegistrar registrar) {
    registrar.registerReferenceProvider(
      XmlPatterns.xmlAttributeValue()
        .withParent(XmlPatterns.xmlAttribute(FILE_NAME_ATTR)
            .withParent(XmlPatterns.xmlTag().withName(FILE_TAG)
                .withParent(XmlPatterns.xmlTag().withName(MULTIPART_TAG))
            )
        ),
      new MultipartFileReferenceProvider()
    );
  }

  private static class MultipartFileReferenceProvider extends PsiReferenceProvider {

    @Override
    public PsiReference[] getReferencesByElement(final PsiElement element, final ProcessingContext context) {
      if (!(element instanceof XmlAttributeValue attrValue)) {
        return PsiReference.EMPTY_ARRAY;
      }
      if (!MultipartFileReferenceUtil.isScenarioXmlFile(attrValue.getContainingFile())) {
        return PsiReference.EMPTY_ARRAY;
      }
      String fileName = attrValue.getValue();
      if (StringUtil.isEmpty(fileName)) {
        return PsiReference.EMPTY_ARRAY;
      }
      TextRange textRange = ElementManipulators.getValueTextRange(attrValue);
      return new PsiReference[]{ new MultipartFileReference(attrValue, textRange, fileName) };
    }
  }

}
