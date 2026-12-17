// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Scenario;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Web;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.WebRepeat;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Native;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.NativeRepeat;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Mobilebrowser;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.MobilebrowserRepeat;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.TagRenderer;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.*;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import static com.intellij.openapi.util.text.StringUtil.decapitalize;

/**
 * Provides tag renderers, tag icons and tags which were found by {@link com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.parser.JAXBModelParser}
 */
public class TagHolder {
  public static final String ROOT = "scenario";

  private static final Map<String, Supplier<TagRenderer>> tagRenderers = new HashMap<>();
  private static final Map<String, Icon> tagIcons = new HashMap<>();
  private static final Map<String, Tag<?>> tags = new HashMap<>();

  static {
    tagRenderers.put("Scenario", ScenarioRenderer::new);
    tagRenderers.put("Http", HttpRenderer::new);
    tagRenderers.put("Include", IncludeRenderer::new);
    tagRenderers.put("Overview", OverviewRenderer::new);
    tagRenderers.put("Settings", SettingsRenderer::new);
    tagRenderers.put("Var", VarRenderer::new);
    tagRenderers.put("BrowserTab", BrowserTabRenderer::new);
    tagRenderers.put("Alert", AlertRenderer::new);
    tagRenderers.put("WebVar", WebVarRenderer::new);
    tagRenderers.put("NativeVar", NativeVarRenderer::new);
    tagRenderers.put("Repeat", RepeatRenderer::new);
    tagRenderers.put("WebRepeat", WebRepeatRenderer::new);
    tagRenderers.put("Scroll", ScrollRenderer::new);
    tagRenderers.put("Navigate", WebNavigateRenderer::new);
    tagRenderers.put("Shell", ShellRenderer::new);
    tagRenderers.put("MobilebrowserRepeat", MobileRepeatRenderer::new);
    tagRenderers.put("NativeRepeat", NativeRepeatRenderer::new);
    tagRenderers.put("NativeImage", NativeImageRenderer::new);
    tagRenderers.put("SwipeNative", NativeSwipeRenderer::new);
    tagRenderers.put("SwipePage", SwipePageRenderer::new);
    tagRenderers.put("SwipeElement", SwipeElementRenderer::new);
    tagRenderers.put("Assert", AssertRenderer::new);
    tagRenderers.put("WebAssert", WebAssertRenderer::new);
    tagRenderers.put("NativeAssert", NativeAssertRenderer::new);
    tagRenderers.put("DropDown", DropDownRenderer::new);
    tagRenderers.put("DragAndDrop", DragAndDropRenderer::new);
    tagRenderers.put("Postgres", () -> new DatabaseRenderer("postgres"));
    tagRenderers.put("SqlDatabase", () -> new DatabaseRenderer("sqlDatabase"));
    tagRenderers.put("Mysql", () -> new DatabaseRenderer("mysql"));
    tagRenderers.put("Oracle", () -> new DatabaseRenderer("oracle"));
    tagRenderers.put("Mongo", () -> new DatabaseRenderer("mongo"));
    tagRenderers.put("Redis", RedisRenderer::new);
    tagRenderers.put("RedisQuery", RedisQueryRenderer::new);
    tagRenderers.put("Clickhouse", () -> new DatabaseRenderer("clickhouse"));
    tagRenderers.put("Dynamo", () -> new DatabaseRenderer("dynamo"));
    tagRenderers.put("WebFullScreen", FullScreenRenderer::new);
    tagRenderers.put("Ses", SesRenderer::new);
    tagRenderers.put("S3File", S3FileRenderer::new);
    tagRenderers.put("Sendgrid", SendgridRenderer::new);
    tagRenderers.put("S3Bucket", S3BucketRenderer::new);
    tagRenderers.put("ReceiveSqsMessage", MessagingRenderer::new);
    tagRenderers.put("SendSqsMessage", MessagingRenderer::new);
    tagRenderers.put("ReceiveKafkaMessage", MessagingRenderer::new);
    tagRenderers.put("SendKafkaMessage", KafkaSendRenderer::new);
    tagRenderers.put("SendRmqMessage", RabbitSendRenderer::new);
    tagRenderers.put("ReceiveRmqMessage", MessagingRenderer::new);
    tagRenderers.put("Elasticsearch", ElasticSearchRenderer::new);
    tagRenderers.put("WebsocketSend", MessagingRenderer::new);
    tagRenderers.put("WebsocketReceive", MessagingRenderer::new);
    tagRenderers.put("Lambda", LambdaRenderer::new);
    tagRenderers.put("Graphql", GraphqlRenderer::new);
    tagRenderers.put("SwitchToFrame", SwitchToFrameRenderer::new);
    tagRenderers.put("Migrate", MigrateRenderer::new);
    tagRenderers.put("Ai", AiRenderer::new);
  }

