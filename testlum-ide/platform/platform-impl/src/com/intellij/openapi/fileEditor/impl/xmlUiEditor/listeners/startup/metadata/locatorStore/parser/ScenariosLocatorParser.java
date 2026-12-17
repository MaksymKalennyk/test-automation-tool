package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.parser;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.holder.UsedLocatorsContextHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store.LocatorStore;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store.LocatorStoreEntry;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util.FilesUtil;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ScenariosLocatorParser {

  private static final String SCENARIOS_FOLDER_NAME = "scenarios";
  private static final String LOCATORS_FOLDER_NAME = "locators";
  private static final String PAGES_FOLDER_NAME = "pages";
  private static final String COMPONENT_FOLDER_NAME = "component";
  private static final String LOCATORS_FILE_EXTENSION = ".xml";

  private static final DocumentBuilderFactory FACTORY = DocumentBuilderFactory.newInstance();

  static {
    FACTORY.setNamespaceAware(true);
  }

  public static Set<SimpleLocatorEntry> parse() {
    String resourcePath = ActiveProjectHolder.getResourcePath(ActiveProjectHolder.getActiveProject());
    if (resourcePath == null) {
      return Collections.emptySet();
    }
    Path scenariosDirPath = FilesUtil.buildPath(resourcePath, SCENARIOS_FOLDER_NAME);
    List<Path> scenarioPaths = FilesUtil.findFilesRecursivelyWithinDirectory(scenariosDirPath, FileUtils.SCENARIO_FILE_NAME);
    Map<Path, List<SimpleLocatorEntry>> locatorsInUse = LocatorUsageCollector.collectUsedLocatorsFromScenarios(scenarioPaths, FACTORY);
    Path locatorsDirPath = FilesUtil.buildPath(resourcePath, LOCATORS_FOLDER_NAME);
    return LocatorDefinitionCollector.collectLocatorsDefinitions(FACTORY, locatorsInUse, locatorsDirPath);
  }

  public static Set<SimpleLocatorEntry> parseUpdatedScenario(final Path updatedScenarioPath) {
    UsedLocatorsContextHolder contextHolder = UsedLocatorsContextHolder.getInstance();
    LocatorStore store = LocatorStore.getInstance(ActiveProjectHolder.getActiveProject());

    Set<SimpleLocatorEntry> allLocatorsBeforeUpdate = contextHolder.getAllCurrentlyUsedLocators();

    contextHolder.removeScenarioLocators(updatedScenarioPath);

    String resourcePath = ActiveProjectHolder.getResourcePath(ActiveProjectHolder.getActiveProject());
    if (resourcePath == null) {
      return Collections.emptySet();
    }
    List<Path> scenarioPaths = List.of(updatedScenarioPath);
    Map<Path, List<SimpleLocatorEntry>> locatorsInUse = LocatorUsageCollector.collectUsedLocatorsFromScenarios(scenarioPaths, FACTORY);
    Path locatorsDirPath = FilesUtil.buildPath(resourcePath, LOCATORS_FOLDER_NAME);
    Set<SimpleLocatorEntry> newLocators = LocatorDefinitionCollector.collectLocatorsDefinitions(FACTORY, locatorsInUse, locatorsDirPath);

    Set<SimpleLocatorEntry> allLocatorsAfterUpdate = contextHolder.getAllCurrentlyUsedLocators();

    Set<SimpleLocatorEntry> removedLocators = allLocatorsBeforeUpdate.stream()
      .filter(locator -> !allLocatorsAfterUpdate.contains(locator))
      .collect(Collectors.toSet());

    for (SimpleLocatorEntry removed : removedLocators) {
      store.removeLocator(removed.getValue(), removed.getStrategy());
    }

    return newLocators;
  }

  /**
   * Reconciles the persisted store against the files currently on disk by removing data that no
   * longer has a backing file. Runs on every project open (for an already-populated store) so
   * deletions made while the IDE was closed — git pulls, branch switches, external removals — are
   * cleaned up. It only PRUNES; it does not re-derive counts for files that still exist.
   */
  public static void pruneDeletedFiles() {
    String resourcePath = ActiveProjectHolder.getResourcePath(ActiveProjectHolder.getActiveProject());
    if (resourcePath == null) {
      return;
    }
    LocatorStore store = LocatorStore.getInstance(ActiveProjectHolder.getActiveProject());

    Path locatorsDirPath = FilesUtil.buildPath(resourcePath, LOCATORS_FOLDER_NAME);
    Set<String> liveLocatorFileNames = new HashSet<>();
    liveLocatorFileNames.addAll(collectLocatorFileNames(FilesUtil.buildPath(locatorsDirPath.toString(), PAGES_FOLDER_NAME)));
    liveLocatorFileNames.addAll(collectLocatorFileNames(FilesUtil.buildPath(locatorsDirPath.toString(), COMPONENT_FOLDER_NAME)));

    Path scenariosDirPath = FilesUtil.buildPath(resourcePath, SCENARIOS_FOLDER_NAME);
    Set<Path> liveScenarioPaths = FilesUtil.findFilesRecursivelyWithinDirectory(scenariosDirPath, FileUtils.SCENARIO_FILE_NAME)
      .stream().map(Path::normalize).collect(Collectors.toSet());

    Set<String> staleLocatorFileNames = store.getAllEntries().stream()
      .map(entry -> entry.locatorFileName)
      .filter(name -> name != null && !liveLocatorFileNames.contains(name))
      .collect(Collectors.toSet());
    staleLocatorFileNames.forEach(store::removeAllForLocatorFile);

    Set<String> staleScenarioKeys = store.getAllEntries().stream()
      .flatMap(entry -> entry.scenarioUsageCounts.keySet().stream())
      .filter(key -> !liveScenarioPaths.contains(safeNormalize(key)))
      .collect(Collectors.toSet());
    staleScenarioKeys.forEach(store::removeAllUsagesForScenario);
  }

  private static Set<String> collectLocatorFileNames(final Path dirPath) {
    return FilesUtil.findFilesRecursivelyWithinDirectoryByExtension(dirPath, LOCATORS_FILE_EXTENSION)
      .stream()
      .map(FilesUtil::getFileNameWithoutExtension)
      .collect(Collectors.toSet());
  }

  /** Converts a stored scenario key to a normalized {@link Path}, or {@code null} if malformed. */
  private static Path safeNormalize(final String pathKey) {
    try {
      return Path.of(pathKey).normalize();
    } catch (Exception e) {
      return null;
    }
  }
}
