// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.label;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.panel.AliasUsagePanel;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.panel.IntegrationHeaderComponent;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTracker;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.alias.AliasReferenceFindService;
import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectUtil;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Optional;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.ALIAS_FIELD_TYPE_VALUE;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.INTEGRATION_FIELD_TYPE_KEY;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.ALIAS_ATTR_NAME;

public final class ShowAllIcon extends JBLabel {

  public ShowAllIcon(Node configNode, IntegrationHeaderComponent headerComponent, UiTagSelectable tag, VirtualFile file) {
    super(AllIcons.Testlum.Icons.Show_all);
    setToolTipText("View scenarios");
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    addMouseListener(new ShowAllMouseListener(configNode, headerComponent, tag, file));
  }

  private static class ShowAllMouseListener extends MouseAdapter {

    private final Node configNode;
    private final IntegrationHeaderComponent headerComponent;
    private final UiTagSelectable tag;
    private final VirtualFile file;

    private ShowAllMouseListener(Node configNode, IntegrationHeaderComponent headerComponent, UiTagSelectable tag, VirtualFile file) {
      this.configNode = configNode;
      this.headerComponent = headerComponent;
      this.tag = tag;
      this.file = file;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
      processShowAllClick();
    }

    private void processShowAllClick() {
      Node aliasAttr = XMLUtil.getNodeAttribute(configNode, ALIAS_ATTR_NAME);
      if (aliasAttr == null) {
        return;
      }
      Project project = ProjectUtil.guessProjectForFile(file);
      if (project == null) {
        return;
      }
      String aliasValue = aliasAttr.getNodeValue();
      if (StringUtil.isEmptyOrSpaces(aliasValue)) {
        aliasValue = LinkTracker.getInstance(project).findLinkFor(file, configNode);
      }
      AliasReferenceFindService service = AliasReferenceFindService.getInstance(project);
      List<CrossReferenceService.UsageInfo> usages =
        service.findUsagesOfConfigType(CrossReferenceType.INTEGRATION, configNode, file, aliasValue, "scenarios");
      List<String> displayPaths = usages.stream().map(CrossReferenceService.UsageInfo::displayPath).distinct().toList();
      String displayAliasValue = findAliasField().map(JTextComponent::getText).orElse(aliasValue);
      JPanel usagePanel = new AliasUsagePanel(displayAliasValue, displayPaths);
      new CustomEditorDialog(project, "OK", null, "Alias usage", usagePanel)
        .showAndGet();
    }

    private Optional<JTextComponent> findAliasField() {
      JBPanel<?> headerRow = headerComponent.getHeaderRow();
      return Optional.ofNullable(UIUtils.findComponentWithClientProperty(
        headerRow, INTEGRATION_FIELD_TYPE_KEY, ALIAS_FIELD_TYPE_VALUE))
        .filter(JTextComponent.class::isInstance)
        .map(JTextComponent.class::cast);
    }
  }
}
