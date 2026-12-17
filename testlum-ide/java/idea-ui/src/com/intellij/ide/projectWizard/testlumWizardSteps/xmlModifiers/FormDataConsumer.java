// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

@FunctionalInterface
public interface FormDataConsumer<T extends Document, U extends Node, V extends FormData> {

  void consume(T document, U node, V data);

}
