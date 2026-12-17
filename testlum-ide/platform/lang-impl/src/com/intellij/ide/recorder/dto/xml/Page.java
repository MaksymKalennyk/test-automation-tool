// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.xml;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;

@XmlRootElement
public class Page {
  private String xmlnsXsi;
  private String xmlns;
  private String xsiSchemaLocation;
  private Details details;
  private List<Include> includes;
  private Locators locators;

  public Page() {
  }

  public Page(String xmlnsXsi, String xmlns, String xsiSchemaLocation) {
    this.xmlnsXsi = xmlnsXsi;
    this.xmlns = xmlns;
    this.xsiSchemaLocation = xsiSchemaLocation;
  }

  public String getXmlnsXsi() {
    return xmlnsXsi;
  }

  @XmlAttribute(name = "xmlns:xsi")
  public void setXmlnsXsi(String xmlnsXsi) {
    this.xmlnsXsi = xmlnsXsi;
  }

  public String getXmlns() {
    return xmlns;
  }

  @XmlAttribute
  public void setXmlns(String xmlns) {
    this.xmlns = xmlns;
  }

  public String getXsiSchemaLocation() {
    return xsiSchemaLocation;
  }

  @XmlAttribute(name = "xsi:schemaLocation")
  public void setXsiSchemaLocation(String xsiSchemaLocation) {
    this.xsiSchemaLocation = xsiSchemaLocation;
  }

  @XmlElement
  public Details getDetails() {
    return details;
  }

  public void setDetails(Details details) {
    this.details = details;
  }

  public List<Include> getIncludes() {
    return includes;
  }

  @XmlElement(name = "include")
  public void setIncludes(List<Include> includes) {
    this.includes = includes;
  }

  public Locators getLocators() {
    return locators;
  }

  @XmlElement
  public void setLocators(Locators locators) {
    this.locators = locators;
  }
}
