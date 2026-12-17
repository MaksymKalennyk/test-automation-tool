// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.updateSettings.impl.core;

import com.intellij.openapi.progress.ProgressIndicator;
import org.jetbrains.annotations.NotNull;
import java.nio.file.Path;

public interface UpdateDownloader {
  @NotNull Path downloadArtifact(@NotNull String url,
                                 @NotNull String fileSuffix,
                                 @NotNull ProgressIndicator indicator) throws Exception;
}
