
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.XmlTreeConfig;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Alias;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.NonEmpty;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.PatternMatch;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.PaletteTab;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.TabConfig;

import javax.xml.bind.annotation.*;


/**
 * <p>Java class for twilio complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="twilio"&gt;
 *   &lt;complexContent&gt;
 *     &lt;extension base="{http://www.knubisoft.com/testlum/testing/model/scenario}abstractCommand"&gt;
 *       &lt;sequence&gt;
 *         &lt;element name="message" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString"/&gt;
 *       &lt;/sequence&gt;
 *       &lt;attribute name="alias" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}aliasPattern" /&gt;
 *       &lt;attribute name="destinationPhoneNumber" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString" /&gt;
 *     &lt;/extension&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "twilio", propOrder = {
    "message"
})
@XmlTreeConfig(showChildren = false)
@TabConfig(PaletteTab.MESSAGING)
public class Twilio
  extends AbstractCommand
{
    @NonEmpty(errorMsg = "Message should not be empty")
    @XmlElement(required = true)
    protected String message;
    @Alias(tagName = {"twilio"}, errorMsg = "Alias is not present as integration")
    @PatternMatch(value = "[a-zA-Z_\\-/\\d]+", errorMsg = "Alias is not valid")
    @XmlAttribute(name = "alias", required = true)
    protected String alias;
    @NonEmpty(errorMsg = "Phone number should not be empty")
    @PatternMatch(value = "^\\+[1-9]\\d{7,14}$", errorMsg = "Phone number should be in international format")
    @XmlAttribute(name = "destinationPhoneNumber", required = true)
    protected String destinationPhoneNumber;

    /**
     * Gets the value of the message property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the value of the message property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setMessage(String value) {
        this.message = value;
    }

    /**
     * Gets the value of the alias property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getAlias() {
        return alias;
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
     * Gets the value of the destinationPhoneNumber property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDestinationPhoneNumber() {
        return destinationPhoneNumber;
    }

    /**
     * Sets the value of the destinationPhoneNumber property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDestinationPhoneNumber(String value) {
        this.destinationPhoneNumber = value;
    }

}
