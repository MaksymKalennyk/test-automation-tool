// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.alias;

import com.intellij.openapi.project.Project;

import javax.swing.text.JTextComponent;

public final class AliasFieldBuilder {

  private final AliasFieldFactory factory;
  private final AliasFieldBinder binder;

  public AliasFieldBuilder(Project project) {
    this.factory = new AliasFieldFactory();
    this.binder = new AliasFieldBinder(project);
  }

  public JTextComponent build(AliasFieldContext fieldContext) {
    JTextComponent field = factory.create(fieldContext.configNode(), fieldContext.dependencies().tag());
    binder.bind(field, fieldContext);
    return field;
  }
}
