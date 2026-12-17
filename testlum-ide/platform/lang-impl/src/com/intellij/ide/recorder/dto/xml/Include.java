// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.xml;

import javax.xml.bind.annotation.XmlAttribute;

public class Include {

  private String component;

  public String getComponent() {
    return component;
  }

  @XmlAttribute
  public void setComponent(String component) {
    this.component = component;
  }
}
