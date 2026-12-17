// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.multipartFile;

import com.intellij.openapi.util.TextRange;
import com.intellij.psi.*;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.util.xml.customReferences.psi.PsiFileUtils;
import com.intellij.util.xml.customReferences.util.multipartFile.MultipartFileReferenceUtil;

import java.util.List;

/**
 * Reference from <file fileName="file.png"/> (inside <multipart>) to the actual file on disk.
 * <p>
 * Resolution rule: the file is searched starting from the directory of the scenario.xml that
 * owns this XML, going down the tree. The closest level wins — a file sitting right next to
 * scenario.xml takes priority over the same name in a subfolder.
 */
public final class MultipartFileReference extends PsiReferenceBase<XmlAttributeValue> implements PsiPolyVariantReference {

  private final String fileName;

  public MultipartFileReference(final XmlAttributeValue element, final TextRange rangeInElement, final String fileName) {
    super(element, rangeInElement);
    this.fileName = fileName;
  }

  @Override
  public PsiElement resolve() {
    PsiFile scenarioFile = getElement().getContainingFile();
    if (scenarioFile == null) {
      return null;
    }
    PsiDirectory scenarioDir = scenarioFile.getParent();
    return PsiFileUtils.findFileClosestFirstOccurrence(scenarioDir, fileName).orElse(null);
  }

  @Override
  public ResolveResult[] multiResolve(final boolean incompleteCode) {
    PsiElement resolvedElement = resolve();
    if (resolvedElement == null) {
      return ResolveResult.EMPTY_ARRAY;
    }
    return new ResolveResult[]{ new PsiElementResolveResult(resolvedElement) };
  }

  @Override
  public Object[] getVariants() {
    PsiFile scenarioFile = getElement().getContainingFile();
    if (scenarioFile == null) {
      return EMPTY_ARRAY;
    }
    PsiDirectory scenarioDir = scenarioFile.getParent();
    List<String> names = MultipartFileReferenceUtil.collectVisibleForScenarioFileNames(scenarioDir);
    return names.toArray();
  }

  @Override
  public PsiElement handleElementRename(String newElementName) {
    return ElementManipulators.handleContentChange(getElement(), getRangeInElement(), newElementName);
  }

}
