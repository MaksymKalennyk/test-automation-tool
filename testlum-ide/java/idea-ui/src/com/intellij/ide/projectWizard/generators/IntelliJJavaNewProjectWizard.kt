// Copyright 2000-2021 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
package com.intellij.ide.projectWizard.generators

import com.intellij.ide.highlighter.ModuleFileType
import com.intellij.ide.projectWizard.NewProjectWizard
import com.intellij.ide.projectWizard.NewProjectWizardConstants.BuildSystem.INTELLIJ
import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector
import com.intellij.ide.starters.local.StandardAssetsProvider
import com.intellij.ide.util.newProjectWizard.AbstractProjectWizard
import com.intellij.ide.util.projectWizard.JavaModuleBuilder
import com.intellij.ide.wizard.AbstractWizard
import com.intellij.ide.wizard.TestlumProjectWizard
import com.intellij.ide.wizard.TestlumProjectWizardStep
import com.intellij.ide.wizard.NewProjectWizardStep
import com.intellij.ide.wizard.NewProjectWizardChainStep.Companion.nextStep
import com.intellij.ide.wizard.NewProjectWizardStep.Companion.MODIFIABLE_MODULE_MODEL_KEY
import com.intellij.ide.wizard.component.TypeConfigCollector
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.roots.ProjectRootManager
import com.intellij.openapi.startup.StartupManager
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.wm.WindowManager
import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.impl.ActionButton
import com.intellij.ui.GotItTooltip
import com.intellij.openapi.ui.popup.Balloon
import java.awt.Component
import java.awt.Container
import javax.swing.JComponent
import com.intellij.openapi.util.io.FileUtil
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.ui.dsl.builder.Panel
import com.intellij.util.Alarm
import org.eclipse.jgit.api.Git
import java.io.File
import java.nio.file.Paths
import javax.swing.SwingUtilities

class IntelliJJavaNewProjectWizard : TestlumProjectWizard {

  override val name = INTELLIJ

  override val ordinal = 0

  override fun createStep(parent: TestlumProjectWizardStep): NewProjectWizardStep =
    Step(parent)
      .nextStep(::AssetsStep)

  class Step(parent: TestlumProjectWizardStep) :
    IntelliJNewProjectWizardStep<TestlumProjectWizardStep>(parent),
    IntelliJJavaNewProjectWizardData {

    companion object {
      private val MODULE_NAME_PATTERN = "^[a-zA-Z_][a-zA-Z\\d_.-]*$".toRegex()
    }

    override fun setupSettingsUI(builder: Panel) {
      //setupCITool(builder)
      setupJavaSdkUI(builder)
      sdkProperty.afterChange { updateWizardState() }
      //setupSampleCodeUI(builder)
    }

    override fun setupAdvancedSettingsUI(builder: Panel) {
      setupModuleNameUI(builder)
      setupModuleContentRootUI(builder)
      setupModuleFileLocationUI(builder)
    }

    override fun setupProject(project: Project) {
      val builder = JavaModuleBuilder()
      val moduleFile = Paths.get(moduleFileLocation, moduleName + ModuleFileType.DOT_DEFAULT_EXTENSION)

      builder.name = moduleName
      builder.moduleFilePath = FileUtil.toSystemDependentName(moduleFile.toString())
      builder.contentEntryPath = FileUtil.toSystemDependentName(contentRoot)

      if (context.isCreatingNewProject) {
        // New project with a single module: set project JDK
        context.projectJdk = sdk
      }
      else {
        // New module in an existing project: set module JDK
        val sameSDK = ProjectRootManager.getInstance(project).projectSdk?.name == sdk?.name
        builder.moduleJdk = if (sameSDK) null else sdk
      }

      val model = context.getUserData(MODIFIABLE_MODULE_MODEL_KEY)
      builder.commit(project, model)
    }

    init {
      data.putUserData(IntelliJJavaNewProjectWizardData.KEY, this)
      SwingUtilities.invokeLater { updateWizardState() }
      parent.nameProperty.afterChange { updateWizardState() }
      parent.pathProperty.afterChange { updateWizardState() }
      parent.addTypeSelectionListener { updateWizardState() }
    }

    private fun updateWizardState() {
      val wizard = context.getUserData(AbstractWizard.KEY) as? AbstractProjectWizard ?: return
      val isSdkValid = sdk != null
      val isPathValid = parent.path.isNotBlank()
      val isTypeSelected = TypeConfigCollector.values().any { it.isSelected }
      val isNameValid = parent.name.matches(MODULE_NAME_PATTERN)
      val projectFile = File(parent.path, parent.name)
      val isEmptyDir = !projectFile.exists() || projectFile.list()?.isEmpty() != false
      wizard.setExternalValidationPassed(isSdkValid && isNameValid && isPathValid && isTypeSelected && isEmptyDir)
    }
  }

