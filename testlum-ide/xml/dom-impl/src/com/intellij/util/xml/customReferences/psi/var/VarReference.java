// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.var;

import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.icons.AllIcons;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.ElementManipulators;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReferenceBase;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.util.xml.customReferences.index.var.VarDeclarationLookup;

public final class VarReference extends PsiReferenceBase<PsiElement> {

  private final String identifier;

  public VarReference(final PsiElement element, final TextRange rangeInElement, final String identifier) {
    super(element, rangeInElement, true);
    this.identifier = identifier;
  }

  public String getIdentifier() {
    return identifier;
  }

  @Override
  public PsiElement resolve() {
    if (DumbService.isDumb(myElement.getProject())) {
      return null;
    }
    return VarDeclarationLookup.resolve(myElement.getProject(), identifier, myElement,
                                        getAbsoluteRange().getStartOffset());
  }

  /**
   * The rename target is the bare identifier inside {{ }}, so we replace only the range
   */
  @Override
  public PsiElement handleElementRename(final String newElementName) {
    TextRange range = getRangeInElement();
    String fullText = myElement.getText();
    String updated = fullText.substring(0, range.getStartOffset())
                     + newElementName
                     + fullText.substring(range.getEndOffset());
    if (myElement instanceof XmlAttributeValue
        && myElement.getParent() instanceof XmlAttribute attr
        && updated.length() >= 2 && updated.startsWith("\"") && updated.endsWith("\"")) {
      attr.setValue(updated.substring(1, updated.length() - 1));
      return attr.getValueElement() != null ? attr.getValueElement() : myElement;
    }
    PsiElement renamed = ElementManipulators.handleContentChange(myElement, range, newElementName);
    return renamed != null ? renamed : myElement;
  }

  @Override
  public Object[] getVariants() {
    return VarDeclarationLookup.findVisibleInjectValues(
      myElement.getProject(), myElement, getAbsoluteRange().getStartOffset()).stream()
      .map(id -> LookupElementBuilder.create(id)
        .withTypeText("Variable")
        .withIcon(AllIcons.Nodes.Variable))
      .toArray();
  }
}