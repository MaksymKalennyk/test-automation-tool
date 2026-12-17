// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.file.finder;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.util.containers.ContainerUtil;
import org.apache.commons.lang3.StringUtils;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class ScenarioPathQueryableFilesFinder extends ScenarioFileFinder {

  private final static List<String> APPLICABLE_EXTENSIONS = List.of(
    ".xml", ".html", ".json", ".yaml", ".yml", ".jsonl", ".bson"
  );

  @Override
  public boolean isFileApplicable(final Path path) {
    return isFilePathQueryable(path);
  }

  public static boolean isFilePathQueryable(Path path) {
    if (Objects.isNull(path) || Objects.isNull(path.getFileName())
        || StringUtils.isEmpty(path.getFileName().toString())) {
      return false;
    }
    String fileName = path.getFileName().toString();
    boolean hasValidExtension = ContainerUtil.exists(APPLICABLE_EXTENSIONS, fileName::endsWith);
    return hasValidExtension && !path.toString().endsWith(FileUtils.SCENARIO_FILE_NAME);
  }
}
