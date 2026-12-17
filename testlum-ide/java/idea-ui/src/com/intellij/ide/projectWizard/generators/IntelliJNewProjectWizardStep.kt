// Copyright 2000-2022 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.generators

import com.intellij.icons.AllIcons
import com.intellij.ide.JavaUiBundle
import com.intellij.ide.projectWizard.NewProjectWizardCollector.Base.logAddSampleCodeChanged
import com.intellij.ide.projectWizard.NewProjectWizardCollector.Intellij.logContentRootChanged
import com.intellij.ide.projectWizard.NewProjectWizardCollector.Intellij.logModuleFileLocationChanged
import com.intellij.ide.projectWizard.NewProjectWizardCollector.Intellij.logModuleNameChanged
import com.intellij.ide.projectWizard.generators.AssetsJavaNewProjectWizardStep.Companion.proposeToGenerateOnboardingTipsByDefault
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle
import com.intellij.ide.util.projectWizard.ProjectWizardUtil
import com.intellij.ide.wizard.AbstractNewProjectWizardStep
import com.intellij.ide.wizard.NewProjectWizardBaseData
import com.intellij.ide.wizard.NewProjectWizardStep
import com.intellij.ide.wizard.NewProjectWizardStep.Companion.ADD_SAMPLE_CODE_PROPERTY_NAME
import com.intellij.ide.wizard.NewProjectWizardStep.Companion.CI_TOOL_PROPERTY_NAME
import com.intellij.ide.wizard.NewProjectWizardStep.Companion.GENERATE_ONBOARDING_TIPS_NAME
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox
import com.intellij.openapi.module.ModuleManager
import com.intellij.openapi.observable.properties.GraphProperty
import com.intellij.openapi.observable.util.bindBooleanStorage
import com.intellij.openapi.observable.util.bindStorage
import com.intellij.openapi.observable.util.toUiPathProperty
import com.intellij.openapi.projectRoots.Sdk
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.observable.util.not
import com.intellij.openapi.progress.ProcessCanceledException
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.projectRoots.JavaSdk
import com.intellij.openapi.projectRoots.ProjectJdkTable
import com.intellij.openapi.projectRoots.impl.SdkConfigurationUtil
import com.intellij.openapi.projectRoots.impl.jdkDownloader.JdkInstaller
import com.intellij.openapi.projectRoots.impl.jdkDownloader.JdkListDownloader
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.roots.ui.configuration.ProjectStructureConfigurable
import com.intellij.openapi.ui.BrowseFolderDescriptor.Companion.withPathToTextConvertor
import com.intellij.openapi.ui.BrowseFolderDescriptor.Companion.withTextToPathConvertor
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.openapi.ui.getCanonicalPath
import com.intellij.openapi.ui.getPresentablePath
import com.intellij.ui.JBColor
import com.intellij.ui.UIBundle
import com.intellij.ui.dsl.builder.*
import com.intellij.ui.layout.ValidationInfoBuilder
import java.awt.Cursor
import java.awt.Dimension
import javax.swing.DefaultComboBoxModel
import javax.swing.JLabel

