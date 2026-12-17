// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.completion;

import com.intellij.codeInsight.completion.*;
import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.icons.AllIcons;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.psi.PsiElement;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlTag;
import com.intellij.util.ProcessingContext;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;
import com.intellij.util.xml.customReferences.util.CrossReferenceXmlUtil;
import com.intellij.util.xml.customReferences.index.XmlDeclarationIndexUtil;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class XmlCrossReferenceCompletionContributor extends CompletionContributor {

  public XmlCrossReferenceCompletionContributor() {
    extend(CompletionType.BASIC, PlatformPatterns.psiElement().inside(XmlAttributeValue.class), new XmlCrossReferenceCompletionProvider());
  }

  private static class XmlCrossReferenceCompletionProvider extends CompletionProvider<CompletionParameters> {

    @Override
    protected void addCompletions(@NotNull CompletionParameters parameters, @NotNull ProcessingContext context, @NotNull CompletionResultSet result) {
      PsiElement psiElement = parameters.getPosition();
      if (!(psiElement.getParent() instanceof XmlAttributeValue attrValue)) {
        return;
      }
      XmlCrossReferenceType referenceType = XmlDeclarationIndexUtil.detectUsageType(attrValue);
      if (referenceType == null) {
        return;
      }
      String tagName = getTagName(attrValue);
      List<XmlDeclarationIndexUtil.IdentifiedDeclaration> declarations;
      if (tagName != null) {
        declarations = XmlDeclarationIndexUtil.findAllDeclarationsForTag(psiElement.getProject(), referenceType, tagName);
      } else {
        declarations = XmlDeclarationIndexUtil.findAllDeclarations(psiElement.getProject(), referenceType);
      }
      for (XmlDeclarationIndexUtil.IdentifiedDeclaration declaration : declarations) {
        result.addElement(
          LookupElementBuilder.create(declaration.identifier())
            .withTypeText(referenceType.getDisplayName(), true)
            .withIcon(AllIcons.Nodes.Property)
            .withPsiElement(declaration.element())
            .bold());
      }
    }

    private static String getTagName(XmlAttributeValue attrValue) {
      String tagName = null;
      if (attrValue.getParent() instanceof XmlAttribute attr) {
        XmlTag xmlTag = attr.getParent();
        if (xmlTag != null) {
          tagName = CrossReferenceXmlUtil.getConfigXmlName(xmlTag.getLocalName());
        }
      }
      return tagName;
    }
  }
}
