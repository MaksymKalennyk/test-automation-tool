// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.messaging.MessagingFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.messaging.MessagingTool;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.AbstractConfigModifier;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.XmlElementConsumer;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.List;
import java.util.Map;

public class MessagingConfigModifier extends AbstractConfigModifier {

  private final List<XmlElementConsumer<MessagingFormData>> xmlCommonTagsConsumers = List.of(
    (config, messagingNode, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(config.isEnabled()), messagingNode),
    (config, messagingNode, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.alias"), config.getAlias(), messagingNode)
  );

  private final Map<MessagingTool, List<XmlElementConsumer<MessagingFormData>>> xmlTypedTagsConsumers = Map.of(
    MessagingTool.SENDGRID, List.of(
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.api.key"), config.getApiKey(), messagingNode, document)
    ),
    MessagingTool.SES, List.of(
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.region"), config.getRegion(), messagingNode, document),
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.endpoint"), config.getEndpoint(), messagingNode, document),
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.accessKeyId"), config.getAccessKeyId(), messagingNode, document),
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.secretAccessKey"), config.getSecretAccessKey(), messagingNode, document)
    ),
    MessagingTool.SMTP, List.of(
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.host"), config.getHost(), messagingNode, document),
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.port"), config.getPort(), messagingNode, document),
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.username"), config.getUsername(), messagingNode, document),
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.password"), config.getPassword(), messagingNode, document),
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.smtp.auth"), String.valueOf(config.isSmtpAuth()), messagingNode, document),
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.smtp.starttlsEnable"), String.valueOf(config.isSmtpStarttlsEnable()), messagingNode, document)
    ),
    MessagingTool.TWILIO, List.of(
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.account.sid"), config.getAccountSid(), messagingNode, document),
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.auth.token"), config.getAuthToken(), messagingNode, document),
      (config, messagingNode, document) -> createNode(TestlumNodeNamesBundle.message("node.twilio.number"), config.getTwilioNumber(), messagingNode, document)
    )
  );

  @Override
  public void apply(Document document, ConfigCollector configCollector) {
    configCollector.getMessagingConfigs().forEach(messagingConfig -> {
      MessagingTool messagingTool = messagingConfig.getMessagingTool();
      Node messagingNode = getExistingParentNode(document, messagingTool.getTagName());
      Node newNode = document.createElement(messagingTool.getConfigTagName());
      messagingNode.appendChild(newNode);
      xmlCommonTagsConsumers.forEach(c -> c.consume(messagingConfig, newNode, document));
      xmlTypedTagsConsumers.get(messagingTool).forEach(c -> c.consume(messagingConfig, newNode, document));
    });
  }
}
