
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Locator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.MinLength;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.NonEmpty;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Number;

import javax.xml.bind.annotation.*;

/**
 * <p>Java class for commandWithLocator complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="commandWithLocator"&gt;
 *   &lt;complexContent&gt;
 *     &lt;extension base="{http://www.knubisoft.com/testlum/testing/model/scenario}abstractUiCommand"&gt;
 *       &lt;attribute name="locatorStrategy" type="{http://www.knubisoft.com/testlum/testing/model/scenario}locatorStrategy" default="locatorId" /&gt;
 *       &lt;attribute name="locator" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString" /&gt;
 *     &lt;/extension&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "commandWithLocator")
@XmlSeeAlso({
    Clickable.class,
    Visible.class,
    AssertChecked.class,
    AssertPresent.class,
    Click.class,
    DoubleClick.class,
    Hover.class,
    Input.class,
    DropDown.class,
    Clear.class,
    ScrollTo.class
})
public abstract class CommandWithLocator
    extends AbstractUiCommand
{

    @XmlAttribute(name = "locatorStrategy")
    protected LocatorStrategy locatorStrategy;
    @NonEmpty(errorMsg = "Locator should not be empty")
    @Locator(errorMsg = "Provided locator doesn't exist")
    @XmlAttribute(name = "locator", required = true)
    protected String locator;
    @MinLength(value = 10, errorMsg = "Comment should consist of at least 10 symbols")
    @XmlAttribute(name = "comment", required = true)
    protected String comment;
    @Number(min = 1, errorMsg = "Threshold should be a positive integer")
    @XmlAttribute(name = "threshold")
    protected Integer threshold;
    @XmlAttribute(name = "condition")
    protected String condition;

    /**
     * Gets the value of the locatorStrategy property.
     * 
     * @return
     *     possible object is
     *     {@link LocatorStrategy }
     *     
     */
    public LocatorStrategy getLocatorStrategy() {
        if (locatorStrategy == null) {
            return LocatorStrategy.LOCATOR_ID;
        } else {
            return locatorStrategy;
        }
    }

    /**
     * Sets the value of the locatorStrategy property.
     * 
     * @param value
     *     allowed object is
     *     {@link LocatorStrategy }
     *     
     */
    public void setLocatorStrategy(LocatorStrategy value) {
        this.locatorStrategy = value;
    }

    /**
     * Gets the value of the locator property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getLocator() {
        return locator;
    }

    /**
     * Sets the value of the locator property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setLocator(String value) {
        this.locator = value;
    }

  /**
   * Gets the value of the comment property.
   *
   * @return
   *     possible object is
   *     {@link String }
   *
   */
  @Override
  public String getComment() {
    return comment;
  }

  /**
   * Sets the value of the comment property.
   *
   * @param value
   *     allowed object is
   *     {@link String }
   *
   */
  @Override
  public void setComment(String value) {
    this.comment = value;
  }

  /**
   * Gets the value of the threshold property.
   *
   * @return
   *     possible object is
   *     {@link Integer }
   *
   */
  @Override
  public Integer getThreshold() {
    return threshold;
  }

  /**
   * Sets the value of the threshold property.
   *
   * @param value
   *     allowed object is
   *     {@link Integer }
   *
   */
  @Override
  public void setThreshold(Integer value) {
    this.threshold = value;
  }

  /**
   * Gets the value of the condition property.
   *
   * @return
   *     possible object is
   *     {@link String }
   *
   */
  @Override
  public String getCondition() {
    return condition;
  }

  /**
   * Sets the value of the condition property.
   *
   * @param value
   *     allowed object is
   *     {@link String }
   *
   */
  @Override
  public void setCondition(String value) {
    this.condition = value;
  }

}
