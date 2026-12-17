// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.scenario.get.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ScenariosResponse {

  private List<ScenarioResponse> scenarios;
  private List<DeletedScenarioResponse> deletedScenarios;

  public ScenariosResponse() {
  }

  public ScenariosResponse(List<ScenarioResponse> scenarios, List<DeletedScenarioResponse> deletedScenarios) {
    this.scenarios = scenarios;
    this.deletedScenarios = deletedScenarios;
  }

  public List<ScenarioResponse> getScenarios() {
    return scenarios;
  }

  public void setScenarios(List<ScenarioResponse> scenarios) {
    this.scenarios = scenarios;
  }

  public List<DeletedScenarioResponse> getDeletedScenarios() {
    return deletedScenarios;
  }

  public void setDeletedScenarios(List<DeletedScenarioResponse> deletedScenarios) {
    this.deletedScenarios = deletedScenarios;
  }
}