  static {
    tagIcons.put("Scenario", AllIcons.Testlum.BigTags.Scenario);
    tagIcons.put("Http", AllIcons.Testlum.BigTags.Http);
    tagIcons.put("Overview", AllIcons.Testlum.BigTags.Overview);
    tagIcons.put("Settings", AllIcons.Testlum.BigTags.Settings);
    tagIcons.put("Wait", AllIcons.Testlum.BigTags.Wait);
    tagIcons.put("Twilio", AllIcons.Testlum.BigTags.Twilio);
    tagIcons.put("Migrate", AllIcons.Testlum.BigTags.Migrate);
    tagIcons.put("Include", AllIcons.Testlum.BigTags.Include);
    tagIcons.put("Var", AllIcons.Testlum.BigTags.Var);
    tagIcons.put("Repeat", AllIcons.Testlum.BigTags.Repeat);
    tagIcons.put("Auth", AllIcons.Testlum.BigTags.Auth);
    tagIcons.put("Mobilebrowser", AllIcons.Testlum.BigTags.Mobile);
    tagIcons.put("Web", AllIcons.Testlum.BigTags.Web);
    tagIcons.put("Native", AllIcons.Testlum.BigTags.Native);
    tagIcons.put("Postgres", AllIcons.Testlum.BigTags.Postgres);
    tagIcons.put("Mysql", AllIcons.Testlum.BigTags.Mysql);
    tagIcons.put("Oracle", AllIcons.Testlum.BigTags.Oracle);
    tagIcons.put("Mongo", AllIcons.Testlum.BigTags.Mongo);
    tagIcons.put("Redis", AllIcons.Testlum.BigTags.Redis);
    tagIcons.put("SqlDatabase", AllIcons.Testlum.BigTags.Sql_database);
    tagIcons.put("Rabbit", AllIcons.Testlum.BigTags.Rabbitmq);
    tagIcons.put("Kafka", AllIcons.Testlum.BigTags.Kafka);
    tagIcons.put("Elasticsearch", AllIcons.Testlum.BigTags.Elasticsearch);
    tagIcons.put("Sendgrid", AllIcons.Testlum.BigTags.Sendgrid);
    tagIcons.put("Dynamo", AllIcons.Testlum.BigTags.Dynamo);
    tagIcons.put("Graphql", AllIcons.Testlum.BigTags.Graphql);
    tagIcons.put("Websocket", AllIcons.Testlum.BigTags.Websocket);
    tagIcons.put("Assert", AllIcons.Testlum.BigTags.Assert);
    tagIcons.put("Condition", AllIcons.Testlum.BigTags.Condition);
    tagIcons.put("Shell", AllIcons.Testlum.BigTags.Shell);
    tagIcons.put("Click", AllIcons.Testlum.BigTags.Click);
    tagIcons.put("DoubleClick", AllIcons.Testlum.BigTags.Doubleclick);
    tagIcons.put("Input", AllIcons.Testlum.BigTags.Input);
    tagIcons.put("DropDown", AllIcons.Testlum.BigTags.Dropdown);
    tagIcons.put("UiWait", AllIcons.Testlum.BigTags.Wait);
    tagIcons.put("Clear", AllIcons.Testlum.BigTags.Clear);
    tagIcons.put("Scroll", AllIcons.Testlum.BigTags.Scroll);
    tagIcons.put("Image", AllIcons.Testlum.BigTags.Image);
    tagIcons.put("Navigate", AllIcons.Testlum.BigTags.Navigate);
    tagIcons.put("Hover", AllIcons.Testlum.BigTags.Hover);
    tagIcons.put("SwitchToFrame", AllIcons.Testlum.BigTags.Switch_to_frame);
    tagIcons.put("Swipe", AllIcons.Testlum.BigTags.Swipe);
    tagIcons.put("DragAndDrop", AllIcons.Testlum.BigTags.Dragdrop);
    tagIcons.put("HotKey", AllIcons.Testlum.BigTags.Hot_key);
    tagIcons.put("BrowserTab", AllIcons.Testlum.BigTags.Browsertab);
    tagIcons.put("ScrollTo", AllIcons.Testlum.BigTags.Scroll_to);
    tagIcons.put("Alert", AllIcons.Testlum.BigTags.WebAlert);
    tagIcons.put("S3", AllIcons.Testlum.BigTags.S3);
    tagIcons.put("Sqs", AllIcons.Testlum.BigTags.Sqs);
    tagIcons.put("Clickhouse", AllIcons.Testlum.BigTags.Clickhouse);
    tagIcons.put("Lambda", AllIcons.Testlum.BigTags.Lambda);
    tagIcons.put("Ses", AllIcons.Testlum.BigTags.Ses);
    tagIcons.put("Smtp", AllIcons.Testlum.BigTags.Smtp);
    tagIcons.put("AssertAlert", AllIcons.Testlum.BigTags.Alert);
    tagIcons.put("AssertAttribute", AllIcons.Testlum.BigTags.Attribute);
    tagIcons.put("BackSpace", AllIcons.Testlum.BigTags.Backspace);
    tagIcons.put("AssertChecked", AllIcons.Testlum.BigTags.Checked);
    tagIcons.put("Copy", AllIcons.Testlum.BigTags.Copy);
    tagIcons.put("Cut", AllIcons.Testlum.BigTags.Cut);
    tagIcons.put("Enter", AllIcons.Testlum.BigTags.Enter);
    tagIcons.put("AssertEqual", AllIcons.Testlum.BigTags.Equal);
    tagIcons.put("Escape", AllIcons.Testlum.BigTags.Escape);
    tagIcons.put("Highlight", AllIcons.Testlum.BigTags.Highlight);
    tagIcons.put("Javascript", AllIcons.Testlum.BigTags.JS);
    tagIcons.put("MobileImage", AllIcons.Testlum.BigTags.Image);
    tagIcons.put("NativeAssert", AllIcons.Testlum.BigTags.Assert);
    tagIcons.put("NativeImage", AllIcons.Testlum.BigTags.Image);
    tagIcons.put("NavigateNative", AllIcons.Testlum.BigTags.Navigate);
    tagIcons.put("NativeRepeat", AllIcons.Testlum.BigTags.Repeat);
    tagIcons.put("SwipeNative", AllIcons.Testlum.BigTags.Swipe);
    tagIcons.put("NativeVar", AllIcons.Testlum.BigTags.Var);
    tagIcons.put("WaitNative", AllIcons.Testlum.BigTags.Wait);
    tagIcons.put("AssertNotEqual", AllIcons.Testlum.BigTags.Not_equal);
    tagIcons.put("Paste", AllIcons.Testlum.BigTags.Paste);
    tagIcons.put("AssertPresent", AllIcons.Testlum.BigTags.Present);
    tagIcons.put("Space", AllIcons.Testlum.BigTags.Space);
    tagIcons.put("Tab", AllIcons.Testlum.BigTags.Tab);
    tagIcons.put("AssertTitle", AllIcons.Testlum.BigTags.Title);
    tagIcons.put("UiCondition", AllIcons.Testlum.BigTags.Condition);
    tagIcons.put("WebAssert", AllIcons.Testlum.BigTags.Assert);
    tagIcons.put("WebRepeat", AllIcons.Testlum.BigTags.Repeat);
    tagIcons.put("WebVar", AllIcons.Testlum.BigTags.Var);
    tagIcons.put("WebView", AllIcons.Testlum.BigTags.Web_view);
    tagIcons.put("Refresh", AllIcons.Testlum.BigTags.Refresh);
    tagIcons.put("MobilebrowserRepeat", AllIcons.Testlum.BigTags.Repeat);
    tagIcons.put("DragAndDropNative", AllIcons.Testlum.BigTags.Dragdrop);
    tagIcons.put("S3Bucket", AllIcons.Testlum.BigTags.Bucket);
    tagIcons.put("S3File", AllIcons.Testlum.BigTags.File);
    tagIcons.put("Visible", AllIcons.Testlum.BigTags.Wait_visible);
    tagIcons.put("Clickable", AllIcons.Testlum.BigTags.Wait_clickable);
    tagIcons.put("FullScreen", AllIcons.Testlum.BigTags.Fullscreen);
    tagIcons.put("WebFullScreen", AllIcons.Testlum.BigTags.Fullscreen);
    tagIcons.put("Picture", AllIcons.Testlum.BigTags.Picture);
    tagIcons.put("Part", AllIcons.Testlum.BigTags.Part);
    tagIcons.put("ReceiveKafkaMessage", AllIcons.Testlum.BigTags.Kafka_receive);
    tagIcons.put("SendKafkaMessage", AllIcons.Testlum.BigTags.Kafka_send);
    tagIcons.put("ReceiveRmqMessage", AllIcons.Testlum.BigTags.Rabbit_receive);
    tagIcons.put("SendRmqMessage", AllIcons.Testlum.BigTags.Rabbit_send);
    tagIcons.put("RedisQuery", AllIcons.Testlum.BigTags.Redis_query);
    tagIcons.put("ReceiveSqsMessage", AllIcons.Testlum.BigTags.Sqs_receive);
    tagIcons.put("SendSqsMessage", AllIcons.Testlum.BigTags.Sqs_send);
    tagIcons.put("SwipePage", AllIcons.Testlum.BigTags.Swipe_page);
    tagIcons.put("SwipeElement", AllIcons.Testlum.BigTags.Swipe_element);
    tagIcons.put("WebsocketReceive", AllIcons.Testlum.BigTags.Websocket_receive);
    tagIcons.put("WebsocketSend", AllIcons.Testlum.BigTags.Websocket_send);
    tagIcons.put("WebsocketSubscribe", AllIcons.Testlum.BigTags.Stomp_subscribe);
    tagIcons.put("WebsocketStomp", AllIcons.Testlum.BigTags.Stomp);
    tagIcons.put("Ai", AllIcons.Testlum.BigTags.AI);
    tagIcons.put("UiAi", AllIcons.Testlum.BigTags.AI);
  }

