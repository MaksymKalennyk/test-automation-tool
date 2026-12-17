// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.api;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.UiSelectable;

import javax.swing.*;
import java.util.Arrays;

public enum ApiType implements UiSelectable {

  HTTP("apis", "HTTP", AllIcons.Testlum.BigTags.Http),
  GRAPHQL("graphqlIntegration", "GraphQL", AllIcons.Testlum.BigTags.Graphql),
  WEBSOCKET("websockets", "WebSocket", AllIcons.Testlum.BigTags.Websocket);

  ApiType(String tagName, String uiLabel, Icon icon) {
    this.tagName = tagName;
    this.uiLabel = uiLabel;
    this.icon = icon;
  }

  private final String tagName;
  private final String uiLabel;
  private final Icon icon;

  public String getTagName() {
    return tagName;
  }

  public String getUiLabel() {
    return uiLabel;
  }

  public Icon getIcon() {
    return icon;
  }

  public static ApiType getEnumByUiLabel(String text) {
    return Arrays.stream(values()).filter(t -> t.getUiLabel().equals(text)).findFirst().orElse(HTTP);
  }
}
