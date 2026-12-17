
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Alias;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.NonEmpty;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.PatternMatch;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.PaletteTab;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.TabConfig;

import javax.xml.bind.annotation.*;

/**
 * <p>Java class for smtp complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="smtp"&gt;
 *   &lt;complexContent&gt;
 *     &lt;extension base="{http://www.knubisoft.com/testlum/testing/model/scenario}abstractCommand"&gt;
 *       &lt;sequence&gt;
 *         &lt;element name="subject" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString"/&gt;
 *         &lt;element name="text" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString"/&gt;
 *       &lt;/sequence&gt;
 *       &lt;attribute name="alias" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}aliasPattern" /&gt;
 *       &lt;attribute name="recipientEmail" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString" /&gt;
 *     &lt;/extension&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "smtp", propOrder = {
    "subject",
    "text"
})
@TabConfig(PaletteTab.MESSAGING)
public class Smtp
  extends AbstractCommand
{
    @NonEmpty(errorMsg = "Subject should not be empty")
    @XmlElement(required = true)
    protected String subject;
    @NonEmpty(errorMsg = "Text should not be empty")
    @XmlElement(required = true)
    protected String text;
    @Alias(tagName = {"smtp"}, errorMsg = "Alias is not present as integration")
    @PatternMatch(value = "[a-zA-Z_\\-/\\d]+", errorMsg = "Alias is not valid")
    @XmlAttribute(name = "alias", required = true)
    protected String alias;
    @NonEmpty(errorMsg = "Recipient email should not be empty")
    @PatternMatch(value = "^(?=.{2,250}@.{2,250}$)[a-zA-Z0-9]+[.]{0,1}+([a-zA-Z0-9-_+][.]{0,1})+(\\.[a-z0-9-+_]+)*+[a-zA-Z0-9]+@[a-zA-Z0-9]+[a-zA-Z0-9-]+(\\.[a-zA-Z0-9]+)*(\\.[A-Za-z]{2,})$", errorMsg = "Recipient email should be a valid email")
    @XmlAttribute(name = "recipientEmail", required = true)
    protected String recipientEmail;

    /**
     * Gets the value of the subject property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Sets the value of the subject property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setSubject(String value) {
        this.subject = value;
    }

    /**
     * Gets the value of the text property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getText() {
        return text;
    }

    /**
     * Sets the value of the text property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setText(String value) {
        this.text = value;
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
     * Gets the value of the recipientEmail property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getRecipientEmail() {
        return recipientEmail;
    }

    /**
     * Sets the value of the recipientEmail property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setRecipientEmail(String value) {
        this.recipientEmail = value;
    }

}
