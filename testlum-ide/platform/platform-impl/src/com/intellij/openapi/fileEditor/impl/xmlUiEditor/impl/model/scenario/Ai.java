// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.PaletteTab;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.TabConfig;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Alias;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.NonEmpty;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.PatternMatch;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

/**
 * <p>Java class for askAi complex type.
 *
 * <p>The following schema fragment specifies the expected content contained within this class.
 *
 * <pre>
 * &lt;complexType name="ai"&gt;
 *   &lt;complexContent&gt;
 *     &lt;extension base="{http://www.knubisoft.com/testlum/testing/model/scenario}abstractCommand"&gt;
 *       &lt;attribute name="alias" type="{http://www.knubisoft.com/testlum/testing/model/scenario}aliasPattern" default="DEFAULT" /&gt;
 *       &lt;attribute name="name" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString" /&gt;
 *       &lt;attribute name="prompt" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString" /&gt;
 *     &lt;/extension&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 *
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ai")
@TabConfig(PaletteTab.TESTLUM)
public class Ai
  extends AbstractCommand
{

  @Alias(tagName = {"ai"}, errorMsg = "Alias is not present as integration")
  @PatternMatch(value = "[a-zA-Z_\\-/\\d]+", errorMsg = "Alias is not valid")
  @XmlAttribute(name = "alias", required = true)
  protected String alias;
  @NonEmpty(errorMsg =  "Name should not be empty")
  @XmlAttribute(name = "name", required = true)
  protected String name;
  @NonEmpty(errorMsg =  "Prompt should not be empty")
  @XmlAttribute(name = "prompt", required = true)
  protected String prompt;

  /**
   * Gets the value of the alias property.
   *
   * @return
   *     possible object is
   *     {@link String }
   *
   */
  public String getAlias() {
    if (alias == null) {
      return "DEFAULT";
    } else {
      return alias;
    }
  }

  /**
   * Sets the value of the alias property.
   *
   * @param value
   *     allowed object is
   *     {@link String }
   *
   */
  public void setAlias(String value) {
    this.alias = value;
  }

  /**
   * Gets the value of the name property.
   *
   * @return
   *     possible object is
   *     {@link String }
   *
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the value of the name property.
   *
   * @param value
   *     allowed object is
   *     {@link String }
   *
   */
  public void setName(String value) {
    this.name = value;
  }

  /**
   * Gets the value of the prompt property.
   *
   * @return
   *     possible object is
   *     {@link String }
   *
   */
  public String getPrompt() {
    return prompt;
  }

  /**
   * Sets the value of the prompt property.
   *
   * @param value
   *     allowed object is
   *     {@link String }
   *
   */
  public void setPrompt(String value) {
    this.prompt = value;
  }

}


