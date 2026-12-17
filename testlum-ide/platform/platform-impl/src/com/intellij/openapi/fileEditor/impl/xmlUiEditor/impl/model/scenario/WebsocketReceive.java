
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.XmlTreeConfig;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.MinLength;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.NonEmpty;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Number;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.PatternMatch;

import javax.xml.bind.annotation.*;
import java.math.BigInteger;

/**
 * <p>Java class for websocketReceive complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="websocketReceive"&gt;
 *   &lt;complexContent&gt;
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType"&gt;
 *       &lt;choice&gt;
 *         &lt;element name="message" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString"/&gt;
 *         &lt;element name="file" type="{http://www.knubisoft.com/testlum/testing/model/scenario}expectedPattern"/&gt;
 *       &lt;/choice&gt;
 *       &lt;attribute name="comment" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}stringMin10" /&gt;
 *       &lt;attribute name="topic" type="{http://www.knubisoft.com/testlum/testing/model/scenario}endpointPattern" /&gt;
 *       &lt;attribute name="limit" type="{http://www.w3.org/2001/XMLSchema}positiveInteger" /&gt;
 *       &lt;attribute name="timeoutMillis" type="{http://www.w3.org/2001/XMLSchema}long" default="0" /&gt;
 *     &lt;/restriction&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "websocketReceive", propOrder = {
    "message",
    "file"
})
@XmlTreeConfig(showChildren = false)
public class WebsocketReceive {
    @NonEmpty(errorMsg = "Message should not be empty")
    protected String message;
    @PatternMatch(value = "expected_\\d+\\.json", errorMsg = "Expected file is not valid")
    protected String file;
    @MinLength(value = 10, errorMsg = "Comment should consist of at least 10 symbols")
    @XmlAttribute(name = "comment", required = true)
    protected String comment;
    @PatternMatch(value = "(^$|/[^/].+)", errorMsg = "Endpoint is not valid")
    @XmlAttribute(name = "topic")
    protected String topic;
    @Number(min = 0, errorMsg = "Limit should be a positive integer")
    @XmlAttribute(name = "limit")
    @XmlSchemaType(name = "positiveInteger")
    protected BigInteger limit;
    @Number(min = 0, errorMsg = "Timeout should be a positive integer")
    @XmlAttribute(name = "timeoutMillis")
    protected Long timeoutMillis;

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
     * Gets the value of the file property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getFile() {
        return file;
    }

    /**
     * Sets the value of the file property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setFile(String value) {
        this.file = value;
    }

    /**
     * Gets the value of the comment property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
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
    public void setComment(String value) {
        this.comment = value;
    }

    /**
     * Gets the value of the topic property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTopic() {
        return topic;
    }

    /**
     * Sets the value of the topic property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTopic(String value) {
        this.topic = value;
    }

    /**
     * Gets the value of the limit property.
     * 
     * @return
     *     possible object is
     *     {@link BigInteger }
     *     
     */
    public BigInteger getLimit() {
        return limit;
    }

    /**
     * Sets the value of the limit property.
     * 
     * @param value
     *     allowed object is
     *     {@link BigInteger }
     *     
     */
    public void setLimit(BigInteger value) {
        this.limit = value;
    }

    /**
     * Gets the value of the timeoutMillis property.
     * 
     * @return
     *     possible object is
     *     {@link Long }
     *     
     */
    public long getTimeoutMillis() {
        if (timeoutMillis == null) {
            return  0L;
        } else {
            return timeoutMillis;
        }
    }

    /**
     * Sets the value of the timeoutMillis property.
     * 
     * @param value
     *     allowed object is
     *     {@link Long }
     *     
     */
    public void setTimeoutMillis(Long value) {
        this.timeoutMillis = value;
    }

}
