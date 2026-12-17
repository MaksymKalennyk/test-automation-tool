package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.listener;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.parser.ScenariosLocatorParser;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.parser.SimpleLocatorEntry;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store.LocatorStore;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store.LocatorStoreEntry;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util.DocumentUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util.FilesUtil;
import com.intellij.openapi.vfs.AsyncFileListener;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.newvfs.events.VFileContentChangeEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileDeleteEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import com.intellij.util.concurrency.SequentialTaskExecutor;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

public class ScenarioChangeListener implements AsyncFileListener {

  private static final Logger LOG = Logger.getInstance(ScenarioChangeListener.class);

  private static final String DEFAULT_STRATEGY = "locatorId";
  private static final String LOCATORS_FOLDER_NAME = "locators";
  private static final String PAGES_FOLDER_NAME = "pages";

  private static final DocumentBuilderFactory FACTORY = DocumentBuilderFactory.newInstance();

  static {
    FACTORY.setNamespaceAware(true);
  }

  /**
   * Single-threaded executor backed by the application pool. We funnel every
   * parse / store-update invocation through it so that two recorder writes
   * hitting the same scenario in quick succession cannot run concurrently.
   */
  private static final ExecutorService PARSE_EXECUTOR =
    SequentialTaskExecutor.createSequentialApplicationPoolExecutor("ScenarioChangeListener-Parse");

  /**
   * When {@code true}, {@link #prepareChange} returns {@code null} so that VFS
   * events produced by the recorder's write cycle are silently ignored.
   */
  private static final AtomicBoolean SUPPRESSED = new AtomicBoolean(false);

  /**
   * Runs {@code action} with the listener suppressed, then restores the flag in
   * {@code finally} so it cannot be left {@code true} if {@code action} throws.
   */
  @ApiStatus.Internal
  public static void withSuppressed(final Runnable action) {
    SUPPRESSED.set(true);
    try {
      action.run();
    } finally {
      SUPPRESSED.set(false);
    }
  }

  /**
   * Queues a full locator-store parse for the given scenario on the serial
   * executor so ordering is preserved. Used by the recorder after a write cycle.
   */
  @ApiStatus.Internal
  public static void triggerParseForScenario(final Path scenarioPath) {
    PARSE_EXECUTOR.execute(() -> ScenariosLocatorParser.parseUpdatedScenario(scenarioPath));
  }

  @Override
  public @Nullable ChangeApplier prepareChange(final @NotNull List<? extends @NotNull VFileEvent> events) {
    if (SUPPRESSED.get()) {
      return null;
    }

    Map<String, String> oldContentMap = new HashMap<>();
    Map<String, VirtualFile> fileMap = new HashMap<>();
    List<String> deletedScenarioPaths = new ArrayList<>();

    for (VFileEvent event : events) {
      if (event instanceof VFileContentChangeEvent && event.getPath().endsWith(FileUtils.SCENARIO_FILE_NAME)) {
        VirtualFile file = event.getFile();
        if (file != null && !file.isDirectory()) {
          try {
            oldContentMap.put(event.getPath(), VfsUtilCore.loadText(file));
            fileMap.put(event.getPath(), file);
          } catch (IOException e) {
            LOG.warn("Failed to read old content for " + event.getPath(), e);
          }
        }
      } else if (event instanceof VFileDeleteEvent) {
        collectDeletedScenarioPaths(event.getFile(), deletedScenarioPaths);
      }
    }

    if (oldContentMap.isEmpty() && deletedScenarioPaths.isEmpty()) {
      return null;
    }

    return new ChangeApplier() {
      @Override
      public void afterVfsChange() {
        if (!deletedScenarioPaths.isEmpty()) {
          PARSE_EXECUTOR.execute(() -> {
            LocatorStore store = LocatorStore.getInstance(ActiveProjectHolder.getActiveProject());
            deletedScenarioPaths.forEach(store::removeAllUsagesForScenario);
          });
        }

        if (fileMap.isEmpty()) {
          return;
        }

        Map<String, String> newContentMap = new HashMap<>();
        fileMap.forEach((path, file) -> {
          try {
            newContentMap.put(path, VfsUtilCore.loadText(file));
          } catch (IOException e) {
            LOG.warn("Failed to read new content for " + path, e);
          }
        });

        if (newContentMap.isEmpty()) {
          return;
        }

        PARSE_EXECUTOR.execute(() -> {
          newContentMap.forEach((path, newContent) -> {
            try {
              calculateDiff(oldContentMap.get(path), newContent, path);
            } catch (Exception e) {
              LOG.error("Failed to process scenario diff for " + path, e);
            }
          });
        });
      }
    };
  }

