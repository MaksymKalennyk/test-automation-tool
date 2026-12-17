
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.XmlTreeConfig;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.NonEmpty;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;


/**
 * <p>Java class for s3File complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="s3File"&gt;
 *   &lt;complexContent&gt;
 *     &lt;extension base="{http://www.knubisoft.com/testlum/testing/model/scenario}abstractCommand"&gt;
 *       &lt;choice&gt;
 *         &lt;element name="upload" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString"/&gt;
 *         &lt;element name="download" type="{http://www.knubisoft.com/testlum/testing/model/scenario}s3FileDownload"/&gt;
 *         &lt;element name="remove" type="{http://www.knubisoft.com/testlum/testing/model/scenario}s3FileRemove"/&gt;
 *       &lt;/choice&gt;
 *       &lt;attribute name="bucket" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString" /&gt;
 *       &lt;attribute name="key" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}nonEmptyString" /&gt;
 *     &lt;/extension&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "s3File", propOrder = {
    "upload",
    "download",
    "remove"
})
@XmlTreeConfig(showChildren = false)
public class S3File
  extends AbstractCommand
{
    @NonEmpty(errorMsg = "File should not be empty")
    protected String upload;
    protected S3FileDownload download;
    protected S3FileRemove remove;
    @NonEmpty(errorMsg = "Bucket should not be empty")
    @XmlAttribute(name = "bucket", required = true)
    protected String bucket;
    @NonEmpty(errorMsg = "Key should not be empty")
    @XmlAttribute(name = "key", required = true)
    protected String key;

    /**
     * Gets the value of the upload property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getUpload() {
        return upload;
    }

    /**
     * Sets the value of the upload property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setUpload(String value) {
        this.upload = value;
    }

    /**
     * Gets the value of the download property.
     * 
     * @return
     *     possible object is
     *     {@link S3FileDownload }
     *     
     */
    public S3FileDownload getDownload() {
        return download;
    }

    /**
     * Sets the value of the download property.
     * 
     * @param value
     *     allowed object is
     *     {@link S3FileDownload }
     *     
     */
    public void setDownload(S3FileDownload value) {
        this.download = value;
    }

    /**
     * Gets the value of the remove property.
     * 
     * @return
     *     possible object is
     *     {@link S3FileRemove }
     *     
     */
    public S3FileRemove getRemove() {
        return remove;
    }

    /**
     * Sets the value of the remove property.
     * 
     * @param value
     *     allowed object is
     *     {@link S3FileRemove }
     *     
     */
    public void setRemove(S3FileRemove value) {
        this.remove = value;
    }

    /**
     * Gets the value of the bucket property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getBucket() {
        return bucket;
    }

    /**
     * Sets the value of the bucket property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setBucket(String value) {
        this.bucket = value;
    }

    /**
     * Gets the value of the key property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getKey() {
        return key;
    }

    /**
     * Sets the value of the key property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setKey(String value) {
        this.key = value;
    }

}