abstract class IntelliJNewProjectWizardStep<ParentStep>(val parent: ParentStep) :
  AbstractNewProjectWizardStep(parent), IntelliJNewProjectWizardData
  where ParentStep : NewProjectWizardStep,
        ParentStep : NewProjectWizardBaseData {

  final override val sdkProperty = propertyGraph.property<Sdk?>(null)
  final override val moduleNameProperty = propertyGraph.lazyProperty(::suggestModuleName)
  final override val contentRootProperty = propertyGraph.lazyProperty(::suggestContentRoot)
  final override val moduleFileLocationProperty = propertyGraph.lazyProperty(::suggestModuleFilePath)
  final override val addSampleCodeProperty = propertyGraph.property(true)
    .bindBooleanStorage(ADD_SAMPLE_CODE_PROPERTY_NAME)
  final override val generateOnboardingTipsProperty = propertyGraph.property(proposeToGenerateOnboardingTipsByDefault())
    .bindBooleanStorage(GENERATE_ONBOARDING_TIPS_NAME)
  final override val ciToolProperty: GraphProperty<String> = propertyGraph.lazyProperty(::suggestCiTool)
    .bindStorage(CI_TOOL_PROPERTY_NAME)

  final override var sdk by sdkProperty
  final override var moduleName by moduleNameProperty
  final override var contentRoot by contentRootProperty
  final override var moduleFileLocation by moduleFileLocationProperty
  final override var ciTool by ciToolProperty
  final override var addSampleCode by addSampleCodeProperty
  final override var generateOnboardingTips by generateOnboardingTipsProperty

  private val isCorrectJdkInstalled = propertyGraph.property(false)


  /**
   * Map with CI tool name and job config file
   *
   * To add new CI tool need to create default config file in assets directory and put it as the value with key of name of CI tool
   *
   * Added CI toll here will automatically appear in combobox on create new project window
   */
  final override val ciToolMap = mapOf("GitHub Actions" to "/assets/.github/workflows/github-action.yml")

  private var userDefinedContentRoot: Boolean = false
  private var userDefinedModuleFileLocation: Boolean = false

  private fun suggestModuleName(): String {
    return parent.name
  }

  private fun suggestContentRoot(): String {
    return "${parent.path}/${parent.name}"
  }

  private fun suggestModuleFilePath(): String {
    return contentRoot
  }

  private fun suggestCiTool(): String {
    return ciToolMap.keys.first()
  }

  init {
    moduleNameProperty.dependsOn(parent.nameProperty, ::suggestModuleName)

    contentRootProperty.dependsOn(parent.nameProperty, ::suggestContentRoot)
    contentRootProperty.dependsOn(parent.pathProperty, ::suggestContentRoot)

    moduleFileLocationProperty.dependsOn(contentRootProperty, ::suggestModuleFilePath)

    val existingCorretto17 = findCorretto17()

    if (existingCorretto17 != null) {
      sdkProperty.set(existingCorretto17)
      isCorrectJdkInstalled.set(true)
    } else {
      isCorrectJdkInstalled.set(false)
    }
  }

  private fun findCorretto17(): Sdk? {
    return ProjectJdkTable.getInstance().allJdks.find { sdk ->
      val name = sdk.name.lowercase()
      val version = sdk.versionString
      val home = sdk.homePath?.lowercase() ?: ""

      val isCorretto = name.contains("corretto") || name.contains("amazon") || home.contains("corretto")
      val isVersion17 = version?.contains("17") == true

      isCorretto && isVersion17
    }
  }

  protected fun setupCITool(builder: Panel) {
    builder.row{
      val ciTool = LabeledComboBox(WizardUiBundle.message("generator.general.ci.tool"))
      ciTool.model = DefaultComboBoxModel(ciToolMap.keys.toTypedArray())
      ciTool.preferredSize = Dimension(0, 50);
      // maybe this functionality will be needed with 2 options
      // (but more likely it's been handled by .bindItem(ciTooProperty)
      //browserType.addItemListener { event ->
      //  if (event.stateChange == ItemEvent.SELECTED) {
      //    ciToolProperty.set(browserType.selectedItem as String)
      //  }
      //}
      cell(ciTool)
        .bindItem(ciToolProperty)
        .align(AlignX.FILL)
    }.bottomGap(BottomGap.SMALL)
  }

  protected fun setupJavaSdkUI(builder: Panel) {
    val isNotInstalled = isCorrectJdkInstalled.not()

    builder.row("JDK:") {
      val btn = javax.swing.JButton("Download & Install Java 17")

      btn.putClientProperty("JButton.buttonType", "default")
      btn.icon = AllIcons.Actions.Download
      btn.iconTextGap = 8
      btn.cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
      btn.preferredSize = Dimension(btn.preferredSize.width, 36)

      btn.addActionListener { downloadCorretto17() }

      cell(btn)
        .align(AlignX.FILL)
        .validationOnApply {
          if (!isCorrectJdkInstalled.get()) {
            ValidationInfo("You must download Java 17 to proceed", it)
          } else {
            null
          }
        }
    }.visibleIf(isNotInstalled)

    builder.row("") {
      val errorLabel = JLabel("Java 17 is required to generate this project")
      errorLabel.foreground = JBColor.RED
      errorLabel.icon = AllIcons.General.Error

      cell(errorLabel)
    }.visibleIf(isNotInstalled)


    builder.row("JDK:") {
      label("Java 17 installed")
        .apply {
          component.icon = AllIcons.General.InspectionsOK
          component.foreground = JBColor.GREEN
        }
    }.visibleIf(isCorrectJdkInstalled)
  }

  private fun downloadCorretto17() {
    ProgressManager.getInstance().run(object : Task.Modal(context.project, "Setting up Java", false) {
      override fun run(indicator: ProgressIndicator) {
        indicator.text = "Looking for Java 17..."

        try {
          val downloader = JdkListDownloader.getInstance()
          val model = downloader.downloadModelForJdkInstaller(indicator)

          val correttoItem = model.find { item ->
            val vendor = item.product.vendor.lowercase()
            val version = item.jdkMajorVersion
            (vendor.contains("amazon") || vendor.contains("corretto")) && version == 17
          }

          if (correttoItem == null) return

          indicator.text = "Preparing installation..."

          val installer = JdkInstaller.getInstance()
          val targetPath = installer.defaultInstallDir(correttoItem)
          val request = installer.prepareJdkInstallation(correttoItem, targetPath)

          indicator.text = "Downloading Java 17..."

          installer.installJdk(request, indicator, null)

          val homePath = request.javaHome.toString()

          ApplicationManager.getApplication().invokeLater {
            registerSdkAndFinish(homePath)
          }

        } catch (e: Exception) {
          e.printStackTrace()
        }
      }
    })
  }

  private fun registerSdkAndFinish(homePath: String) {
    ApplicationManager.getApplication().runWriteAction {
      val virtualFile = LocalFileSystem.getInstance().refreshAndFindFileByPath(homePath)
      if (virtualFile == null) return@runWriteAction

      val sdkType = JavaSdk.getInstance()
      val sdkName = SdkConfigurationUtil.createUniqueSdkName("Amazon Corretto 17", ProjectJdkTable.getInstance().allJdks.toList())

      val newSdk = SdkConfigurationUtil.createSdk(
        ProjectJdkTable.getInstance().allJdks.toList(),
        virtualFile,
        sdkType,
        null,
        sdkName
      )

      sdkType.setupSdkPaths(newSdk)

      SdkConfigurationUtil.addSdk(newSdk)

      sdkProperty.set(newSdk)
      isCorrectJdkInstalled.set(true)
    }
  }

  protected fun setupSampleCodeUI(builder: Panel) {
    builder.row {
      checkBox(UIBundle.message("label.project.wizard.new.project.add.sample.code"))
        .bindSelected(addSampleCodeProperty)
        .whenStateChangedFromUi { logAddSampleCodeChanged(it) }
    }.topGap(TopGap.MEDIUM)
  }

  protected fun setupModuleNameUI(builder: Panel) {
    builder.row(UIBundle.message("label.project.wizard.new.project.module.name")) {
      textField()
        .bindText(moduleNameProperty)
        .align(AlignX.FILL)
        .validationOnInput { validateModuleName() }
        .validationOnApply { validateModuleName() }
        .whenTextChangedFromUi { logModuleNameChanged() }
    }
  }

  protected fun setupModuleContentRootUI(builder: Panel) {
    builder.row(UIBundle.message("label.project.wizard.new.project.content.root")) {
      val browseDialogTitle = UIBundle.message("label.project.wizard.new.project.content.root.title")
      val fileChooserDescriptor = FileChooserDescriptorFactory.createSingleFolderDescriptor()
        .withPathToTextConvertor(::getPresentablePath)
        .withTextToPathConvertor(::getCanonicalPath)
      textFieldWithBrowseButton(browseDialogTitle, context.project, fileChooserDescriptor)
        .bindText(contentRootProperty.toUiPathProperty())
        .align(AlignX.FILL)
        .validationOnApply { validateContentRoot() }
        .whenTextChangedFromUi { userDefinedContentRoot = true }
        .whenTextChangedFromUi { logContentRootChanged() }
    }
  }

  protected fun setupModuleFileLocationUI(builder: Panel) {
    builder.row(UIBundle.message("label.project.wizard.new.project.module.file.location")) {
      val browseDialogTitle = UIBundle.message("label.project.wizard.new.project.module.file.location.title")
      val fileChooserDescriptor = FileChooserDescriptorFactory.createSingleFolderDescriptor()
        .withPathToTextConvertor(::getPresentablePath)
        .withTextToPathConvertor(::getCanonicalPath)
      textFieldWithBrowseButton(browseDialogTitle, context.project, fileChooserDescriptor)
        .bindText(moduleFileLocationProperty.toUiPathProperty())
        .align(AlignX.FILL)
        .validationOnApply { validateModuleFileLocation() }
        .whenTextChangedFromUi { userDefinedModuleFileLocation = true }
        .whenTextChangedFromUi { logModuleFileLocationChanged() }
    }
  }

  protected open fun setupSettingsUI(builder: Panel) {
    //setupCITool(builder)
    setupJavaSdkUI(builder)
    @Suppress("DEPRECATION")
    builder.customOptions()
    //setupSampleCodeUI(builder)
  }

  protected open fun setupAdvancedSettingsUI(builder: Panel) {
    setupModuleNameUI(builder)
    setupModuleContentRootUI(builder)
    setupModuleFileLocationUI(builder)
    @Suppress("DEPRECATION")
    builder.customAdditionalOptions()
  }

  @Suppress("DeprecatedCallableAddReplaceWith")
  @Deprecated("Implements setupSettingsUI function directly")
  open fun Panel.customOptions() = Unit

  @Suppress("DeprecatedCallableAddReplaceWith")
  @Deprecated("Implements setupAdvancedSettingsUI function directly")
  open fun Panel.customAdditionalOptions() = Unit

  override fun setupUI(builder: Panel) {
    setupSettingsUI(builder)
    //builder.collapsibleGroup(UIBundle.message("label.project.wizard.new.project.advanced.settings")) {
    //  setupAdvancedSettingsUI(this)
    //}.topGap(TopGap.MEDIUM)
  }

  private fun ValidationInfoBuilder.validateModuleName(): ValidationInfo? {
    if (moduleName.isEmpty()) return error(JavaUiBundle.message("module.name.location.dialog.message.enter.module.name"))

    // Name uniqueness
    val project = context.project
    if (project != null) {
      val module = when (val model = ProjectStructureConfigurable.getInstance(project)?.context?.modulesConfigurator?.moduleModel) {
        null -> ModuleManager.getInstance(project)?.findModuleByName(moduleName)
        else -> model.findModuleByName(moduleName)
      }
      if (module != null) return error(
        JavaUiBundle.message("module.name.location.dialog.message.module.already.exist.in.project", moduleName))
    }
    return null
  }

  private fun ValidationInfoBuilder.validateContentRoot(): ValidationInfo? {
    if (!ProjectWizardUtil.createDirectoryIfNotExists(JavaUiBundle.message("directory.module.content.root"), contentRoot,
        userDefinedContentRoot))
      return error(JavaUiBundle.message("module.name.location.dialog.message.error.content.root", contentRoot))
    return null
  }

  private fun ValidationInfoBuilder.validateModuleFileLocation(): ValidationInfo? {
    if (moduleFileLocation.isEmpty())
      return error(JavaUiBundle.message("module.name.location.dialog.message.enter.module.file.location"))
    if (!ProjectWizardUtil.createDirectoryIfNotExists(JavaUiBundle.message("directory.module.file"), moduleFileLocation,
        userDefinedModuleFileLocation))
      return error(JavaUiBundle.message("module.name.location.dialog.message.error.module.file.location", moduleFileLocation))
    return null
  }
}