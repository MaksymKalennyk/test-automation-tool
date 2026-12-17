// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.alias.AliasFieldContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.IntegrationsChangeService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTracker;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.alias.AliasReferenceFindService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.util.text.Strings;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.JComponent;
import javax.swing.text.JTextComponent;
import java.awt.Container;
import java.util.List;
import java.util.stream.Collectors;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;

public class IntegrationsUiUtil {

  public static String getMessageForChangeBalloon(AliasFieldContext fieldContext, JTextComponent aliasField, UiTagSelectable tag) {
    VirtualFile file = fieldContext.dependencies().fileEditor().getFile();
    Node configNode = fieldContext.configNode();
    AliasReferenceFindService crossRefService = AliasReferenceFindService.getInstance(ActiveProjectHolder.getActiveProject());
    String selectedConfig = IntegrationsXmlUtil.getAliasFromNode(configNode);
    if (Strings.isEmptyOrSpaces(selectedConfig)) {
      selectedConfig = LinkTracker.getInstance(ActiveProjectHolder.getActiveProject()).findLinkFor(file, configNode);
    }
    if (!Strings.isEmptyOrSpaces(selectedConfig)) {
      return String.format(ALIAS_CHANGE_MESSAGE, crossRefService.countUsages(CrossReferenceType.INTEGRATION, configNode, file, selectedConfig));
    }
    return "No scenario found for selected alias";
  }

  public static String getToggleLabel(boolean isSelected) {
    return isSelected ? TOGGLE_ENABLED_LABEL : TOGGLE_DISABLED_LABEL;
  }

  public static void removePanelWithNode(JBPanel<?> configPanel, Node configNode, UiTagSelectable tag,
                                         RestoredPanelStateHolder stateHolder, VirtualFile file) {
    stateHolder.toggleConfigPanelExpandedState(tag, configPanel, false);
    IntegrationsChangeService.processConfigRemoving(configPanel.getParent(), configPanel, configNode, file);
  }

  public static List<JTextComponent> collectConfigAliasesFromContainer(Container panel) {
    List<JComponent> fields = UIUtils.findComponentsWithProperty(panel, INTEGRATION_FIELD_TYPE_KEY, ALIAS_FIELD_TYPE_VALUE);
    return fields.stream()
      .filter(JTextComponent.class::isInstance)
      .map(JTextComponent.class::cast)
      .collect(Collectors.toList());
  }

}
