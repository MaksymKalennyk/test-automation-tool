// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.xml;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import java.util.ArrayList;
import java.util.List;


public class Locator {

    private String locatorId;
    private List<String> xpath;
    private List<String> id;
    private List<String> cssSelector;
    private List<String> className;
    private List<String> text;

    public String getLocatorId() {
        return locatorId;
    }

    @XmlAttribute
    public void setLocatorId(String locatorId) {
        this.locatorId = locatorId;
    }

    public List<String> getXpath() {
        if (xpath == null) {
            return List.of();
        }
        return new ArrayList<>(xpath);
    }

    @XmlElement
    public void setXpath(List<String> xpath) {
        this.xpath = xpath;
    }

    public List<String> getId() {
        if (id == null) {
            return List.of();
        }
        return new ArrayList<>(id);
    }

    @XmlElement
    public void setId(List<String> id) {
        this.id = id;
    }

    public List<String> getCssSelector() {
        if (cssSelector == null) {
            return List.of();
        }
        return new ArrayList<>(cssSelector);
    }

    @XmlElement
    public void setCssSelector(List<String> cssSelector) {
        this.cssSelector = cssSelector;
    }

    public List<String> getClassName() {
        if (className == null) {
            return List.of();
        }
        return new ArrayList<>(className);
    }

    @XmlElement
    public void setClassName(List<String> className) {
        this.className = className;
    }

    public List<String> getText() {
        if (text == null) {
            return List.of();
        }
        return new ArrayList<>(text);
    }

    @XmlElement
    public void setText(List<String> text) {
        this.text = text;
    }
}
