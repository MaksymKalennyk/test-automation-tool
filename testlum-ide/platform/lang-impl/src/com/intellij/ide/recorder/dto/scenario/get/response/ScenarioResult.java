// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.scenario.get.response;

import com.intellij.ide.recorder.dto.scenario.send.request.ScenarioRequest;

import java.util.List;

public record ScenarioResult(
  List<ScenarioRequest> validScenarios,
  List<DeletedScenarioResponse> deletedScenarios
) {
}
