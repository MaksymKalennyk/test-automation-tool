// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.xml;

import javax.xml.bind.annotation.XmlElement;
import java.util.List;

public class Locators {

    private List<Locator> locator;

    public Locators(List<Locator> locator) {
        this.locator = locator;
    }

    public List<Locator> getLocator() {
        return locator;
    }

    @XmlElement
    public void setLocator(List<Locator> locator) {
        this.locator = locator;
    }
}
