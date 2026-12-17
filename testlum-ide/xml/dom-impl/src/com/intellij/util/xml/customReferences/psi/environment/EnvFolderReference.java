// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.environment;

import com.intellij.psi.ElementManipulators;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiElementResolveResult;
import com.intellij.psi.PsiPolyVariantReference;
import com.intellij.psi.PsiReferenceBase;
import com.intellij.psi.ResolveResult;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.openapi.util.TextRange;
import com.intellij.util.xml.customReferences.util.env.EnvReferenceFileUtil;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Reference from <env folder="env"/> value to the directiry resources/config/env.
 */
public class EnvFolderReference extends PsiReferenceBase<XmlAttributeValue> implements PsiPolyVariantReference {

  private final String folderName;

  public EnvFolderReference(final XmlAttributeValue element, final TextRange rangeInElement, final String folderName) {
    super(element, rangeInElement);
    this.folderName = folderName;
  }

  @Override
  public PsiElement resolve() {
    PsiDirectory configDir = EnvReferenceFileUtil.findConfigDirectory(getElement().getProject());
    if (configDir == null) {
      return null;
    }
    return configDir.findSubdirectory(folderName);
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
    PsiDirectory configDir = EnvReferenceFileUtil.findConfigDirectory(getElement().getProject());
    if (configDir == null) {
      return EMPTY_ARRAY;
    }
    PsiDirectory[] subdirs = configDir.getSubdirectories();
    List<String> subdirNames = new ArrayList<>(subdirs.length);
    for (PsiDirectory subdir : subdirs) {
      subdirNames.add(subdir.getName());
    }
    return subdirNames.toArray();
  }

  @Override
  public PsiElement handleElementRename(@NotNull String newElementName) {
    return ElementManipulators.handleContentChange(getElement(), getRangeInElement(), newElementName);
  }
}
