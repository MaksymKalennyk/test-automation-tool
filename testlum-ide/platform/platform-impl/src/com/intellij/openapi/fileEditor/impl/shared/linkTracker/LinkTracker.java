// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.linkTracker;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.util.indexing.FileBasedIndex;
import org.w3c.dom.Node;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * This is the service that saves the links between XML nodes of declaration (alias, locatorID)
 * and their last known values.
 * <p>
 * It allows renaming usages even when the identifier has been cleared completely.
 * <p>
 * Main problem: after the identifier has been cleared, {@link CrossReferenceService}
 * can't find the usages anymore as {@link FileBasedIndex} doesn't contain declaration
 * of this identifier, so the rename operation is not possible to be performed.
 * <p>
 * To resolve this problem, {@link LinkTracker} stores the link "node -> lastKnownIdentifier" in
 * the memory ({@link #runtimeLinks}) until user enters new identifier. In this case, we store the link after
 * DOM reparse (that triggers with selectNorify, document reparse listener, etc), manual
 * changes in XML file (insertion/deletion/changing XML tags), any UI changes.
 * <p>
 * This service cannot help with saving the links after the node has been completely cut
 * and paste somewhere (so obvious reasons) and after IDE restarts (as we don't store those
 * links in persistent memory).
 * <p>
 * SmartPointer and positional path are stored as {@link LinkedTag} object - method {@link #createLink}.
 * <p>
 * Usage flow:
 * - After an identifier gets cleared, new {@link LinkedTag} is put into {@link #runtimeLinks};
 * - When the user enters a new identifier, {@link #findLinkFor} is called. If the link is found,
 *  we return {@link LinkedTag#lastKnownAlias}.
 * - If the user deletes the node, {@link #captureDeletionPath} saves the position, and after
 * deletion, {@link #onNodeDeleted} shifts the positions to minus one (those that need to be shifted).
 *
 */
@Service(Service.Level.PROJECT)
public final class LinkTracker {

  private final Project project;
  private final Map<String, LinkedTag> runtimeLinks = new ConcurrentHashMap<>();

  public LinkTracker(Project project) {
    this.project = project;
  }

  public static LinkTracker getInstance(final Project project) {
    return project.getService(LinkTracker.class);
  }

  /**
   * Creates a link for the provided DOM node.
   *
   * @param file the virtual file associated with the DOM node
   * @param domNode the DOM node for which the link is being created
   * @param lastKnownAlias the alias to be associated with the DOM node
   * @return a unique identifier for the created link, or null if the link could not be created
   */
  public String createLink(final VirtualFile file, final Node domNode, final String lastKnownAlias) {
    XmlTag psiTag = LinkTrackerPsiUtil.findPsiTagForDomNode(file, domNode);
    if (psiTag == null) {
      return null;
    }

    List<PathSegment> path = LinkTrackerPathUtil.buildPath(domNode);
    if (path.isEmpty()) {
      return null;
    }

    String linkId = UUID.randomUUID().toString();
    runtimeLinks.put(linkId, new LinkedTag(
      LinkTrackerPsiUtil.createPointer(psiTag), lastKnownAlias, file.getPath(), path));
    return linkId;
  }

  /**
   * Finds a link associated with a DOM node in the specified virtual file.
   * <p>
   * This method attempts to retrieve a link for the given DOM node by first
   * searching for a corresponding XML tag using a smart pointer. If no smart pointer
   * is found, it falls back to locating the link based on the positional path
   * of the node in the file.
   * <p>
   *
   * @param file the virtual file associated with the DOM node
   * @param domNode the DOM node for which the link is being searched
   * @return the identifier associated with the link, or null if no link is found
   */
  public String findLinkFor(final VirtualFile file, final Node domNode) {
    XmlTag currentPsiTag = LinkTrackerPsiUtil.findPsiTagForDomNode(file, domNode);
    if (currentPsiTag == null) {
      return null;
    }

    // Try to find SmartPointer
    for (LinkedTag linkedTag : runtimeLinks.values()) {
      XmlTag xmlSmartPointer = linkedTag.getPointerElement();
      if (xmlSmartPointer != null && xmlSmartPointer.equals(currentPsiTag)) {
        return linkedTag.lastKnownAlias;
      }
    }

    // If not found - try to find via a positional path
    List<PathSegment> currentPath = LinkTrackerPathUtil.buildPath(domNode);
    String filePath = file.getPath();
    for (LinkedTag linked : runtimeLinks.values()) {
      if (!filePath.equals(linked.filePath)) {
        continue;
      }
      if (linked.path.equals(currentPath)) {
        linked.setPointer(LinkTrackerPsiUtil.createPointer(currentPsiTag));
        return linked.lastKnownAlias;
      }
    }
    return null;
  }

  /**
   * Removes the saved link of the node. This is called when
   * the node identifier (alias/locatorId) is not empty anymore
   * so we don't need to store it and the regular flow with
   * {@link CrossReferenceService} could find the usages.
   *
   * @param file integrations/locators file.
   * @param domNode DOM node which link has to be removed from the list.
   */
  public void removeLinkForNode(final VirtualFile file, final Node domNode) {
    List<PathSegment> targetPath = LinkTrackerPathUtil.buildPath(domNode);
    String filePath = file.getPath();
    List<String> linksToRemove = new ArrayList<>();
    runtimeLinks.forEach((id, linked) -> {
      if (filePath.equals(linked.filePath) && linked.path.equals(targetPath)) {
        linksToRemove.add(id);
      }
    });
    linksToRemove.forEach(runtimeLinks::remove);
  }

  /**
   * It saves the position (path) of the node whenever the user deletes the one.
   * Further this path is used to shift the positions after the deletion with
   * the method {@link #onNodeDeleted}.
   *
   * @return path of the deleted node
   */
  public List<PathSegment> captureDeletionPath(final Node nodeToBeDeleted) {
    if (nodeToBeDeleted.getParentNode() == null) {
      System.err.println("Node already detached from DOM");
      return Collections.emptyList();
    }
    return LinkTrackerPathUtil.buildPath(nodeToBeDeleted);
  }

  /**
   * Shifts the positions to minus one (those that need to be shifted) after the node deletion.
   *
   * @param file virtual file of integrations/locators.
   * @param deletedPath path of the deleted node
   */
  public void onNodeDeleted(final VirtualFile file, final List<PathSegment> deletedPath) {
    if (deletedPath.isEmpty()) {
      return;
    }
    String filePath = file.getPath();
    List<String> linksToRemove = new ArrayList<>();

    runtimeLinks.forEach((id, linked) -> {
      if (!filePath.equals(linked.filePath)) {
        return;
      }
      List<PathSegment> shiftedPath = LinkTrackerPathUtil.shiftPathAfterDeletion(linked.path, deletedPath);
      if (shiftedPath == null) {
        linksToRemove.add(id);
      } else if (shiftedPath != linked.path) {
        runtimeLinks.put(id, linked.withPath(shiftedPath));
      }
    });
    linksToRemove.forEach(runtimeLinks::remove);
  }

  /**
   * Updates SmartPointer after writeDocument has been called (so a new document has been written).
   * @param file the file that has been written
   */
  public void reconcileAfterReparse(final VirtualFile file) {
    String filePath = file.getPath();
    for (LinkedTag linked : runtimeLinks.values()) {
      if (!filePath.equals(linked.filePath)) {
        continue;
      }
      if (linked.getPointerElement() == null) {
        XmlTag fresh = LinkTrackerPsiUtil.resolveTagByPath(file, linked.path);
        if (fresh != null) {
          linked.setPointer(LinkTrackerPsiUtil.createPointer(fresh));
        }
      }
    }
  }

}