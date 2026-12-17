// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Scenario;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.FieldValidatorHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.FileSubscriber;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.TagRenderer;
import com.intellij.openapi.project.DumbService;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.Component;
import java.awt.BorderLayout;
import java.util.*;

public class AttributesPanel extends JBPanel {

  private final XmlPreviewFileEditor fileEditor;
  private final Map<DefaultMutableTreeNode, Integer> nodePanels = new HashMap<>();
  private final FocusRestoreHelper focusRestoreHelper;
  private final PanelListenersHolder listenersHolder;

  public AttributesPanel(XmlPreviewFileEditor fileEditor) {
    super();
    this.fileEditor = fileEditor;
    super.setLayout(new BorderLayout());
    super.withBorder(JBUI.Borders.customLine(UIConstant.Colors.BORDER_COLOR));
    focusRestoreHelper = new FocusRestoreHelper(this);
    listenersHolder = new PanelListenersHolder();
  }

  public void addNodeRenderer(DefaultMutableTreeNode treeNode) {
    if (super.getComponentCount() != 0) {
      UIUtils.executeSafelyInEDTSynchronously(() -> {
        super.remove(0);
        releasePanelResources();
      });
    }
    if (treeNode != null) {
      Tag<?> tag = (Tag<?>)treeNode.getUserObject();
      if (tag.getClazz().equals(Scenario.class)) {
        return;
      }
      TagRenderer renderer = TagHolder.createTagRenderer(tag.getName(), fileEditor);
      if (renderer != null) {
        Component attributesContent = renderer.createAttributesComponent(treeNode);
        super.add(attributesContent, BorderLayout.CENTER);
        super.revalidate();
        nodePanels.put(treeNode, attributesContent.hashCode());
        JPanel attributesPanel = (JPanel)((JBScrollPane)attributesContent).getViewport().getView();
        UIFieldUtil.addMouseListenerToFieldsRecursively(
          attributesPanel, focusRestoreHelper.createListenerOnAttributeFocus(attributesPanel), listenersHolder);
        focusRestoreHelper.restoreFocusState(attributesPanel);
        DumbService.getInstance(ActiveProjectHolder.getActiveProject()).runWhenSmart(FieldValidatorHolder::revalidateActiveFields);
      }
    }
  }

  public void restoreFocusStateOnEditorSelected() {
    if (getComponentCount() == 0) {
      return;
    }
    if (getComponent(0) instanceof JBScrollPane scrollPane
        && scrollPane.getViewport().getView() instanceof JPanel attributesContent) {
      focusRestoreHelper.restoreFocusState(attributesContent);
    }
  }

  public void clearFocusHistory() {
    focusRestoreHelper.clearFocusHistory();
  }

  /**
   * This method called during removing of the node from the tree. {@link Alarm} alarm also calls {@link XmlPreviewFileEditor#updateXmlPreviewPanel}
   * from {@link XmlPreviewFileEditor}during deletion, thats why we may enter this method twice, but second time out treeNode will be null, because of
   * already executed deletion during 1st Thread (event of documentChange logic in XmlPreviewFileEditor). Null check added to prevent NPE in this case
   *
   * @param treeNode deletedNode from the UI
   */
  public void disposeAttributesContent(DefaultMutableTreeNode treeNode) {
    if (treeNode != null) {
      nodePanels.keySet().stream()
        .filter(node -> treeNode.isNodeDescendant(node))
        .findAny()
        .ifPresent(childNode -> {
          if(getComponentCount() > 0 && getComponent(0).hashCode() == nodePanels.get(childNode)){
            disposeRemovedNodeContent();
          }
        });
    }
  }

  public void disposeRemovedNodeContent() {
    super.removeAll();
    super.revalidate();
    super.repaint();
  }

  private void releasePanelResources() {
    FieldValidatorHolder.clearActiveValidators();
    FileSubscriber.getInstance().clearFileListeners();
    listenersHolder.deregisterAllListeners();
  }

  public Component getFirstComponent() {
    return super.getComponent(0);
  }

  public PanelListenersHolder getListenersHolder() {
    return listenersHolder;
  }
}