// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.core;

import java.util.Set;

public final class XmlUsageDescriptor {

  private final String directoryPath;
  private final String filePattern;
  private final Set<String> tagNames;
  private final String referenceAttribute;

  public XmlUsageDescriptor(String directoryPath, String filePattern, Set<String> tagNames, String referenceAttribute) {
    this.directoryPath = directoryPath;
    this.filePattern = filePattern;
    this.tagNames = tagNames;
    this.referenceAttribute = referenceAttribute;
  }

  public XmlUsageDescriptor(String directoryPath, Set<String> tagNames, String referenceAttribute) {
    this(directoryPath, "*.xml", tagNames, referenceAttribute);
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

  public String getReferenceAttribute() {
    return referenceAttribute;
  }

}
