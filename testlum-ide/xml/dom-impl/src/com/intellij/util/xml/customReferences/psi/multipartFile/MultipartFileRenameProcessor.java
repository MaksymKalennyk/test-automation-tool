// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.multipartFile;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiReference;
import com.intellij.psi.search.SearchScope;
import com.intellij.refactoring.rename.RenameDialog;
import com.intellij.refactoring.rename.RenamePsiElementProcessor;
import com.intellij.util.xml.customReferences.ui.multipartFile.MultipartFileRenameDialog;
import com.intellij.util.xml.customReferences.util.multipartFile.MultipartFileReferenceUtil;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Custom Rename processor for multipart-referenced files.
 * <p>
 * When such a file is renamed, every <file fileName="…"/> in the scenario.xml that
 * points to it is renamed as well (if checkbox is select in the dialog).
 */
public final class MultipartFileRenameProcessor extends RenamePsiElementProcessor {

  // Volatile because we share the checkbox state between the rename dialog and this processor.
  private static volatile boolean renameXmlUsages = true;

  public static void setRenameXmlUsages(boolean value) {
    renameXmlUsages = value;
  }

  @Override
  public boolean canProcessElement(final PsiElement element) {
    if (!(element instanceof PsiFile psiFile)) {
      return false;
    }
    if (psiFile.getParent() == null || !MultipartFileReferenceUtil.isUnderScenariosRoot(psiFile.getParent())) {
      return false;
    }
    return MultipartFileReferenceUtil.findScenarioXmlUpwards(psiFile) != null
           && !FileUtils.SCENARIO_FILE_NAME.equals(psiFile.getName());
  }

  @Override
  public RenameDialog createRenameDialog(final Project project, final PsiElement element,
                                         final PsiElement nameSuggestionContext, final Editor editor) {
    return new MultipartFileRenameDialog(project, element, nameSuggestionContext, editor);
  }

  @Override
  public Collection<PsiReference> findReferences(final PsiElement element,
                                                 final SearchScope searchScope,
                                                 final boolean searchInCommentsAndStrings) {
    Collection<PsiReference> allReferences = super.findReferences(element, searchScope, searchInCommentsAndStrings);
    if (renameXmlUsages) {
      return allReferences;
    }
    Collection<PsiReference> multipartReferences = new ArrayList<>(allReferences.size());
    for (PsiReference ref : allReferences) {
      if (!(ref instanceof MultipartFileReference)) {
        multipartReferences.add(ref);
      }
    }
    return multipartReferences;
  }

}
