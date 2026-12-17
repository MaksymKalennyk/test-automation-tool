// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.idea.maven.project.acivity.compilation;

import com.intellij.execution.BeforeRunTask;
import com.intellij.openapi.util.Key;

public final class WaitForCompilationBeforeRunTask extends BeforeRunTask<WaitForCompilationBeforeRunTask> {

  public static final Key<WaitForCompilationBeforeRunTask> ID = Key.create("Testlum.WaitForCompilation");

  public WaitForCompilationBeforeRunTask() {
    super(ID);
    setEnabled(true);
  }
}