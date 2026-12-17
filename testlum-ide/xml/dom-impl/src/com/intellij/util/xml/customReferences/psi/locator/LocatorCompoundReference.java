// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.locator;

import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.icons.AllIcons;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReferenceBase;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlElement;
import com.intellij.psi.xml.XmlTag;
import com.intellij.psi.xml.XmlTagValue;
import com.intellij.psi.xml.XmlText;
import com.intellij.util.xml.customReferences.index.locator.LocatorIndexLookup;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class LocatorCompoundReference extends PsiReferenceBase<XmlElement> {

  public LocatorCompoundReference(final XmlAttributeValue element) {
    super(element, calculateAttributeRange(element), true);
  }

  public LocatorCompoundReference(final XmlTag element) {
    super(element, calculateTagValueRange(element), true);
  }

  @Override
  public @Nullable PsiElement resolve() {
    if (DumbService.isDumb(myElement.getProject())) {
      return null;
    }
    String value = getValue();
    if (value.isBlank()) {
      return null;
    }
    return LocatorIndexLookup.resolveCompoundLocator(myElement.getProject(), value);
  }

  @Override
  public @NotNull PsiElement handleElementRename(@NotNull String newElementName) {
    String currentValue = getValue();
    int dot = currentValue.indexOf('.');
    String newValue = dot > 0 ? currentValue.substring(0, dot + 1) + newElementName : newElementName;

    if (myElement.getParent() instanceof XmlAttribute attr) {
      attr.setValue(newValue);
      return attr.getValueElement() != null ? attr.getValueElement() : myElement;
    }
    if (myElement instanceof XmlTag tag) {
      XmlText[] textElements = tag.getValue().getTextElements();
      if (textElements.length > 0) {
        textElements[0].setValue(newValue);
      }
      return myElement;
    }
    return myElement;
  }

  @Override
  public Object[] getVariants() {
    List<LocatorIndexLookup.CompoundLocatorInfo> locators = LocatorIndexLookup.getAllCompoundLocators(myElement.getProject());
    return locators.stream()
      .map(info -> LookupElementBuilder.create(info.compoundId())
        .withTypeText(info.sourceFileName().equals(info.pageFileName()) ? "page" : "component: " + info.sourceFileName())
        .withIcon(AllIcons.Nodes.Property)
        .bold())
      .toArray();
  }

  public String getValue() {
    if (myElement instanceof XmlAttributeValue attrValue) {
      return attrValue.getValue();
    }
    if (myElement instanceof XmlTag tag) {
      return tag.getValue().getTrimmedText();
    }
    return "";
  }

  private static TextRange calculateAttributeRange(@NotNull XmlAttributeValue element) {
    String text = element.getText();
    if (text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"")) {
      return new TextRange(1, text.length() - 1);
    }
    return new TextRange(0, text.length());
  }

  private static TextRange calculateTagValueRange(@NotNull XmlTag tag) {
    XmlTagValue value = tag.getValue();
    String text = value.getText();
    int leading = 0;
    while (leading < text.length() && Character.isWhitespace(text.charAt(leading))) {
      leading++;
    }
    int trailing = text.length();
    while (trailing > leading && Character.isWhitespace(text.charAt(trailing - 1))) {
      trailing--;
    }
    int valueStartInTag = value.getTextRange().getStartOffset() - tag.getTextRange().getStartOffset();
    return new TextRange(valueStartInTag + leading, valueStartInTag + trailing);
  }
}
