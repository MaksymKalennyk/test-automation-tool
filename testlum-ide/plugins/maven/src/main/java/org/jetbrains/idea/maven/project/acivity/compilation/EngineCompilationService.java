// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.idea.maven.project.acivity.compilation;

import com.intellij.compiler.CompilerConfiguration;
import com.intellij.compiler.CompilerConfigurationImpl;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.compiler.CompileStatusNotification;
import com.intellij.openapi.compiler.CompilerManager;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import org.jetbrains.jps.model.java.compiler.ProcessorConfigProfile;

import java.util.concurrent.CompletableFuture;

@Service(Service.Level.PROJECT)
public final class EngineCompilationService {

  public static EngineCompilationService getInstance(Project project) {
    return project.getService(EngineCompilationService.class);
  }

  public void compileEngineInBackground(Project project, Module module) {
    DumbService.getInstance(project).smartInvokeLater(() -> {
      if (project.isDisposed()) {
        return;
      }

      CompletableFuture<Boolean> compilationFuture = EngineCompilationState.getInstance(project).beginCompilation();
      CompilerManager compilerManager = CompilerManager.getInstance(project);

      CompileStatusNotification callback = (aborted, errors, warnings, ctx) -> {
        boolean success = !aborted && errors == 0;
        System.err.println("Compile done: aborted=" + aborted + " errors=" + errors + ". Success=" + success);
        compilationFuture.complete(success);
      };

      enableAnnotationProcessing(project);
      compilerManager.make(
        compilerManager.createModulesCompileScope(new Module[]{module}, true, true),
        callback
      );
    });
  }

  private void enableAnnotationProcessing(Project project) {
    CompilerConfiguration compilerConfiguration = CompilerConfiguration.getInstance(project);
    if (compilerConfiguration instanceof CompilerConfigurationImpl impl) {
      ProcessorConfigProfile profile = impl.getDefaultProcessorProfile();
      if (!profile.isEnabled()) {
        ApplicationManager.getApplication().runWriteAction(() -> {
          profile.setEnabled(true);
          profile.setObtainProcessorsFromClasspath(true);
        });
      }
    }
  }

}
