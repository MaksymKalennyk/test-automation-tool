// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.entity;

import com.intellij.util.containers.ContainerUtil;

public enum LocatorsFileType {

  COMPONENT("component"), PAGE("page");

  LocatorsFileType(String rootTagName) {
    this.rootTagName = rootTagName;
  }

  private final String rootTagName;

  public String getRootTagName() {
    return rootTagName;
  }

  public static LocatorsFileType fromRootTagName(String tagName) {
    return ContainerUtil.find(values(), type -> type.rootTagName.equals(tagName));
  }

}
