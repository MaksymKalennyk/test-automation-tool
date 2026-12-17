// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.updateSettings.impl.core;


import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.util.io.HttpRequests;

import java.nio.file.Files;
import java.nio.file.Path;

public final class HttpUpdateDownloader implements UpdateDownloader {
  @Override
  public Path downloadArtifact(String url, String suffix, ProgressIndicator indicator) throws Exception {
    Path tmp = Files.createTempFile("testlum-update-", suffix);
    indicator.setText("Downloading " + suffix + "…");
    HttpRequests.request(url).connect(req -> { req.saveToFile(tmp.toFile(), indicator); return null; });
    return tmp;
  }
}
