// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.restorer.PanelStateRestorer;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.restorer.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator.LocatorsUiButtonsCreator;
import com.intellij.openapi.fileEditor.impl.shared.control.PanelControl;
import com.intellij.openapi.fileEditor.impl.shared.util.ButtonUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.ui.components.ActionLink;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.UIUtil;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.CONTROL_CLIENT_KEY;
import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.*;
import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.ACTION_KEY;
import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.REMOVE_ACTION_VALUE;

public class LocatorsUiButtonsUtils {

  public static void updateRemoveButtonVisibility(JBPanel<?> container) {
    List<JComponent> components = UIUtil.uiTraverser(container)
      .filter(JComponent.class)
      .filter(comp -> Objects.equals(comp.getClientProperty(ACTION_KEY), REMOVE_ACTION_VALUE))
      .toList();
    boolean isSingleBlock = components.size() == 1;
    for (JComponent comp : components) {
      if (comp instanceof JBLabel label) {
        label.setVisible(!isSingleBlock);
      }
    }
  }

  public static void updateMinusButtonVisibility(Map<JBPanel<?>, JLabel> dynamicRowsMap) {
    int size = dynamicRowsMap.size();
    if (size == 0) return;

    boolean isEnabled = (size > 1);
    for (JLabel button : dynamicRowsMap.values()) {
      button.setEnabled(isEnabled);
      button.setVisible(isEnabled);
    }
  }

  public static void attachMinusButtonListener(JLabel minusButton, LocatorsUiButtonsCreator.ClickContextHolder clickContextHolder) {
    JPanel parentPanel = clickContextHolder.getParentPanel();
    JPanel fieldRow = clickContextHolder.getFieldRow();
    Node locatorTypeNode = clickContextHolder.getLocatorTypeNode();
    Map<JBPanel<?>, JLabel> dynamicRowsMap = clickContextHolder.getDynamicRowsMap();
    minusButton.addMouseListener(getMinusButtonListener(clickContextHolder, parentPanel, fieldRow, locatorTypeNode, dynamicRowsMap));
  }

  private static MouseAdapter getMinusButtonListener(LocatorsUiButtonsCreator.ClickContextHolder clickContextHolder,
                                                     JPanel parentPanel,
                                                     JPanel fieldRow,
                                                     Node locatorTypeNode,
                                                     Map<JBPanel<?>, JLabel> dynamicRowsMap) {
    return new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (parentPanel.getComponentCount() > clickContextHolder.getStaticComponentsCount() + 1) {
          int myIndex = findPanelIndex(parentPanel, fieldRow);
          if (myIndex != -1) {
            removeBoxFiller(myIndex, parentPanel);
            LocatorsXmlUtil.removeLocatorTypeNode(locatorTypeNode);
            parentPanel.remove(fieldRow);
            dynamicRowsMap.remove(fieldRow);
          }
          UiUtil.updatePanel(parentPanel);
          updateMinusButtonVisibility(dynamicRowsMap);
        }
      }
    };
  }

  private static int findPanelIndex(JPanel parentPanel, JPanel fieldRow) {
    int myIndex = -1;
    for (int i = 0; i < parentPanel.getComponentCount(); i++) {
      if (parentPanel.getComponent(i) == fieldRow) {
        myIndex = i;
        break;
      }
    }
    return myIndex;
  }

  private static void removeBoxFiller(int myIndex, JPanel parentPanel) {
    if (myIndex > 0 && parentPanel.getComponent(myIndex - 1) instanceof Box.Filler) {
      parentPanel.remove(myIndex - 1);
    }
  }

  public static JBLabel createRemoveButton(String label) {
    JBLabel removeLabel = ButtonUtil.createRemoveButton(label);
    removeLabel.putClientProperty(ACTION_KEY, REMOVE_ACTION_VALUE);
    return removeLabel;
  }

  public static JLabel createMinusButton() {
    JLabel minusButton = new JLabel(AllIcons.Testlum.Icons.Minus_icon);
    minusButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    return minusButton;
  }

  public static JLabel createPlusButton(String toolTip) {
    JLabel plusButton = new JLabel(AllIcons.Testlum.Icons.Plus_icon);
    plusButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    plusButton.setToolTipText(toolTip);
    return plusButton;
  }

  public static ActionLink createToggleLocatorPanelLink(JBPanel<?> targetDetailsPanel, RestoredPanelStateHolder stateHolder) {
    ToggleDetailsLink toggleAction = new ToggleDetailsLink(targetDetailsPanel, stateHolder);
    ActionLink link = new ActionLink(toggleAction);
    link.putClientProperty(ACTION_LINK_TYPE, TOGGLE_ACTION_LINK_VALUE);
    PanelControl expandControl = toggleAction::toggleLinkState;
    link.putClientProperty(CONTROL_CLIENT_KEY, expandControl);
    link.setAlignmentY(Component.CENTER_ALIGNMENT);
    return link;
  }

  private static class ToggleDetailsLink extends AbstractAction {

    private boolean expanded = false;
    private final JBPanel<?> targetDetailsPanel;
    private final RestoredPanelStateHolder stateHolder;

    private ToggleDetailsLink(JBPanel<?> targetDetailsPanel, RestoredPanelStateHolder stateHolder) {
      super(OPEN_DETAILS_LABEL);
      putValue(SMALL_ICON, AllIcons.General.ArrowDown);
      this.targetDetailsPanel = targetDetailsPanel;
      this.stateHolder = stateHolder;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
      toggleLinkState(!expanded);
    }

    public void toggleLinkState(boolean expand) {
      if (this.expanded == expand) {
        return;
      }
      this.expanded = expand;
      targetDetailsPanel.setVisible(expanded);
      putValue(NAME, expanded ? HIDE_DETAILS_LABEL : OPEN_DETAILS_LABEL);
      putValue(SMALL_ICON, expanded ? AllIcons.General.ArrowUp : AllIcons.General.ArrowDown);
      PanelStateRestorer.getConfigPanelStateAction((JBPanel<?>)targetDetailsPanel.getParent(), stateHolder).accept(expanded);
      Container parent = targetDetailsPanel.getTopLevelAncestor();
      if (parent != null) {
        parent.revalidate();
        parent.repaint();
      }
    }
  }
}
