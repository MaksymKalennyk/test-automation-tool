// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util;

import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.util.indexing.FileBasedIndex;
import com.intellij.util.xml.customReferences.index.XmlDeclarationIndex;

import java.util.ArrayList;
import java.util.List;

public final class CrossReferenceFileUtil {

  public static String computeDisplayPath(final VirtualFile file, final String relativeTo) {
    if (relativeTo == null){
      return file.getName();
    }
    String fullPath = file.getPath();
    int index = fullPath.indexOf("/" + relativeTo + "/");
    if (index >= 0) {
      return fullPath.substring(index + relativeTo.length() + 2);
    }
    return file.getName();
  }

  public static List<PsiFile> collectScenarioFiles(final GlobalSearchScope scope, final PsiManager psiManager, final Project project) {
    List<PsiFile> scenarioFiles = new ArrayList<>();
    FileBasedIndex.getInstance().processAllKeys(XmlDeclarationIndex.NAME, key -> true, scope, null);
    VfsUtilCore.iterateChildrenRecursively(
      project.getBaseDir(),
      vf -> true,
      virtualFile -> {
        if (isScenarioFile(virtualFile)) {
          PsiFile psiFile = psiManager.findFile(virtualFile);
          if (psiFile != null) {
            scenarioFiles.add(psiFile);
          }
        }
        return true;
      }
    );
    return scenarioFiles;
  }

  public static String normalizeIdentifier(final CrossReferenceType typeId, final String newIdentifier) {
    String renameValue = newIdentifier;
    if (CrossReferenceType.LOCATOR == typeId && newIdentifier.contains(".")) {
      renameValue = newIdentifier.substring(newIdentifier.lastIndexOf('.') + 1);
    }
    return renameValue;
  }

  private static boolean isScenarioFile(final VirtualFile vf) {
    return vf.getName().endsWith(FileUtils.XML_FILE_EXTENSION) && vf.getPath().contains("resources/scenarios/");
  }

}
