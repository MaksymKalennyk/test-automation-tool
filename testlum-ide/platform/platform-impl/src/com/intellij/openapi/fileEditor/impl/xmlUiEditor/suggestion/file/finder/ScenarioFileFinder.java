// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.file.finder;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.util.containers.ContainerUtil;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public abstract class ScenarioFileFinder {

  public List<SuggestionItem> getFilesFromScenarioDirectory(final Path scenarioDirectoryPath) {
    List<String> fileNames = new ArrayList<>();
    try (Stream<Path> pathStream = Files.walk(scenarioDirectoryPath)) {
      pathStream
        .filter(Files::isRegularFile)
        .filter(this::isFileApplicable)
        .map(scenarioDirectoryPath::relativize)
        .map(Path::toString)
        .forEach(fileNames::add);
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
    }
    return ContainerUtil.map(fileNames, f -> new SuggestionItem("file", f));
  }

  public abstract boolean isFileApplicable(Path path);
}
