// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.ui.ThreeComponentsSplitter;

import javax.swing.*;
import java.awt.event.MouseEvent;

public class SplitterBuilder {
  private final Disposable disposable;
  private final boolean vertical;
  private int fixedFirstSize = -1;
  private JComponent firstComponent;
  private JComponent innerComponent;
  private JComponent lastComponent;

  private SplitterBuilder(Disposable disposable, boolean vertical) {
    this.disposable = disposable;
    this.vertical = vertical;
  }

  public static SplitterBuilder vertical(Disposable disposable) {
    return new SplitterBuilder(disposable, true);
  }

  public static SplitterBuilder horizontal(Disposable disposable) {
    return new SplitterBuilder(disposable, false);
  }

  public SplitterBuilder withFixedFirstSize(int size) {
    this.fixedFirstSize = size;
    return this;
  }

  public SplitterBuilder withFirstComponent(JComponent comp) {
    this.firstComponent = comp;
    return this;
  }

  public SplitterBuilder withInnerComponent(JComponent comp) {
    this.innerComponent = comp;
    return this;
  }

  public SplitterBuilder withLastComponent(JComponent comp) {
    this.lastComponent = comp;
    return this;
  }

  public ThreeComponentsSplitter build() {
    ThreeComponentsSplitter splitter;
    if (fixedFirstSize > 0) {
      splitter = new FixedFirstSplitter(disposable, vertical, fixedFirstSize);
    } else {
      splitter = new ThreeComponentsSplitter(vertical, disposable);
    }

    if (firstComponent != null) splitter.setFirstComponent(firstComponent);
    if (innerComponent != null) splitter.setInnerComponent(innerComponent);
    if (lastComponent != null) splitter.setLastComponent(lastComponent);

    return splitter;
  }

  private static class FixedFirstSplitter extends ThreeComponentsSplitter {

    private final int fixedSize;

    private FixedFirstSplitter(Disposable parentDisposable, boolean vertical, int fixedSize) {
      super(vertical, parentDisposable);
      this.fixedSize = fixedSize;
      setFirstSize(fixedSize);
    }

    @Override
    protected void processMouseMotionEvent(MouseEvent e) {
      if (isResizingFirstComponent(e)) {
        e.consume();
      } else {
        super.processMouseMotionEvent(e);
      }
    }

    private boolean isResizingFirstComponent(MouseEvent e) {
      return Math.abs(e.getX() - getFirstSize()) < getDividerWidth();
    }

    @Override
    public void doLayout() {
      setFirstSize(fixedSize);
      super.doLayout();
    }
  }
}

