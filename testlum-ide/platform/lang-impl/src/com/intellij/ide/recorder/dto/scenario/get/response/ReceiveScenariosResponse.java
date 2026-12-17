// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.scenario.get.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReceiveScenariosResponse {

  @JsonProperty("body")
  private ScenariosResponse scenariosResponse;

  public ReceiveScenariosResponse() {
  }

  public ReceiveScenariosResponse(ScenariosResponse scenariosResponse) {
    this.scenariosResponse = scenariosResponse;
  }

  public ScenariosResponse getScenariosResponse() {
    return scenariosResponse;
  }

  public void setScenariosResponse(ScenariosResponse scenariosResponse) {
    this.scenariosResponse = scenariosResponse;
  }
}
