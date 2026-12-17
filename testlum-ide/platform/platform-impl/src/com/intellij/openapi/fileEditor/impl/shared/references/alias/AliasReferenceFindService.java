// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.references.alias;

import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import org.w3c.dom.Node;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * Service interface for finding alias references and usages across scenario files.
 * <p>
 * Extends {@link CrossReferenceService} with lookup operations that take scenario
 * tags and configuration XML files into account.
 */
public interface AliasReferenceFindService extends CrossReferenceService {

  /**
   * Returns the service instance for the given project.
   *
   * @param project the project
   * @return the service registered for the project
   */
  static AliasReferenceFindService getInstance(Project project) {
    return project.getService(AliasReferenceFindService.class);
  }

  /**
   * Finds the set of files in which the given identifier is used.
   *
   * <p>If the identifier's declaration cannot be resolved, the search falls back
   * to locating usages without a declaration - it finds the usages inside PSI-files based on {@param identifier}.
   *
   * @param typeId          the cross-reference type
   * @param identifier      the identifier to search for
   * @param scenarioTagName the scenario tag name used to resolve the declaration
   * @return the set of file paths containing usages; empty if none are found
   */
  Set<Path> findUsageFiles(CrossReferenceType typeId, Node configNode, VirtualFile file, String identifier);

  /**
   * Finds usages of an identifier of the given configuration tag (e.g. postgres, mysql, etc).
   * <p>
   * Commits all uncommitted documents before searching. If the declaration cannot
   * be resolved, it finds the usages inside PSI-files based on {@param identifier}.
   *
   * @param typeId        the cross-reference type
   * @param configXmlName the name of the configuration tag holding the declaration
   * @param identifier    the identifier to search for
   * @param relativeTo    the base path/context used to compute relative paths in {@link UsageInfo}
   * @return the list of usages found
   */
  List<CrossReferenceService.UsageInfo> findUsagesOfConfigType(CrossReferenceType typeId, Node configNode, VirtualFile file, String identifier, String relativeTo);

  /**
   * Counts the usages of an identifier declared in the given configuration tag (e.g. postgres, mysql, etc).
   *
   * @param typeId        the cross-reference type
   * @param configXmlName the name of the configuration tag holding the declaration
   * @param identifier    the identifier to search for
   * @return the number of usages found
   */
  int countUsages(CrossReferenceType typeId, Node configNode, VirtualFile file, String identifier);

  /**
   * Returns all identifiers of the given type for the specified scenario tags.
   * <p></p>
   * If a configuration XML cannot be determined for one of the tags, all
   * declarations of the given type in the project are returned instead.
   *
   * @param typeId           the cross-reference type
   * @param scenarioTagNames the scenario tag names
   * @return the list of identifiers; empty if the type is not found
   */
  List<String> getAllIdentifiersForScenarioTag(CrossReferenceType typeId, String ... scenarioTagNames);


}
