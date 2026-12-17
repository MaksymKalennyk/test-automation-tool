// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.ui.capabilities;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.UiConfigurationType;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util.DocumentUtil;
import org.w3c.dom.*;

import java.util.List;
import java.util.Optional;

@Service(Service.Level.PROJECT)
public final class DeviceCapabilitiesMetadataWriter {

  private static final String COMPONENT_NAME = "DeviceCapabilitiesComponent";
  private static final String COMPONENT_NAME_ATTR = "name";
  private static final String COMPONENT_XPATH = "//component[@name='" + COMPONENT_NAME + "']";
  private static final String CAPABILITY_NODE = "CapabilityNode";
  private static final String CAPABILITIES = "capabilities";
  private static final String CAPABILITY = "capability";
  private static final String COMPONENT = "component";
  private static final String CAPABILITY_FILEPATH = "filePath";
  private static final String CAPABILITY_ORDER = "order";
  private static final String CAPABILITY_TYPE = "type";

  private final DeviceCapabilitiesMetadataHandler metadataHandler;

  public DeviceCapabilitiesMetadataWriter() {
    this.metadataHandler = ActiveProjectHolder.getActiveProject().getService(DeviceCapabilitiesMetadataHandler.class);
  }

  public void saveCapabilities(final CapabilityKey key, final Node capabilitiesNode) {
    Document dom = getDocument();
    if (dom == null || capabilitiesNode == null) {
      return;
    }
    Node capabilityNode = getOrCreateCapabilityNode(dom, key);
    XMLUtil.removeAllChildren(capabilityNode);
    capabilityNode.appendChild(buildCleanCapabilitiesNode(dom,capabilitiesNode));
    metadataHandler.writeDocument();
  }

  public Optional<Node> loadCapabilities(final CapabilityKey key) {
    Document dom = getDocument();
    if (dom == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(DocumentUtil.findNodeByXpathExpression(dom, buildCapabilityNodeXpath(key) + "/" + CAPABILITIES));
  }

  private Node getOrCreateCapabilityNode(final Document dom, final CapabilityKey key) {
    Node existing = DocumentUtil.findNodeByXpathExpression(dom, buildCapabilityNodeXpath(key));
    if (existing != null) {
      return existing;
    }
    Element node = dom.createElement(CAPABILITY_NODE);
    node.setAttribute(CAPABILITY_FILEPATH, key.filePath());
    node.setAttribute(CAPABILITY_ORDER, String.valueOf(key.order()));
    node.setAttribute(CAPABILITY_TYPE, key.type().name());
    getOrCreateComponentNode(dom).appendChild(node);
    return node;
  }

  private Node getOrCreateComponentNode(final Document dom) {
    Node existing = DocumentUtil.findNodeByXpathExpression(dom, COMPONENT_XPATH);
    if (existing != null) {
      return existing;
    }
    Element component = dom.createElement(COMPONENT);
    component.setAttribute(COMPONENT_NAME_ATTR, COMPONENT_NAME);
    dom.getDocumentElement().appendChild(component);
    return component;
  }

  public void removeCapabilities(final CapabilityKey key) {
    Document dom = getDocument();
    if (dom == null) {
      return;
    }
    Node node = DocumentUtil.findNodeByXpathExpression(dom, buildCapabilityNodeXpath(key));
    if (node != null) {
      node.getParentNode().removeChild(node);
      metadataHandler.writeDocument();
    }
  }

  public void refreshCapabilitiesOrderForType(final UiConfigurationType type) {
    Document dom = getDocument();
    if (dom == null) {
      return;
    }
    Node capabilitiesComponent = DocumentUtil.findNodeByXpathExpression(dom, COMPONENT_XPATH);
    if (capabilitiesComponent == null) {
      return;
    }
    List<Element> capabilitiesEntries = XMLUtil.getChildElements(capabilitiesComponent);
    for (int i = 0; i < capabilitiesEntries.size(); i++) {
      Element capabilityNode = capabilitiesEntries.get(i);
      if (type.name().equals(capabilityNode.getAttribute(CAPABILITY_TYPE))) {
        capabilityNode.setAttribute(CAPABILITY_ORDER, String.valueOf(i));
      }
    }
    metadataHandler.writeDocument();
  }

  private String buildCapabilityNodeXpath(final CapabilityKey key) {
    return String.format("//component[@name='%s']/CapabilityNode[@filePath='%s' and @order='%d' and @type='%s']",
                         COMPONENT_NAME,
                         key.filePath(),
                         key.order(),
                         key.type().name());
  }

  /**
   * Source node imported from a namespace-aware document (ui-config schema).
   * Strips the xmlns declaration that would otherwise insert xmlns namespace in capabilities node
   */
  private Element buildCleanCapabilitiesNode(final Document dom, final Node capabilitiesNode) {
    Element clean = dom.createElement(CAPABILITIES);
    NodeList children = capabilitiesNode.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node child = children.item(i);
      if (child.getNodeType() != Node.ELEMENT_NODE) {
        continue;
      }
      Element cleanChild = dom.createElement(CAPABILITY);
      NamedNodeMap attrs = child.getAttributes();
      for (int j = 0; j < attrs.getLength(); j++) {
        Attr attr = (Attr)attrs.item(j);
        if (!attr.getName().startsWith("xmlns")) {
          cleanChild.setAttribute(attr.getName(), attr.getValue());
        }
      }
      clean.appendChild(cleanChild);
    }
    return clean;
  }

  private Document getDocument() {
    return metadataHandler.getDomDocument();
  }
}