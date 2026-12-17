// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi;

import com.intellij.openapi.editor.Editor;
import com.intellij.psi.PsiElement;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.refactoring.rename.RenamePsiElementProcessor;

public class XmlDeclarationRenameProcessor extends RenamePsiElementProcessor {

  @Override
  public boolean canProcessElement(final PsiElement element) {
    if (element instanceof XmlAttributeValue attrValue) {
      return XmlDeclarationManipulator.isDeclaration(attrValue);
    }
    if (element instanceof XmlAttribute attr) {
      XmlAttributeValue value = attr.getValueElement();
      return value != null && XmlDeclarationManipulator.isDeclaration(value);
    }
    return false;
  }

  @Override
  public PsiElement substituteElementToRename(final PsiElement element, final Editor editor) {
    if (element instanceof XmlAttribute attr) {
      return attr.getValueElement();
    }
    return element;
  }
}
