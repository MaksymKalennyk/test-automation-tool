// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.service.find;

import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.search.searches.ReferencesSearch;
import com.intellij.util.containers.ContainerUtil;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;
import com.intellij.util.xml.customReferences.index.XmlDeclarationIndexUtil;
import com.intellij.util.xml.customReferences.index.locator.LocatorIndexLookup;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static com.intellij.util.xml.customReferences.util.CrossReferencePsiUtil.*;

public abstract class AbstractReferenceFindService implements CrossReferenceService {

  protected final Project project;
  protected final PsiUsagesFindService findUsageService;
  private final Map<String, Set<String>> pendingRemoved = new ConcurrentHashMap<>();

  public AbstractReferenceFindService(final Project project) {
    this.project = project;
    this.findUsageService = new PsiUsagesFindService();
  }

  protected List<CrossReferenceService.UsageInfo> findUsagesForDeclaration(CrossReferenceType typeId, PsiElement declaration, String relativeTo) {
    if (declaration == null) {
      return Collections.emptyList();
    }
    VirtualFile declFile = declaration.getContainingFile().getVirtualFile();
    return ReferencesSearch.search(declaration, getUsageScope(typeId, project)).findAll().stream()
      .map(ref -> toUsageInfo(ref.getElement(), relativeTo, project))
      .filter(Objects::nonNull)
      .filter(info -> declFile == null || !info.filePath().equals(declFile.toNioPath()))
      .toList();
  }

  protected int countUsagesForDeclaration(CrossReferenceType typeId, PsiElement declaration) {
    if (declaration == null) {
      return 0;
    }
    VirtualFile declFile = declaration.getContainingFile().getVirtualFile();
    return (int) ReferencesSearch.search(declaration, getUsageScope(typeId, project)).findAll().stream()
      .map(ref -> ref.getElement().getContainingFile().getVirtualFile())
      .filter(refFile -> refFile != null && !refFile.equals(declFile))
      .distinct()
      .count();
  }

  @Override
  public List<String> getAllIdentifiers(final CrossReferenceType typeId) {
    if (DumbService.isDumb(project)) {
      return Collections.emptyList();
    }
    return ReadAction.compute(() -> {
      List<String> fromIndex;
      if (CrossReferenceType.LOCATOR == typeId) {
        fromIndex = new ArrayList<>(ContainerUtil.map(
          LocatorIndexLookup.getAllCompoundLocators(project),
          LocatorIndexLookup.CompoundLocatorInfo::compoundId));
      } else {
        XmlCrossReferenceType type = findType(typeId);
        if (type == null) {
          return Collections.emptyList();
        }
        fromIndex = new ArrayList<>(ContainerUtil.map(
          XmlDeclarationIndexUtil.findAllDeclarations(project, type),
          XmlDeclarationIndexUtil.IdentifiedDeclaration::identifier));
      }
      Set<String> removed = pendingRemoved.get(typeId.getTypeId());
      if (removed != null && !removed.isEmpty()) {
        fromIndex.removeIf(removed::contains);
      }
      return fromIndex;
    });
  }

  @Override
  public void markRemoved(CrossReferenceType typeId, String identifier) {
    if (identifier == null) {
      return;
    }
    pendingRemoved.computeIfAbsent(typeId.getTypeId(), k -> ConcurrentHashMap.newKeySet()).add(identifier);
  }

  @Override
  public void clearPending(CrossReferenceType typeId) {
    pendingRemoved.remove(typeId.getTypeId());
  }
}
