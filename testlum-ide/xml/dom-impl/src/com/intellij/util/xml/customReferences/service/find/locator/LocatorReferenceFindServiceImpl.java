// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.service.find.locator;

import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.locator.LocatorReferenceFindService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.util.xml.customReferences.service.find.AbstractReferenceFindService;
import org.w3c.dom.Node;

import java.util.List;

import static com.intellij.util.xml.customReferences.util.CrossReferencePsiUtil.*;

public final class LocatorReferenceFindServiceImpl extends AbstractReferenceFindService implements LocatorReferenceFindService {

  public LocatorReferenceFindServiceImpl(Project project) {
    super(project);
  }

  @Override
  public List<CrossReferenceService.UsageInfo> findUsages(CrossReferenceType typeId, Node locatorNode, VirtualFile file,
                                                          String identifier, String relativeTo) {
    return ReadAction.compute(() -> {
      PsiElement declaration = resolveDeclarationByNode(typeId, locatorNode, file, project);
      if (declaration == null) {
        return findUsageService.findUsagesWithoutDeclaration(typeId, identifier).stream()
          .map(attr -> toUsageInfo(attr, relativeTo, project))
          .toList();
      }
      return findUsagesForDeclaration(typeId, declaration, relativeTo);
    });
  }

  @Override
  public int countUsages(final CrossReferenceType typeId, final Node locatorNode, final VirtualFile file, final String identifier) {
    return ReadAction.compute(() -> {
      PsiElement declaration = resolveDeclarationByNode(typeId, locatorNode, file, project);
      if (declaration == null) {
        return findUsageService.findUsagesWithoutDeclaration(typeId, identifier).size();
      }
      return countUsagesForDeclaration(typeId, declaration);
    });
  }


}
