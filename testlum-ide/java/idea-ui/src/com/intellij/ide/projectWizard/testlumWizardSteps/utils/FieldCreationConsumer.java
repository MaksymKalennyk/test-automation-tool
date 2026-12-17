// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.utils;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;

import javax.swing.*;
import java.awt.*;

@FunctionalInterface
public interface FieldCreationConsumer<T extends FormData, U extends GridBagConstraints, V extends JPanel> {

  void accept(T data, U gbc, V panel);

}
