// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.integrations;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.integrations.IntegrationsMapHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.warnings.WarningMessageUtil;
import com.intellij.openapi.project.Project;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumIdeBundle;
import org.w3c.dom.Element;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class IntegrationsXmlHelper {

  public static Optional<String> getAliasValueFromIntegration(final String xmlTagName, final Project project) {
    String wrapperTagForIntegration = IntegrationXMLMappings.INTEGRATION_MAPPING_CHILD_TO_WRAPPER.get(xmlTagName);
    Optional<String> defaultAliasForTag = Optional.of("DEFAULT");
    if (wrapperTagForIntegration != null) {
      Map<String, List<Element>> mapWrapperTagToChildIntegrations = IntegrationsMapHolder.getAliasMap();
      List<Element> elements = mapWrapperTagToChildIntegrations.get(wrapperTagForIntegration);
      if (elements == null || elements.isEmpty()){
        WarningMessageUtil.processWarningMessage(project, TestlumIdeBundle.message("integration.enabled.missing.warning"));
        return defaultAliasForTag;
      }
      String element = findIntegrationWithEnabledAlias(elements);
      defaultAliasForTag = Optional.of(element);
    }
    return defaultAliasForTag;
  }

  private static String findIntegrationWithEnabledAlias(List<Element> elements) {
    boolean isDefaultEnabled = elements.stream()
      .filter(element -> "true".equals(element.getAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"))))
      .anyMatch(element -> "DEFAULT".equals(element.getAttribute(TestlumAttributeNamesBundle.message("attribute.alias"))));
    if (isDefaultEnabled) {
      return "DEFAULT";
    }

    for (Element element : elements){
      if ("true".equals(element.getAttribute(TestlumAttributeNamesBundle.message("attribute.enabled")))){
        return element.getAttribute(TestlumAttributeNamesBundle.message("attribute.alias"));
      }
    }
    return elements.get(0).getAttribute(TestlumAttributeNamesBundle.message("attribute.alias"));
  }
}
