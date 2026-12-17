// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.state;

import com.intellij.openapi.components.*;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;


@Service(Service.Level.PROJECT)
@State(name = "CsvColumnsState", storages = {
  @Storage("csv-columns.xml")
})
public final class CsvColumnsStateService implements PersistentStateComponent<CsvColumnsStateService.State> {

  private State state = new State();

  @Override
  public State getState() {
    return state;
  }

  @Override
  public void loadState(@NotNull final State state) {
    this.state = state;
  }

  public void putColumnWidth(final String fileName, final String keyBasedOnColumnName, final int width) {
    this.state.fileToCsvColumnsRelation.computeIfAbsent(fileName, key -> new LinkedHashMap<>()).put(keyBasedOnColumnName, width);
  }

  public void removeColumnWidth(final String fileName, final String keyBasedOnColumnName) {
    Map<String, Integer> map = this.state.fileToCsvColumnsRelation.get(fileName);
    if (map == null) {
      return;
    }
    map.remove(keyBasedOnColumnName);
  }

  public void renameFileWithColumnEntries(final String oldFileName, final String newFileName) {
    Map<String, Integer> oldFileColumnEntries = this.state.fileToCsvColumnsRelation.get(oldFileName);
    if (oldFileColumnEntries == null) {
      return;
    }
    this.state.fileToCsvColumnsRelation.remove(oldFileName);
    this.state.fileToCsvColumnsRelation.put(newFileName, oldFileColumnEntries);
  }

  public void removeFileWithColumnEntries(final String oldFileName) {
    this.state.fileToCsvColumnsRelation.remove(oldFileName);
  }

  public Map<String, Integer> getColumnWidthEntries(final String fileName) {
    return this.state.fileToCsvColumnsRelation.get(fileName);
  }

  public void migrateColumnWidthOnRename(final String oldColumnName, final String newColumnName, final String fileName) {
    Map<String, Integer> stateEntriesForFile = this.state.fileToCsvColumnsRelation.get(fileName);
    if (stateEntriesForFile == null) {
      return;
    }
    Integer oldColumnWidth = stateEntriesForFile.get(oldColumnName);
    stateEntriesForFile.remove(oldColumnName);
    if (oldColumnWidth != null) {
      stateEntriesForFile.put(newColumnName, oldColumnWidth);
    }
  }


  /**
   * Each file name is a key to the map of column name <-> width entries
   * <p>
   * <pre>
   * {@code
   *    <component name="CsvColumnsState">
   *     <option name="fileToCsvColumnsRelation">
   *     <map>
   *         <entry key="test.csv">
   *           <value>
   *             <map>
   *               <entry key="test1" value="337" />
   *               <entry key="test2" value="282" />
   *             </map>
   *           </value>
   *         </entry>
   *         <entry key="test1.csv">
   *           <value>
   *             <map>
   *               <entry key="test1" value="183" />
   *               <entry key="test2" value="173" />
   *             </map>
   *           </value>
   *         </entry>
   *       </map>
   *     </option>
   *   </component>
   * </project>
   * </pre>
   * }
   */
  public static class State {
    public Map<String, Map<String, Integer>> fileToCsvColumnsRelation = new LinkedHashMap<>();
  }
}
