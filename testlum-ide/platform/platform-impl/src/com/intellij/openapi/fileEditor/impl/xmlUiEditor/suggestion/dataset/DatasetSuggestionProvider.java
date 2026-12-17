// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.dataset;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variation.DataFileAbstractSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variation.DataFilesCollector;
import com.intellij.openapi.project.Project;

import java.nio.file.Path;
import java.util.function.Predicate;

@Service(Service.Level.PROJECT)
public final class DatasetSuggestionProvider extends DataFileAbstractSuggestionProvider {

  public DatasetSuggestionProvider(Project project) {
    super(project);
  }

  @Override
  public Predicate<Path> getFilesFilter() {
    return DataFilesCollector::isDatasetCompatibleFile;
  }

}
