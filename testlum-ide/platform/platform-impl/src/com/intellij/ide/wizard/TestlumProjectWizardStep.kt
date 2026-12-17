// Copyright 2000-2021 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
package com.intellij.ide.wizard

import com.intellij.ide.IdeBundle
import com.intellij.ide.wizard.NewProjectWizardBaseData.Companion.baseData
import com.intellij.ide.wizard.component.TypeConfigCollector
import com.intellij.ide.wizard.component.TypeGroupWrapLayout
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.dsl.builder.*
import org.jetbrains.annotations.Nls
import java.awt.Color
import java.awt.FlowLayout
import javax.swing.JLabel
import javax.swing.JPanel

class TestlumProjectWizardStep(
  parent: NewProjectWizardStep
) : AbstractNewProjectWizardMultiStep<TestlumProjectWizardStep, TestlumProjectWizard>(parent, TestlumProjectWizard.EP_NAME),
    NewProjectWizardBaseData by parent.baseData!! {

  override val self: TestlumProjectWizardStep = this

  override val label: @Nls String = IdeBundle.message("label.project.wizard.new.project.type")

  private val onSelectionChange = mutableListOf<() -> Unit>()

  fun addTypeSelectionListener(listener: () -> Unit) {
    onSelectionChange.add(listener)
  }

  override fun createAndSetupSwitcher(builder: Row): Cell<JBScrollPane> {
    TypeConfigCollector.values().forEach { type ->
      type.isSelected = (type == TypeConfigCollector.WEB)
    }

    val panel = JPanel(TypeGroupWrapLayout(FlowLayout.LEFT, 20, 10))

    val checkboxes = TypeConfigCollector.values().map { t ->
      JBCheckBox(t.checkboxLabel, t.isSelected)
    }
    checkboxes.forEach { checkbox ->
      checkbox.addItemListener {
        handleCheckbox(checkbox.text, checkbox.isSelected)
        onSelectionChange.forEach { it.invoke() }
      }
      panel.add(checkbox)
    }

    val scrollPane = JBScrollPane(panel).apply {
      border = null
      viewportBorder = null
    }

    return builder.cell(scrollPane)
      .resizableColumn()
      .align(AlignX.FILL)
      .validationRequestor { validate ->
        onSelectionChange.add(validate)
      }
      .validationOnInput {
        val isAnySelected = TypeConfigCollector.values().any { it.isSelected }
        if (!isAnySelected) {
          error(IdeBundle.message("error.project.wizard.no.type.selected"))
        } else null
      }
      .validationOnApply {
        val isAnySelected = TypeConfigCollector.values().any { it.isSelected }

        if (!isAnySelected) {
          error(IdeBundle.message("error.project.wizard.no.type.selected"))
        }
        else {
          null
        }
      }
  }

  private fun handleCheckbox(text: String, isSelected: Boolean) {
    TypeConfigCollector.fromLabel(text)?.isSelected = isSelected
  }

  override fun setupSwitcherUi(builder: Panel) {
    val labelComponent = JLabel(label).apply {
      foreground = Color(192, 193, 196);
    }
    with(builder) {
      row(labelComponent) {
        createAndSetupSwitcher(this@row)
      }.bottomGap(BottomGap.SMALL)
    }
  }
}