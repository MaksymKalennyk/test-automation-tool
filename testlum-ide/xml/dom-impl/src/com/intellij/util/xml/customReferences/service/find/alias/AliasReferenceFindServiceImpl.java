// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.service.find.alias;

import com.intellij.openapi.fileEditor.impl.shared.constants.FolderName;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.alias.AliasReferenceFindService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.util.containers.ContainerUtil;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;
import com.intellij.util.xml.customReferences.index.XmlDeclarationIndexUtil;
import com.intellij.util.xml.customReferences.index.locator.LocatorIndexLookup;
import com.intellij.util.xml.customReferences.service.find.AbstractReferenceFindService;
import com.intellij.util.xml.customReferences.util.CrossReferenceXmlUtil;
import org.w3c.dom.Node;

import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

import static com.intellij.util.xml.customReferences.util.CrossReferencePsiUtil.*;

public final class AliasReferenceFindServiceImpl extends AbstractReferenceFindService implements AliasReferenceFindService {

  public AliasReferenceFindServiceImpl(Project project) {
    super(project);
  }

  @Override
  public Set<Path> findUsageFiles(CrossReferenceType typeId, Node configNode, VirtualFile file, String identifier) {
    return ReadAction.compute(() -> {
      PsiElement declaration = resolveDeclarationByNode(typeId, configNode, file, project);
      if (declaration == null) {
        return findUsageService.findUsagesWithoutDeclaration(typeId, identifier).stream()
          .map(attr -> toUsageInfo(attr, FolderName.SCENARIOS_FOLDER_NAME, project))
          .filter(Objects::nonNull)
          .map(CrossReferenceService.UsageInfo::filePath)
          .collect(Collectors.toSet());
      }
      return findUsagesForDeclaration(typeId, declaration, FolderName.SCENARIOS_FOLDER_NAME).stream()
        .map(CrossReferenceService.UsageInfo::filePath)
        .collect(Collectors.toSet());
    });
  }

  @Override
  public List<CrossReferenceService.UsageInfo> findUsagesOfConfigType(CrossReferenceType typeId, Node configNode,
                                                                      VirtualFile file, String identifier, String relativeTo) {
    ApplicationManager.getApplication().invokeAndWait(() -> {
      WriteCommandAction.runWriteCommandAction(project, () -> PsiDocumentManager.getInstance(project).commitAllDocuments());
    });
    return ReadAction.compute(() -> {
      PsiElement declaration = resolveDeclarationByNode(typeId, configNode, file, project);
      if (declaration == null) {
        return findUsageService.findUsagesWithoutDeclaration(typeId, identifier).stream()
          .map(attr -> toUsageInfo(attr, relativeTo, project))
          .distinct().toList();
      }
      return findUsagesForDeclaration(typeId, declaration, relativeTo);
    });
  }

  @Override
  public int countUsages(final CrossReferenceType typeId, Node configNode, VirtualFile file, final String identifier) {
    return ReadAction.compute(() -> {
      PsiElement declaration = resolveDeclarationByNode(typeId, configNode, file, project);
      if (declaration == null) {
        return findUsageService.findUsagesWithoutDeclaration(typeId, identifier).size();
      }
      return countUsagesForDeclaration(typeId, declaration);
    });
  }

  @Override
  public List<String> getAllIdentifiersForScenarioTag(final CrossReferenceType typeId, final String ... scenarioTagNames) {
    return ReadAction.compute(() -> {
      if (CrossReferenceType.LOCATOR == typeId) {
        return ContainerUtil.map(
          LocatorIndexLookup.getAllCompoundLocators(project),
          LocatorIndexLookup.CompoundLocatorInfo::compoundId);
      }
      XmlCrossReferenceType type = findType(typeId);
      if (type == null) {
        return Collections.emptyList();
      }
      List<String> allIdentifiers = new ArrayList<>();
      for (String scenarioTagName : scenarioTagNames) {
        String configXmlName = CrossReferenceXmlUtil.getConfigXmlName(scenarioTagName);
        if (configXmlName != null) {
          allIdentifiers.addAll(
            ContainerUtil.map(
              XmlDeclarationIndexUtil.findAllDeclarationsForTag(project, type, configXmlName),
              XmlDeclarationIndexUtil.IdentifiedDeclaration::identifier));
        } else {
          return ContainerUtil.map(
            XmlDeclarationIndexUtil.findAllDeclarations(project, type),
            XmlDeclarationIndexUtil.IdentifiedDeclaration::identifier);
        }
      }
      return allIdentifiers;
    });
  }

}
