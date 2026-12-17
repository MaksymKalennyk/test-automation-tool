// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi;

import com.intellij.psi.PsiElement;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;
import com.intellij.util.xml.customReferences.index.XmlDeclarationIndexUtil;

public final class XmlDeclarationManipulator {

  private XmlDeclarationManipulator() {}

  public static PsiElement setName(final XmlAttributeValue attributeValue, final String newName) {
    if (attributeValue.getParent() instanceof XmlAttribute attr) {
      attr.setValue(newName);
      XmlAttributeValue newValue = attr.getValueElement();
      return newValue != null ? newValue : attributeValue;
    }
    return attributeValue;
  }

  public static String getName(final XmlAttributeValue attributeValue) {
    return attributeValue.getValue();
  }

  public static boolean isDeclaration(PsiElement element) {
    if (!(element instanceof XmlAttributeValue attrValue)) {
      return false;
    }
    return XmlDeclarationIndexUtil.detectDeclarationType(attrValue) != null;
  }
}