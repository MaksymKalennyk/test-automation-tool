// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.linkTracker;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.SmartPointerManager;
import com.intellij.psi.SmartPsiElementPointer;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import org.w3c.dom.Node;

import java.util.List;

public final class LinkTrackerPsiUtil {

  public static XmlTag findPsiTagForDomNode(VirtualFile file, Node domNode) {
    List<PathSegment> path = LinkTrackerPathUtil.buildPath(domNode);
    return path.isEmpty() ? null : resolveTagByPath(file, path);
  }

  public static XmlTag resolveTagByPath(VirtualFile file, List<PathSegment> path) {
    if (!(PsiManager.getInstance(ActiveProjectHolder.getActiveProject()).findFile(file) instanceof XmlFile psiFile)) {
      return null;
    }
    XmlTag root = psiFile.getRootTag();
    return root != null ? traversePath(root, path, 0) : null;
  }

  /**
   * Finds the live PSI-element.
   * <p>
   * It takes {@param domNode} and uses {@link LinkTrackerPathUtil#buildPath} to build
   * a path from the node up to the root.
   * Then it takes a live PSI file from {@param file}, takes the XML root of it
   * and uses {@link LinkTrackerPsiUtil#traversePath} to find a live PSI-element
   * from a previously fetched path.
   *
   * @param file      file where to find the PSI-element
   * @param domNode   node to find
   * @param project   the active project
   * @return actual (live) PSI-element of {@param domNode}
   */
  public static XmlTag findPsiTagForDomNode(VirtualFile file, Node domNode, Project project) {
    PsiFile psiFile = PsiManager.getInstance(project).findFile(file);
    if (!(psiFile instanceof XmlFile psiXmlFile)) {
      return null;
    }
    XmlTag root = psiXmlFile.getRootTag();
    if (root == null) {
      return null;
    }
    List<PathSegment>path = LinkTrackerPathUtil.buildPath(domNode);
    return traversePath(root, path, 0);
  }

  public static SmartPsiElementPointer<XmlTag> createPointer(XmlTag tag) {
    return SmartPointerManager.getInstance(ActiveProjectHolder.getActiveProject()).createSmartPsiElementPointer(tag);
  }

  private static XmlTag traversePath(XmlTag root, List<PathSegment> path, int depth) {
    if (depth >= path.size()) {
      return root;
    }
    PathSegment seg = path.get(depth);
    int count = 0;
    for (XmlTag child : root.getSubTags()) {
      if (child.getLocalName().equals(seg.tagName())) {
        if (count == seg.index()) {
          return traversePath(child, path, depth + 1);
        }
        count++;
      }
    }
    return null;
  }

}
