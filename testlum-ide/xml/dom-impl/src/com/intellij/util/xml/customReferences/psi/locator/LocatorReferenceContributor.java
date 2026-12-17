// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.locator;

import com.intellij.patterns.PlatformPatterns;
import com.intellij.psi.*;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.util.ProcessingContext;
import com.intellij.util.xml.customReferences.index.locator.LocatorDeclarationIndexUtil;
import org.jetbrains.annotations.NotNull;

public class LocatorReferenceContributor extends PsiReferenceContributor {

  private static final String SCENARIOS_DIR = "scenarios";

  /** {@code dragAndDrop} carries its source locator as the text of a {@code <fromLocator>} element. */
  private static final String FROM_LOCATOR_ELEMENT = TestlumAttributeNamesBundle.message("fromLocator.attribute");

  @Override
  public void registerReferenceProviders(@NotNull PsiReferenceRegistrar registrar) {
    registrar.registerReferenceProvider(
      PlatformPatterns.psiElement(XmlAttributeValue.class),
      new LocatorReferenceProvider()
    );
    registrar.registerReferenceProvider(
      PlatformPatterns.psiElement(XmlTag.class),
      new LocatorElementReferenceProvider()
    );
  }

  private static boolean isNotScenarioDir(final PsiFile containingFile) {
    return (containingFile == null || containingFile.getVirtualFile() == null) ||
           (!containingFile.getVirtualFile().getPath().contains(SCENARIOS_DIR));
  }

  private static boolean isNotCompoundValue(final String value) {
    return !value.contains(".") || value.contains("{{");
  }

  private static class LocatorReferenceProvider extends PsiReferenceProvider {

    @Override
    public PsiReference @NotNull [] getReferencesByElement(@NotNull PsiElement element,
                                                           @NotNull ProcessingContext context) {
      if (!(element instanceof XmlAttributeValue attrValue)) {
        return PsiReference.EMPTY_ARRAY;
      }

      if (checkForNotLocatorAttr(attrValue)) {
        return PsiReference.EMPTY_ARRAY;
      }

      if (isNotScenarioDir(attrValue.getContainingFile())) {
        return PsiReference.EMPTY_ARRAY;
      }

      if (isNotCompoundValue(attrValue.getValue())) {
        return PsiReference.EMPTY_ARRAY;
      }

      return new PsiReference[]{new LocatorCompoundReference(attrValue)};
    }

    private boolean checkForNotLocatorAttr(final XmlAttributeValue attrValue) {
      if (!(attrValue.getParent() instanceof XmlAttribute attr)) {
        return true;
      }
      String attrName = attr.getLocalName();
      if (!LocatorDeclarationIndexUtil.LOCATOR_ACCEPTED_ATTRS.contains(attrName)) {
        return true;
      }
      return !LocatorDeclarationIndexUtil.isStrategyValidForLocator(attr);
    }
  }

  /**
   * Handles the source locator of a {@code dragAndDrop} command, which is carried by the text of a
   * {@code <fromLocator>} element rather than by an attribute. The reference is attached to the
   * {@link XmlTag} (which honors {@link PsiReferenceContributor}) and not to the inner text node.
   */
  private static class LocatorElementReferenceProvider extends PsiReferenceProvider {

    @Override
    public PsiReference @NotNull [] getReferencesByElement(@NotNull PsiElement element,
                                                           @NotNull ProcessingContext context) {
      if (!(element instanceof XmlTag tag) || !FROM_LOCATOR_ELEMENT.equals(tag.getLocalName())) {
        return PsiReference.EMPTY_ARRAY;
      }

      if (isNotScenarioDir(tag.getContainingFile())) {
        return PsiReference.EMPTY_ARRAY;
      }

      if (isNotCompoundValue(tag.getValue().getTrimmedText())) {
        return PsiReference.EMPTY_ARRAY;
      }

      return new PsiReference[]{new LocatorCompoundReference(tag)};
    }
  }
}
