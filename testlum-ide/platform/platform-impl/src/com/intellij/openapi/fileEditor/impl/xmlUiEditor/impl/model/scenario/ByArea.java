
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.NonEmpty;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Number;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;
import javax.xml.bind.annotation.XmlSchemaType;
import java.math.BigInteger;

/**
 * <p>Java class for byArea complex type.
 *
 * <p>The following schema fragment specifies the expected content contained within this class.
 *
 * <pre>
 * &lt;complexType name="byArea"&gt;
 *   &lt;complexContent&gt;
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType"&gt;
 *       &lt;attribute name="x" use="required" type="{http://www.w3.org/2001/XMLSchema}nonNegativeInteger" /&gt;
 *       &lt;attribute name="y" use="required" type="{http://www.w3.org/2001/XMLSchema}nonNegativeInteger" /&gt;
 *       &lt;attribute name="width" use="required" type="{http://www.w3.org/2001/XMLSchema}nonNegativeInteger" /&gt;
 *       &lt;attribute name="height" use="required" type="{http://www.w3.org/2001/XMLSchema}nonNegativeInteger" /&gt;
 *     &lt;/restriction&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 *
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "byArea")
public class ByArea {

    @XmlAttribute(name = "x", required = true)
    @XmlSchemaType(name = "nonNegativeInteger")
    @NonEmpty(errorMsg = "X coordinate should not be empty")
    @Number(min = 0, errorMsg = "X coordinate should be positive number")
    protected BigInteger x;
    @XmlAttribute(name = "y", required = true)
    @XmlSchemaType(name = "nonNegativeInteger")
    @NonEmpty(errorMsg = "Y coordinate should not be empty")
    @Number(min = 0, errorMsg = "Y coordinate should be positive number")
    protected BigInteger y;
    @XmlAttribute(name = "width", required = true)
    @XmlSchemaType(name = "nonNegativeInteger")
    @NonEmpty(errorMsg = "Width should not be empty")
    @Number(min = 0, errorMsg = "Width should be positive number")
    protected BigInteger width;
    @XmlAttribute(name = "height", required = true)
    @XmlSchemaType(name = "nonNegativeInteger")
    @NonEmpty(errorMsg = "Height should not be empty")
    @Number(min = 0, errorMsg = "Height should be positive number")
    protected BigInteger height;

    /**
     * Gets the value of the x property.
     *
     * @return
     *     possible object is
     *     {@link BigInteger }
     *
     */
    public BigInteger getX() {
    return x;
  }

    /**
     * Sets the value of the x property.
     *
     * @param value
     *     allowed object is
     *     {@link BigInteger }
     *
     */
    public void setX(BigInteger value) {
    this.x = value;
  }

    /**
     * Gets the value of the y property.
     *
     * @return
     *     possible object is
     *     {@link BigInteger }
     *
     */
    public BigInteger getY() {
    return y;
  }

    /**
     * Sets the value of the y property.
     *
     * @param value
     *     allowed object is
     *     {@link BigInteger }
     *
     */
    public void setY(BigInteger value) {
    this.y = value;
  }

    /**
     * Gets the value of the width property.
     *
     * @return
     *     possible object is
     *     {@link BigInteger }
     *
     */
    public BigInteger getWidth() {
    return width;
  }

    /**
     * Sets the value of the width property.
     *
     * @param value
     *     allowed object is
     *     {@link BigInteger }
     *
     */
    public void setWidth(BigInteger value) {
    this.width = value;
  }

    /**
     * Gets the value of the height property.
     *
     * @return
     *     possible object is
     *     {@link BigInteger }
     *
     */
    public BigInteger getHeight() {
    return height;
  }

    /**
     * Sets the value of the height property.
     *
     * @param value
     *     allowed object is
     *     {@link BigInteger }
     *
     */
    public void setHeight(BigInteger value) {
      this.height = value;
    }

}
