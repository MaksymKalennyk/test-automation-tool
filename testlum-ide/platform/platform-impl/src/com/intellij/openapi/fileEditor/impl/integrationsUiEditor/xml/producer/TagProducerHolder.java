// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.producer;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.*;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.producer.impl.*;
import org.w3c.dom.Node;

import java.util.Map;
import java.util.function.BiConsumer;

public class TagProducerHolder {

  private static final Map<Class<? extends UiTagSelectable>, BiConsumer<UiTagSelectable, Node>> TAG_PRODUCERS = Map.of(
    DatabaseTag.class, (tag, node) -> DatabaseTagProducer.produceDefaultsForNode((DatabaseTag)tag, node),
    AwsTag.class, (tag, node) -> AwsTagProducer.produceDefaultsForNode(node),
    MessagingTag.class, (tag, node) -> MessagingTagProducer.produceDefaultsForNode((MessagingTag)tag, node),
    QueueTag.class, (tag, node) -> QueueTagProducer.produceDefaultsForNode((QueueTag)tag, node),
    SearchingTag.class, (tag, node) -> SearchingTagProducer.produceDefaultsForNode(node),
    ApiTag.class, (tag, node) -> ApiTagProducer.produceDefaultsForNode((ApiTag)tag, node)
  );

  public static void setDefaultsForNode(UiTagSelectable tag, Node node) {
    BiConsumer<UiTagSelectable, Node> sampleProducer = TAG_PRODUCERS.get(tag.getClass());
    if (sampleProducer != null) {
      sampleProducer.accept(tag, node);
    }
  }
}
