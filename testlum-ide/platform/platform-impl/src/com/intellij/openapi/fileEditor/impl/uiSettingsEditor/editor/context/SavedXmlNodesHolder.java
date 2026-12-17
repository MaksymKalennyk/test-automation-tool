// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context;

import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import org.w3c.dom.Node;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class SavedXmlNodesHolder {

  private Node webNode;
  private Node mobileBrowserNode;
  private Node nativeNode;
  private Node browserStackNode;
  private final Map<Integer, Node> webCapabilities = new HashMap<>();
  private final Map<Integer, Node> mobileBrowserCapabilities = new HashMap<>();
  private final Map<Integer, Node> nativeCapabilities = new HashMap<>();
  private final Map<Integer, Node> webArguments = new HashMap<>();

  public Node getWebNode() {
    return webNode;
  }

  public void setWebNode(Node webNode) {
    this.webNode = webNode;
  }

  public Node getMobileBrowserNode() {
    return mobileBrowserNode;
  }

  public void setMobileBrowserNode(Node mobileBrowserNode) {
    this.mobileBrowserNode = mobileBrowserNode;
  }

  public Node getNativeNode() {
    return nativeNode;
  }

  public void setNativeNode(Node nativeNode) {
    this.nativeNode = nativeNode;
  }

  public Node getBrowserStackNode() {
    return browserStackNode;
  }

  public void setBrowserStackNode(Node browserStackNode) {
    this.browserStackNode = browserStackNode;
  }

  public Optional<Node> getSavedNode(Node configNode) {
    UiConfigurationType type = UiSettingsUIUtil.getTypeByNodeName(configNode.getNodeName());
    return getSavedNodeByType(type);
  }

  public Optional<Node> getSavedNodeByType(UiConfigurationType type) {
    return switch (type) {
      case WEB -> Optional.ofNullable(getWebNode());
      case MOBILE_BROWSER -> Optional.ofNullable(getMobileBrowserNode());
      case NATIVE -> Optional.ofNullable(getNativeNode());
    };
  }

  public void saveNodeInNodeHolder(Node configNode) {
    UiConfigurationType type = UiSettingsUIUtil.getTypeByNodeName(configNode.getNodeName());
    switch (type) {
      case WEB -> setWebNode(configNode);
      case MOBILE_BROWSER -> setMobileBrowserNode(configNode);
      case NATIVE -> setNativeNode(configNode);
    }
  }

  public void addCapabilitiesNode(int configurationOrder, Node capabilitiesNode, UiConfigurationType type) {
    switch (type) {
      case WEB -> webCapabilities.put(configurationOrder, capabilitiesNode);
      case MOBILE_BROWSER -> mobileBrowserCapabilities.put(configurationOrder, capabilitiesNode);
      case NATIVE -> nativeCapabilities.put(configurationOrder, capabilitiesNode);
    }
  }

  public Node getCapabilitiesNode(int configurationOrder, UiConfigurationType type) {
    return switch (type) {
      case WEB -> webCapabilities.get(configurationOrder);
      case MOBILE_BROWSER -> mobileBrowserCapabilities.get(configurationOrder);
      case NATIVE -> nativeCapabilities.get(configurationOrder);
    };
  }

  public void removeCapabilitiesNode(int configurationOrder, UiConfigurationType type) {
    switch (type) {
      case WEB -> webCapabilities.remove(configurationOrder);
      case MOBILE_BROWSER -> mobileBrowserCapabilities.remove(configurationOrder);
      case NATIVE -> nativeCapabilities.remove(configurationOrder);
    };
  }

  public void addWebArgumentsNode(int configurationOrder, Node argumentsNode) {
    webArguments.put(configurationOrder, argumentsNode);
  }

  public Node getWebArgumentsNode(int configurationOrder) {
    return webArguments.get(configurationOrder);
  }
}
