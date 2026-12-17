// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.application.WriteAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util.DocumentUtil;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import org.xml.sax.SAXException;

import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Validator;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.function.Consumer;


public abstract class ProjectMetadataHandler<V extends ProjectMetadataValidator> {

  private VirtualFile virtualFile;
  private org.w3c.dom.Document domDocument;

  protected abstract Class<V> getValidatorClass();

  protected void initTestlumMetadataFile(final String metadataFileName, final String metadataDefaultStructureFileName,
                                         final Runnable onComplete) {
    Project activeProject = ActiveProjectHolder.getActiveProject();
    if (activeProject == null) {
      return;
    }
    String basePath = activeProject.getBasePath();
    if (basePath == null) {
      return;
    }
    Path metadataFilePath = Path.of(basePath, metadataFileName);

    if (Files.notExists(metadataFilePath)) {
      createDefaultMetadataFile(metadataDefaultStructureFileName, metadataFilePath, onComplete);
    } else {
      processExistingMetadataFile(metadataFilePath);
      if (onComplete != null) {
        onComplete.run();
      }
    }
  }

  public void writeDocument() {
    DocumentUtil.writeDocument(this.domDocument, this.virtualFile);
  }

  private void createDefaultMetadataFile(final String metadataDefaultStructureFileName, final Path metadataFilePath,
                                         final Runnable onComplete) {
    ApplicationManager.getApplication().executeOnPooledThread(() -> {
      createIdeaDirectoryMetadataFile(metadataFilePath, (file) -> {
        processMetadataFile(file);
        if (onComplete != null) {
          ApplicationManager.getApplication().invokeLater(onComplete);
        }
      }, metadataDefaultStructureFileName);
    });
  }

  private void createIdeaDirectoryMetadataFile(final Path metadataFilePath,
                                               final Consumer<VirtualFile> onFileReady,
                                               final String metadataDefaultStructureFileName) {
    if (!copyDefaultStructureToMainFile(metadataFilePath, metadataDefaultStructureFileName)) {
      return;
    }
    refreshCopiedMetadataFile(metadataFilePath, onFileReady);
  }

  private boolean copyDefaultStructureToMainFile(final Path metadataFilePath, final String metadataDefaultStructureFileName) {
    try (InputStream templateStream = getClass().getClassLoader().getResourceAsStream(metadataDefaultStructureFileName)) {
      if (templateStream == null) {
        return false;
      }
      Path parentDir = metadataFilePath.getParent();
      if (parentDir != null && Files.notExists(parentDir)) {
        Files.createDirectories(parentDir);
      }
      try {
        Files.copy(templateStream, metadataFilePath);
      } catch (FileAlreadyExistsException e) {
        return true;
      }
    }
    catch (IOException e) {
      throw new RuntimeException("Failed to create metadata file: " + metadataFilePath, e);
    }
    return true;
  }

  private void refreshCopiedMetadataFile(final Path metadataFilePath, final Consumer<VirtualFile> onFileReady) {
    LocalFileSystem localFileSystem = LocalFileSystem.getInstance();
    localFileSystem.refreshNioFiles(List.of(metadataFilePath), true, false, () -> {
      VirtualFile file = localFileSystem.findFileByNioFile(metadataFilePath);
      if (file == null) {
        file = localFileSystem.refreshAndFindFileByNioFile(metadataFilePath);
      }
      if (file != null) {
        this.virtualFile = file;
        VirtualFile finalFile = file;
        WriteAction.run(() -> DocumentUtil.saveDocument(finalFile));
        onFileReady.accept(file);
      }
    });
  }

  private void processExistingMetadataFile(final Path metadataFilePath) {
    this.virtualFile = VirtualFileManager.getInstance().findFileByNioPath(metadataFilePath);
    if (this.virtualFile == null) {
      this.virtualFile = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(metadataFilePath);
    }
    if (this.virtualFile == null) {
      return;
    }
    validateMetadataFile();
    processMetadataFile(this.virtualFile);
  }

  private void validateMetadataFile() {
    try {
      Source xmlSource = new StreamSource(this.virtualFile.getInputStream());
      Validator validator = ActiveProjectHolder.getActiveProject().getService(this.getValidatorClass()).constructValidator();

      if (validator == null) {
        return;
      }

      validator.validate(xmlSource);
    }
    catch (IOException | SAXException e) {
      ApplicationManager.getApplication().invokeLater(() -> {
        Messages.showErrorDialog("Error reading file: " + e.getMessage(), "XML Validation Error");
      });
    }
  }

  private void processMetadataFile(final VirtualFile file) {
    if (file == null) {
      return;
    }
    this.virtualFile = file;
    Document fileDocument = ReadAction.compute(() -> FileDocumentManager.getInstance().getDocument(this.virtualFile));
    if (fileDocument == null) {
      return;
    }
    this.domDocument = DocumentUtil.parseDomDocument(this.virtualFile, fileDocument);
  }

  public org.w3c.dom.Document getDomDocument() {
    return this.domDocument;
  }
}