// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service;

import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTracker;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.PathSegment;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class IntegrationsChangeService {

  public static void processConfigRemoving(Container container, JBPanel<?> configPanel, Node configNode, VirtualFile file) {
    int index = findRemovingIndex(container, configPanel);
    if (index == -1) {
      return;
    }
    if ((index + 1) < container.getComponentCount() &&
        container.getComponent(index + 1) instanceof Box.Filler) {
      container.remove(index + 1);
    }
    LinkTracker tracker = LinkTracker.getInstance(ActiveProjectHolder.getActiveProject());
    List<PathSegment> deletedPath = tracker.captureDeletionPath(configNode);
    if (deletedPath.isEmpty()) {
      return;
    }
    tracker.removeLinkForNode(file, configNode);
    removePanelWithTag(container, configPanel, configNode);
    tracker.onNodeDeleted(file, deletedPath);
    SwingUtilities.invokeLater(() -> UiUtil.updatePanel(container));
  }

  private static void removePanelWithTag(Container container, JBPanel<?> configPanel, Node configNode) {
    Node nextNode = configNode.getNextSibling();
    Node parentNode = configNode.getParentNode();
    if (XMLUtil.isNodeWhitespace(nextNode)) {
      parentNode.removeChild(nextNode);
    }
    parentNode.removeChild(configNode);
    container.remove(configPanel);
  }

  private static int findRemovingIndex(Container container, JBPanel<?> configPanel) {
    int index = -1;
    for(int i = 0; i < container.getComponentCount(); i++) {
      if (container.getComponent(i) == configPanel) {
        index = i;
        break;
      }
    }
    return index;
  }

}
