// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiFile;

import java.util.*;

public final class PsiFileUtils {

  /**
   * Breadth-first search for {@code fileName} starting at the scenario directory.
   * Files directly in the scenario dir take priority over the same name in subfolders.
   * Never searches above the scenario directory.
   * <p>
   * We're not using {@link FileUtils#findFile} becuase it's Depth-first search.
   */
  public static Optional<PsiFile> findFileClosestFirstOccurrence(final PsiDirectory scenarioDir, final String fileName) {
    String targetFileName = fileName.startsWith("/") ? fileName.substring(1) : fileName;
    Deque<PsiDirectory> foldersQueue = new ArrayDeque<>();
    foldersQueue.add(scenarioDir);
    while (!foldersQueue.isEmpty()) {
      List<PsiDirectory> nextFolderLevel = new ArrayList<>();
      for (int i = 0; i < foldersQueue.size(); i++) {
        PsiDirectory dir = foldersQueue.poll();
        PsiFile candidate = dir.findFile(targetFileName);
        if (candidate != null) {
          return Optional.of(candidate);
        }
        Collections.addAll(nextFolderLevel, dir.getSubdirectories());
      }
      foldersQueue.addAll(nextFolderLevel);
    }
    return Optional.empty();
  }

}
