// Copyright 2000-2022 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard

import com.intellij.ide.projectWizard.NewProjectWizardConstants.Generators
import com.intellij.ide.util.projectWizard.WizardContext
import com.intellij.ide.wizard.*
import com.intellij.ide.wizard.NewProjectWizardChainStep.Companion.nextStep
import com.intellij.openapi.application.Experiments
import com.intellij.ui.UIBundle
import com.intellij.util.ui.EmptyIcon
import javax.swing.Icon

class NewProjectBuilder : AbstractNewProjectWizardBuilder() {

  override fun getBuilderId(): String = Generators.SIMPLE_PROJECT
  override fun getPresentableName(): String = UIBundle.message("label.project.wizard.project.generator.name")
  override fun getDescription(): String = UIBundle.message("label.project.wizard.project.generator.description")
  override fun getNodeIcon(): Icon = EmptyIcon.ICON_0
  override fun isAvailable(): Boolean = Experiments.getInstance().isFeatureEnabled("new.project.wizard")

  override fun createStep(context: WizardContext): NewProjectWizardStep =
    RootNewProjectWizardStep(context)
      .nextStep(::newProjectWizardBaseStepWithoutGap)
      .nextStep(::GitNewProjectWizardStep)
      .nextStep(::TestlumProjectWizardStep)
  
}
