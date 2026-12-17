// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.starred;

import com.intellij.openapi.application.PathManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;

import java.io.*;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Serializes/deserializes components which were added to starred tab of Palette panel by user
 */
public class StarredItemsManagerImpl implements StarredItemsManager {

  private static final String STARRED_ITEMS_FILE = "starredPaletteItems.ser";
  private static final StarredItemsManager INSTANCE = new StarredItemsManagerImpl();
  private Set<Tag<?>> starredItems = new HashSet<>();
  private final ExecutorService executor = Executors.newSingleThreadExecutor();

  public Set<Tag<?>> getStarredItems() {
    return this.starredItems;
  }

  public void setStarredItems(final Set<Tag<?>> starredItems) {
    this.starredItems = starredItems;
  }

  public static StarredItemsManager getInstance() {
    return INSTANCE;
  }

  @Override
  public void writeStarredItems(Set<Tag<?>> starredItems) {
    this.starredItems = starredItems;
    executor.execute(() -> {
      File starredFile = new File(PathManager.getConfigPath(), STARRED_ITEMS_FILE);
      File parent = starredFile.getParentFile();
      if (parent != null && !parent.exists()) {
        parent.mkdirs();
      }
      try (FileOutputStream fos = new FileOutputStream(starredFile);
           ObjectOutputStream oos = new ObjectOutputStream(fos)) {
        oos.writeObject(starredItems);
        this.setStarredItems(starredItems);
      }
      catch (IOException e) {
        e.printStackTrace();
      }
    });
  }

  @Override
  public Set<Tag<?>> readStarredItemsFromFile() {
    if (!getStarredItems().isEmpty()) {
      return starredItems;
    } else {
      File starredFile = new File(PathManager.getConfigPath(), STARRED_ITEMS_FILE);
      if (!starredFile.exists()) {
        System.err.println("File with starred tags has not been found");
        return new HashSet<>();
      }
      try (FileInputStream fis = new FileInputStream(starredFile);
           ObjectInputStream ois = new ObjectInputStream(fis)) {
        starredItems = (Set<Tag<?>>)ois.readObject();
        return starredItems;
      }
      catch (FileNotFoundException e) {
        return new HashSet<>();
      }
      catch (IOException | ClassNotFoundException e) {
        e.printStackTrace();
      }
      return new HashSet<>();
    }
  }

  @Override
  public Set<Tag<?>> readStarredItems() {
    return this.getStarredItems();
  }
}
