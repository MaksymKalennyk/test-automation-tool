// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.shared.control.PanelControl;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.PanelStateRestorer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.ui.components.ActionLink;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.function.Consumer;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.CONTROL_CLIENT_KEY;

public class ActionLinkUtil {

  public static ActionLink createRemovePanelActionLink(Icon icon, Runnable ... removePostActions) {
    ActionLink link = new ActionLink(new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        Arrays.stream(removePostActions).forEach(Runnable::run);
      }
    });
    link.setIcon(icon);
    return link;
  }

  public static JBLabel createGeneralExpandLink(JBPanel<?> expandedPanel, String openMessage, String closeMessage, UiTagSelectable tag, RestoredPanelStateHolder stateHolder) {
    return createExpandLink(expandedPanel, openMessage, closeMessage, PanelStateRestorer.getGeneralPanelStateAction(tag, stateHolder));
  }

  public static JBLabel createConfigExpandLink(JBPanel<?> expandedPanel, String openMessage, String closeMessage, UiTagSelectable tag, RestoredPanelStateHolder stateHolder) {
    return createExpandLink(expandedPanel, openMessage, closeMessage, PanelStateRestorer.getConfigPanelStateAction(expandedPanel, tag, stateHolder));
  }

  private static JBLabel createExpandLink(JBPanel<?> expandedPanel, String openMessage, String closeMessage, Consumer<Boolean> restoreStateAction) {
    JBLabel expandLinkLabel = new JBLabel(openMessage);
    expandLinkLabel.setIcon(AllIcons.General.ArrowDown);
    expandLinkLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    expandLinkLabel.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        boolean newExpandState = !expandedPanel.isVisible();
        togglePanel(newExpandState, expandedPanel, expandLinkLabel, openMessage, closeMessage);
        restoreStateAction.accept(newExpandState);
        ApplicationManager.getApplication().invokeLater(() -> UiUtil.scheduleScrollPaneUpdate(expandedPanel));
      }
    });
    setActionControlForPanel(expandedPanel, openMessage, closeMessage, expandLinkLabel);
    return expandLinkLabel;
  }

  private static void setActionControlForPanel(JBPanel<?> expandPanel, String openMessage, String closeMessage, JBLabel expandLinkLabel) {
    PanelControl control = open ->
        togglePanel(open, expandPanel, expandLinkLabel, openMessage, closeMessage);
    expandPanel.putClientProperty(CONTROL_CLIENT_KEY, control);
  }

  private static void togglePanel(boolean open, JBPanel<?> expandedPanel, JBLabel expandLinkLabel, String openMessage, String closeMessage) {
    expandedPanel.setVisible(open);
    expandLinkLabel.setIcon(!open ? AllIcons.General.ArrowDown : AllIcons.General.ArrowUp);
    expandLinkLabel.setText(!open ? openMessage : closeMessage);
    UiUtil.scheduleScrollPaneUpdate(expandedPanel);
  }

  public static void getRemoveUiPanelAction(Container panelToRemove) {
    Container parentPanel = panelToRemove.getParent();
    parentPanel.remove(panelToRemove);
    parentPanel.revalidate();
    parentPanel.repaint();
  }
}
