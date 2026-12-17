// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.utils.ConfigResourcesUtil;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl.*;
import com.intellij.openapi.observable.properties.GraphProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.ConfigResourcesConstants.*;

public class XmlSampleConfigurator {

  private final ConfigCollector configCollector;
  private final GraphProperty<Boolean> sampleEnabledSupplier;

  private final Map<Function<ConfigCollector, Boolean>, AbstractConfigModifier> integrationConfigModifiers = Map.of(
    collector -> !collector.getApiConfigs().isEmpty(), new ApiConfigModifier(),
    collector -> !collector.getDbConfigs().isEmpty(), new DbConfigModifier(),
    collector -> !collector.getMessagingConfigs().isEmpty(), new MessagingConfigModifier(),
    collector -> !collector.getQueueConfigs().isEmpty(), new QueueConfigModifier(),
    collector -> !collector.getAwsConfigs().isEmpty(), new AwsConfigModifier(),
    collector -> !collector.getSearchingConfigs().isEmpty(), new SearchingConfigModifier(),
    collector -> !collector.getAiConfigs().isEmpty(), new AiConfigModifier()
  );

  private final Map<Function<ConfigCollector, Boolean>, AbstractConfigModifier> uiConfigModifiers = new LinkedHashMap<>();

  public XmlSampleConfigurator(ConfigCollector configCollector, @Nullable GraphProperty<@NotNull Boolean> sampleEnabledSupplier) {
    this.configCollector = configCollector;
    this.sampleEnabledSupplier = sampleEnabledSupplier;
    uiConfigModifiers.put(collector -> collector.getWebCommonUiFormData() != null, new WebUiConfigModifier());
    uiConfigModifiers.put(collector -> collector.getMobileBrowserCommonUiFormData() != null, new MobileBrowserConfigModifier());
    uiConfigModifiers.put(collector -> collector.getNativeCommonUiFormData() != null, new NativeConfigModifier());
    uiConfigModifiers.put(collector -> collector.getBrowserStackLoginData() != null, new BrowserStackLoginConfigModifier());
  }

  public void modifyConfigFiles(List<Path> files){
    Path integrationConfigPath = ConfigResourcesUtil.findPathEndingWith(files, INTEGRATION_XML_PATH);
    Document integrationConfigDocument = ConfigResourcesUtil.getDocumentFromPath(integrationConfigPath);

    Path uiConfigPath = ConfigResourcesUtil.findPathEndingWith(files, UI_XML_PATH);
    Document uiConfigDocument = ConfigResourcesUtil.getDocumentFromPath(uiConfigPath);

    removeSampleDataIfRequired(integrationConfigDocument, uiConfigDocument);
    if (integrationConfigDocument != null) {
      updateIntegrationXmlFile(integrationConfigDocument, integrationConfigPath);
    }
    if (uiConfigDocument != null) {
      updateUiXmlFile(uiConfigDocument, uiConfigPath);
    }
  }

  private void removeSampleDataIfRequired(Document integrationConfigDocument, Document uiConfigDocument) {
    if (sampleEnabledSupplier != null) {
      boolean shouldCustomConfigBeAdded = Stream.concat(
          integrationConfigModifiers.keySet().stream(),
          uiConfigModifiers.keySet().stream()
        )
        .anyMatch(k -> k.apply(configCollector));
      if (shouldCustomConfigBeAdded && !sampleEnabledSupplier.get()) {
        removeSampleData(integrationConfigDocument);
        removeSampleData(uiConfigDocument);
      }
    }
  }

  private void removeSampleData(Document configDocument) {
    if (configDocument != null) {
      Element rootElement = configDocument.getDocumentElement();
      if (rootElement != null) {
        IntStream.iterate(rootElement.getChildNodes().getLength() - 1,
                          i -> i >= 0, i -> i - 1)
          .mapToObj(i -> rootElement.getChildNodes().item(i))
          .filter(child -> child.getNodeType() == Node.ELEMENT_NODE)
          .forEach(rootElement::removeChild);
      }
    }
  }

  private void updateIntegrationXmlFile(Document document, Path integrationXmlFile) {
    applyGenerator(integrationConfigModifiers, document);
    ConfigResourcesUtil.writeDocumentToFile(document, integrationXmlFile);
  }

  private void updateUiXmlFile(Document document, Path uiXmlFile) {
    applyGenerator(uiConfigModifiers, document);
    ConfigResourcesUtil.writeDocumentToFile(document, uiXmlFile);
  }

  private void applyGenerator(Map <Function<ConfigCollector, Boolean>, AbstractConfigModifier> configModifiers, Document document) {
    for (Map.Entry<Function<ConfigCollector, Boolean>, AbstractConfigModifier> entry : configModifiers.entrySet()) {
      if (entry.getKey().apply(configCollector)) {
        entry.getValue().apply(document, configCollector);
      }
    }
  }
}
