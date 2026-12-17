// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.environment;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReference;
import com.intellij.psi.search.SearchScope;
import com.intellij.refactoring.rename.RenameDialog;
import com.intellij.refactoring.rename.RenamePsiElementProcessor;
import com.intellij.util.xml.customReferences.ui.env.EnvFolderRenameDialog;
import com.intellij.util.xml.customReferences.util.env.EnvReferenceFileUtil;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Custom Rename processor for env directories under resources/config.
 */
public class EnvFolderRenameProcessor extends RenamePsiElementProcessor {

  // ThreadLocal - to share checkbox state between the rename dialog and rename processor
  public static final ThreadLocal<Boolean> RENAME_XML_USAGES = ThreadLocal.withInitial(() -> Boolean.TRUE);

  @Override
  public boolean canProcessElement(final PsiElement element) {
    return element instanceof PsiDirectory psiElem && EnvReferenceFileUtil.isDirectChildOfConfigDir(psiElem);
  }

  @NotNull
  @Override
  public RenameDialog createRenameDialog(final Project project, final PsiElement element,
                                         final PsiElement nameSuggestionContext, final Editor editor) {
    return new EnvFolderRenameDialog(project, element, nameSuggestionContext, editor);
  }

  @NotNull
  @Override
  public Collection<PsiReference> findReferences(final PsiElement element, final SearchScope searchScope,
                                                 final boolean searchInCommentsAndStrings) {
    Collection<PsiReference> allElementReferences = super.findReferences(element, searchScope, searchInCommentsAndStrings);
    if (Boolean.TRUE.equals(RENAME_XML_USAGES.get())) {
      return allElementReferences;
    }
    Collection<PsiReference> filteredReferences = new ArrayList<>(allElementReferences.size());
    for (PsiReference ref : allElementReferences) {
      if (!(ref instanceof EnvFolderReference)) {
        filteredReferences.add(ref);
      }
    }
    return filteredReferences;
  }

}