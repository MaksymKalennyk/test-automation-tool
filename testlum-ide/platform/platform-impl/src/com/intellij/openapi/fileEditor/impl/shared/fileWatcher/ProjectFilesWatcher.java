// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.fileWatcher;

import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceChangeListener;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.alias.AliasReferenceFindService;
import com.intellij.openapi.fileEditor.impl.shared.references.locator.LocatorReferenceFindService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;
import java.util.EnumSet;

public class ProjectFilesWatcher implements ProjectActivity {

  @Override
  public @Nullable Object execute(@NotNull Project project, @NotNull Continuation<? super Unit> continuation) {
    project.getMessageBus().connect(project).subscribe(VirtualFileManager.VFS_CHANGES, new BulkFileListener() {
        @Override
        public void after(@NotNull List<? extends VFileEvent> events) {
          Set<FolderType> changedTypes = EnumSet.noneOf(FolderType.class);
          TestlumFileChangedListener publisher =
            project.getMessageBus().syncPublisher(TestlumFileChangedListener.TOPIC);
          for (VFileEvent event : events) {
            VirtualFile file = event.getFile();
            if (file == null) {
              continue;
            }
            for (FolderType type : FolderType.values()) {
              if (type.isApplicable(file)) {
                changedTypes.add(type);
                publisher.onFileChanged(type, file);
              }
            }
          }
          notifyCrossReferenceListeners(changedTypes, project);
        }
      }
    );
    return Unit.INSTANCE;
  }

  private void notifyCrossReferenceListeners(final Set<FolderType> changedTypes, final Project project) {
    CrossReferenceChangeListener crPublisher =
      project.getMessageBus().syncPublisher(CrossReferenceChangeListener.TOPIC);
    if (changedTypes.contains(FolderType.LOCATORS)) {
      LocatorReferenceFindService.getInstance(project).clearPending(CrossReferenceType.LOCATOR);
      crPublisher.onCrossReferencesChanged(CrossReferenceType.LOCATOR.getTypeId());
    }
    if (changedTypes.contains(FolderType.INTEGRATIONS)) {
      AliasReferenceFindService.getInstance(project).clearPending(CrossReferenceType.INTEGRATION);
      crPublisher.onCrossReferencesChanged(CrossReferenceType.INTEGRATION.getTypeId());
    }
  }
}
