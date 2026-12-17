// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments;

import com.intellij.execution.RunManager;
import com.intellij.execution.configurations.RunConfiguration;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.EditorFactory;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import org.apache.log4j.Logger;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.HashMap;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ProgramArgumentUtil.*;

public class ProgramArgumentsCollector {

  private static final Logger log = Logger.getLogger(ProgramArgumentsCollector.class);

  private static HashMap<Path, Editor> activeEditors = new HashMap<>();

  public static void collectProgramArguments(Project project) {
    for (RunConfiguration runConfiguration : RunManager.getInstance(project).getAllConfigurationsList()) {
      if ("Run Testlum".equals(runConfiguration.getName())) {
        setProjectProgramArguments(project, runConfiguration);
        break;
      } else if (checkForMavenProperty(runConfiguration)) {
        setMavenProgramArguments(project, runConfiguration);
      }
    }
  }

  /**
   * Subscribes to changes in the global config file, ensures that changes are saved
   * (to trigger VFS change event if some code needs it) and the appropriate listener
   * {@link ConfigFileChangeListener} is notified when the file is updated.
   *
   * @param globalConfigFilePath the path to the global config file
   */
  public static void startConfigFileChangeSubscription(Path globalConfigFilePath) {
    Document document = FileUtils.getDocumentFromPath(globalConfigFilePath);
    if (document != null) {
      Editor editor = EditorFactory.getInstance().createViewer(document, ActiveProjectHolder.getActiveProject());
      document.addDocumentListener(new DocumentListener() {
        private boolean isSaving = false;
        @Override
        public void documentChanged(@NotNull DocumentEvent event) {
            if (isSaving) return;
            if (globalConfigFilePath.equals(ActiveProjectHolder.getGlobalConfigPath())) {
              ApplicationManager.getApplication().invokeLater(() -> {
                try {
                  isSaving = true;
                  ApplicationManager.getApplication().runWriteAction(() -> {
                    FileDocumentManager.getInstance().saveDocument(document);
                  });
                  try {
                    ActiveProjectHolder.getActiveProject().getMessageBus()
                      .syncPublisher(ConfigFileChangeListener.TOPIC)
                      .configFileChanged();
                  } catch (Throwable t) {
                    if(!(t instanceof RuntimeException)) {
                      throw t;
                    } else {
                      log.warn("No ConfigFileChangeListener registered yet – skipping");
                    }
                  }
                } finally {
                  isSaving = false;
                }
              });
            }
          }
        });
      activeEditors.put(globalConfigFilePath, editor);
    }
  }

  public static HashMap<Path, Editor> getActiveEditors() {
    return activeEditors;
  }
}
