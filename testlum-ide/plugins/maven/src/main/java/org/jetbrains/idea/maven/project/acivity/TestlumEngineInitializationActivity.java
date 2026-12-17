// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.idea.maven.project.acivity;

import com.intellij.execution.RunManager;
import com.intellij.execution.RunnerAndConfigurationSettings;
import com.intellij.execution.ShortenCommandLine;
import com.intellij.execution.RunManagerEx;
import com.intellij.execution.BeforeRunTask;
import com.intellij.execution.application.ApplicationConfiguration;
import com.intellij.execution.application.ApplicationConfigurationType;
import com.intellij.execution.configurations.ConfigurationFactory;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.messages.MessageBusConnection;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.idea.maven.project.MavenImportListener;
import org.jetbrains.idea.maven.project.MavenProject;
import org.jetbrains.idea.maven.project.MavenProjectsManager;
import org.jetbrains.idea.maven.project.acivity.compilation.EngineCompilationService;
import org.jetbrains.idea.maven.project.acivity.compilation.WaitForCompilationBeforeRunTask;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class TestlumEngineInitializationActivity implements ProjectActivity {

  public static final String RUN_CONFIG_NAME = "Run Testlum";
  private static final String MAIN_CLASS = "com.knubisoft.testlum.starter.TESTLUMStarter";
  private static final String MODULE_NAME = "engine";

  @Override
  public Object execute(@NotNull Project project, @NotNull Continuation<? super @NotNull Unit> $completion) {
    DumbService.getInstance(project).runWhenSmart(() -> {
      ApplicationManager.getApplication().invokeLater(() -> {
        if (project.isDisposed()) {
          return;
        }

        RunManager runManager = RunManager.getInstance(project);
        Module module = ModuleManager.getInstance(project).findModuleByName(MODULE_NAME);
        boolean configExists = runManager.findConfigurationByName(RUN_CONFIG_NAME) != null;
        if (configExists && module != null) {
          return;
        }

        if (module != null) {
          ensureRunConfiguration(project, module);
          return;
        }

        File pomFile = new File(project.getBasePath(), "testlum-engine/pom.xml");
        VirtualFile virtualPom = LocalFileSystem.getInstance().refreshAndFindFileByIoFile(pomFile);
        if (virtualPom == null) {
          return;
        }

        MavenProjectsManager mavenManager = MavenProjectsManager.getInstance(project);
        subscribeToImportFinished(project);
        boolean alreadyManaged = mavenManager.isManagedFile(virtualPom);
        if (!alreadyManaged) {
          mavenManager.addManagedFilesOrUnignore(Collections.singletonList(virtualPom));
        }
      }, ModalityState.nonModal());
    });
    return Unit.INSTANCE;
  }

  private static void subscribeToImportFinished(@NotNull Project project) {
    Disposable listenerDisposer = Disposer.newDisposable("TestlumEngineMavenImportListener");
    Disposer.register(project, listenerDisposer);
    MessageBusConnection connection = project.getMessageBus().connect(listenerDisposer);
    connection.subscribe(MavenImportListener.TOPIC, new MavenImportListener() {
      @Override
      public void importFinished(@NotNull Collection<MavenProject> importedProjects, @NotNull List<Module> newModules) {
        ApplicationManager.getApplication().invokeLater(() -> {
          if (project.isDisposed()) {
            return;
          }
          Module engineModule = findEngineModule(newModules);
          if (engineModule == null) {
            engineModule = ModuleManager.getInstance(project).findModuleByName(MODULE_NAME);
          }
          if (engineModule == null) {
            return;
          }
          if (!Disposer.isDisposed(listenerDisposer)) {
            Disposer.dispose(listenerDisposer);
          }
          ensureRunConfiguration(project, engineModule);
          compileCoreProject(engineModule, project);
        }, ModalityState.any());
      }
    });
  }

  private static void compileCoreProject(final Module engineModule, final Project project) {
    EngineCompilationService.getInstance(project).compileEngineInBackground(project, engineModule);
  }

  private static Module findEngineModule(@NotNull List<Module> modules) {
    for (Module module : modules) {
      if (MODULE_NAME.equals(module.getName())) {
        return module;
      }
    }
    return null;
  }

  private static void ensureRunConfiguration(@NotNull Project project, @NotNull Module module) {
    RunManager runManager = RunManager.getInstance(project);

    RunnerAndConfigurationSettings existing = runManager.findConfigurationByName(RUN_CONFIG_NAME);
    if (existing != null) {
      updateExistingRunConfiguration(existing, project, module);
      return;
    }

    RunnerAndConfigurationSettings settings = createNewRunConfiguration(runManager, project, module);
    runManager.addConfiguration(settings);
    runManager.setSelectedConfiguration(settings);
  }

  private static void updateExistingRunConfiguration(@NotNull RunnerAndConfigurationSettings existing,
                                                     @NotNull Project project,
                                                     @NotNull Module module) {
    if (existing.getConfiguration() instanceof ApplicationConfiguration config) {
      if (!MAIN_CLASS.equals(config.getMainClassName())) {
        config.setMainClassName(MAIN_CLASS);
      }
      if (config.getConfigurationModule().getModule() == null) {
        config.setModule(module);
      }
    }
  }

  private static RunnerAndConfigurationSettings createNewRunConfiguration(@NotNull RunManager runManager,
                                                                          @NotNull Project project,
                                                                          @NotNull Module module) {
    ConfigurationFactory factory = ApplicationConfigurationType.getInstance().getConfigurationFactories()[0];
    RunnerAndConfigurationSettings settings = runManager.createConfiguration(RUN_CONFIG_NAME, factory);
    ApplicationConfiguration config = (ApplicationConfiguration) settings.getConfiguration();

    config.setMainClassName(MAIN_CLASS);
    config.setModule(module);
    config.setWorkingDirectory(engineWorkingDir(project));
    config.setProgramParameters(defaultProgramParameters(project));
    config.setShortenCommandLine(ShortenCommandLine.MANIFEST);

    addWaitBeforeRunTask(project, config);
    return settings;
  }

  private static void addWaitBeforeRunTask(@NotNull Project project, ApplicationConfiguration config) {
    RunManagerEx runManagerEx = RunManagerEx.getInstanceEx(project);
    List<BeforeRunTask> tasks = new ArrayList<>(runManagerEx.getBeforeRunTasks(config));
    tasks.add(new WaitForCompilationBeforeRunTask());
    runManagerEx.setBeforeRunTasks(config, tasks);
  }

  private static String engineWorkingDir(@NotNull Project project) {
    return new File(project.getBasePath(), "testlum-engine").getAbsolutePath();
  }

  private static String defaultProgramParameters(@NotNull Project project) {
    return "\"-c=global-config.xml\" " +
           "\"-p=" + project.getBasePath() + File.separator + "resources\"";
  }
}