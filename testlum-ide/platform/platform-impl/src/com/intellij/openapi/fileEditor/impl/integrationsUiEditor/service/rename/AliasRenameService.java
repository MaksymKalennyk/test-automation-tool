// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.rename;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.rename.dto.AliasRenameRequest;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.ValidationUtil;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTracker;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTrackerPsiUtil;
import com.intellij.openapi.fileEditor.impl.shared.psi.PsiXmlUtil;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceRenamingService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.util.ValidatorUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import org.w3c.dom.Node;

import javax.swing.SwingUtilities;
import java.awt.Container;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.ALIAS_ATTR_NAME;

@Service(Service.Level.PROJECT)
public final class AliasRenameService {

  private final Project project;
  private final LinkTracker linkTracker;
  private final CrossReferenceRenamingService crossReferenceRenameService;

  public static AliasRenameService getInstance() {
    return ActiveProjectHolder.getActiveProject().getService(AliasRenameService.class);
  }

  private AliasRenameService(Project project) {
    this.project = project;
    this.linkTracker = LinkTracker.getInstance(project);
    this.crossReferenceRenameService = CrossReferenceRenamingService.getInstance(project);
  }

  public void renameAlias(AliasRenameRequest renameRequest, IntegrationsPreviewFileEditor editor, Runnable onAliasChanged) {
    String currentAliasValue = renameRequest.getAliasAttributeFromNode();
    String newAliasValue = renameRequest.getAliasFieldText();

    if (newAliasValue.isEmpty()) {
      clearAliasAndSaveLink(renameRequest, currentAliasValue, editor.getFile());
      return;
    }
    String previousAliasValue = resolvePreviousAlias(renameRequest, currentAliasValue);
    if (isFreshAliasOrUnchanged(previousAliasValue, newAliasValue)) {
      persistNewAliasValueDirectly(renameRequest, currentAliasValue, newAliasValue);
      return;
    }
    Container integrationListPanel = SwingUtilities.getAncestorOfClass(ConfigRoundedPanel.class, renameRequest.aliasField());
    if (isAliasValid(renameRequest, newAliasValue, integrationListPanel)) {
      performAliasRename(renameRequest, previousAliasValue, newAliasValue, editor, onAliasChanged);
      ValidatorUtil.resetInfoBorder(renameRequest.aliasField());
    }
  }

  private void clearAliasAndSaveLink(AliasRenameRequest aliasRenameRequest, String currentAlias, VirtualFile file) {
    if (!currentAlias.isEmpty()) {
      linkTracker.createLink(aliasRenameRequest.file(), aliasRenameRequest.configNode(), currentAlias);
      PsiXmlUtil.changeAttributeValue(aliasRenameRequest.configNode(), "", ALIAS_ATTR_NAME, file);
      XMLUtil.setAttribute(aliasRenameRequest.configNode(), ALIAS_ATTR_NAME, "");
    }
  }

  private String resolvePreviousAlias(AliasRenameRequest renameRequest, String currentAlias) {
    return currentAlias.isEmpty() ? linkTracker.findLinkFor(renameRequest.file(),renameRequest.configNode()) : currentAlias;
  }

  private boolean isFreshAliasOrUnchanged(String previousAliasValue, String newAliasValue) {
    return previousAliasValue == null || previousAliasValue.isEmpty() || newAliasValue.equals(previousAliasValue);
  }

  private void persistNewAliasValueDirectly(AliasRenameRequest renameRequest, String currentAliasValue, String newAliasValue) {
    if (!newAliasValue.equals(currentAliasValue)) {
      PsiXmlUtil.changeAttributeValue(renameRequest.configNode(), newAliasValue, ALIAS_ATTR_NAME, renameRequest.file());
      XMLUtil.setAttribute(renameRequest.configNode(), ALIAS_ATTR_NAME, newAliasValue);
    }
    linkTracker.removeLinkForNode(renameRequest.file(), renameRequest.configNode());
  }

  private boolean isAliasValid(AliasRenameRequest renameRequest, String newAliasValue, Container integrationListPanel) {
    return renameRequest.validator().isFieldValid(renameRequest.aliasField())
           && ValidationUtil.validateAliasField(newAliasValue,
                                                integrationListPanel,
                                                XMLUtil.getNodeAttribute(renameRequest.configNode(), ALIAS_ATTR_NAME),
                                                renameRequest.uiTag());
  }

  /**
   * Performs the actual alias rename. The whole process of validation look like this:
   * 1. Tries to fetch "alias" attribute from the config {@link Node}.
   * 2. Renames all the usages that where found with this declaration.
   * 3. If the attribute is not found (so there is not declaration),
   * it means that the alias value is empty or has been cleared. In this case,
   * it tryies to resolve the previously saved alias for this node using {@link LinkTracker}.
   * 3. If the saved value is present, it finds all the usages (PSI-elements)
   * and renames them.
   *
   * @param renameRequest       the object with all required data to perform the rename
   * @param previousAliasValue  the value found previously either from node or from {@link LinkTracker}
   * @param newAliasValue       the new value to be set
   * @param editor              file editor
   * @param onAliasChanged      post rename action
   */
  private void performAliasRename(AliasRenameRequest renameRequest, String previousAliasValue, String newAliasValue,
                                  IntegrationsPreviewFileEditor editor, Runnable onAliasChanged) {
    editor.flushDomToTextSilently();
    boolean renamed = crossReferenceRenameService.rename(
      CrossReferenceType.INTEGRATION,
      renameRequest.configNode(), renameRequest.file(),
      previousAliasValue, newAliasValue, false);
    if (!renamed) {
      crossReferenceRenameService.renameIdentifierInScenarios(CrossReferenceType.INTEGRATION, previousAliasValue, newAliasValue);
    }
    PsiXmlUtil.changeAttributeValue(renameRequest.configNode(), newAliasValue, ALIAS_ATTR_NAME, editor.getFile());
    XMLUtil.setAttribute(renameRequest.configNode(), ALIAS_ATTR_NAME, newAliasValue);
    linkTracker.removeLinkForNode(renameRequest.file(), renameRequest.configNode());
    onAliasChanged.run();
  }
}