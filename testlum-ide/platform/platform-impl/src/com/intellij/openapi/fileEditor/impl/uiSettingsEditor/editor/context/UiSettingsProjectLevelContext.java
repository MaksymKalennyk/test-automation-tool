// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileDeleteEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service(Service.Level.PROJECT)
public final class UiSettingsProjectLevelContext {

  private final Map<String, SavedXmlNodesHolder> uiSettingsSaveNodes = new HashMap<>();

  public UiSettingsProjectLevelContext(final Project project) {
    setupUiSettingsFileDeletionListener();
  }

  public void addUiSettingsNodeContext(final String path, final SavedXmlNodesHolder xmlNodesHolder) {
    uiSettingsSaveNodes.put(path, xmlNodesHolder);
  }

  public Optional<SavedXmlNodesHolder> getUiSettingsNodeContext(final String path) {
    return Optional.ofNullable(uiSettingsSaveNodes.get(path));
  }

  public void removeUiSettingsNodeContext(final String path) {
    uiSettingsSaveNodes.remove(path);
  }

  private void setupUiSettingsFileDeletionListener() {
    ActiveProjectHolder.getActiveProject().getMessageBus().connect()
      .subscribe(VirtualFileManager.VFS_CHANGES, new BulkFileListener() {
        @Override
        public void before(@NotNull List<? extends @NotNull VFileEvent> events) {
          for (VFileEvent event : events) {
            if (event instanceof VFileDeleteEvent) {
              removeUiSettingsNodeContext(event.getPath());
            }
          }
        }
      });
  }
}
