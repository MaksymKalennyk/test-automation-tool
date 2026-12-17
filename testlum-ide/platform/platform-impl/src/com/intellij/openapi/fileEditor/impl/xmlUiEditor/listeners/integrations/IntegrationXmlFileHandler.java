// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.integrations;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditorManagerEvent;
import com.intellij.openapi.fileEditor.FileEditorManagerListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ConfigFileChangeListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ProgramArgumentsChangedListener;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Element;


public final class IntegrationXmlFileHandler {

  public static void executeIntegrationCollection(final Project project) {
    startGlobalConfigFilesChangeSubscription(project);
    startProgramArgumentsChangeSubscription(project);
    IntegrationXmlDataCollector integrationXmlDataCollector = project.getService(IntegrationXmlDataCollector.class);
    parseIntegrationXmlFile(project, integrationXmlDataCollector);
    setupIntegrationXmlFileListener(project, integrationXmlDataCollector);
  }

  private static void parseIntegrationXmlFile(final Project project, final IntegrationXmlDataCollector integrationXmlDataCollector) {
    Element currentEnvNode = integrationXmlDataCollector.parseGlobalConfigFileForActiveEnvNode(project);
    if (currentEnvNode != null) {
      integrationXmlDataCollector.parseIntegrationXmlFile(currentEnvNode);
    }
  }

  private static void setupIntegrationXmlFileListener(final Project project,
                                                      final IntegrationXmlDataCollector integrationXmlDataCollector) {
    project.getMessageBus().connect(project).subscribe(FileEditorManagerListener.FILE_EDITOR_MANAGER, new FileEditorManagerListener() {
      @Override
      public void selectionChanged(@NotNull FileEditorManagerEvent event) {
        VirtualFile oldVirtualFile = event.getOldFile();
        if (oldVirtualFile != null && "integration.xml".endsWith(oldVirtualFile.getName())) {
          FileDocumentManager fileDocManager = FileDocumentManager.getInstance();
          Document currentFile = fileDocManager.getDocument(oldVirtualFile);
          if (currentFile != null) {
            fileDocManager.saveDocument(currentFile);
            VfsUtilCore.virtualToIoFile(oldVirtualFile);
            IntegrationsMapHolder.clearIntegrationsMap();
            parseIntegrationXmlFile(project, integrationXmlDataCollector);
          }
        }
      }
    });
  }

  private static void startGlobalConfigFilesChangeSubscription(final Project project) {
    project.getMessageBus().connect()
      .subscribe(ConfigFileChangeListener.TOPIC, new ConfigFileChangeListener() {
        @Override
        public void configFileChanged() {
          IntegrationXmlDataCollector integrationXmlDataCollector = project.getService(IntegrationXmlDataCollector.class);
          parseIntegrationXmlFile(project, integrationXmlDataCollector);
        }
      });
  }

  private static void startProgramArgumentsChangeSubscription(final Project project) {
    project.getMessageBus().connect()
      .subscribe(ProgramArgumentsChangedListener.TOPIC, new ProgramArgumentsChangedListener() {
        @Override
        public void programArgumentsChanged() {
          IntegrationXmlDataCollector integrationXmlDataCollector = project.getService(IntegrationXmlDataCollector.class);
          parseIntegrationXmlFile(project, integrationXmlDataCollector);
        }
      });

  }

}