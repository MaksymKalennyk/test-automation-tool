// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.service.rename;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.util.xml.customReferences.util.CrossReferenceFileUtil;
import com.intellij.util.xml.customReferences.service.find.PsiUsagesFindService;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static com.intellij.util.xml.customReferences.util.CrossReferencePsiUtil.getUsageScope;

/**
 * To rename usages only via PSI parsing.
 * Reasons for usage - when the PsiElement of the declaration is not found
 * (for example, when the declaration tag is empty and we're using LinkTracker).
 */
public final class PsiRenameService {

  private final PsiUsagesFindService findUsageService;
  private final Project project = ActiveProjectHolder.getActiveProject();

  public PsiRenameService() {
    this.findUsageService = new PsiUsagesFindService();
  }

  /**
   * To rename all usages with a single {@param #newIdentifier}
   */
  public boolean renameIdentifier(final CrossReferenceType typeId, final String oldIdentifier, final String newIdentifier) {
    if (oldIdentifier == null || oldIdentifier.isBlank()) {
      return false;
    }
    String normalizedIdentifier = CrossReferenceFileUtil.normalizeIdentifier(typeId, newIdentifier);
    GlobalSearchScope scope = getUsageScope(typeId, project);
    PsiManager psiManager = PsiManager.getInstance(project);
    List<PsiFile> scenarioFiles = CrossReferenceFileUtil.collectScenarioFiles(scope, psiManager, project);
    if (scenarioFiles.isEmpty()) {
      return false;
    }
    ApplicationManager.getApplication().invokeAndWait(() -> {
      WriteCommandAction.runWriteCommandAction(project, "Rename identifiers in scenarios", null, () -> {
        renameIdentifiersInFiles(typeId, oldIdentifier, scenarioFiles, normalizedIdentifier);
      });
      PsiDocumentManager.getInstance(project).commitAllDocuments();
    });
    return true;
  }

  /**
   * To rename identifiers per files with values from {@param #finalValues}.
   */
  public void renameIdentifiersPerFile(final CrossReferenceType typeId,
                                       final String commandName, final String oldIdentifier,
                                       final Map<Path, String> finalValues) {
    ApplicationManager.getApplication().invokeAndWait(() -> {
      WriteCommandAction.runWriteCommandAction(project, commandName + typeId.getTypeId(), null, () -> {
        for (XmlAttribute attr : findUsageService.findUsagesWithoutDeclaration(typeId, oldIdentifier)) {
          PsiFile psiFile = attr.getContainingFile();
          if (psiFile == null || psiFile.getVirtualFile() == null) {
            continue;
          }
          Path refPath = psiFile.getVirtualFile().toNioPath();
          String newValue = finalValues.get(refPath);
          if (newValue != null) {
            changeAttribute(typeId, attr, oldIdentifier, newValue);
          }
        }
      });
      PsiDocumentManager.getInstance(project).commitAllDocuments();
    });
  }

  private void renameIdentifiersInFiles(CrossReferenceType typeId, String oldIdentifier, List<PsiFile> scenarioFiles, String newIdentifier) {
    for (PsiFile psiFile : scenarioFiles) {
      if (!(psiFile instanceof XmlFile xmlFile)) {
        continue;
      }
      XmlTag rootTag = xmlFile.getRootTag();
      if (rootTag == null) {
        continue;
      }
      findUsageService.findUsages(typeId, rootTag, oldIdentifier)
        .forEach(attr -> changeAttribute(typeId, attr, oldIdentifier, newIdentifier));
    }
  }

  private void changeAttribute(CrossReferenceType typeId, XmlAttribute attr, String oldIdentifier, String newIdentifier) {
    if (typeId == CrossReferenceType.LOCATOR) {
      String prefix = oldIdentifier.contains(".") ? oldIdentifier.substring(0, oldIdentifier.lastIndexOf('.') + 1) : "";
      attr.setValue(prefix + newIdentifier);
    } else {
      attr.setValue(newIdentifier);
    }
  }

}
