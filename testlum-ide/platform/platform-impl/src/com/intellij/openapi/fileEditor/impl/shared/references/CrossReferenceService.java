// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.references;

import com.intellij.openapi.fileEditor.impl.shared.references.alias.AliasReferenceFindService;
import com.intellij.openapi.fileEditor.impl.shared.references.locator.LocatorReferenceFindService;

import java.nio.file.Path;
import java.util.List;

/**
 * Base contract for services that resolve cross-references between configuration
 * elements and the scenarios that use them.
 * <p>
 * Defines the shared {@link UsageInfo} type and the common identifier and
 * lifecycle operations refined by specialized services such as
 * {@link AliasReferenceFindService} or {@link LocatorReferenceFindService}.
 */
public interface CrossReferenceService {

  /**
   * Returns all known identifiers of the given cross-reference type.
   *
   * @param typeId the cross-reference type
   * @return the list of identifiers
   */
  List<String> getAllIdentifiers(CrossReferenceType typeId);

  /**
   * Marks the identifier of the given type as removed to exclude it from further
   * usage searches.
   *
   * @param typeId     the cross-reference type
   * @param identifier the identifier to mark as removed
   */
  void markRemoved(CrossReferenceType typeId, String identifier);

  /**
   * Clears any pending (not yet applied) changes for the given cross-reference type.
   *
   * @param typeId the cross-reference type
   */
  void clearPending(CrossReferenceType typeId);

  /**
   * A single cross-reference usage.
   *
   * @param filePath    the absolute path to the file containing the usage
   * @param displayPath the path shown to the user
   * @param lineNumber  the line number of the usage
   * @param lineText    the text of the line containing the usage
   */
  record UsageInfo(Path filePath, String displayPath, int lineNumber, String lineText) {}
}