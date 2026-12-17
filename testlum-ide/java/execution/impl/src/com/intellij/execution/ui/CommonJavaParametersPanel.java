// Copyright 2000-2020 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license that can be found in the LICENSE file.
package com.intellij.execution.ui;

import com.intellij.execution.CommonJavaRunConfigurationParameters;
import com.intellij.execution.ExecutionBundle;
import com.intellij.execution.InputRedirectAware;
import com.intellij.execution.configurations.RunConfiguration;
import com.intellij.ide.macro.MacrosDialog;
import com.intellij.openapi.ui.LabeledComponent;
import com.intellij.ui.RawCommandLineEditor;
import com.intellij.ui.components.fields.ExtendableTextField;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import java.awt.*;

public class CommonJavaParametersPanel extends CommonProgramParametersPanel {

  public CommonJavaParametersPanel() {
    super();
  }

  @Override
  protected void addComponents() {

    super.addComponents();

  }

  @Override
  protected final boolean isMacroSupportEnabled() {
    return true;
  }

  @Override
  protected void initMacroSupport() {
    super.initMacroSupport();
  }


  @Override
  public void setAnchor(JComponent labelAnchor) {
    super.setAnchor(labelAnchor);

  }

  @Override
  protected void setupAnchor() {
    super.setupAnchor();
  }

  public void applyTo(CommonJavaRunConfigurationParameters configuration) {
    super.applyTo(configuration);
  }

  public void reset(CommonJavaRunConfigurationParameters configuration) {
    super.reset(configuration);
  }
}
