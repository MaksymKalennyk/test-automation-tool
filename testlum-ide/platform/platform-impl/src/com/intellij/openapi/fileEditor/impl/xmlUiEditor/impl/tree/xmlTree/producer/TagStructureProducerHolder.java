// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.integrations.IntegrationsXmlHelper;
import com.intellij.openapi.project.Project;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.util.*;

public class TagStructureProducerHolder {
  private static final Map<String, TagStructureProducer> defaultTagStructureProducerMap = new HashMap<>();
  private static final DefaultTagStructurePopulator defaultTagStructurePopulator = new DefaultTagStructurePopulator();

  static {
    defaultTagStructureProducerMap.put("Http", new HttpDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Elasticsearch", new ElasticDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Mysql", new DbDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Oracle", new DbDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Postgres", new DbDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Mongo", new DbDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Dynamo", new DbDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Clickhouse", new DbDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("SqlDatabase", new DbDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Graphql", new GraphqlDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Lambda", new LambdaDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Websocket", new WebSocketDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("WebsocketStomp", new WebSocketStompDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Web", new WebDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Var", new VarDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Alert", new AlertDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Assert", new AssertDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("WebAssert", new AssertDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("NativeAssert", new AssertDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Repeat", new RepeatDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Scroll", new ScrollDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("WebRepeat", new RepeatDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("MobilebrowserRepeat", new RepeatDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("NativeRepeat", new RepeatDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("HotKey", new HotKeyDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Swipe", new SwipeNativeDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("SwipeNative", new SwipeNativeRepeatDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("SwipeElement", new SwipeElementDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("SwipePage", new SwipePageDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Mobilebrowser", new MobileBrowserDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Native", new NativeDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("UiWait", new UiWaitTagStructureProducer());
    defaultTagStructureProducerMap.put("Image", new ImageDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("MobileImage", new ImageDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("NativeImage", new ImageDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Ses", new SesDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("S3", new S3DefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Shell", new ShellDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Sendgrid", new SendgridDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Sqs", new SqsDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Rabbit", new RabbitDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Kafka", new KafkaDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Auth", new AuthDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("Redis", new RedisDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("RedisQuery", new RedisQueryDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("WebFullScreen", new FullScreenDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("SwitchToFrame", new SwitchToFrameDefaultTagStructureProducer());
    defaultTagStructureProducerMap.put("WebView", new WebViewTagStructureProducer());
    defaultTagStructureProducerMap.put("Smtp", new SmtpTagStructureProducer());
    defaultTagStructureProducerMap.put("Twilio", new TwilioTagStructureProducer());
    defaultTagStructureProducerMap.put("Migrate", new MigrateTagStructureProducer());
    defaultTagStructureProducerMap.put("Ai", new AiTagStructureProducer());
    defaultTagStructureProducerMap.put("UiAi", new AiTagStructureProducer());
  }

  public static Element getPopulatedXmlElement(final Tag<?> tag, final Node parentXmlElement, final Project project) {
    Document document = parentXmlElement.getOwnerDocument();
    Element xmlElement = document.createElement(tag.getXmlTagName());

    if (!hasStructureProducer(tag)) {
      populateWithDefault(tag, xmlElement, document);
      return xmlElement;
    }

    try {
      Element populated = tryProducePopulatedElement(tag, xmlElement, document, project);
      if (populated != null) {
        return populated;
      }
    } catch (Exception e) {
      System.err.printf("Error populating XML element for tag '%s': %s%n", tag.getName(), e.getMessage());
    }

    return xmlElement;
  }

  private static boolean hasStructureProducer(final Tag<?> tag) {
    return defaultTagStructureProducerMap.containsKey(tag.getName());
  }

  private static void populateWithDefault(final Tag<?> tag, final Element xmlElement, final Document document) {
    defaultTagStructurePopulator.populateTag(tag, xmlElement, document);
  }

  private static Element tryProducePopulatedElement(final Tag<?> tag, final Element xmlElement,
                                                    final Document document, final Project project) throws Exception {
    String tagName = tag.getName();
    if (TagUtils.isSwipeNativeTag(tag)) {
      tagName = TagUtils.getCorrectSwipeTagName(tag);
    }
    TagStructureProducer producer = defaultTagStructureProducerMap.get(tagName);

    String xmlTagName = "Migrate".equals(tag.getName()) ? "postgres" : tag.getXmlTagName();
    Optional<String> alias = IntegrationsXmlHelper.getAliasValueFromIntegration(xmlTagName, project);

    String tagXml = producer.produceDefaultTagStructure(xmlElement, alias);
    Document populatedDoc = DOMUtil.parseStringIntoDocument(tagXml);

    return (populatedDoc != null)
           ? (Element) document.importNode(populatedDoc.getDocumentElement(), true)
           : null;
  }
}
