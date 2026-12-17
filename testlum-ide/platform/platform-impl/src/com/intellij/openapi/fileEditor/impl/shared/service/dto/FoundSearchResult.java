// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.service.dto;

import java.util.Objects;

public record FoundSearchResult(String searchResult, String resultLabel) {

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) return false;
    FoundSearchResult result = (FoundSearchResult)o;
    return Objects.equals(searchResult, result.searchResult) && Objects.equals(resultLabel, result.resultLabel);
  }
}