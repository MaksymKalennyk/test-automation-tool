// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.file.finder;

import java.nio.file.Path;

public class ScenarioExpectedFilesFinder extends ScenarioFileFinder {

  private static final String EXPECTED_FILE_PATTERN = "expected_";

  @Override
  public boolean isFileApplicable(final Path path) {
    return path.getFileName().toString().startsWith(EXPECTED_FILE_PATTERN);
  }
}
