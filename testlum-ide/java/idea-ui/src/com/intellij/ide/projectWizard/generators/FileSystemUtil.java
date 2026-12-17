// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.generators;

import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;

import java.io.File;

public class FileSystemUtil {

  public static void refreshPomFile(final String projectPath) {
    String pomPath = "%s%spom.xml".formatted(projectPath, File.separatorChar);
    VirtualFile pomFile = LocalFileSystem.getInstance().refreshAndFindFileByPath(pomPath);
    if (pomFile != null) {
      pomFile.refresh(false, true);
      System.out.println("Maven pom.xml refreshed: " + pomPath);
    } else {
      System.out.println("pom.xml not found at: " + pomPath);
    }
  }

}
