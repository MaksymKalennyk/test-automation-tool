// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.idea.maven.project.acivity.compilation;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

@Service(Service.Level.PROJECT)
public final class EngineCompilationState {

  /**
   * Represents whether compilation is done. isDone() == false
   * means that the compilation is still running or hasn't started yet
   */
  private final AtomicReference<CompletableFuture<Boolean>> compilationFuture = new AtomicReference<>();

  public static EngineCompilationState getInstance(Project project) {
    return project.getService(EngineCompilationState.class);
  }

  /**
   * Sets {@link #compilationFuture} which means that the compilation
   * has started
   */
  public CompletableFuture<Boolean> beginCompilation() {
    CompletableFuture<Boolean> future = new CompletableFuture<>();
    compilationFuture.set(future);
    return future;
  }

  public boolean isCompiling() {
    CompletableFuture<Boolean> f = compilationFuture.get();
    return f != null && !f.isDone();
  }

  public CompletableFuture<Boolean> getFuture() {
    return compilationFuture.get();
  }
}