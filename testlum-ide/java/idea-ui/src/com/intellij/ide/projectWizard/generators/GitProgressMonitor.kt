// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.generators

import org.eclipse.jgit.lib.ProgressMonitor
import com.intellij.openapi.progress.ProgressIndicator

class GitProgressMonitor(private val indicator: ProgressIndicator) : ProgressMonitor {
  private var totalWork = 0
  private var completedWork = 0

  /**
   * Empty because git clone steps are pretty different
   * in time-consuming. So, user may experience fast 0-50%
   * and very slow 50-100%
   */
  override fun start(totalTasks: Int) {
  }

  override fun beginTask(title: String, totalWork: Int) {
    this.totalWork = totalWork
    this.completedWork = 0
    indicator.text2 = title
  }

  override fun update(completed: Int) {
    completedWork += completed
    if (totalWork > 0) {
      indicator.fraction = completedWork.toDouble() / totalWork
    }

    indicator.checkCanceled()
  }

  override fun endTask() {
    indicator.text2 = ""
  }

  override fun isCancelled(): Boolean = indicator.isCanceled

  /**
   * Empty because we handle it manually with 'text2' var
   */
  override fun showDuration(enabled: Boolean) {
  }
}