  private class AssetsStep(
    private val parent: Step
  ) : AssetsJavaNewProjectWizardStep(parent) {

    override fun setupAssets(project: Project) {
      outputDirectory = parent.contentRoot

      val pathToCiConfigFileResource: String? = parent.ciToolMap[parent.ciTool]
      if (context.isCreatingNewProject) {
        addAssets(StandardAssetsProvider().getTestlumStructure(pathToCiConfigFileResource))
      }
      setSampleEnabledProperty(parent.addSampleCodeProperty)

      if (parent.addSampleCode) {
        val collector = context.getUserData(NewProjectWizard.CONFIG_COLLECTOR_KEY)
                        ?: ConfigCollector()
        addAssets(StandardAssetsProvider().getSampleResources(collector, project.name))
      } else {
        addAssets(StandardAssetsProvider().getDefaultStructure())
      }
    }

    override fun setupProject(project: Project) {
      super.setupProject(project)
      val collector = context.getUserData(NewProjectWizard.CONFIG_COLLECTOR_KEY)
      if (collector != null) {
        TestlumProjectConfigurator.patchProjectFiles(parent.contentRoot, collector)
      }

      val findFirstThatExist: File? = FileUtil.findFirstThatExist(project.basePath)
      val tempDir = File(findFirstThatExist, "testlum-engine")

      ProgressManager.getInstance().runProcessWithProgressSynchronously({
        val indicator = ProgressManager.getInstance().progressIndicator
        indicator.isIndeterminate = false
        indicator.text = "Cloning Testlum Engine from GitHub..."
        tryCloneEngineRepository(project, tempDir, indicator)
      }, "Clone Testlum Engine", true, project)

      if (parent.generateOnboardingTips) {
        prepareTipsInEditor(project)
      }
      StartupManager.getInstance(project).runAfterOpened {
        DumbService.getInstance(project).runWhenSmart {
          scheduleWaitForRunButton(project)
        }
      }
    }

    private fun tryCloneEngineRepository(project: Project, tempDir: File, indicator: ProgressIndicator) {
      val tagName = "v1.1.0"
      val localBranchName = "testlum-$tagName"
      try {
        Git.cloneRepository()
          .setURI("https://github.com/TestlumFramework/Testlum.git")
          .setBranch("refs/tags/$tagName")
          .setDirectory(tempDir)
          .setDepth(1)
          .setCloneAllBranches(false)
          .setProgressMonitor(GitProgressMonitor(indicator))
          .call()
          .use { git ->
            git.branchCreate()
              .setName(localBranchName)
              .setStartPoint("refs/tags/$tagName")
              .call()

            git.checkout()
              .setName(localBranchName)
              .call()

            VfsUtil.markDirtyAndRefresh(false, true, true, tempDir)

            showCloneSuccessNotification(project)
          }
      }
      catch (e: Exception) {
        System.err.println("Error in engine cloning: " + e.message)
        showCloneErrorNotification(e, project)
      }
    }

    private fun showCloneSuccessNotification(project: Project) {
      NotificationGroupManager.getInstance()
        .getNotificationGroup("ProjectClone")
        .createNotification(
          "Clone success",
          "You have successfully cloned the Testlum engine",
          NotificationType.INFORMATION
        ).notify(project)
    }

    private fun showCloneErrorNotification(e: Exception, project: Project) {
      NotificationGroupManager.getInstance()
        .getNotificationGroup("ProjectClone")
        .createNotification(
          "Clone Failed",
          "Could not clone Testlum Engine from GitHub. Error: ${e.message}",
          NotificationType.ERROR
        )
        .notify(project)
    }

    private fun scheduleWaitForRunButton(project: Project) {
      val alarm = Alarm(Alarm.ThreadToUse.SWING_THREAD, project)
      var attempts = 0
      val maxAttempts = 200

      fun check() {
        if (project.isDisposed) {
          return
        }

        val frame = WindowManager.getInstance().getFrame(project)
        val runButton = if (frame != null) findRunButton(frame) else null

        val isReady = runButton != null &&
                      runButton.isShowing &&
                      runButton.isEnabled &&
                      !DumbService.getInstance(project).isDumb

        if (isReady) {
          Alarm(Alarm.ThreadToUse.SWING_THREAD, project).addRequest({
                                                                      showRunButtonHint(project)
                                                                    }, 500)
        }
        else {
          attempts++
          if (attempts < maxAttempts) {
            alarm.addRequest({ check() }, 200)
          }
          else {
            NotificationGroupManager.getInstance()
              .getNotificationGroup("ProjectClone")
              .createNotification("Ready!", "Project is ready.", NotificationType.INFORMATION)
              .notify(project)
          }
        }
      }
      check()
    }

    private fun findRunButton(container: Container): Component? {
      return findComponentByActionId(container, "Run")
    }

    private fun showRunButtonHint(project: Project) {
      val frame = WindowManager.getInstance().getFrame(project) ?: return
      val runButton = findRunButton(frame)

      if (runButton is JComponent && runButton.isShowing) {
        val tipId = "testlum.run.hint.${project.name.hashCode()}"
        GotItTooltip(tipId, "Click here to execute your Testlum scenario.", project)
          .withHeader("Ready to Launch!")
          .withPosition(Balloon.Position.below)
          .show(runButton, GotItTooltip.BOTTOM_MIDDLE)
      }
      else {
        NotificationGroupManager.getInstance()
          .getNotificationGroup("ProjectClone")
          .createNotification(
            "Ready!",
            "Project setup complete. You can run your tests now.",
            NotificationType.INFORMATION
          )
          .notify(project)
      }
    }

    private fun findComponentByActionId(container: Container, actionId: String): Component? {
      if (container is ActionButton) {
        val action = container.action
        val id = ActionManager.getInstance().getId(action)
        if (actionId.equals(id, ignoreCase = true)) return container
      }

      for (comp in container.components) {
        if (comp is Container) {
          val found = findComponentByActionId(comp, actionId)
          if (found != null) return found
        }
      }
      return null
    }
  }
}