  private static final Map<Class<?>, Class<?>> PARENT_REPEAT_CLASSES_TO_MAP_LIST = Map.of(
    WebRepeat.class, Web.class,
    NativeRepeat.class, Native.class,
    MobilebrowserRepeat.class, Mobilebrowser.class
  );

  private static final Set<String> ALLOWED_PARENT_NAMES = Set.of(
    "repeat", "native", "web", "mobilebrowser"
  );

  /**
   * Retrieves {@link TagRenderer} implementation for tag by its name
   *
   * @param tagName
   * @return {@link TagRenderer} implementation for a tag or {@link DefaultTagRenderer}
   */
  public static TagRenderer createTagRenderer(String tagName, XmlPreviewFileEditor editor) {
    Supplier<TagRenderer> factory = tagRenderers.getOrDefault(tagName, DefaultTagRenderer::new);
    TagRenderer renderer = factory.get();
    renderer.init(editor);
    if (renderer instanceof DefaultTagRenderer tagRenderer && tagName != null) {
      tagRenderer.setTag(tags.get(decapitalize(tagName)));
    }
    return renderer;
  }

  /**
   * Provides a map of all {@link Tag}s found by {@link com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.parser.JAXBModelParser#extractMetaInformationFromTag}
   */
  public static Map<String, Tag<?>> getTags() {
    return tags;
  }

