// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi;

import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.icons.AllIcons;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReferenceBase;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlTag;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;
import com.intellij.util.xml.customReferences.core.XmlUsageDescriptor;
import com.intellij.util.xml.customReferences.util.CrossReferenceXmlUtil;
import com.intellij.util.xml.customReferences.index.XmlDeclarationIndexUtil;

import java.util.List;

public class XmlCrossReference extends PsiReferenceBase<XmlAttributeValue> {

  private final XmlCrossReferenceType type;

  public XmlCrossReference(final XmlAttributeValue element, final XmlCrossReferenceType type) {
    super(element, calculateRange(element), true);
    this.type = type;
  }

  private static TextRange calculateRange(final XmlAttributeValue element) {
    String text = element.getText();
    if (text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"")) {
      return new TextRange(1, text.length() - 1);
    }
    return new TextRange(0, text.length());
  }

  @Override
  public PsiElement resolve() {
    if (DumbService.isDumb(myElement.getProject())) {
      return null;
    }
    String identifier = myElement.getValue();
    if (identifier.isBlank()) {
      return null;
    }
    String scenarioTagName = getScenarioTagName();
    if (scenarioTagName != null) {
      String configXmlName = mapScenarioTagToConfigTag(scenarioTagName);
      if (configXmlName != null) {
        return XmlDeclarationIndexUtil.findDeclaration(myElement.getProject(), type, configXmlName, identifier);
      }
    }
    return XmlDeclarationIndexUtil.findDeclaration(myElement.getProject(), type, identifier);
  }


  @Override
  public PsiElement handleElementRename(final String newElementName) {
    if (myElement.getParent() instanceof XmlAttribute attr) {
      attr.setValue(newElementName);
      XmlAttributeValue newValue = attr.getValueElement();
      return newValue != null ? newValue : myElement;
    }
    return myElement;
  }

  @Override
  public Object[] getVariants() {
    String scenarioTagName = getScenarioTagName();
    String configXmlName = scenarioTagName != null ? CrossReferenceXmlUtil.getConfigXmlName(scenarioTagName) : null;
    List<XmlDeclarationIndexUtil.IdentifiedDeclaration> declarations;
    if (configXmlName != null) {
      declarations = XmlDeclarationIndexUtil.findAllDeclarationsForTag(myElement.getProject(), type, configXmlName);
    } else {
      declarations = XmlDeclarationIndexUtil.findAllDeclarations(myElement.getProject(), type);
    }
    return declarations.stream()
      .map(decl -> LookupElementBuilder.create(decl.identifier())
        .withTypeText(type.getDisplayName())
        .withIcon(AllIcons.Nodes.Property)
        .withPsiElement(decl.element()))
      .toArray();
  }

  private String getScenarioTagName() {
    if (!(myElement.getParent() instanceof XmlAttribute attr)) {
      return null;
    }
    XmlTag tag = attr.getParent();
    return tag != null ? tag.getLocalName() : null;
  }

  private String mapScenarioTagToConfigTag(String scenarioTagName) {
    for (XmlUsageDescriptor desc : type.getUsageDescriptors()) {
      if (desc.getTagNames().contains("#all") || desc.getTagNames().contains(scenarioTagName)) {
        return CrossReferenceXmlUtil.getConfigXmlName(scenarioTagName);
      }
    }
    return null;
  }
}
