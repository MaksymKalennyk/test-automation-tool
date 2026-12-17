// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index.variation;

import com.intellij.openapi.fileEditor.OpenFileDescriptor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.impl.FakePsiElement;
import com.intellij.util.xml.customReferences.index.variation.model.VariationColumn;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * A PSI element for a variation column declaration inside a CSV file.
 * CSV files have no dedicated PSI, so this wraps the CSV {@link PsiFile}
 * and exposes the column's header offset as the navigation target
 */
public final class VariationDeclarationElement extends FakePsiElement {

  private final PsiFile csvPsiFile;
  private final VariationColumn variationColumn;

  private VariationDeclarationElement(final VariationColumn variationColumn,
                                      final Project project) {
    this.csvPsiFile = PsiManager.getInstance(project).findFile(variationColumn.csvFile());
    this.variationColumn = variationColumn;
  }

  public static VariationDeclarationElement getDeclarationForColumn(final Project project, final VariationColumn column) {
    PsiFile psiFile = PsiManager.getInstance(project).findFile(column.csvFile());
    if (psiFile == null) {
      return null;
    }
    return new VariationDeclarationElement(column, project);
  }

  public String getColumnName() {
    return variationColumn.name();
  }

  public VirtualFile getCsvFile() {
    return csvPsiFile.getVirtualFile();
  }

  public int getHeaderOffset() {
    return variationColumn.headerOffset();
  }

  @Override
  public PsiElement getParent() {
    return csvPsiFile;
  }

  @Override
  public PsiFile getContainingFile() {
    return csvPsiFile;
  }

  @Override
  public TextRange getTextRange() {
    return TextRange.from(variationColumn.headerOffset(), variationColumn.length());
  }

  @Override
  public int getTextOffset() {
    return variationColumn.headerOffset();
  }

  @Override
  public String getName() {
    return variationColumn.name();
  }

  @Override
  public boolean isValid() {
    return csvPsiFile.isValid();
  }

  @Override
  public @NotNull Project getProject() {
    return csvPsiFile.getProject();
  }

  @Override
  public void navigate(final boolean requestFocus) {
    VirtualFile vf = csvPsiFile.getVirtualFile();
    if (vf != null) {
      new OpenFileDescriptor(getProject(), vf, variationColumn.headerOffset())
        .navigate(requestFocus);
    }
  }

  @Override
  public boolean canNavigate() {
    return csvPsiFile.getVirtualFile() != null;
  }

  @Override
  public boolean equals(final Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof VariationDeclarationElement that)) {
      return false;
    }
    return variationColumn.headerOffset() == that.variationColumn.headerOffset()
           && csvPsiFile.equals(that.csvPsiFile)
           && variationColumn.name().equals(that.variationColumn.name());
  }

  @Override
  public int hashCode() {
    return Objects.hash(csvPsiFile, variationColumn.headerOffset(), variationColumn.name());
  }
}