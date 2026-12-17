// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.csv;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.GeneralMetadataConstants;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.ProjectMetadataHandler;

@Service(Service.Level.PROJECT)
public final class CsvMetadataHandler extends ProjectMetadataHandler<CsvMetadataValidator> {

  public void initTestlumMetadataFile() {
    super.initTestlumMetadataFile(GeneralMetadataConstants.METADATA_FILE_NAME,GeneralMetadataConstants.METADATA_FILE_DEFAULT_STRUCTURE, null);
  }

  @Override
  protected Class<CsvMetadataValidator> getValidatorClass() {
    return CsvMetadataValidator.class;
  }
}
