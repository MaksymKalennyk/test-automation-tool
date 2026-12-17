// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util.env;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.PlatformDataKeys;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class EnvReferenceFileUtil {

  private static final String CONFIG_FOLDER_NAME = "config";

  public static PsiElement[] resolveSelectedFiles(final AnActionEvent e) {
    PsiElement[] psiArray = e.getData(PlatformDataKeys.PSI_ELEMENT_ARRAY);
    if (psiArray != null && psiArray.length > 0) {
      return psiArray;
    }
    Project project = e.getProject();
    VirtualFile[] files = e.getData(PlatformDataKeys.VIRTUAL_FILE_ARRAY);
    if (project == null || files == null) {
      return PsiElement.EMPTY_ARRAY;
    }
    PsiManager psiManager = PsiManager.getInstance(project);
    List<PsiElement> resultFiles = new ArrayList<>(files.length);
    for (VirtualFile file : files) {
      PsiElement psi = file.isDirectory()
              ? psiManager.findDirectory(file)
              : psiManager.findFile(file);
      if (psi != null) {
        resultFiles.add(psi);
      }
    }
    return resultFiles.toArray(PsiElement.EMPTY_ARRAY);
  }


  /**
   * Returns the list of selected env folders, or null if the selection is empty
   * or contains anything that isn't an env folder. Null signals "delegate to
   * standard Delete action". Null is different from an empty list which
   * would mean "there is nothing to delete".
   */
  public static List<PsiDirectory> allEnvFolders(final PsiElement[] selected) {
    if (selected.length == 0) {
      return null;
    }
    List<PsiDirectory> folders = new ArrayList<>(selected.length);
    for (PsiElement psiElement : selected) {
      if (psiElement instanceof PsiDirectory dir && isDirectChildOfConfigDir(dir)) {
        folders.add(dir);
      }
    }
    if (folders.isEmpty()) {
      return null;
    }
    for (PsiElement psiElement : selected) {
      if (psiElement instanceof PsiDirectory dir && isDirectChildOfConfigDir(dir)) {
        continue;
      }
      Optional<VirtualFile> psiFile = getVirtualFileOfElement(psiElement);
      if (psiFile.isEmpty() || !isInsideAnyEnvFolder(psiFile.get(), folders)) {
        return null;
      }
    }
    return folders;
  }

  private static Optional<VirtualFile> getVirtualFileOfElement(PsiElement element) {
    if (element instanceof PsiDirectory dir) {
      return Optional.of(dir.getVirtualFile());
    }
    if (element instanceof PsiFile file) {
      return Optional.of(file.getVirtualFile());
    }
    return Optional.empty();
  }

  private static boolean isInsideAnyEnvFolder(VirtualFile file, List<PsiDirectory> envFolders) {
    for (PsiDirectory envFolder : envFolders) {
      VirtualFile envFolderVFile = envFolder.getVirtualFile();
      if (VfsUtilCore.isAncestor(envFolderVFile, file, true)) {
        return true;
      }
    }
    return false;
  }

  public static boolean isDirectChildOfConfigDir(final PsiDirectory dir) {
    Path resourcePath = Path.of(ActiveProjectHolder.getResourcePath());
    Path expectedParentDir = resourcePath.resolve(CONFIG_FOLDER_NAME);

    VirtualFile actualVirtualFile = dir.getVirtualFile();
    VirtualFile actualParentDir = actualVirtualFile.getParent();
    if (actualParentDir == null) {
      return false;
    }
    return actualParentDir.toNioPath().equals(expectedParentDir);
  }

  public static boolean isFileDirectlyUnderResources(final PsiFile file) {
    if (file == null) {
      return false;
    }
    VirtualFile virtualFile = file.getVirtualFile();
    if (virtualFile == null) {
      return false;
    }
    VirtualFile parentDirectory = virtualFile.getParent();
    if (parentDirectory == null) {
      return false;
    }
    Path resourcePath = Path.of(ActiveProjectHolder.getResourcePath());
    Path parentDirPath = parentDirectory.toNioPath();
    return parentDirPath.equals(resourcePath);
  }

  public static PsiDirectory findConfigDirectory(final Project project) {
    Path resourcePath = Path.of(ActiveProjectHolder.getResourcePath());
    Path configPath = resourcePath.resolve(CONFIG_FOLDER_NAME);
    VirtualFile configVFile = LocalFileSystem.getInstance().findFileByNioFile(configPath);
    if (configVFile == null || !configVFile.isDirectory()) {
      return null;
    }
    return PsiManager.getInstance(project).findDirectory(configVFile);
  }

}
