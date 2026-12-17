// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.testingEndpoints;

import com.intellij.ide.actions.testingEndpoints.functions.AbstractFunctionPanelCreator;
import com.intellij.ide.actions.testingEndpoints.functions.impl.RemoveTrialFunctionPanelCreator;
import com.intellij.ide.actions.testingEndpoints.functions.impl.UpdateTrialFunctionPanelCreator;

import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public final class TestingEndpointsFunctionsHolder {

  private final Map<TestingFunction, Supplier<AbstractFunctionPanelCreator>> functionCreators = Map.of(
    TestingFunction.REMOVE_TRIAL, RemoveTrialFunctionPanelCreator::new,
    TestingFunction.UPDATE_TRIAL, UpdateTrialFunctionPanelCreator::new
  );

  public Optional<AbstractFunctionPanelCreator> getFunctionPanelCreator(TestingFunction testingFunction) {
    Supplier<AbstractFunctionPanelCreator> supplier = functionCreators.get(testingFunction);
    if (supplier == null) {
      return Optional.empty();
    }
    return Optional.of(supplier.get());
  }

  enum TestingFunction {
    REMOVE_TRIAL("Remove Trial"),
    UPDATE_TRIAL("Update Trial");

    private final String label;

    TestingFunction(String label) {
      this.label = label;
    }

    String getLabel() {
      return label;
    }
  }

}
