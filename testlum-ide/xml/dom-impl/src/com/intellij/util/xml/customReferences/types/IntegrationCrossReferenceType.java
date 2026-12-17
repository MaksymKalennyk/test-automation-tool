// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.types;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.util.containers.ContainerUtil;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;
import com.intellij.util.xml.customReferences.core.XmlDeclarationDescriptor;
import com.intellij.util.xml.customReferences.core.XmlUsageDescriptor;
import com.intellij.util.xml.customReferences.util.CrossReferenceXmlUtil;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class IntegrationCrossReferenceType implements XmlCrossReferenceType {

  private static final Map<String, List<UiTagSelectable>> CONFIG_TAG_MAP = CrossReferenceXmlUtil.ALL_TAGS.stream()
    .collect(Collectors.groupingBy(UiTagSelectable::getConfigXmlName));

  private static final Set<String> DECLARATION_CONFIG_NAMES = CrossReferenceXmlUtil.ALL_TAGS.stream()
    .map(UiTagSelectable::getConfigXmlName)
    .collect(Collectors.toUnmodifiableSet());

  private static final Set<String> ALL_USAGE_TAG_NAMES = CrossReferenceXmlUtil.ALL_TAGS.stream()
    .flatMap(tag -> Arrays.stream(tag.getScenarioTagNames()))
    .collect(Collectors.toUnmodifiableSet());

  @Override
  public @NotNull String getTypeId() {
    return CrossReferenceType.INTEGRATION.getTypeId();
  }

  @Override
  public @NotNull String getDisplayName() {
    return "Integration";
  }

  @Override
  public @NotNull XmlDeclarationDescriptor getDeclarationDescriptor() {
    return new XmlDeclarationDescriptor(
      "config",
      "integration.xml",
      DECLARATION_CONFIG_NAMES,
      TestlumAttributeNamesBundle.message("attribute.alias")
    );
  }

  @Override
  public @NotNull List<XmlUsageDescriptor> getUsageDescriptors() {
    return List.of(
      new XmlUsageDescriptor(
        "scenarios",
        ALL_USAGE_TAG_NAMES,
        TestlumAttributeNamesBundle.message("attribute.alias")
      )
    );
  }

  @Override
  public boolean isDeclarationAttribute(@NotNull XmlAttributeValue attributeValue) {
    if (!(attributeValue.getParent() instanceof XmlAttribute attr)) {
      return false;
    }
    if (!TestlumAttributeNamesBundle.message("attribute.alias").equals(attr.getLocalName())) {
      return false;
    }
    XmlTag tag = attr.getParent();
    if (tag == null) {
      return false;
    }
    List<UiTagSelectable> uiTags = CONFIG_TAG_MAP.get(tag.getLocalName());
    if (uiTags == null) {
      return false;
    }
    XmlTag parent = tag.getParentTag();
    if (parent == null) {
      return false;
    }

    return ContainerUtil.exists(uiTags, c -> c.getIntegrationXmlName().equals(parent.getLocalName()));
  }
}