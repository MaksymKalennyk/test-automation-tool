
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.PaletteConfig;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.numeration.CountChildrenAsScenarioStep;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Alias;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.PatternMatch;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.PaletteTab;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.TabConfig;

import javax.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;


/**
 * <p>Java class for redis complex type.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="redis"&gt;
 *   &lt;complexContent&gt;
 *     &lt;extension base="{http://www.knubisoft.com/testlum/testing/model/scenario}abstractCommand"&gt;
 *       &lt;sequence&gt;
 *         &lt;element name="query" type="{http://www.knubisoft.com/testlum/testing/model/scenario}redisQuery" maxOccurs="unbounded"/&gt;
 *       &lt;/sequence&gt;
 *       &lt;attribute name="alias" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}aliasPattern" /&gt;
 *       &lt;attribute name="file" use="required" type="{http://www.knubisoft.com/testlum/testing/model/scenario}expectedPattern" /&gt;
 *     &lt;/extension&gt;
 *   &lt;/complexContent&gt;
 * &lt;/complexType&gt;
 * </pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "redis", propOrder = {
    "query"
})
@CountChildrenAsScenarioStep
@PaletteConfig(showChildren = true)
@TabConfig(PaletteTab.DATABASES)
public class Redis
  extends AbstractCommand
{

    @XmlElement(required = true)
    protected List<RedisQuery> query;
    @Alias(tagName = {"redis"}, errorMsg = "Alias is not present as integration")
    @PatternMatch(value = "[a-zA-Z_\\-/\\d]+", errorMsg = "Alias is not valid")
    @XmlAttribute(name = "alias", required = true)
    protected String alias;
    @PatternMatch(value = "expected_\\d+\\.json", errorMsg = "Expected file is not valid")
    @XmlAttribute(name = "file", required = true)
    protected String file;

    /**
     * Gets the value of the query property.
     * 
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the query property.
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getQuery().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link RedisQuery }
     * 
     * 
     */
    public List<RedisQuery> getQuery() {
        if (query == null) {
            query = new ArrayList<RedisQuery>();
        }
        return this.query;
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

}
