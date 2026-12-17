// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.service.rename;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceRenamingService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiReference;
import com.intellij.psi.search.searches.ReferencesSearch;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlFile;
import com.intellij.util.xml.customReferences.psi.XmlDeclarationManipulator;
import com.intellij.util.xml.customReferences.util.CrossReferenceFileUtil;
import org.w3c.dom.Node;

import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static com.intellij.util.xml.customReferences.util.CrossReferencePsiUtil.*;

public final class CrossReferenceRenamingServiceImpl implements CrossReferenceRenamingService {

  private final Project project;
  private final PsiRenameService psiRenameService;

  public CrossReferenceRenamingServiceImpl(final Project project) {
    this.project = project;
    this.psiRenameService = new PsiRenameService();
  }

  @Override
  public boolean rename(CrossReferenceType typeId, String oldIdentifier, String newIdentifier, boolean onlyUsage) {
    PsiElement declaration = ReadAction.compute(() -> resolveDeclaration(typeId, oldIdentifier, project));
    return doRename(typeId, declaration, oldIdentifier, newIdentifier, onlyUsage);
  }

  @Override
  public boolean rename(final CrossReferenceType typeId, final Node domNode, final VirtualFile file,
                        final String savedIdentifier, String newIdentifier, boolean onlyUsage) {
    XmlAttributeValue declaration = resolveDeclarationByNode(typeId, domNode, file, project);
    return doRename(typeId, declaration, savedIdentifier, newIdentifier, onlyUsage);
  }

  @Override
  public boolean rename(CrossReferenceType typeId, String configXmlName, String oldIdentifier, String newIdentifier, boolean onlyUsage) {
    PsiElement declaration = ReadAction.compute(() -> resolveDeclarationByConfigTag(typeId, configXmlName, oldIdentifier, project));
    return doRename(typeId, declaration, oldIdentifier, newIdentifier, onlyUsage);
  }

  @Override
  public boolean renameLocatorWithNewValuePerFile(CrossReferenceType typeId, String oldIdentifier, Map<Path, String> fileToNewValue) {
    PsiElement declaration = ReadAction.compute(() -> resolveDeclaration(typeId, oldIdentifier, project));
    return doRenamePerFile(typeId, declaration, fileToNewValue, "Rename usages ", oldIdentifier, true);
  }

  @Override
  public boolean renameAliasWithNewValuePerFile(CrossReferenceType typeId, String configXmlName, String oldIdentifier, Map<Path, String> fileToNewValue) {
    PsiElement declaration = ReadAction.compute(() -> resolveDeclarationByConfigTag(typeId, configXmlName, oldIdentifier, project));
    return doRenamePerFile(typeId, declaration, fileToNewValue, "Rename ", oldIdentifier, true);
  }

  @Override
  public boolean renameIdentifierInScenarios(CrossReferenceType typeId, String oldIdentifier, String newIdentifier) {
    return psiRenameService.renameIdentifier(typeId, oldIdentifier, newIdentifier);
  }

  private boolean doRename(CrossReferenceType typeId, PsiElement declaration, String oldIdentifier, String newIdentifier, boolean onlyUsage) {
    if (declaration == null && oldIdentifier != null) {
      return psiRenameService.renameIdentifier(typeId, oldIdentifier, newIdentifier);
    }
    String finalRenameValue = CrossReferenceFileUtil.normalizeIdentifier(typeId, newIdentifier);
    ApplicationManager.getApplication().invokeAndWait(() -> {
      String commandPrefix = onlyUsage ? "Rename usages " : "Rename ";
      WriteCommandAction.runWriteCommandAction(project, commandPrefix + typeId.getTypeId(), null, () -> {
        Collection<PsiReference> refs = ReferencesSearch.search(declaration, getUsageScope(typeId, project)).findAll();
        for (PsiReference ref : refs) {
          ref.handleElementRename(finalRenameValue);
        }
        if (!onlyUsage && declaration instanceof XmlAttributeValue attrValue) {
          XmlDeclarationManipulator.setName(attrValue, finalRenameValue);
        }
      });
      PsiDocumentManager.getInstance(project).commitAllDocuments();
    });
    return true;
  }

  private boolean doRenamePerFile(final CrossReferenceType typeId, final PsiElement declaration,
                                  final Map<Path, String> fileToNewValue, final String commandName,
                                  final String oldIdentifier, final boolean onlyUsage) {
    Map<Path, String> finalValues = prepareRenameData(typeId, fileToNewValue);
    if (declaration == null) {
      psiRenameService.renameIdentifiersPerFile(typeId, commandName, oldIdentifier, finalValues);
    } else {
      ApplicationManager.getApplication().invokeAndWait(() -> {
        WriteCommandAction.runWriteCommandAction(project, commandName + typeId.getTypeId(), null, () -> {
          Collection<PsiReference> refs = ReferencesSearch.search(declaration, getUsageScope(typeId, project)).findAll();
          for (PsiReference ref : refs) {
            PsiFile psiFile = ref.getElement().getContainingFile();
            if (psiFile == null || psiFile.getVirtualFile() == null) {
              continue;
            }
            Path refPath = psiFile.getVirtualFile().toNioPath();
            String newValue = finalValues.get(refPath);
            if (newValue != null) {
              ref.handleElementRename(newValue);
            }
          }
          if (!onlyUsage && declaration instanceof XmlAttributeValue attrValue) {
            finalValues.values().stream().findFirst().ifPresent(
              newDeclValue -> XmlDeclarationManipulator.setName(attrValue, newDeclValue));
          }
        });
        PsiDocumentManager.getInstance(project).commitAllDocuments();
      });
    }
    return true;
  }

  private Map<Path, String> prepareRenameData(final CrossReferenceType typeId, final Map<Path, String> fileToNewValue) {
    Map<Path, String> normalizedValues = fileToNewValue;
    if (CrossReferenceType.LOCATOR == typeId) {
      normalizedValues = new HashMap<>();
      for (var entry : fileToNewValue.entrySet()) {
        String val = entry.getValue();
        if (val.contains(".")) {
          val = val.substring(val.lastIndexOf('.') + 1);
        }
        normalizedValues.put(entry.getKey(), val);
      }
    }
    return normalizedValues;
  }

}
