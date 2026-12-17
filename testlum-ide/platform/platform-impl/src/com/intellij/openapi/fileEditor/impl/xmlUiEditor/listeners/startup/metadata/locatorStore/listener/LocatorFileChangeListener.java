package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.listener;

import com.intellij.diff.comparison.ComparisonManager;
import com.intellij.diff.comparison.ComparisonPolicy;
import com.intellij.diff.fragments.LineFragment;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store.LocatorStore;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store.LocatorStoreEntry;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util.DocumentUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util.FilesUtil;
import com.intellij.openapi.progress.DumbProgressIndicator;
import com.intellij.openapi.vfs.AsyncFileListener;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.newvfs.events.VFileContentChangeEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileCreateEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileDeleteEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import com.intellij.util.concurrency.SequentialTaskExecutor;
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
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;

public class LocatorFileChangeListener implements AsyncFileListener {

  private static final Logger LOG = Logger.getInstance(LocatorFileChangeListener.class);

  private static final String PAGES_FOLDER_MARKER = "/locators/pages/";
  private static final String COMPONENT_FOLDER_MARKER = "/locators/component/";
  private static final String LOCATOR_ID_OPENING_TAG = "<locator ";
  private static final String LOCATOR_ID_ATTR = "locatorId=\"";

  private static final DocumentBuilderFactory FACTORY = DocumentBuilderFactory.newInstance();

  static {
    FACTORY.setNamespaceAware(true);
  }

  private static final ExecutorService UPDATE_EXECUTOR =
    SequentialTaskExecutor.createSequentialApplicationPoolExecutor("LocatorFileChangeListener-Update");

  @Override
  public @Nullable ChangeApplier prepareChange(final @NotNull List<? extends @NotNull VFileEvent> events) {
    Map<String, String> oldContentMap = new HashMap<>();
    List<VFileEvent> relevantEvents = new ArrayList<>();
    List<String> deletedFileNames = new ArrayList<>();

    for (VFileEvent event : events) {
      if (event instanceof VFileDeleteEvent) {
        collectDeletedLocatorFileNames(event.getFile(), deletedFileNames);
        continue;
      }
      if (!isLocatorFile(event.getPath())) {
        continue;
      }
      if (event instanceof VFileContentChangeEvent) {
        VirtualFile file = event.getFile();
        if (file != null && !file.isDirectory()) {
          try {
            oldContentMap.put(event.getPath(), VfsUtilCore.loadText(file));
            relevantEvents.add(event);
          } catch (IOException e) {
            LOG.warn("Failed to read old content for " + event.getPath(), e);
          }
        }
      } else if (event instanceof VFileCreateEvent && !((VFileCreateEvent) event).isDirectory()) {
        oldContentMap.put(event.getPath(), "");
        relevantEvents.add(event);
      }
    }

    if (relevantEvents.isEmpty() && deletedFileNames.isEmpty()) {
      return null;
    }

    return new ChangeApplier() {
      @Override
      public void afterVfsChange() {
        if (!deletedFileNames.isEmpty()) {
          UPDATE_EXECUTOR.execute(() -> {
            LocatorStore store = LocatorStore.getInstance(ActiveProjectHolder.getActiveProject());
            deletedFileNames.forEach(store::removeAllForLocatorFile);
          });
        }

        if (relevantEvents.isEmpty()) {
          return;
        }

        Map<String, String> newContentMap = new HashMap<>();
        for (VFileEvent event : relevantEvents) {
          VirtualFile file = event.getFile();
          if (file != null && !file.isDirectory()) {
            try {
              newContentMap.put(event.getPath(), VfsUtilCore.loadText(file));
            } catch (IOException e) {
              LOG.warn("Failed to read new content for " + event.getPath(), e);
            }
          }
        }

        if (newContentMap.isEmpty()) {
          return;
        }

        UPDATE_EXECUTOR.execute(() -> {
          newContentMap.forEach((path, newContent) -> {
            try {
              calculateDiff(oldContentMap.get(path), newContent, path);
            } catch (Exception e) {
              LOG.error("Failed to process locator file diff for " + path, e);
            }
          });
        });
      }
    };
  }

