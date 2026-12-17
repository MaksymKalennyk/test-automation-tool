package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import com.intellij.util.concurrency.AppExecutorUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service(Service.Level.PROJECT)
@State(name = "LocatorStore", storages = @Storage("locatorStore.xml"))
public final class LocatorStore implements PersistentStateComponent<LocatorStoreState> {

  private static final long SAVE_DEBOUNCE_MS = 500;

  private final Project project;
  private LocatorStoreState state = new LocatorStoreState();
  private @Nullable ScheduledFuture<?> pendingSave;

  public LocatorStore(@NotNull Project project) {
    this.project = project;
  }

  public static LocatorStore getInstance(final @NotNull Project project) {
    return project.getService(LocatorStore.class);
  }

  @Override
  public synchronized @NotNull LocatorStoreState getState() {
    return state;
  }

  @Override
  public synchronized void loadState(final @NotNull LocatorStoreState state) {
    this.state = state;
  }

  /**
   * Called once after the state is loaded (even when no state was persisted). We schedule a save
   * here so the {@code locatorStore.xml} file is created right after project creation instead of
   * only appearing after the first locator is pushed into the state. This relies on
   * {@link LocatorStoreState#entries} being annotated with {@code @Property(alwaysWrite = true)} so
   * that an empty state still serializes to a non-empty element and the file is actually written.
   */
  @Override
  public void initializeComponent() {
    scheduleSave();
  }

  /**
   * Adds a new entry or, if an entry with the same (value, locatorType) already exists,
   * merges the incoming {@code scenarioUsageCounts} into the existing one.
   */
  public synchronized void addOrUpdateLocator(final @NotNull LocatorStoreEntry entry) {
    Optional<LocatorStoreEntry> existing = findEntry(entry.value, entry.locatorType);
    if (existing.isPresent()) {
      LocatorStoreEntry current = existing.get();
      entry.scenarioUsageCounts.forEach((scenario, count) ->
        current.scenarioUsageCounts.merge(scenario, count, Integer::sum));
    } else {
      state.entries.add(entry);
    }
    scheduleSave();
  }

  /** Removes the entry identified by (value, locatorType). No-op if not found. */
  public synchronized void removeLocator(final @Nullable String value, final @Nullable String locatorType) {
    state.entries.removeIf(e -> Objects.equals(e.value, value) && Objects.equals(e.locatorType, locatorType));
    scheduleSave();
  }

  /**
   * Increments the usage count of the entry identified by (value, locatorType) for
   * the given scenario path. No-op if the entry does not exist.
   */
  public synchronized void incrementScenarioUsage(final @Nullable String value,
                                                   final @Nullable String locatorType,
                                                   final @NotNull String scenarioPath) {
    incrementScenarioUsageBy(value, locatorType, scenarioPath, 1);
  }

  public synchronized void incrementScenarioUsageBy(final @Nullable String value,
                                                     final @Nullable String locatorType,
                                                     final @NotNull String scenarioPath,
                                                     final int count) {
    findEntry(value, locatorType).ifPresent(e ->
      e.scenarioUsageCounts.merge(scenarioPath, count, Integer::sum));
    scheduleSave();
  }

  /**
   * Decrements the usage count for the given scenario. Removes the scenario key when
   * the count reaches zero, and removes the entire entry when no scenarios remain.
   */
  public synchronized void decrementScenarioUsage(final @Nullable String value,
                                                   final @Nullable String locatorType,
                                                   final @NotNull String scenarioPath) {
    decrementScenarioUsageBy(value, locatorType, scenarioPath, 1);
  }

  public synchronized void decrementScenarioUsageBy(final @Nullable String value,
                                                     final @Nullable String locatorType,
                                                     final @NotNull String scenarioPath,
                                                     final int count) {
    findEntry(value, locatorType).ifPresent(e -> {
      e.scenarioUsageCounts.computeIfPresent(scenarioPath, (k, v) -> v <= count ? null : v - count);
      if (e.scenarioUsageCounts.isEmpty()) {
        state.entries.remove(e);
      }
    });
    scheduleSave();
  }

  /**
   * Removes {@code scenarioPath} from every entry's usage map and then removes
   * entries that have no remaining usages. Use when a scenario file is deleted.
   */
  public synchronized void removeAllUsagesForScenario(final @NotNull String scenarioPath) {
    state.entries.forEach(e -> e.scenarioUsageCounts.remove(scenarioPath));
    state.entries.removeIf(e -> e.scenarioUsageCounts.isEmpty());
    scheduleSave();
  }

  /**
   * Removes every entry declared by the given locator definition file, matched by
   * {@link LocatorStoreEntry#locatorFileName}. Use when a locator file (under
   * {@code locators/pages} or {@code locators/component}) is deleted: its resolved
   * locators no longer have a source, so they must drop out of the store regardless
   * of which scenarios still reference them. Inline locators ({@code locatorFileName == null})
   * are never matched.
   */
  public synchronized void removeAllForLocatorFile(final @NotNull String fileName) {
    state.entries.removeIf(e -> Objects.equals(e.locatorFileName, fileName));
    scheduleSave();
  }

  /** Finds the first entry whose {@code locatorId} matches. */
  public synchronized Optional<LocatorStoreEntry> findByLocatorId(final @Nullable String locatorId) {
    return state.entries.stream()
      .filter(e -> Objects.equals(e.locatorId, locatorId))
      .findFirst();
  }

  /**
   * Returns all entries whose {@code locatorId} matches.
   * A single locatorId maps to multiple entries (one per locator type — xpath, id, cssSelector, etc.),
   * so callers that need to act on every resolved value must use this rather than {@link #findByLocatorId}.
   */
  public synchronized List<LocatorStoreEntry> findAllByLocatorId(final @Nullable String locatorId) {
    return state.entries.stream()
      .filter(e -> Objects.equals(e.locatorId, locatorId))
      .collect(Collectors.toList());
  }

  /** Finds the entry identified by (value, locatorType). */
  public synchronized Optional<LocatorStoreEntry> findByValueAndType(final @Nullable String value,
                                                                      final @Nullable String locatorType) {
    return findEntry(value, locatorType);
  }

  /** Returns an unmodifiable snapshot of all entries. */
  public synchronized List<LocatorStoreEntry> getAllEntries() {
    return List.copyOf(state.entries);
  }

  private Optional<LocatorStoreEntry> findEntry(final @Nullable String value, final @Nullable String locatorType) {
    return state.entries.stream()
      .filter(e -> Objects.equals(e.value, value) && Objects.equals(e.locatorType, locatorType))
      .findFirst();
  }

  private synchronized void scheduleSave() {
    if (pendingSave != null) {
      pendingSave.cancel(false);
    }
    pendingSave = AppExecutorUtil.getAppScheduledExecutorService().schedule(() -> {
      if (!project.isDisposed()) {
        project.save();
      }
    }, SAVE_DEBOUNCE_MS, TimeUnit.MILLISECONDS);
  }
}
