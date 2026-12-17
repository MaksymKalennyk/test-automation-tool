// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.types;

import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;
import com.intellij.util.xml.customReferences.core.XmlDeclarationDescriptor;
import com.intellij.util.xml.customReferences.core.XmlUsageDescriptor;

import java.util.List;
import java.util.Set;

public class LocatorCrossReferenceType implements XmlCrossReferenceType {

  @Override
  public String getTypeId() {
    return CrossReferenceType.LOCATOR.getTypeId();
  }

  @Override
  public String getDisplayName() {
    return "Locator";
  }

  @Override
  public XmlDeclarationDescriptor getDeclarationDescriptor() {
    return new XmlDeclarationDescriptor(
      "locators",
      Set.of("locator"),
      TestlumAttributeNamesBundle.message("locatorId.attribute")
    );
  }

  @Override
  public List<XmlUsageDescriptor> getUsageDescriptors() {
    return List.of(
      new XmlUsageDescriptor(
        "scenarios",
        Set.of("#all"),
        TestlumAttributeNamesBundle.message("locator.attribute")
      ),
      new XmlUsageDescriptor(
        "scenarios",
        Set.of("#all"),
        TestlumAttributeNamesBundle.message("fromLocator.attribute")
      ),
      new XmlUsageDescriptor(
        "scenarios",
        Set.of("#all"),
        TestlumAttributeNamesBundle.message("toLocator.attribute")
      )
    );
  }
}