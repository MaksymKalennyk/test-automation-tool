// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.core;

import com.intellij.openapi.extensions.ExtensionPointName;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiFile;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlTag;
import com.intellij.util.containers.ContainerUtil;

import java.util.List;

public interface XmlCrossReferenceType {

  ExtensionPointName<XmlCrossReferenceType> EP_NAME = ExtensionPointName.create("com.intellij.xmlCrossReferenceType");

  static List<XmlCrossReferenceType> allTypes() {
    return EP_NAME.getExtensionList();
  }

  // Examples for types: "locator", "integration"
  String getTypeId();

  // For displaying errors. Example: "Locator", "Integration"
  String getDisplayName();

  XmlDeclarationDescriptor getDeclarationDescriptor();

  List<XmlUsageDescriptor> getUsageDescriptors();

  default boolean isDeclarationAttribute(XmlAttributeValue attributeValue) {
    if (!(attributeValue.getParent() instanceof XmlAttribute attr)) {
      return false;
    }
    XmlTag tag = attr.getParent();
    if (tag == null) {
      return false;
    }
    XmlDeclarationDescriptor descriptor = getDeclarationDescriptor();
    return attr.getLocalName().equals(descriptor.getIdentifierAttribute())
           && descriptor.getTagNames().contains(tag.getLocalName());
  }

  default boolean isUsageAttribute(XmlAttributeValue attributeValue) {
    if (!(attributeValue.getParent() instanceof XmlAttribute attr)) {
      return false;
    }
    XmlTag tag = attr.getParent();
    if (tag == null) {
      return false;
    }
    PsiFile file = attributeValue.getContainingFile();
    if (file == null) {
      return false;
    }
    VirtualFile virtualFile = file.getVirtualFile();
    if (virtualFile == null) {
      return false;
    }
    String filePath = virtualFile.getPath();
    return ContainerUtil.exists(getUsageDescriptors(), descriptor ->
      attr.getLocalName().equals(descriptor.getReferenceAttribute())
      && (descriptor.getTagNames().contains("#all") || descriptor.getTagNames().contains(tag.getLocalName()))
      && filePath.contains(descriptor.getDirectoryPath()));
  }
}