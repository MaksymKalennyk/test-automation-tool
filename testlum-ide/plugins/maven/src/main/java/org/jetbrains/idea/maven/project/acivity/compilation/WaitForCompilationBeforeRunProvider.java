// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.idea.maven.project.acivity.compilation;

import com.intellij.execution.BeforeRunTaskProvider;
import com.intellij.execution.configurations.RunConfiguration;
import com.intellij.execution.runners.ExecutionEnvironment;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Key;
import org.jetbrains.idea.maven.project.acivity.TestlumEngineInitializationActivity;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

public final class WaitForCompilationBeforeRunProvider extends BeforeRunTaskProvider<WaitForCompilationBeforeRunTask> {


  @Override
  public Key<WaitForCompilationBeforeRunTask> getId() {
    return WaitForCompilationBeforeRunTask.ID;
  }

  @Override
  public String getName() {
    return "Wait for Testlum Engine compilation";
  }

  @Override
  public WaitForCompilationBeforeRunTask createTask(RunConfiguration configuration) {
    if (TestlumEngineInitializationActivity.RUN_CONFIG_NAME.equals(configuration.getName())) {
      return new WaitForCompilationBeforeRunTask();
    }
    return null;
  }

  @Override
  public boolean canExecuteTask(RunConfiguration configuration, WaitForCompilationBeforeRunTask task) {
    return true;
  }

  @Override
  public boolean executeTask(final DataContext context,
                             final RunConfiguration configuration,
                             final ExecutionEnvironment env,
                             final WaitForCompilationBeforeRunTask task) {
    Project project = configuration.getProject();
    CompletableFuture<Boolean> future = EngineCompilationState.getInstance(project).getFuture();

    if (future == null || future.isDone()) {
      // Compilation hasn't started or has already completed
      return future == null || resultOf(future);
    }

    AtomicBoolean success = new AtomicBoolean(false);
    ProgressManager.getInstance().run(
      new Task.Modal(project, "Compiling Testlum Engine…", false) {
        @Override
        public void run(ProgressIndicator indicator) {
          indicator.setIndeterminate(true);
          indicator.setText("Waiting for Testlum Engine to finish compiling…");
          try {
            // Gets blocked until the compilation finished
            success.set(future.get());
          } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            success.set(false);
          } catch (Exception e) {
            success.set(false);
          }
        }
      });

    return success.get();
  }

  private static boolean resultOf(final CompletableFuture<Boolean> future) {
    try {
      return future.get();
    } catch (Exception e) {
      return false;
    }
  }
}