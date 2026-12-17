// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.service;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.search.GlobalSearchScope;
import org.jetbrains.annotations.NotNull;

public final class CrossReferenceSearchScope {

  private CrossReferenceSearchScope() {}

  public static GlobalSearchScope scenariosScope(final Project project) {
    return GlobalSearchScope.projectScope(project).intersectWith(
      new GlobalSearchScope(project) {
        @Override
        public boolean isSearchInModuleContent(@NotNull Module module) {
          return true;
        }

        @Override
        public boolean isSearchInLibraries() {
          return false;
        }

        @Override
        public boolean contains(@NotNull VirtualFile file) {
          if (!file.getName().endsWith(FileUtils.XML_FILE_EXTENSION)) {
            return false;
          }
          String path = file.getPath();
          if (!path.contains("/scenarios/")) {
            return false;
          }
          String activeResourcePath = ActiveProjectHolder.getResourcePath(project);
          if (activeResourcePath != null) {
            String normalizedActivePath = activeResourcePath.replace("\\", "/");
            if (!path.startsWith(normalizedActivePath)) {
              return false;
            }
          }
          return true;
        }
      }
    );
  }

  public static GlobalSearchScope integrationUsagesScope(final Project project) {
    return scenariosScope(project);
  }

  public static GlobalSearchScope locatorUsagesScope(final Project project) {
    return scenariosScope(project);
  }
}
