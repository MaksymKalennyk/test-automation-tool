// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.renderer.builder.EntityPanelBuilder;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.entity.LocatorType;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator.LocatorsUiButtonsCreator;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsXmlUtil;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.PathSegment;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTracker;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.List;
import java.util.function.ObjIntConsumer;

public class LocatorChangeService {

  public static boolean processLocatorRemoving(JBPanel<?> container, JBPanel<?> locatorPanel, Node locatorNode, VirtualFile file) {
    int index = findRemovingIndex(container, locatorPanel);
    if (index == -1) {
      return true;
    }
    if ((index + 1) < container.getComponentCount() &&
        container.getComponent(index + 1) instanceof Box.Filler) {
      container.remove(index + 1);
    }
    Project project = ActiveProjectHolder.getActiveProject();
    LinkTracker tracker = LinkTracker.getInstance(project);

    List<PathSegment> deletedPath = tracker.captureDeletionPath(locatorNode);
    if (deletedPath.isEmpty()) {
      return true;
    }

    tracker.removeLinkForNode(file, locatorNode);
    WriteCommandAction.runWriteCommandAction(ActiveProjectHolder.getActiveProject(), () -> {
      LocatorsXmlUtil.removeLocatorTypeNode(locatorNode);
    });
    tracker.onNodeDeleted(file, deletedPath);
    container.remove(locatorPanel);
    return false;
  }

  private static int findRemovingIndex(JBPanel<?> container, JBPanel<?> locatorPanel) {
    int index = -1;
    for (int i = 0; i < container.getComponentCount(); i++) {
      if (container.getComponent(i) == locatorPanel) {
        index = i;
        break;
      }
    }
   
    return index;
  }

  public static void switchLocatorType(LocatorType selectedType,
                                       Node locatorTypeNode,
                                       LocatorsUiButtonsCreator.ClickContextHolder clickContextHolder,
                                       ObjIntConsumer<LocatorsUiButtonsCreator.ClickContextHolder> createNewRowMethod) {
    JPanel parentPanel = clickContextHolder.getParentPanel();
    JPanel fieldRow = clickContextHolder.getFieldRow();
    int currentIndex = LocatorsUiButtonsCreator.getCurrentFieldIndex(parentPanel, clickContextHolder);
    currentIndex = EntityPanelBuilder.checkFoxBoxFiller(currentIndex, parentPanel);
    parentPanel.remove(fieldRow);
    clickContextHolder.getDynamicRowsMap().remove(fieldRow);
    Element newTypeNode = LocatorsXmlUtil.replaceLocatorTypeNodes(selectedType, locatorTypeNode);
    createNewRowMethod.accept(new LocatorsUiButtonsCreator.ClickContextHolder(
      clickContextHolder.getStaticComponentsCount(),
      parentPanel,
      newTypeNode,
      clickContextHolder.getDynamicRowsMap()), currentIndex);
    UiUtil.updatePanel(parentPanel);
  }
}