  private static boolean isLocatorFile(final String path) {
    return path.endsWith(".xml") &&
           (path.contains(PAGES_FOLDER_MARKER) || path.contains(COMPONENT_FOLDER_MARKER));
  }

  /**
   * Collects the base names (without extension) of every deleted locator definition file.
   * A single file delete contributes its own name; a directory delete (e.g. removing the whole
   * {@code pages/} folder) fires ONE event, so its {@code .xml} descendants under
   * {@code locators/pages} or {@code locators/component} are enumerated here while still in VFS.
   */
  private static void collectDeletedLocatorFileNames(final @Nullable VirtualFile file, final List<String> out) {
    if (file == null) {
      return;
    }
    if (file.isDirectory()) {
      VfsUtilCore.processFilesRecursively(file, child -> {
        if (!child.isDirectory() && isLocatorFile(child.getPath())) {
          out.add(FilesUtil.getFileNameWithoutExtension(Path.of(child.getPath())));
        }
        return true;
      });
    } else if (isLocatorFile(file.getPath())) {
      out.add(FilesUtil.getFileNameWithoutExtension(Path.of(file.getPath())));
    }
  }


  private static void calculateDiff(final String oldText, final String newText, final String locatorFilePath) {
    String locatorFileName = FilesUtil.getFileNameWithoutExtension(Path.of(locatorFilePath));

    ComparisonManager manager = ComparisonManager.getInstance();
    List<LineFragment> fragments = manager.compareLines(
      oldText,
      newText,
      ComparisonPolicy.IGNORE_WHITESPACES,
      DumbProgressIndicator.INSTANCE
    );

    LocatorStore store = LocatorStore.getInstance(ActiveProjectHolder.getActiveProject());

    for (LineFragment fragment : fragments) {
      String removedContent = oldText.substring(fragment.getStartOffset1(), fragment.getEndOffset1());
      String addedContent   = newText.substring(fragment.getStartOffset2(), fragment.getEndOffset2());
      LOG.warn("Removed locator content: " + removedContent);
      LOG.warn("Added locator content: " + addedContent);

      Set<LocatorStoreEntry> removedEntries = extractEntriesFromFragment(
        removedContent, oldText, fragment.getStartOffset1(), locatorFileName);
      Set<LocatorStoreEntry> addedEntries = extractEntriesFromFragment(
        addedContent, newText, fragment.getStartOffset2(), locatorFileName);

      for (LocatorStoreEntry removed : removedEntries) {
        store.findByValueAndType(removed.value, removed.locatorType).ifPresent(stored ->
          removed.scenarioUsageCounts.putAll(stored.scenarioUsageCounts));
      }

      for (LocatorStoreEntry removed : removedEntries) {
        store.removeLocator(removed.value, removed.locatorType);
      }

      for (LocatorStoreEntry added : addedEntries) {
        removedEntries.stream()
          .filter(r -> Objects.equals(r.locatorId, added.locatorId)
                       && Objects.equals(r.locatorType, added.locatorType))
          .findFirst()
          .ifPresent(matching -> added.scenarioUsageCounts.putAll(matching.scenarioUsageCounts));

        store.addOrUpdateLocator(added);
      }
    }
  }

