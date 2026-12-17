// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueGroup;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.ui.MobileBrowserCatalogueGroupItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.ui.NativeCatalogueGroupItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.ui.WebCatalogueGroupItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GroupItemHolder {

  private static final Map<Class<?>, Class<? extends TagCatalogueGroup>> tagClassToGroup = new HashMap<>();

  private static final List<Class<?>> sharedClassesAcrossGroups = List.of(
    Click.class, Input.class, Clear.class, UiCondition.class, WebAssert.class, DropDown.class, UiWait.class, Scroll.class, ScrollTo.class,
    Javascript.class, Navigate.class, Hover.class, BrowserTab.class, SwitchToFrame.class, DragAndDrop.class, WebVar.class, UiAi.class
  );

  private static final Map<Class<?>, Class<? extends TagCatalogueGroup>> parentClassToGroup = Map.ofEntries(
    Map.entry(Web.class, WebCatalogueGroupItem.class),
    Map.entry(Native.class, NativeCatalogueGroupItem.class),
    Map.entry(Mobilebrowser.class, MobileBrowserCatalogueGroupItem.class)
  );

  static {
    tagClassToGroup.put(Assert.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(AssertEqual.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(AssertNotEqual.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(Auth.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(Condition.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(Http.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(Include.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(Migrate.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(Mobilebrowser.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(Native.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(Repeat.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(Var.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(Wait.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(Web.class, TestlumCatalogueGroupItem.class);
    tagClassToGroup.put(Ai.class, TestlumCatalogueGroupItem.class);

    tagClassToGroup.put(AssertAttribute.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(AssertTitle.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(AssertAlert.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(AssertChecked.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(AssertPresent.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(DoubleClick.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(HotKey.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Copy.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Paste.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Cut.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Highlight.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Tab.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Enter.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Escape.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Space.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(BackSpace.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Image.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(WebFullScreen.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Picture.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Part.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(WebRepeat.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Clickable.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Visible.class, WebCatalogueGroupItem.class);
    tagClassToGroup.put(Alert.class, WebCatalogueGroupItem.class);


    tagClassToGroup.put(MobilebrowserRepeat.class, MobileBrowserCatalogueGroupItem.class);
    tagClassToGroup.put(MobileImage.class, MobileBrowserCatalogueGroupItem.class);

    tagClassToGroup.put(NativeAssert.class, NativeCatalogueGroupItem.class);
    tagClassToGroup.put(WaitNative.class, NativeCatalogueGroupItem.class);
    tagClassToGroup.put(NativeImage.class, NativeCatalogueGroupItem.class);
    tagClassToGroup.put(Refresh.class, NativeCatalogueGroupItem.class);
    tagClassToGroup.put(NavigateNative.class, NativeCatalogueGroupItem.class);
    tagClassToGroup.put(DragAndDropNative.class, NativeCatalogueGroupItem.class);
    tagClassToGroup.put(SwipeNative.class, NativeCatalogueGroupItem.class);
    tagClassToGroup.put(WebView.class, NativeCatalogueGroupItem.class);
    tagClassToGroup.put(NativeVar.class, NativeCatalogueGroupItem.class);
    tagClassToGroup.put(NativeRepeat.class, NativeCatalogueGroupItem.class);
    tagClassToGroup.put(SwipeElement.class, NativeCatalogueGroupItem.class);
    tagClassToGroup.put(SwipePage.class, NativeCatalogueGroupItem.class);

    tagClassToGroup.put(Clickhouse.class, DatabasesCatalogueGroupItem.class);
    tagClassToGroup.put(Dynamo.class, DatabasesCatalogueGroupItem.class);
    tagClassToGroup.put(Mongo.class, DatabasesCatalogueGroupItem.class);
    tagClassToGroup.put(Mysql.class, DatabasesCatalogueGroupItem.class);
    tagClassToGroup.put(Oracle.class, DatabasesCatalogueGroupItem.class);
    tagClassToGroup.put(Postgres.class, DatabasesCatalogueGroupItem.class);
    tagClassToGroup.put(Redis.class, DatabasesCatalogueGroupItem.class);
    tagClassToGroup.put(RedisQuery.class, DatabasesCatalogueGroupItem.class);
    tagClassToGroup.put(SqlDatabase.class, DatabasesCatalogueGroupItem.class);

    tagClassToGroup.put(Sendgrid.class, MessagingCatalogueGroupItem.class);
    tagClassToGroup.put(Ses.class, MessagingCatalogueGroupItem.class);
    tagClassToGroup.put(Smtp.class, MessagingCatalogueGroupItem.class);
    tagClassToGroup.put(Twilio.class, MessagingCatalogueGroupItem.class);

    tagClassToGroup.put(Kafka.class, QueueCatalogueGroupItem.class);
    tagClassToGroup.put(SendKafkaMessage.class, QueueCatalogueGroupItem.class);
    tagClassToGroup.put(ReceiveKafkaMessage.class, QueueCatalogueGroupItem.class);
    tagClassToGroup.put(Rabbit.class, QueueCatalogueGroupItem.class);
    tagClassToGroup.put(SendRmqMessage.class, QueueCatalogueGroupItem.class);
    tagClassToGroup.put(ReceiveRmqMessage.class, QueueCatalogueGroupItem.class);
    tagClassToGroup.put(Sqs.class, QueueCatalogueGroupItem.class);
    tagClassToGroup.put(SendSqsMessage.class, QueueCatalogueGroupItem.class);
    tagClassToGroup.put(ReceiveSqsMessage.class, QueueCatalogueGroupItem.class);

    tagClassToGroup.put(Lambda.class, AWSCatalogueGroupItem.class);
    tagClassToGroup.put(S3.class, AWSCatalogueGroupItem.class);
    tagClassToGroup.put(S3Bucket.class, AWSCatalogueGroupItem.class);
    tagClassToGroup.put(S3File.class, AWSCatalogueGroupItem.class);

    tagClassToGroup.put(Elasticsearch.class, OtherCatalogueGroupItem.class);
    tagClassToGroup.put(Graphql.class, OtherCatalogueGroupItem.class);
    tagClassToGroup.put(Shell.class, OtherCatalogueGroupItem.class);
    tagClassToGroup.put(Websocket.class, OtherCatalogueGroupItem.class);
    tagClassToGroup.put(WebsocketStomp.class, OtherCatalogueGroupItem.class);
    tagClassToGroup.put(WebsocketSend.class, OtherCatalogueGroupItem.class);
    tagClassToGroup.put(WebsocketReceive.class, OtherCatalogueGroupItem.class);
    tagClassToGroup.put(WebsocketSubscribe.class, OtherCatalogueGroupItem.class);

  }

  public static Class<? extends TagCatalogueGroup> findGroupForTag(final Tag<?> tag) {
    Class<? extends TagCatalogueGroup> aClass = tagClassToGroup.get(tag.getClazz());
    if (aClass != null) {
      return aClass;
    }
    if (tag.getParentTagClass() != null) {
      if (sharedClassesAcrossGroups.contains(tag.getClazz())) {
        return parentClassToGroup.get(tag.getParentTagClass());
      }
    }
    return null;
  }
}
