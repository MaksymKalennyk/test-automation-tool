// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.scenario.send.request;

public class SendScenarioPayload {

    private ScenarioRequest scenarioRequest;

    public SendScenarioPayload() {
    }

    public SendScenarioPayload(ScenarioRequest scenarioRequest) {
        this.scenarioRequest = scenarioRequest;
    }

  public ScenarioRequest getScenarioRequest() {
    return scenarioRequest;
  }

  public void setScenarioRequest(ScenarioRequest scenarioRequest) {
    this.scenarioRequest = scenarioRequest;
  }
}
