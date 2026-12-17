// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion.vfsListener;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.*;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * The folder structure watcher is responsible for monitoring changes in the folder structure
 * of a project. It listens for Virtual File changes and notifies registered listeners
 * about specific events, such as file creation, deletion, renaming, or movement.
 * <p>
 * This class interacts with the {@link FolderWatchRegistry} to identify and notify
 * relevant listeners associated with files or directories from event.
 * <p>
 * The following operations are handled:
 * - File or directory creation
 * - File or directory deletion
 * - File or directory renaming
 * - File or directory movement
 * - General project structure changes that can include file property updates or copying
 */
public class FolderStructureWatcher implements ProjectActivity {

  private final Map<Class<? extends VFileEvent>, FolderChangeEventHandler> processors = Map.of(
    VFileCopyEvent.class, this::notifyOnFileCopied,
    VFileCreateEvent.class, this::notifyOnFileCreated,
    VFileDeleteEvent.class, this::notifyOnFileDeleted,
    VFilePropertyChangeEvent.class, this::notifyOnFileRenamed,
    VFileMoveEvent.class, this::notifyOnFileMoved
  );

  @Override
  public @Nullable Object execute(@NotNull Project project,
                                  @NotNull Continuation<? super Unit> continuation) {
    FolderWatchRegistry registry = FolderWatchRegistry.getInstance(project);

    project.getMessageBus().connect(project).subscribe(
      VirtualFileManager.VFS_CHANGES,
      new BulkFileListener() {
        @Override
        public void after(@NotNull List<? extends VFileEvent> events) {
          events.forEach(e -> {
            FolderChangeEventHandler processor = processors.get(e.getClass());
            if (processor != null) {
              processor.onFolderStructureChanged(e, registry);
            }
          });
        }
      }
    );
    return Unit.INSTANCE;
  }

  private void notifyOnFileCopied(final VFileEvent event, final FolderWatchRegistry registry) {
    if (!(event instanceof VFileCopyEvent copy)) {
      return;
    }
    VirtualFile newParent = copy.getNewParent();
    String newPath = newParent.getPath() + FileUtils.VFS_SEPARATOR + copy.getNewChildName();
    registry.getListenersForPath(newPath).forEach(
      FolderChangeListener::onFolderStructureChanged);
  }

  /**
   * Notifies all registered listeners about the creation of a new file.
   */
  private void notifyOnFileCreated(final VFileEvent event, final FolderWatchRegistry registry) {
    if (!(event instanceof VFileCreateEvent create)) {
      return;
    }
    VirtualFile vf = create.getFile();
    if (vf != null) {
      registry.getListenersForFile(vf).forEach(l -> {
        l.onFolderStructureChanged();
        l.onCreated(vf);
      });
    }
  }

  /**
   * Notifies all registered listeners of a file deletion event.
   */
  private void notifyOnFileDeleted(final VFileEvent event, final FolderWatchRegistry registry) {
    if (!(event instanceof VFileDeleteEvent delete)) {
      return;
    }
    VirtualFile vf = delete.getFile();
    String pathOfDeletedFile = delete.getPath();
    registry.getListenersForPath(pathOfDeletedFile).forEach(l -> {
      l.onFolderStructureChanged();
      l.onDeleted(pathOfDeletedFile, vf.isDirectory());
    });
  }

  /**
   * Notifies all registered listeners when a file has been renamed.
   */
  private void notifyOnFileRenamed(final VFileEvent event, final FolderWatchRegistry registry) {
    if (!(event instanceof VFilePropertyChangeEvent renameEvent) || !VirtualFile.PROP_NAME.equals(renameEvent.getPropertyName())) {
      return;
    }
    VirtualFile vf = renameEvent.getFile();
    registry.getListenersForFile(vf).forEach(l -> {
      l.onFolderStructureChanged();
      l.onRenamed(vf, String.valueOf(renameEvent.getOldValue()), String.valueOf(renameEvent.getNewValue()));
    });
  }

  /**
   * Notifies listeners about a file move operation. It triggers notifications for both
   * the file itself and its old parent directory.
   */
  private void notifyOnFileMoved(final VFileEvent event, final FolderWatchRegistry registry) {
    if (!(event instanceof VFileMoveEvent moveEvent)) {
      return;
    }
    VirtualFile vf = moveEvent.getFile();
    String oldPath = moveEvent.getOldParent().getPath() + FileUtils.VFS_SEPARATOR + vf.getName();

    registry.getListenersForPath(oldPath).forEach(l -> {
      l.onFolderStructureChanged();
      l.onMoved(vf, moveEvent.getOldParent(), moveEvent.getNewParent());
    });

    registry.getListenersForFile(vf).forEach(l -> {
      l.onFolderStructureChanged();
      l.onMoved(vf, moveEvent.getOldParent(), moveEvent.getNewParent());
    });
  }

  @FunctionalInterface
  interface FolderChangeEventHandler {

    void onFolderStructureChanged(VFileEvent event, FolderWatchRegistry registry);

  }
}