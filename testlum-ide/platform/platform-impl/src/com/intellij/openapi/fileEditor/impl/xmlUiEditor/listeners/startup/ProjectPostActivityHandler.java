// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup;

import com.intellij.execution.RunManagerListener;
import com.intellij.execution.RunnerAndConfigurationSettings;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.editor.EditorFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.integrations.IntegrationXmlFileHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ProgramArgumentsCollector;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.csv.CsvMetadataHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.parser.ScenariosLocatorParser;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store.LocatorStore;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.ui.capabilities.DeviceCapabilitiesMetadataHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.tags.SettingsTagHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.locator.LocatorIdsHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import com.intellij.openapi.project.ProjectManagerListener;
import com.intellij.openapi.startup.ProjectPostStartupActivity;
import com.intellij.openapi.startup.StartupManager;
import com.intellij.openapi.wm.WindowManager;
import com.intellij.util.concurrency.AppExecutorUtil;
import com.intellij.util.messages.MessageBusConnection;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowEvent;
import java.awt.event.WindowFocusListener;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Perform project post startup events. This class ensures that the currently active project's
 * program arguments is set in {@link ActiveProjectHolder}, and also tracks focus changes to switch the
 * active project and recollect its data accordingly.
 * <p>
 * The implementation attaches listeners to the project to detect focus changes
 * updates the active project in {@link ActiveProjectHolder} and recollect its data.
 */
public class ProjectPostActivityHandler implements ProjectPostStartupActivity {

  private final Set<Window> windowsWithFocusListeners = Collections.newSetFromMap(new WeakHashMap<>());

  @Override
  public @Nullable Object execute(@NotNull Project project, @NotNull Continuation<? super Unit> $completion) {
    saveProject(project);
    Arrays.stream(ProjectManager.getInstance().getOpenProjects())
      .forEach(p -> {
        attachFocusListener(p);
        attachProgramArgumentsChangeListener(p);
        attachProjectCloseListener(p);
      });
    onProgramArgumentsSet(project);
    return Unit.INSTANCE;
  }

  /**
   * Initializes the program arguments for the given project and invoke necessary collectors.
   * Also establishing subscriptions to config file changes.
   *
   * @param project the active project
   */
  private void onProgramArgumentsSet(@NotNull Project project) {
    ProgramArgumentsCollector.collectProgramArguments(project);
    if(ActiveProjectHolder.getGlobalConfigPath() == null || ActiveProjectHolder.getGlobalConfigPath().toString().isEmpty()) {
      project.getMessageBus().connect(project).subscribe(RunManagerListener.TOPIC, new RunManagerListener() {
        @Override
        public void runConfigurationAdded(@NotNull RunnerAndConfigurationSettings settings) {
          ProgramArgumentsCollector.collectProgramArguments(project);
          System.out.println("Program arguments have been added.");
          collectProjectArtifacts();
        }
      });
    } else {
      collectProjectArtifacts();
    }
  }

  /**
   * Collects necessary project-related data by invoking collection handlers.
   * <p>
   * This method acts on the currently active project stored in {@link ActiveProjectHolder}.
   */
  private void collectProjectArtifacts() {
    System.out.println("Active global config file: " + ActiveProjectHolder.getGlobalConfigPath());
    StartupManager.getInstance(ActiveProjectHolder.getActiveProject()).runWhenProjectIsInitialized(() -> {
      ProgramArgumentsCollector.startConfigFileChangeSubscription(ActiveProjectHolder.getGlobalConfigPath());
    });
    IntegrationXmlFileHandler.executeIntegrationCollection(ActiveProjectHolder.getActiveProject());
    SettingsTagHandler.executeSettingsTagCollection(ActiveProjectHolder.getActiveProject());
    initMetadataFiles();
    LocatorIdsHolder.getInstance().clearLocators();
  }

  private void initMetadataFiles() {
    Project activeProject = ActiveProjectHolder.getActiveProject();

    ReadAction.nonBlocking(() -> {
        activeProject.getService(CsvMetadataHandler.class).initTestlumMetadataFile();
        initLocatorStore(activeProject);
        activeProject.getService(DeviceCapabilitiesMetadataHandler.class).initTestlumMetadataFile();
      })
      .inSmartMode(activeProject)
      .submit(AppExecutorUtil.getAppExecutorService());
  }

  private static void initLocatorStore(final Project project) {
    LocatorStore store = LocatorStore.getInstance(project);
    if (store.getAllEntries().isEmpty()) {
      ScenariosLocatorParser.parse();
    } else {
      ScenariosLocatorParser.pruneDeletedFiles();
    }
  }

  /**
   * This action of saving project is needed to make sure all required directories and files
   * (especially .idea which isn't getting created until a new project is saved) as some of
   * our functionalities depend on them (for example, we're fetching path to global-config
   * file from .idea/workspace.xml which might not been created)
   *
   * @param project - active project
   */
  private void saveProject(@NotNull Project project) {
    project.save();
  }

  /**
   * The reason of adding listener on focus event is to keep track of focused project and
   * switch active project in {@link ActiveProjectHolder}.
   * <p>
   * This logic is mandatory when we've opened multiple projects and are switching between them
   *
   * @param project - active project
   */
  private void attachFocusListener(Project project) {
    StartupManager.getInstance(project).runAfterOpened(() -> {
      SwingUtilities.invokeLater(() -> {
        Window projectWindow = WindowManager.getInstance().getFrame(project);
        if (projectWindow != null && windowsWithFocusListeners.add(projectWindow)) {
          projectWindow.addWindowFocusListener(new WindowFocusListener() {
            @Override
            public void windowGainedFocus(WindowEvent focusEvent) {
                if (!project.isDisposed() && ActiveProjectHolder.getActiveProject() != project) {
                  ActiveProjectHolder.setActiveProject(project);
                  saveProject(project);
                  onProgramArgumentsSet(project);
                }
            }

            @Override
            public void windowLostFocus(WindowEvent e) {
              // no-op
            }
          });
        }
      });
    });
  }

  /**
   * Attaches a listener to monitor changes in the run configuration associated with the given project.
   * The listener is triggered whenever a run configuration is modified and performs collecting
   * program arguments for the project.
   *
   * @param project - active project
   */
  private void attachProgramArgumentsChangeListener(Project project) {
      MessageBusConnection connection = project.getMessageBus().connect(project);
      connection.subscribe(RunManagerListener.TOPIC, new RunManagerListener() {
        @Override
        public void runConfigurationChanged(@NotNull RunnerAndConfigurationSettings settings) {
          System.out.println("Program arguments changed: " + settings.getName());
          ProgramArgumentsCollector.collectProgramArguments(project);
          collectProjectArtifacts();
          RunManagerListener.super.runConfigurationChanged(settings);
        }
      });
  }

  /**
   * Attaches a listener to the specified project to monitor its closing event.
   * The listener is triggered when the project is closing, ensuring that
   * associated editors or resources are released to prevent resource leaks.
   *
   * @param project the project to attach the closing listener to
   */
  private void attachProjectCloseListener(Project project){
    MessageBusConnection connection = project.getMessageBus().connect(project);
    connection.subscribe(ProjectManager.TOPIC, new ProjectManagerListener() {
      @Override
      public void projectClosing(Project closingProject) {
        if (closingProject.equals(project)) {
          ProgramArgumentsCollector.getActiveEditors().forEach((p, e) -> {
            if(e.getProject() == project && !e.isDisposed()){
              EditorFactory.getInstance().releaseEditor(e);
            }
          });
        }
      }
    });
  }
}
