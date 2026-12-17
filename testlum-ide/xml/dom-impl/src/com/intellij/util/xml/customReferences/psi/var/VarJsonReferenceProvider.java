// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.var;

import com.intellij.openapi.fileEditor.impl.shared.constants.FolderName;
import com.intellij.json.psi.JsonStringLiteral;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiReference;
import com.intellij.psi.PsiReferenceProvider;
import com.intellij.testFramework.LightVirtualFile;
import com.intellij.util.ProcessingContext;
import com.intellij.util.xml.customReferences.util.var.VarUsageScanner;

/**
 * Provides var references inside JSON string in expected/body files,
 * e.g. "firstName": "{{first_name}}".
 */
public final class VarJsonReferenceProvider extends PsiReferenceProvider {

  @Override
  public PsiReference[] getReferencesByElement(final PsiElement element, final ProcessingContext context) {
    if (!(element instanceof JsonStringLiteral literal)) {
      return PsiReference.EMPTY_ARRAY;
    }
    if (!isScenarioResourceFile(literal.getContainingFile())) {
      return PsiReference.EMPTY_ARRAY;
    }
    String elementText = literal.getText();
    if (!VarUsageScanner.hasUsage(elementText)) {
      return PsiReference.EMPTY_ARRAY;
    }
    return VarUsageScanner.scan(literal, elementText, 0);
  }

  public static boolean isScenarioResourceFile(final PsiFile psiFile) {
    if (psiFile == null) {
      return false;
    }
    VirtualFile vf = psiFile.getViewProvider().getVirtualFile();
    if (Boolean.TRUE.equals(vf.getUserData(FileUtils.RAW_INPUT_FILE_KEY))) {
      return false;
    }
    if (vf instanceof LightVirtualFile) {
      return false;
    }
    return vf.getPath().contains(FolderName.getRelativeScenariosFolderPath());
  }

}