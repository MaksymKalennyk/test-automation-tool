// Copyright 2000-2021 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
package com.intellij.ide.wizard

import com.intellij.ide.projectWizard.NewProjectWizardCollector.Base.logLanguageChanged
import com.intellij.ide.projectWizard.NewProjectWizardCollector.Base.logLanguageFinished
import com.intellij.ide.wizard.NewProjectWizardBaseData.Companion.baseData
import com.intellij.openapi.observable.properties.GraphProperty
import com.intellij.openapi.project.Project
import com.intellij.ui.UIBundle
import com.intellij.ui.dsl.builder.*
import org.jetbrains.annotations.Nls

class NewProjectWizardLanguageStep(
  parent: NewProjectWizardStep
) : AbstractNewProjectWizardMultiStep<NewProjectWizardLanguageStep, LanguageNewProjectWizard>(parent, LanguageNewProjectWizard.EP_NAME),
    LanguageNewProjectWizardData,
    NewProjectWizardBaseData by parent.baseData!! {

  override val self: NewProjectWizardLanguageStep = this

  override val label: @Nls String = UIBundle.message("label.project.wizard.new.project.language")

  override val languageProperty: GraphProperty<String> by ::stepProperty
  override var language: String by ::step


  override fun createAndSetupSwitcher(builder: Row): CellBase<*> {
    return super.createAndSetupSwitcher(builder)
      //.whenItemSelectedFromUi { logLanguageChanged() }
  }

  override fun setupSwitcherUi(builder: Panel) {
    with(builder) {
      row(label) {
        createAndSetupSwitcher(this@row)
      }.bottomGap(BottomGap.SMALL)
    }
  }

  override fun setupProject(project: Project) {
    super.setupProject(project)

    logLanguageFinished()
  }

  init {
    data.putUserData(LanguageNewProjectWizardData.KEY, this)
  }
}