  /**
   * Collects the paths of every {@code scenario.xml} affected by a delete event. A single file
   * delete contributes its own path; a directory delete (the common case — a scenario lives in
   * its own folder) fires ONE event for the directory, so its descendant scenario files must be
   * enumerated here while they are still present in VFS.
   */
  private static void collectDeletedScenarioPaths(final @Nullable VirtualFile file, final List<String> out) {
    if (file == null) {
      return;
    }
    if (file.isDirectory()) {
      VfsUtilCore.processFilesRecursively(file, child -> {
        if (!child.isDirectory() && child.getName().equals(FileUtils.SCENARIO_FILE_NAME)) {
          out.add(child.getPath());
        }
        return true;
      });
    } else if (file.getPath().endsWith(FileUtils.SCENARIO_FILE_NAME)) {
      out.add(file.getPath());
    }
  }

  /**
   * Diffs the locator usage of a scenario by comparing the FULL old and new documents
   * (not line fragments). Parsing whole documents avoids the fragility of extracting
   * locators from partial diff fragments — in particular it correctly handles steps that
   * are not self-closing (e.g. {@code dragAndDrop} with a {@code <fromLocator>} child).
   * The per-locator delta (new minus old) is then applied as increments/decrements so the
   * stored per-scenario counts stay accurate.
   */
  private static void calculateDiff(final String oldText, final String newText, final String scenarioPathAsString) {
    Map<SimpleLocatorEntry, Integer> oldCounts = parseLocatorCounts(oldText);
    Map<SimpleLocatorEntry, Integer> newCounts = parseLocatorCounts(newText);
    if (oldCounts == null || newCounts == null) {
      return;
    }

    Map<SimpleLocatorEntry, Integer> removed = new HashMap<>();
    Map<SimpleLocatorEntry, Integer> added = new HashMap<>();
    Set<SimpleLocatorEntry> keys = new HashSet<>(oldCounts.keySet());
    keys.addAll(newCounts.keySet());
    for (SimpleLocatorEntry key : keys) {
      int delta = newCounts.getOrDefault(key, 0) - oldCounts.getOrDefault(key, 0);
      if (delta > 0) {
        added.put(key, delta);
      } else if (delta < 0) {
        removed.put(key, -delta);
      }
    }

    LocatorStore store = LocatorStore.getInstance(ActiveProjectHolder.getActiveProject());
    processRemovedLocators(removed, scenarioPathAsString, store);
    processAddedLocators(added, scenarioPathAsString, store);
  }

  /**
   * Parses a full scenario document and returns the multiset of locator references it contains
   * (value+strategy → occurrence count). Returns {@code null} when the text cannot be parsed as
   * XML, so the caller can skip the update instead of corrupting the stored counts.
   */
  private static @Nullable Map<SimpleLocatorEntry, Integer> parseLocatorCounts(final String text) {
    if (text == null) {
      return null;
    }
    try {
      DocumentBuilder builder = FACTORY.newDocumentBuilder();
      Document doc = builder.parse(new InputSource(new StringReader(text)));
      doc.getDocumentElement().normalize();

      Map<SimpleLocatorEntry, Integer> counts = new HashMap<>();
      extractGeneralLocators(doc, counts);
      extractDragAndDropLocators(doc, counts);
      return counts;
    } catch (Exception e) {
      LOG.warn("Failed to parse scenario document for locator counts", e);
      return null;
    }
  }

  private static void extractGeneralLocators(final Document doc, final Map<SimpleLocatorEntry, Integer> out) {
    NodeList nodes = DocumentUtil.findNodeListByXpathExpression(doc, "//*[@locator]");
    for (int i = 0; i < nodes.getLength(); i++) {
      Element el = (Element) nodes.item(i);
      String locatorValue = el.getAttribute("locator");
      if (locatorValue.isBlank()) continue;
      String strategy = resolveStrategy(el, "locatorStrategy");
      out.merge(new SimpleLocatorEntry(locatorValue, strategy), 1, Integer::sum);
    }
  }

