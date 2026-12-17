// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.BrowserStackLoginData;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.AbstractConfigModifier;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.XmlElementConsumer;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.List;

public class BrowserStackLoginConfigModifier extends AbstractConfigModifier {

  private final List<XmlElementConsumer<BrowserStackLoginData>> xmlTagsConsumers = List.of(
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.username"), config.getUsername(), node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.accessKey"), config.getAccessKey(), node, document)
  );

  @Override
  public void apply(Document document, ConfigCollector configCollector) {
    BrowserStackLoginData config = configCollector.getBrowserStackLoginData();
    if (config != null && !StringUtil.isEmpty(config.getUsername()) && !StringUtil.isEmpty(config.getAccessKey())) {
      Node node = getExistingParentNode(document, config.getBrowserStackLogin().getTagName());
      xmlTagsConsumers.forEach(c -> c.consume(config, node, document));
    }
  }
}