  /**
   * Extracts {@link LocatorStoreEntry} objects from an XML diff fragment.
   * Two cases are handled:
   * <ol>
   *   <li>The fragment contains one or more complete {@code <locator locatorId="...">} blocks —
   *       the locatorId is read directly from the attribute.</li>
   *   <li>The fragment contains only child value elements (e.g. {@code <xpath>test</xpath>})
   *       without their enclosing {@code <locator>} — the locatorId is resolved by searching
   *       backwards in the full file text for the nearest opening {@code <locator} tag.</li>
   * </ol>
   */
  private static Set<LocatorStoreEntry> extractEntriesFromFragment(final String fragment,
                                                                   final String fullText,
                                                                   final int fragmentStartOffset,
                                                                   final String locatorFileName) {
    if (fragment == null || fragment.isBlank()) {
      return Set.of();
    }
    Set<LocatorStoreEntry> entries = new HashSet<>();
    try {
      String sanitizedFragment = fragment.replaceAll("(?i)<\\?xml.*?\\?>", "");
      String wrapped = "<_root>" + sanitizedFragment + "</_root>";
      DocumentBuilder builder = FACTORY.newDocumentBuilder();
      Document doc = builder.parse(new InputSource(new StringReader(wrapped)));
      doc.getDocumentElement().normalize();

      NodeList locatorNodes = DocumentUtil.findNodeListByXpathExpression(doc, "//*[@locatorId]");

      if (locatorNodes.getLength() > 0) {
        for (int i = 0; i < locatorNodes.getLength(); i++) {
          Element locatorEl = (Element) locatorNodes.item(i);
          String rawLocatorId = locatorEl.getAttribute("locatorId");
          String fullLocatorId = locatorFileName + "." + rawLocatorId;
          collectChildEntries(locatorEl, fullLocatorId, locatorFileName, entries);
        }
      } else {
        String rawLocatorId = findEnclosingLocatorId(fullText, fragmentStartOffset);
        if (rawLocatorId != null) {
          String fullLocatorId = locatorFileName + "." + rawLocatorId;
          NodeList children = doc.getDocumentElement().getChildNodes();
          for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE) {
              addEntryIfNonBlank(child.getTextContent().trim(), child.getNodeName(),
                                 fullLocatorId, locatorFileName, entries);
            }
          }
        }
      }
    } catch (Exception e) {
      LOG.warn("Failed to parse locator file fragment", e);
    }
    return entries;
  }

  private static void collectChildEntries(final Element locatorEl,
                                          final String fullLocatorId,
                                          final String locatorFileName,
                                          final Set<LocatorStoreEntry> out) {
    NodeList children = locatorEl.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node child = children.item(i);
      if (child.getNodeType() == Node.ELEMENT_NODE) {
        addEntryIfNonBlank(child.getTextContent().trim(), child.getNodeName(),
                           fullLocatorId, locatorFileName, out);
      }
    }
  }

  private static void addEntryIfNonBlank(final String value, final String type,
                                         final String fullLocatorId, final String locatorFileName,
                                         final Set<LocatorStoreEntry> out) {
    if (!value.isBlank()) {
      LocatorStoreEntry entry = new LocatorStoreEntry(value, type);
      entry.locatorId = fullLocatorId;
      entry.locatorFileName = locatorFileName;
      out.add(entry);
    }
  }

  /**
   * Searches backwards from {@code fragmentStartOffset} in {@code fullText} for the raw
   * {@code locatorId} attribute value of the nearest enclosing {@code <locator>} element.
   * Returns {@code null} if not found.
   */
  private static @Nullable String findEnclosingLocatorId(final String fullText,
                                                         final int fragmentStartOffset) {
    if (fragmentStartOffset <= 0) {
      return null;
    }
    String textBefore = fullText.substring(0, fragmentStartOffset);
    int tagStart = textBefore.lastIndexOf(LOCATOR_ID_OPENING_TAG);
    if (tagStart == -1) {
      return null;
    }
    String fromTag = textBefore.substring(tagStart);
    int attrStart = fromTag.indexOf(LOCATOR_ID_ATTR);
    if (attrStart == -1) {
      return null;
    }
    int valueStart = attrStart + LOCATOR_ID_ATTR.length();
    int valueEnd = fromTag.indexOf('"', valueStart);
    if (valueEnd == -1) {
      return null;
    }
    return fromTag.substring(valueStart, valueEnd);
  }
}
