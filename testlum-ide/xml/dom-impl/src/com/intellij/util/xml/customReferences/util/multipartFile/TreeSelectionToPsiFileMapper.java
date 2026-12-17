// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util.multipartFile;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.LangDataKeys;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;

import java.util.ArrayList;
import java.util.List;

public final class TreeSelectionToPsiFileMapper {

  /**
   * Resolve the PSI elements currently selected in the project tree (file structure)
   */
  public PsiElement[] resolveSelectedFiles(final AnActionEvent e) {
    PsiElement[] elements = e.getData(LangDataKeys.PSI_ELEMENT_ARRAY);
    if (elements != null) {
      return elements;
    }
    PsiElement single = e.getData(CommonDataKeys.PSI_ELEMENT);
    return single != null ? new PsiElement[]{ single } : PsiElement.EMPTY_ARRAY;
  }

  /**
   * Returns the selection as PsiFiles if any selected item is not scenario.xml
   * and has an owning scenario.xml above it. Otherwise null which means
   * tp fall back to the standard delete
   */
  public List<PsiFile> allScenarioMultipartFiles(final PsiElement[] selected) {
    if (selected == null || selected.length == 0) {
      return null;
    }
    List<PsiFile> result = new ArrayList<>(selected.length);
    for (PsiElement element : selected) {
      if (!(element instanceof PsiFile psiFile)) {
        return null;
      }
      if (FileUtils.SCENARIO_FILE_NAME.equals(psiFile.getName())) {
        return null;
      }
      PsiDirectory parent = psiFile.getParent();
      if (parent == null || !MultipartFileReferenceUtil.isUnderScenariosRoot(parent)) {
        return null;
      }
      if (MultipartFileReferenceUtil.findScenarioXmlUpwards(psiFile) == null) {
        return null;
      }
      result.add(psiFile);
    }
    return result;
  }

}
