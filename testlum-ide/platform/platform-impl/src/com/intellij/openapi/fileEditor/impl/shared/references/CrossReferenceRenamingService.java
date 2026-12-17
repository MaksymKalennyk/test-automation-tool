// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.references;

import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTracker;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import org.w3c.dom.Node;

import java.nio.file.Path;
import java.util.Map;

/**
 * Renames cross-reference identifiers (aliases, locators) across their
 * declaration and all usages within the project.
 * <p>
 * When a declaration can be resolved, renaming is performed via PSI references
 * inside a {@link com.intellij.openapi.command.WriteCommandAction}; otherwise it
 * falls back to renaming the identifier directly in scenario files
 * (finding and renaming PSI elements).
 */
public interface CrossReferenceRenamingService {

  /**
   * Returns the service instance for the given project.
   *
   * @param project the project
   * @return the service registered for the project
   */
  static CrossReferenceRenamingService getInstance(Project project) {
    return project.getService(CrossReferenceRenamingService.class);
  }

  /**
   * Renames an identifier resolved from its declaration.
   *
   * @param typeId        the cross-reference type
   * @param oldIdentifier the current identifier
   * @param newIdentifier the new identifier
   * @param onlyUsage     if {@code true}, only usages are renamed and the declaration
   *                      is left unchanged; if {@code false}, the declaration is renamed too
   * @return {@code true} when the rename completes
   */
  boolean rename(CrossReferenceType typeId, String oldIdentifier, String newIdentifier, boolean onlyUsage);

  /**
   * Resolves the declaration from the given DOM node and renames it with usages.
   * Ensures that the declaration is most recently saved in the DOM. If the declaration
   * is not found, uses {@param savedIdentifier} from {@link LinkTracker} to find usages.
   *
   * @param typeId            the cross-reference type
   * @param file              locators/integrations file where the declaration is located
   * @param domNode           the DOM node holding the declaration
   * @param savedIdentifier   the saved identifier from {@link LinkTracker}
   * @param newIdentifier     the new identifier
   * @param onlyUsage         if {@code true}, only usages are renamed and the declaration
   *                          is left unchanged; if {@code false}, the declaration is renamed too
   * @return {@code true} when the rename completes
   */
  boolean rename(final CrossReferenceType typeId, final Node domNode, final VirtualFile file,
                 final String savedIdentifier, String newIdentifier, boolean onlyUsage);

  /**
   * Renames an alias identifier whose declaration is related to the given configuration tag (e.g. postgres, mysql, etc).
   *
   * @param typeId        the cross-reference type
   * @param configXmlName the name of the configuration tag holding the declaration
   * @param oldIdentifier the current identifier
   * @param newIdentifier the new identifier
   * @param onlyUsage     if {@code true}, only usages are renamed and the declaration
   *                      is left unchanged; if {@code false}, the declaration is renamed too
   * @return {@code true} when the rename completes
   */
  boolean rename(CrossReferenceType typeId, String configXmlName, String oldIdentifier, String newIdentifier, boolean onlyUsage);

  /**
   * Renames an alias to a different new value in each file, as specified by the
   * given per-file mapping.
   *
   * @param typeId         the cross-reference type
   * @param configXmlName  the name of the configuration tag holding the declaration
   * @param oldIdentifier  the current identifier
   * @param fileToNewValue mapping from file path to the new value to apply in that file
   * @return {@code true} when the rename completes
   */
  boolean renameAliasWithNewValuePerFile(CrossReferenceType typeId, String configXmlName, String oldIdentifier, Map<Path, String> fileToNewValue);

  /**
   * Renames a locator to a different new value in each file, as specified by the
   * given per-file mapping. Locator values are normalized so that only the segment
   * after the last {@code '.'} is applied.
   *
   * @param typeId         the cross-reference type
   * @param oldIdentifier  the current identifier
   * @param fileToNewValue mapping from file path to the new value to apply in that file
   * @return {@code true} when the rename completes
   */
  boolean renameLocatorWithNewValuePerFile(CrossReferenceType typeId, String oldIdentifier, Map<Path, String> fileToNewValue);

  /**
   * Renames the usages directly across scenario files, without resolving a declaration.
   *
   * @param typeId        the cross-reference type
   * @param oldIdentifier the current identifier
   * @param newIdentifier the new identifier
   * @return {@code true} when the rename completes
   */
  boolean renameIdentifierInScenarios(CrossReferenceType typeId, String oldIdentifier, String newIdentifier);

}