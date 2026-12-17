
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Locator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.NonEmpty;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for exclude complex type.
 *
 * <p>The following schema fragment specifies the expected content contained within this class.
 *
 * <pre>
 * &lt;complexType name="exclude"&gt;
 *   &lt;complexContent&gt;
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType"&gt;
 *       &lt;attribute name="locator" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString" /&gt;
 *       &lt;attribute name="locatorStrategy" type="{http://www.knubisoft.com/testlum/testing/model/scenario}locatorStrategy" default="locatorId" /&gt;
 *     &lt;/restriction&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 *
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "exclude", propOrder = {
  "byLocator",
  "byArea"
})
public class Exclude {

    protected ByLocator byLocator;

    protected ByArea byArea;

  /**
   * Gets the value of the byLocator property.
   *
   * @return
   *     possible object is
   *     {@link ByLocator }
   *
   */
  public ByLocator getByLocator() {
    return byLocator;
  }

  /**
   * Sets the value of the byLocator property.
   *
   * @param value
   *     allowed object is
   *     {@link ByLocator }
   *
   */
  public void setByLocator(ByLocator value) {
    this.byLocator = value;
  }

  /**
   * Gets the value of the byArea property.
   *
   * @return
   *     possible object is
   *     {@link ByArea }
   *
   */
  public ByArea getByArea() {
    return byArea;
  }

  /**
   * Sets the value of the byArea property.
   *
   * @param value
   *     allowed object is
   *     {@link ByArea }
   *
   */
  public void setByArea(ByArea value) {
    this.byArea = value;
  }

}
