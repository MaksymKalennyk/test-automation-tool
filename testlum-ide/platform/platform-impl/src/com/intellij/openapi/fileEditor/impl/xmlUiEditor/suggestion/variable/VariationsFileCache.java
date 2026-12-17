// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variable;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.Alarm;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants.CSV_FILE_NAME_EXTENSION;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants.DATA_FOLDER_NAME;

/**
 * A project-level service responsible for maintaining a cache of variations parsed from CSV files.
 * This cache is used to manage and provide suggestion items associated with specific files.
 */
@Service(Service.Level.PROJECT)
public final class VariationsFileCache {

  private static final int DEDUPLICATION_DELAY = 2000;
  private Map<String, List<SuggestionItem>> variations = new ConcurrentHashMap<>();
  private Map<String, Alarm> deduplicationAlarms = new ConcurrentHashMap<>();
  private Map<String, Set<VariationsUpdatedSubscriber>> subscribers = new ConcurrentHashMap<>();

  public static VariationsFileCache getInstance() {
    return ActiveProjectHolder.getActiveProject().getService(VariationsFileCache.class);
  }

  public void scheduleVariationsUpdate(final String fileName, final VariationsUpdatedSubscriber subscriber) {
    subscribers.computeIfAbsent(fileName, k -> ConcurrentHashMap.newKeySet()).add(subscriber);
    Alarm deduplicationAlarm = deduplicationAlarms.computeIfAbsent(
      fileName, k -> new Alarm(Alarm.ThreadToUse.POOLED_THREAD, ActiveProjectHolder.getActiveProject()));
    if (deduplicationAlarm.isDisposed()) {
      return;
    }
    deduplicationAlarm.cancelAllRequests();
    deduplicationAlarm.addRequest(() -> collectVariations(fileName), DEDUPLICATION_DELAY);
  }

  public void collectVariations(final String fileName) {
    String projectBasePath = ActiveProjectHolder.getActiveProject().getBasePath();
    Path dataFolder = FileUtils.findDirectory(Path.of(Objects.requireNonNull(projectBasePath)), DATA_FOLDER_NAME);
    try (Stream<Path> walk = Files.walk(dataFolder)) {
      List<SuggestionItem> fileVariations = walk.filter(Files::isRegularFile)
        .filter(file -> file.getFileName().toString().endsWith(CSV_FILE_NAME_EXTENSION))
        .filter(file -> file.getFileName().toString().startsWith(fileName))
        .sorted(Comparator.comparing(Path::toString))
        .map(this::parseVariationsFile)
        .filter(vars -> !vars.isEmpty())
        .flatMap(Collection::stream)
        .toList();
      List<SuggestionItem> previous = variations.put(fileName, fileVariations);
      if (Objects.equals(previous, fileVariations)) {
        return;
      }
      Set<VariationsUpdatedSubscriber> targetSubs = subscribers.getOrDefault(fileName, Set.of());
      ApplicationManager.getApplication().invokeLater(
          () -> targetSubs.forEach(subscriber -> subscriber.variationsUpdated(fileName)));
    }
    catch (IOException ex) {
      System.err.println("Error while traversing directory " + dataFolder.getFileName().toString());
      ex.printStackTrace();
    }
  }

  public List<SuggestionItem> parseVariationsFile(final Path file) {
    String headerLine = readHeaderLine(file);
    if (headerLine == null || headerLine.isBlank()) {
      return List.of();
    }
    List<SuggestionItem> variationKeys = new ArrayList<>();
    String[] csvKeys = headerLine.split(",");
    Arrays.stream(csvKeys)
      .forEach(k -> variationKeys.add(new SuggestionItem(file.getFileName().toString(), k)));
    return variationKeys;
  }

  private static String readHeaderLine(final Path file) {
    VirtualFile virtualFile = LocalFileSystem.getInstance().findFileByNioFile(file);
    if (virtualFile != null) {
      Document document = ReadAction.compute(() -> FileDocumentManager.getInstance().getCachedDocument(virtualFile));
      if (document != null) {
        return firstLineOf(document);
      }
    }
    return firstLineFromDisk(file);
  }

  private static String firstLineOf(final Document document) {
    if (document.getLineCount() == 0) {
      return null;
    }
    return document.getText(new TextRange(0, document.getLineEndOffset(0)));
  }

  private static String firstLineFromDisk(final Path file) {
    try (Scanner scanner = new Scanner(file.toFile(), StandardCharsets.UTF_8)) {
      return scanner.hasNextLine() ? scanner.nextLine() : null;
    } catch (IOException ex) {
      System.err.println("Failed to read file: " + file.getFileName());
      ex.printStackTrace();
      return null;
    }
  }

  public List<SuggestionItem> getVariations(final String fileName) {
    return variations.getOrDefault(fileName, List.of());
  }

  public void unsubscribe(final VariationsUpdatedSubscriber subscriber) {
    subscribers.values().forEach(set -> set.remove(subscriber));
    subscribers.values().removeIf(Set::isEmpty);
  }

  public interface VariationsUpdatedSubscriber {

    void variationsUpdated(String fileName);

  }
}
