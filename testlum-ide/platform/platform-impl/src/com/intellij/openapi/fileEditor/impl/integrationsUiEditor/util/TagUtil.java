// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.*;
import org.w3c.dom.Node;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TagUtil {

  private static final EnumSet<DatabaseTag>
    tagsWithSchemaAndHikariConfig = EnumSet.of(DatabaseTag.POSTGRES, DatabaseTag.MYSQL, DatabaseTag.ORACLE, DatabaseTag.SQL_DB);

  private final static Map<String, UiTagSelectable> integrationXmlUiTagMap = initTagMap();

  private static Map<String, UiTagSelectable> initTagMap() {
    return Stream.of(
        ApiTag.values(),
        AiTag.values(),
        DatabaseTag.values(),
        MessagingTag.values(),
        QueueTag.values(),
        AwsTag.values(),
        SearchingTag.values()
      ).flatMap(Arrays::stream)
      .map(UiTagSelectable.class::cast)
      .collect(Collectors.collectingAndThen(
        Collectors.toMap(UiTagSelectable::getIntegrationXmlName, tag -> tag),
        Collections::unmodifiableMap
      ));
  }

  public static boolean isTagWithSchemaAndHikariConfig(DatabaseTag tag) {
    return tagsWithSchemaAndHikariConfig.contains(tag);
  }

  public static <T extends Enum<T> & UiTagSelectable> UiTagSelectable[] getUiLabels(Class<T> enumClass) {
    return enumClass.getEnumConstants();
  }


  public static UiTagSelectable getTagByIntegrationNodeName(Node integrationNode) {
    return integrationXmlUiTagMap.get(integrationNode.getNodeName());
  }
}