  /**
   * Provides a map of tags to its icons which should be used in different UI components for better representation
   */
  public static Map<String, Icon> getTagIcons() {
    return tagIcons;
  }

  //todo: perhaps get rid of this method, algorithms should be compared with tryFindTagByContext method
  // this method returns null in some cases when mentioned method returns tag (e.g. when Oracle added to Auth)
  //todo: cover this method with unit tests in future
  public static Tag<?> tryFindTagByXmlNode(Node xmlNode) {
    String xmlNodeName = xmlNode.getNodeName();
    for (Map.Entry<String, Tag<?>> entry : tags.entrySet()) {
      Tag<?> tag = entry.getValue();
      if (xmlNodeName.equals(tag.getXmlTagName())) {
        String parentNodeName = xmlNode.getParentNode().getNodeName();
        Tag<?> parentTag = findTagByClass(tag.getParentTagClass());
        if (parentTag != null && (parentNodeName.equals(parentTag.getXmlTagName())
                                  || parentNodeName.equals("scenario") && parentTag.getClazz().equals(Scenario.class))) {
          return tag;
        }
      }
    }
    return null;
  }

  //todo: cover this method with unit tests in future
  public static Tag<?> tryFindTagByContext(Node xmlNode) {
    String xmlNodeName = xmlNode.getNodeName();
    Node parentNode = xmlNode.getParentNode();
    if (parentNode != null) {
      List<Tag<?>> tagsMatchedByName = getTags().values().stream()
        .filter(tag -> xmlNodeName.equals(tag.getXmlTagName()))
        .toList();
      String parentNodeName = parentNode.getNodeName();
      for (Tag<?> foundTag : tagsMatchedByName) {
        Class<?> foundParentClass = foundTag.getParentTagClass();
        Tag<?> foundParentTag = findTagByClass(foundParentClass);
        if(PARENT_REPEAT_CLASSES_TO_MAP_LIST.containsKey(foundParentClass) ||
           (PARENT_REPEAT_CLASSES_TO_MAP_LIST.containsValue(foundParentClass) && "repeat".equals(parentNodeName))){
          Tag<?> targetNodeTopParentTag = getTags().get(getNodeGroupName(xmlNode));
          Class<?> expectedClass = PARENT_REPEAT_CLASSES_TO_MAP_LIST.containsKey(foundParentClass) ?
                                   PARENT_REPEAT_CLASSES_TO_MAP_LIST.get(foundParentClass) : foundParentClass;
          if(targetNodeTopParentTag != null && expectedClass.equals(targetNodeTopParentTag.getClazz())){
            if(isTagInapplicableDueToAdditionalContextRestrictions(xmlNode, foundTag)){
              continue;
            }
            return foundTag;
          }
        } else if (foundParentTag != null && (parentNodeName.equals(foundParentTag.getXmlTagName())
                                              || isSwipeTag(parentNodeName, foundParentTag))) {
          return foundTag;
        }
      }
    }
    return getTags().get(xmlNodeName);
  }

