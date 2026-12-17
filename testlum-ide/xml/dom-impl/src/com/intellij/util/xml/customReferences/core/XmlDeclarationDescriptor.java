// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.core;

import java.util.Set;

public final class XmlDeclarationDescriptor {

  private final String directoryPath;
  private final String filePattern;
  private final Set<String> tagNames;
  private final String identifierAttribute;

  public XmlDeclarationDescriptor(String directoryPath, String filePattern, Set<String> tagNames, String identifierAttribute) {
    this.directoryPath = directoryPath;
    this.filePattern = filePattern;
    this.tagNames = tagNames;
    this.identifierAttribute = identifierAttribute;
  }

  public XmlDeclarationDescriptor(String directoryPath, Set<String> tagNames, String identifierAttribute) {
    this(directoryPath, "*.xml", tagNames, identifierAttribute);
  }

  public String getDirectoryPath() {
    return directoryPath;
  }

  public String getFilePattern() {
    return filePattern;
  }

  public Set<String> getTagNames() {
    return tagNames;
  }

  public String getIdentifierAttribute() {
    return identifierAttribute;
  }

}
