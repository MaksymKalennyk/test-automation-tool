// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.navigation;

import com.intellij.codeInsight.navigation.actions.GotoDeclarationHandler;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.progress.EmptyProgressIndicator;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.project.DumbService;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiReference;
import com.intellij.psi.search.searches.ReferencesSearch;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlToken;
import com.intellij.psi.xml.XmlTokenType;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;
import com.intellij.util.xml.customReferences.index.XmlDeclarationIndexUtil;

import java.util.Collection;

public class XmlCrossReferenceGotoHandler implements GotoDeclarationHandler {

  @Override
  public PsiElement [] getGotoDeclarationTargets(final PsiElement sourceElement, final int offset, final Editor editor) {
    if (sourceElement == null || DumbService.isDumb(sourceElement.getProject())) {
      return null;
    }
    XmlAttributeValue attrValue = extractAttributeValue(sourceElement);
    if (attrValue == null) {
      return null;
    }
    XmlCrossReferenceType type = XmlDeclarationIndexUtil.detectDeclarationType(attrValue);
    if (type != null) {
      return findUsageTargets(attrValue);
    }
    if (isLocatorDeclaration(attrValue)) {
      return findUsageTargets(attrValue);
    }
    return null;
  }

  private static XmlAttributeValue extractAttributeValue(final PsiElement element) {
    if (element instanceof XmlToken token && token.getTokenType() == XmlTokenType.XML_ATTRIBUTE_VALUE_TOKEN
        && token.getParent() instanceof XmlAttributeValue attrValue) {
      return attrValue;
    }
    if (element instanceof XmlAttributeValue attrValue) {
      return attrValue;
    }
    return null;
  }

  private static boolean isLocatorDeclaration(final XmlAttributeValue attrValue) {
    if (attrValue == null) {
      return false;
    }
    PsiFile file = attrValue.getContainingFile();
    if (file == null || file.getVirtualFile() == null) {
      return false;
    }
    String path = file.getVirtualFile().getPath();
    if (!path.contains("/locators/")) {
      return false;
    }
    PsiElement attr = attrValue.getParent();
    if (!(attr instanceof XmlAttribute xmlAttr)) {
      return false;
    }
    return "locatorId".equals(xmlAttr.getLocalName());
  }

  private static PsiElement[] findUsageTargets(final PsiElement declaration) {
    Collection<PsiReference> refs = ProgressManager.getInstance().runProcess(
      () -> ReferencesSearch.search(declaration).findAll(), new EmptyProgressIndicator());
    if (refs.isEmpty()) {
      return null;
    }
    return refs.stream()
      .map(PsiReference::getElement)
      .toArray(PsiElement[]::new);
  }
}