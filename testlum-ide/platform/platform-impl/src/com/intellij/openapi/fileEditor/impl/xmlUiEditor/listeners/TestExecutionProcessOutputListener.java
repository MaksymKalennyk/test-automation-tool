// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners;

import com.intellij.execution.ExecutionListener;
import com.intellij.execution.ExecutionManager;
import com.intellij.execution.process.ProcessAdapter;
import com.intellij.execution.process.ProcessEvent;
import com.intellij.execution.process.ProcessHandler;
import com.intellij.execution.runners.ExecutionEnvironment;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.treeNodeSuccessExecution.StepState;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.treeNodeSuccessExecution.XmlTreeNodeSuccessStateHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Key;
import com.intellij.util.messages.MessageBusConnection;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestExecutionProcessOutputListener {

  private static final List<String> TARGET_PROCESS_NAMES = List.of("Run", "Debug");

  public static void register(Project project, Disposable parentDisposable) {
    MessageBusConnection connection = project.getMessageBus().connect(parentDisposable);
    connection.subscribe(ExecutionManager.EXECUTION_TOPIC, new ProcessExecutionListener());
  }

  //todo handle coloring for scenarios with Include command
  private static class ProcessExecutionListener implements ExecutionListener {
    private static final Pattern PARENT_STEP_PATTERN  = Pattern.compile("-+ Scenario step #(\\d+).+-+");
    private static final Pattern CHILD_COMMAND_PATTERN = Pattern.compile("-+ (?:\\w+ )?[Cc]ommand #(\\d+).+-+");
    private static final Pattern CURRENT_STEP_PATTERN = Pattern.compile("-+ .+#(\\d+).+-+");
    private static final Pattern FAILED_STEP_PATTERN = Pattern.compile("-+ +EXCEPTION +-+");
    private static final Pattern SKIPPED_STEP_PATTERN = Pattern.compile("Command was skipped because of the condition");
    private static final Pattern SCENARIO_PATH_PATTERN = Pattern.compile(".*=+ Execute for scenario (?<path>([a-zA-Z]:[\\\\/])?(~?[\\\\/])?([^<>:\"|?*\\n\\r]+[\\\\/])*[^<>:\"|?*\\n\\r]+) =+");
    private static final Pattern TEST_RUN_FINISHED_PATTERN = Pattern.compile("Test run finished.*");
    private static final Pattern UNABLE_TO_FIND_KEY_EXCEPTION_PATTERN = Pattern.compile("Unable to find value for key <([^>]+)>\\. Available keys: (.*)");
    private static final Pattern STEP_FINISHED_PATTERN = Pattern.compile("Step execution time\\s*\\|");

    private static boolean isListenerAttachedToProcess = false;
    private Integer parentStepNumber;
    private int stepNumber;
    private String scenarioPath;
    private int exceptionForStepCount = 0;
    private boolean unableToFindKeyExceptionPending = false;
    private boolean hadUnabledToFindKeyException = false;
    private boolean stepSummaryReached = false;

    @Override
    public void processStarted(String executorId, ExecutionEnvironment env, ProcessHandler handler) {
      if (!TARGET_PROCESS_NAMES.contains(executorId) || isListenerAttachedToProcess) {
        return;
      }

      isListenerAttachedToProcess = true;
      stepNumber = 0;
      exceptionForStepCount = 0;
      unableToFindKeyExceptionPending = false;
      hadUnabledToFindKeyException = false;
      stepSummaryReached = false;
      XmlTreeNodeSuccessStateHolder.getSuccessfulStepNumbersState().clear();
      handler.addProcessListener(new ProcessAdapter() {
        @Override
        public void onTextAvailable(ProcessEvent event, Key outputType) {
          String text = event.getText();
          processScenarioPath(text);
          processStepNumber(text);
          processStepFinished(text);
          processUnabledToFindKeyException(text);
          processFailedStepNumber(text);
          processSkippedStepNumber(text);
          processTestRunFinished(text);
        }

        @Override
        public void processTerminated(ProcessEvent event) {
          isListenerAttachedToProcess = false;
        }
      });
    }

    private void processScenarioPath(String text) {
      Matcher scenarioPathMatcher = SCENARIO_PATH_PATTERN.matcher(text);
      if (scenarioPathMatcher.find()) {
        resolveFinalCommandStateInScenario();
        scenarioPath = scenarioPathMatcher.group("path").replace('\\', '/');
        XmlTreeNodeSuccessStateHolder.getSuccessfulStepNumbersState().putIfAbsent(scenarioPath, new HashMap<>());
        this.exceptionForStepCount = 0;
        this.stepSummaryReached = false;
      }
    }

    private void processSkippedStepNumber(String text) {
      Matcher skippedStepMatcher = SKIPPED_STEP_PATTERN.matcher(text);
      if (skippedStepMatcher.find()) {
        if (isStepAlreadyFailed(stepNumber)) {
          return;
        }
        getStepStateMapForCurrentScenario().put(stepNumber, StepState.SKIPPED);
      }
    }

    private void processFailedStepNumber(String text) {
      Matcher failedStepMatcher = FAILED_STEP_PATTERN.matcher(text);
      if (failedStepMatcher.find()) {
        if (stepSummaryReached) {
          return;
        }
        this.exceptionForStepCount++;
        Map<Integer, StepState> map = getStepStateMapForCurrentScenario();
        map.put(stepNumber, StepState.FAILURE);
        if (parentStepNumber != null && map.get(parentStepNumber) != StepState.FAILURE) {
          map.put(parentStepNumber, StepState.FAILURE);
        }
      }
    }

    private void processUnabledToFindKeyException(final String text) {
      Matcher keyToFoundLogMatcher = UNABLE_TO_FIND_KEY_EXCEPTION_PATTERN.matcher(text);
      if (keyToFoundLogMatcher.find() && exceptionForStepCount == 1) {
        if (stepSummaryReached) {
          return;
        }
        this.exceptionForStepCount = 0;
        this.hadUnabledToFindKeyException = true;
        StepState state = getStepStateMapForCurrentScenario().get(stepNumber);
        if (state == StepState.FAILURE) {
          getStepStateMapForCurrentScenario().put(stepNumber, StepState.SUCCESS);
          this.unableToFindKeyExceptionPending = true;
        }
      }
    }

    private void processStepNumber(String text) {
      Matcher parentStepMatcher = PARENT_STEP_PATTERN.matcher(text);
      if (parentStepMatcher.find()) {
        stepNumber = Integer.parseInt(parentStepMatcher.group(1));
        parentStepNumber = null;
        this.exceptionForStepCount = 0;
        this.stepSummaryReached = false;
        if (this.unableToFindKeyExceptionPending) {
          getStepStateMapForCurrentScenario().put(stepNumber - 1, StepState.FAILURE);
          this.unableToFindKeyExceptionPending = false;
        }
        if (isStepAlreadyFailed(stepNumber)) {
          return;
        }
        getStepStateMapForCurrentScenario().put(stepNumber, StepState.SUCCESS);
      }

      processChildStepNumber(text);
    }

    private void processStepFinished(String text) {
      if (STEP_FINISHED_PATTERN.matcher(text).find()) {
        stepSummaryReached = true;
      }
    }

    private void processChildStepNumber(String text) {
      Matcher childMatcher = CHILD_COMMAND_PATTERN.matcher(text);
      if (childMatcher.find()) {
        if (parentStepNumber == null) {
          parentStepNumber = stepNumber;
        }
        stepNumber = Integer.parseInt(childMatcher.group(1));
        this.exceptionForStepCount = 0;
        if (isStepAlreadyFailed(stepNumber)) {
          return;
        }
        getStepStateMapForCurrentScenario().put(stepNumber, StepState.SUCCESS);
      }
    }

    private void processTestRunFinished(final String text) {
      Matcher testRunFinishedMatcher = TEST_RUN_FINISHED_PATTERN.matcher(text);
      if (testRunFinishedMatcher.find()) {
        resolveFinalCommandStateInScenario();
        this.exceptionForStepCount = 0;
      }
    }

    private void resolveFinalCommandStateInScenario() {
      if (this.unableToFindKeyExceptionPending) {
        getStepStateMapForCurrentScenario().put(stepNumber + 1, StepState.FAILURE);
        this.unableToFindKeyExceptionPending = false;
        this.hadUnabledToFindKeyException = false;
        return;
      }
      boolean hadKeyException = this.hadUnabledToFindKeyException;
      this.hadUnabledToFindKeyException = false;
      if (this.exceptionForStepCount == 1 && hadKeyException) {
        if (getStepStateMapForCurrentScenario().size() == 1) {
          return;
        }
        StepState state = getStepStateMapForCurrentScenario().get(stepNumber);
        if (state == StepState.SKIPPED) {
          getStepStateMapForCurrentScenario().put(stepNumber, StepState.SKIPPED);
        } else {
          getStepStateMapForCurrentScenario().put(stepNumber, StepState.SUCCESS);
        }
      }
    }

    private Map<Integer, StepState> getStepStateMapForCurrentScenario() {
      return XmlTreeNodeSuccessStateHolder.getSuccessfulStepNumbersState().get(scenarioPath);
    }

    private boolean isStepAlreadyFailed(int stepNumber) {
      if (!getStepStateMapForCurrentScenario().containsKey(stepNumber)) {
        return false;
      }
      StepState state = getStepStateMapForCurrentScenario().get(stepNumber);
      return state == StepState.FAILURE;
    }
  }
}