  private static boolean isTagInapplicableDueToAdditionalContextRestrictions(Node xmlNode, Tag<?> foundTag) {
    String xmlNodeName = xmlNode.getNodeName();
    String parentNodeName = xmlNode.getParentNode().getNodeName();
    Class<?> foundParentClass = foundTag.getParentTagClass();

    List<Supplier<Boolean>> additionalContextRestrictions = List.of(
      () -> xmlNodeName.equals(TestlumNodeNamesBundle.message("node.image")) &&
               parentNodeName.equals(TestlumNodeNamesBundle.message("node.mobileBrowser")) &&
               foundParentClass.equals(MobilebrowserRepeat.class)
    );

    boolean isAllowed = ALLOWED_PARENT_NAMES.contains(parentNodeName);

    return additionalContextRestrictions.stream().anyMatch(Supplier::get) || !isAllowed;
  }

  private static String getNodeGroupName(Node xmlNode) {
    if(xmlNode.getParentNode().getNodeName().equals("scenario")){
      return xmlNode.getNodeName();
    }
    return getNodeGroupName(xmlNode.getParentNode());
  }

  private static Tag<?> findTagByClass(Class<?> clazz) {
    for (Map.Entry<String, Tag<?>> entry : tags.entrySet()) {
      Tag<?> tag = entry.getValue();
      if (tag.getClazz().equals(clazz)) {
        return tag;
      }
    }
    return null;
  }

  private static boolean isSwipeTag(String parentNodeName, Tag<?> foundParentTag) {
    return TestlumNodeNamesBundle.message("node.swipeNative").equals(parentNodeName) &&
           TestlumNodeNamesBundle.message("node.swipe").equals(foundParentTag.getXmlTagName());
  }
}
