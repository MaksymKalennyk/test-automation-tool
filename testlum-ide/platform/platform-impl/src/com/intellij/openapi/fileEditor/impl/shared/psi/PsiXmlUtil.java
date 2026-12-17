// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.psi;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTrackerPathUtil;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTrackerPsiUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlTag;
import org.w3c.dom.Node;

public final class PsiXmlUtil {

  /**
   * This method is used to change the attribute of the XML node
   * within the actual (live) XML document with the help of PSI elements.
   * <p>
   * We're using {@link LinkTrackerPsiUtil#findPsiTagForDomNode} to find the PSI-element.
   * - It takes our {@param node} and uses {@link LinkTrackerPathUtil#buildPath} to build
   * a path from the node up to the root.
   * - Then it takes a live PSI file from {@param file}, takes the XML root of it
   * and uses {@link LinkTrackerPsiUtil#traversePath} to find a live PSI-element
   * from a previously fetched path.
   *
   * @param node            node to change attribute value for
   * @param newValue        the new value to set
   * @param attributeName   the name of the attribute to change
   * @param file            file where to find and change the PSI-element
   */
  public static void changeAttributeValue(final Node node, final String newValue, final String attributeName, final VirtualFile file) {
    ApplicationManager.getApplication().invokeLater(() -> {
      Project project = ActiveProjectHolder.getActiveProject();
      if (project.isDisposed() || !file.isValid()) {
        return;
      }
      WriteCommandAction.runWriteCommandAction(project, () -> {
        XmlTag psiNode = LinkTrackerPsiUtil.findPsiTagForDomNode(file, node, project);
        if (psiNode == null) {
          return;
        }
        XmlAttribute attr = psiNode.getAttribute(attributeName);
        if (attr == null) {
          return;
        }
        attr.setValue(newValue);
      });
    });
  }

}
