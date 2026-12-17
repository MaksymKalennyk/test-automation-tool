// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.navigation;

import com.intellij.codeInsight.navigation.actions.GotoDeclarationHandler;
import com.intellij.openapi.fileEditor.impl.shared.constants.FolderName;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.psi.xml.*;
import com.intellij.util.xml.customReferences.index.variation.VariationDeclarationElement;
import com.intellij.util.xml.customReferences.index.variation.model.VariationColumn;
import com.intellij.util.xml.customReferences.psi.var.VarReference;
import com.intellij.util.xml.customReferences.util.var.VarUsageFinder;
import com.intellij.util.xml.customReferences.util.var.VarUsageUtil;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Goto from a <var name="..."/> declaration to its {{...}} usages
 */
public final class VarGotoHandler implements GotoDeclarationHandler {

  @Override
  public PsiElement[] getGotoDeclarationTargets(final PsiElement sourceElement, final int offset, final Editor editor) {
    if (sourceElement == null || DumbService.isDumb(sourceElement.getProject())) {
      return null;
    }
    Project project = sourceElement.getProject();
    XmlAttributeValue declaration = VarUsageUtil.getNameOfVariable(sourceElement);
    if (declaration != null) {
      return resolveVarDeclarationToUsages(declaration, project);
    }

    return resolveVariationDeclarationToUsages(sourceElement, offset);
  }

  private static PsiElement[] resolveVarDeclarationToUsages(final XmlAttributeValue declaration, final Project project) {
    String identifier = declaration.getValue();
    PsiFile psiFile = declaration.getContainingFile();
    if (!(psiFile instanceof XmlFile declaringScenario)) {
      return PsiElement.EMPTY_ARRAY;
    }
    Set<XmlFile> scenarios = VarUsageUtil.getScenariosWhereTargetIsSeeing(project, declaringScenario);
    List<VarReference> usages = VarUsageFinder.findVarReferences(project, scenarios, identifier, declaration);
    if (usages.isEmpty()) {
      return PsiElement.EMPTY_ARRAY;
    }
    return mapUsageToTarget(usages);
  }

  private static PsiElement[] resolveVariationDeclarationToUsages(final PsiElement sourceElement, final int offset) {
    Project project = sourceElement.getProject();
    VariationColumnHit column = getVariationColumnUnderCaret(sourceElement, offset);
    if (column == null) {
      return PsiElement.EMPTY_ARRAY;
    }
    PsiElement declaration = VariationDeclarationElement.getDeclarationForColumn(project, column.column());
    if (declaration == null) {
      return PsiElement.EMPTY_ARRAY;
    }
    return mapUsageToTarget(VarUsageFinder.findVariationUsages(project, column.column().name(), declaration));
  }

  private static PsiElement[] mapUsageToTarget(final List<VarReference> usages) {
    return usages.stream()
      .map(ref -> getElementForNavigation(ref.getElement()))
      .filter(Objects::nonNull)
      .distinct()
      .toArray(PsiElement[]::new);
  }

  /**
   * Find the element to navigate to. For example, if the var
   * is used inside <raw/> tag, then the navigation should go to the <raw/> tag.
   */
  private static PsiElement getElementForNavigation(final PsiElement host) {
    if (host instanceof XmlToken token && token.getTokenType() == XmlTokenType.XML_DATA_CHARACTERS) {
      XmlTag tag = PsiTreeUtil.getParentOfType(token, XmlTag.class);
      return tag != null ? tag : token;
    }
    return host;
  }

  /**
   * If the caret is on the header row of a variation CSV file, returns the
   * column under the caret
   */
  private static VariationColumnHit getVariationColumnUnderCaret(final PsiElement sourceElement, final int offset) {
    PsiFile file = sourceElement.getContainingFile();
    if (file == null || file.getVirtualFile() == null) {
      return null;
    }
    VirtualFile vf = file.getVirtualFile();
    if (!isVariationsFile(vf)) {
      return null;
    }
    Document document = FileDocumentManager.getInstance().getDocument(vf);
    if (document == null || document.getLineCount() == 0 || offset > document.getLineEndOffset(0)) {
      return null;
    }
    String header = document.getText(new TextRange(0, document.getLineEndOffset(0)));
    int cursor = 0;
    for (String rawToken : header.split(",", -1)) {
      String col = rawToken.trim();
      int tokenStart = cursor + rawToken.indexOf(col);
      int tokenEnd = tokenStart + col.length();
      if (!col.isEmpty() && offset >= tokenStart && offset <= tokenEnd) {
        VariationColumn column = new VariationColumn(vf, col, tokenStart, col.length());
        return new VariationColumnHit(vf.getName(), column);
      }
      cursor += rawToken.length() + 1;
    }
    return null;
  }

  private static boolean isVariationsFile(final VirtualFile vf) {
    return vf.getName().endsWith(FileUtils.CSV_FILE_EXTENSION) &&
           vf.getPath().contains(FolderName.getRelativeVariationsFolderPath());
  }

  /** A CSV column resolved from the caret position, with the dataset file name that owns it. */
  private record VariationColumnHit(String datasetName, VariationColumn column) {}
}