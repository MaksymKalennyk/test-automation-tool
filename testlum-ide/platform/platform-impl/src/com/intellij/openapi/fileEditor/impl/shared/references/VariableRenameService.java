// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.references;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;

/**
 * Public entry point for renaming variable / variation usages ({{name}}) from UI.
 * <p>
 * It renames only usages, never the declaration: the caller's own field listener already rewrites
 * the <var name/> attribute or CSV column name.
 */
public interface VariableRenameService {

  static VariableRenameService getInstance(Project project) {
    return project.getService(VariableRenameService.class);
  }

  /**
   * Renames every {{oldName} usage visible from scenarioFile to {@code {{newName}}}.
   *
   * @param oldName      current variable name (no braces)
   * @param newName      new variable name (no braces)
   * @param scenarioFile the scenario XML file that declares the variable
   * @return number of usage occurrences rewritten
   */
  int renameVariableUsages(final String oldName, final String newName, final VirtualFile scenarioFile);

  /**
   * Renames every {{oldName}} usage of a variation column to {{newName}}.
   *
   * @param oldName current column name
   * @param newName new column name
   * @param csvFile the variation CSV whose column was renamed
   * @return number of usage occurrences rewritten
   */
  int renameVariationUsages(final String oldName, final String newName, final VirtualFile csvFile);
}
