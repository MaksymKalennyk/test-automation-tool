// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion.vfsListener;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A project-level service that provides subscribing to and notifying about changes
 * in specific folders and their subdirectories.
 * <p>
 * The service allows clients to register listeners for folder change events such as
 * structure modifications, file creations, deletions, renames, and moves.
 * Subscriptions are automatically managed based on the lifecycle of a parent disposable.
 */
@Service(Service.Level.PROJECT)
public final class FolderWatchRegistry {

  private final List<FolderChangeSubscription> subscriptions = new CopyOnWriteArrayList<>();

  public static FolderWatchRegistry getInstance(@NotNull Project project) {
    return project.getService(FolderWatchRegistry.class);
  }

  /**
   * Subscribes to changes in the specified folder or file and its subdirectories.
   * The subscription will automatically be disposed of when the specified parent disposable is disposed.
   *
   * @param folderOrFile the folder or file to watch for changes
   * @param listener the listener to be notified about folderOrFile changes
   * @param parentDisposable the disposable to associate with the subscription for automatic cleanup
   */
  public void subscribe(final VirtualFile folderOrFile, final FolderChangeListener listener, final Disposable parentDisposable) {
    if (folderOrFile == null || listener == null || parentDisposable == null) {
      return;
    }
    VirtualFile folder = folderOrFile.isDirectory() ? folderOrFile : folderOrFile.getParent();
    FolderChangeSubscription folderSubscription = new FolderChangeSubscription(folder, listener);
    subscriptions.add(folderSubscription);
    Disposer.register(parentDisposable, () -> subscriptions.remove(folderSubscription));
  }


  /**
   * Returns a list of registered listeners whose subscribed folder is an ancestor of the specified file.
   * Calls from the watcher.
   * <p>
   * @param file the virtual file for which to find the corresponding folder change listeners
   * @return a list of {@link FolderChangeListener} instances that are subscribed to folders
   *         which are ancestors of the specified file
   */
  List<FolderChangeListener> getListenersForFile(final VirtualFile file) {
    List<FolderChangeListener> targetListeners = new ArrayList<>();
    for (FolderChangeSubscription subscription : subscriptions) {
      if (subscription.folder().isValid()
          && VfsUtilCore.isAncestor(subscription.folder(), file, false)) {
        targetListeners.add(subscription.listener());
      }
    }
    return targetListeners;
  }

  /**
   * It's for the delete case because the file is already invalid, so
   * we need to match it by path.
   *
   * @param path the file system path for which to find the corresponding folder change listeners
   * @return a list of {@link FolderChangeListener} instances whose subscription folders are ancestors
   *         of the specified path and are currently valid
   */
  List<FolderChangeListener> getListenersForPath(final String path) {
    List<FolderChangeListener> targetListeners = new ArrayList<>();
    for (FolderChangeSubscription subscription : subscriptions) {
      if (subscription.folder().isValid() && isPathUnderAncestor(path, subscription.folder().getPath())) {
        targetListeners.add(subscription.listener());
      }
    }
    return targetListeners;
  }

  private boolean isPathUnderAncestor(final String targetPath, final String ancestorPath) {
    if (targetPath.equals(ancestorPath)) {
      return true;
    }
    String prefix = ancestorPath.endsWith(FileUtils.VFS_SEPARATOR) ? ancestorPath : ancestorPath + FileUtils.VFS_SEPARATOR;
    return targetPath.startsWith(prefix);
  }
}