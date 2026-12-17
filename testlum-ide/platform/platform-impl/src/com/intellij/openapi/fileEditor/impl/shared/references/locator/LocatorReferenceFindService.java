// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.references.locator;

import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import org.w3c.dom.Node;

import java.util.List;

/**
 * Finds cross-reference usages for locators declared in the project.
 * <p>
 * Extends {@link CrossReferenceService} with locator-specific lookup operations.
 * All operations run within an {@link com.intellij.openapi.application.ReadAction}.
 * When the declaration cannot be resolved, the search falls back to locating usages
 * without a declaration (parsing and changing the PSI-elements directly).
 */
public interface LocatorReferenceFindService extends CrossReferenceService {

  /**
   * Returns the service instance for the given project.
   *
   * @param project the project
   * @return the service registered for the project
   */
  static LocatorReferenceFindService getInstance(Project project) {
    return project.getService(LocatorReferenceFindService.class);
  }

  /**
   * Finds usages of the given identifier.
   *
   * @param typeId     the cross-reference type
   * @param identifier the identifier (locatorID) to search for
   * @param relativeTo the base folder path used to compute relative paths in {@link UsageInfo};
   *                   "scenarios" commonly;
   * @return the list of usages found
   */
  List<CrossReferenceService.UsageInfo> findUsages(CrossReferenceType typeId, Node locatorNode, VirtualFile file, String identifier, String relativeTo);

  /**
   * Counts the usages of the given identifier.
   *
   * @param typeId     the cross-reference type
   * @param identifier the identifier to search for
   * @return the number of usages found
   */
  int countUsages(CrossReferenceType typeId, Node locatorNode, VirtualFile file, String identifier);

}
