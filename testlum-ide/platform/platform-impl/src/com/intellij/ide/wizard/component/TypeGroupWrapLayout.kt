// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.wizard.component

import java.awt.Container
import java.awt.Dimension
import java.awt.FlowLayout

class TypeGroupWrapLayout(align: Int = LEFT,
                          private val hgap: Int = 5,
                          private val vgap: Int = 5) : FlowLayout(align, hgap, vgap) {

  override fun preferredLayoutSize(target: Container): Dimension {
    return layoutSize(target, true)
  }

  override fun minimumLayoutSize(target: Container): Dimension {
    val minimum = layoutSize(target, false)
    minimum.width -= (hgap + 1)
    return minimum
  }

  private fun layoutSize(target: Container, preferred: Boolean): Dimension {
    synchronized(target.treeLock) {
      val targetWidth = (target.parent?.width ?: target.width).takeIf { it > 0 } ?: 100
      val insets = target.insets
      val maxWidth = targetWidth - (insets.left + insets.right + hgap * 2)

      var dim = Dimension(0, 0)
      var rowWidth = 0
      var rowHeight = 0

      val nmembers = target.componentCount
      for (i in 0 until nmembers) {
        val m = target.getComponent(i)
        if (m.isVisible) {
          val d = if (preferred) m.preferredSize else m.minimumSize
          if (rowWidth + d.width > maxWidth) {
            dim.width = maxOf(dim.width, rowWidth)
            dim.height += rowHeight + vgap
            rowWidth = 0
            rowHeight = 0
          }
          rowWidth += d.width + hgap
          rowHeight = maxOf(rowHeight, d.height)
        }
      }
      dim.width = maxOf(dim.width, rowWidth)
      dim.height += rowHeight
      dim.width += insets.left + insets.right + hgap * 2
      dim.height += insets.top + insets.bottom + vgap * 2

      return dim
    }
  }
}