  private static void extractDragAndDropLocators(final Document doc, final Map<SimpleLocatorEntry, Integer> out) {
    NodeList nodes = DocumentUtil.findNodeListByXpathExpression(doc, "//*[@toLocator]");
    for (int i = 0; i < nodes.getLength(); i++) {
      Element el = (Element) nodes.item(i);
      String toLocatorValue = el.getAttribute("toLocator");
      if (!toLocatorValue.isBlank()) {
        out.merge(new SimpleLocatorEntry(toLocatorValue, resolveStrategy(el, "toLocatorStrategy")), 1, Integer::sum);
      }
      Node fromLocatorNode = DocumentUtil.findNodeByXpathExpression(el, "./*[local-name()='fromLocator']");
      if (fromLocatorNode != null) {
        String fromValue = fromLocatorNode.getTextContent().trim();
        if (!fromValue.isBlank()) {
          out.merge(new SimpleLocatorEntry(fromValue, DEFAULT_STRATEGY), 1, Integer::sum);
        }
      }
    }
  }

  private static String resolveStrategy(final Element el, final String strategyAttr) {
    return el.hasAttribute(strategyAttr) && !el.getAttribute(strategyAttr).isEmpty()
           ? el.getAttribute(strategyAttr)
           : DEFAULT_STRATEGY;
  }

  private static void processRemovedLocators(final Map<SimpleLocatorEntry, Integer> refs,
                                             final String scenarioPath,
                                             final LocatorStore store) {
    refs.forEach((ref, count) -> {
      if (DEFAULT_STRATEGY.equals(ref.getStrategy())) {
        store.findAllByLocatorId(ref.getValue()).forEach(entry ->
          store.decrementScenarioUsageBy(entry.value, entry.locatorType, scenarioPath, count));
      } else {
        store.decrementScenarioUsageBy(ref.getValue(), ref.getStrategy(), scenarioPath, count);
      }
    });
  }

  private static void processAddedLocators(final Map<SimpleLocatorEntry, Integer> refs,
                                           final String scenarioPath,
                                           final LocatorStore store) {
    refs.forEach((ref, count) -> {
      if (DEFAULT_STRATEGY.equals(ref.getStrategy())) {
        List<LocatorStoreEntry> existing = store.findAllByLocatorId(ref.getValue());
        if (!existing.isEmpty()) {
          existing.forEach(entry -> store.incrementScenarioUsageBy(entry.value, entry.locatorType, scenarioPath, count));
        } else {
          resolveAndAddLocatorId(ref.getValue(), scenarioPath, store, count);
        }
      } else {
        Optional<LocatorStoreEntry> existing = store.findByValueAndType(ref.getValue(), ref.getStrategy());
        if (existing.isPresent()) {
          store.incrementScenarioUsageBy(ref.getValue(), ref.getStrategy(), scenarioPath, count);
        } else {
          LocatorStoreEntry entry = new LocatorStoreEntry(ref.getValue(), ref.getStrategy());
          entry.locatorStrategy = ref.getStrategy();
          entry.scenarioUsageCounts.put(scenarioPath, count);
          store.addOrUpdateLocator(entry);
        }
      }
    });
  }

  private static void resolveAndAddLocatorId(final String locatorAttributeValue,
                                             final String scenarioPath,
                                             final LocatorStore store,
                                             final int count) {
    String resourcePath = ActiveProjectHolder.getResourcePath(ActiveProjectHolder.getActiveProject());
    if (resourcePath == null) {
      return;
    }
    String fileName = FilesUtil.computeFileNameFromLocatorAttribute(locatorAttributeValue);
    String locatorId = FilesUtil.computeLocatorIdFromLocatorAttribute(locatorAttributeValue);
    if (fileName.isEmpty() || locatorId.isEmpty()) {
      return;
    }

    Path pageFilePath = FilesUtil.buildPath(
      resourcePath, LOCATORS_FOLDER_NAME, PAGES_FOLDER_NAME,
      FilesUtil.addExtensionToFileName(fileName, ".xml"));
    try {
      DocumentBuilder builder = FACTORY.newDocumentBuilder();
      Document doc = builder.parse(pageFilePath.toFile());
      doc.getDocumentElement().normalize();

      String xpathExpr = String.format("//*[@locatorId='%s']//*", locatorId);
      NodeList nodes = DocumentUtil.findNodeListByXpathExpression(doc, xpathExpr);

      for (int i = 0; i < nodes.getLength(); i++) {
        Node node = nodes.item(i);
        String value = node.getTextContent().trim();
        String type = node.getNodeName();
        if (!value.isBlank()) {
          LocatorStoreEntry entry = new LocatorStoreEntry(value, type);
          entry.locatorId = locatorAttributeValue;
          entry.locatorFileName = fileName;
          entry.scenarioUsageCounts.put(scenarioPath, count);
          store.addOrUpdateLocator(entry);
        }
      }
    } catch (Exception e) {
      LOG.warn("Failed to resolve locatorId: " + locatorAttributeValue, e);
    }
  }
}
