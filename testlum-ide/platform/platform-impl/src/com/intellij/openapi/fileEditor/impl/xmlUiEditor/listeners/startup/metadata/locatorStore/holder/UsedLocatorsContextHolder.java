package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.holder;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.parser.LocatorEntryWithLocatorId;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.parser.SimpleLocatorEntry;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store.LocatorStore;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store.LocatorStoreEntry;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util.FilesUtil;
import com.intellij.openapi.project.Project;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class UsedLocatorsContextHolder {

  private static volatile UsedLocatorsContextHolder INSTANCE;

  private final Map<Path, Map<Path, Set<LocatorEntryWithLocatorId>>> usedLocatorsDefinedInFiles = new HashMap<>();
  private final Map<Path, Set<SimpleLocatorEntry>> usedLocatorsDefinedInPlace = new HashMap<>();

  private UsedLocatorsContextHolder() {}

  public static UsedLocatorsContextHolder getInstance() {
    if (INSTANCE == null) {
      synchronized (UsedLocatorsContextHolder.class) {
        if (INSTANCE == null) {
          INSTANCE = new UsedLocatorsContextHolder();
        }
      }
    }
    return INSTANCE;
  }

  public synchronized void putDefinedInFilesLocators(final Path scenarioPath,
                                                     final Path locatorFilePath,
                                                     final Set<LocatorEntryWithLocatorId> locatorEntries) {
    if (locatorEntries == null || locatorEntries.isEmpty()) {
      return;
    }

    Set<LocatorEntryWithLocatorId> existingSet = this.usedLocatorsDefinedInFiles
      .computeIfAbsent(scenarioPath, k -> new HashMap<>())
      .computeIfAbsent(locatorFilePath, k -> new HashSet<>());

    Set<LocatorEntryWithLocatorId> trulyNew = new HashSet<>();
    for (LocatorEntryWithLocatorId entry : locatorEntries) {
      if (existingSet.add(entry)) {
        trulyNew.add(entry);
      }
    }

    if (!trulyNew.isEmpty()) {
      LocatorStore store = getLocatorStore();
      String fileName = FilesUtil.getFileNameWithoutExtension(locatorFilePath);
      for (LocatorEntryWithLocatorId e : trulyNew) {
        LocatorStoreEntry storeEntry = new LocatorStoreEntry(e.getValue(), e.getStrategy());
        storeEntry.locatorId = e.getLocatorId();
        storeEntry.locatorFileName = fileName;
        storeEntry.scenarioUsageCounts.put(scenarioPath.toString(), 1);
        store.addOrUpdateLocator(storeEntry);
      }
    }
  }

  public synchronized void putDefinedInPlaceLocators(final Path scenarioPath,
                                                     final Set<SimpleLocatorEntry> locatorEntries) {
    Set<SimpleLocatorEntry> existingSet = this.usedLocatorsDefinedInPlace
      .computeIfAbsent(scenarioPath, k -> new HashSet<>());

    Set<SimpleLocatorEntry> trulyNew = new HashSet<>();
    for (SimpleLocatorEntry entry : locatorEntries) {
      if (existingSet.add(entry)) {
        trulyNew.add(entry);
      }
    }

    if (!trulyNew.isEmpty()) {
      LocatorStore store = getLocatorStore();
      for (SimpleLocatorEntry e : trulyNew) {
        LocatorStoreEntry storeEntry = new LocatorStoreEntry(e.getValue(), e.getStrategy());
        storeEntry.locatorStrategy = e.getStrategy();
        storeEntry.scenarioUsageCounts.put(scenarioPath.toString(), 1);
        store.addOrUpdateLocator(storeEntry);
      }
    }
  }

  public synchronized Map<Path, Map<Path, Set<LocatorEntryWithLocatorId>>> getUsedLocatorsDefinedInFiles() {
    return Map.copyOf(this.usedLocatorsDefinedInFiles);
  }

  public synchronized Map<Path, Set<SimpleLocatorEntry>> getUsedLocatorsDefinedInPlace() {
    return Map.copyOf(this.usedLocatorsDefinedInPlace);
  }

  public synchronized void removeScenarioLocators(final Path scenarioPath) {
    this.usedLocatorsDefinedInPlace.remove(scenarioPath);
    this.usedLocatorsDefinedInFiles.remove(scenarioPath);
  }

  public synchronized Set<SimpleLocatorEntry> getAllCurrentlyUsedLocators() {
    Set<SimpleLocatorEntry> allLocators = new HashSet<>();

    for (Set<SimpleLocatorEntry> locators : this.usedLocatorsDefinedInPlace.values()) {
      allLocators.addAll(locators);
    }

    for (Map<Path, Set<LocatorEntryWithLocatorId>> pageMap : this.usedLocatorsDefinedInFiles.values()) {
      for (Set<LocatorEntryWithLocatorId> locators : pageMap.values()) {
        allLocators.addAll(locators);
      }
    }

    return allLocators;
  }

  private static LocatorStore getLocatorStore() {
    Project project = ActiveProjectHolder.getActiveProject();
    return LocatorStore.getInstance(project);
  }
}
