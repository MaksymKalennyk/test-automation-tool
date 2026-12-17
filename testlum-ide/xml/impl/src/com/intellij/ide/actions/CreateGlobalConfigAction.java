/*
 * Copyright 2000-2010 JetBrains s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.intellij.ide.actions;

import com.intellij.icons.AllIcons;
import com.intellij.ide.fileTemplates.FileTemplateManager;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDirectory;
import com.intellij.xml.XmlBundle;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;

public class CreateGlobalConfigAction extends CreateFileFromTemplateAction implements DumbAware {

  @NonNls private static final String DEFAULT_HTML_TEMPLATE_PROPERTY = "DefaultGlobalConfigTemplate";

  public CreateGlobalConfigAction() {
    super(XmlBundle.messagePointer("global.action.new.file.name"), XmlBundle.messagePointer("global.action.new.file.description"),
          AllIcons.FileTypes.Config);
  }

  @Override
  public void update(@NotNull AnActionEvent e) {
    super.update(e);
    String resourcePathDirectory = ActiveProjectHolder.getResourcePath();
    VirtualFile targetVirtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE);
    if (targetVirtualFile == null) {
      return;
    }
    e.getPresentation().setVisible(targetVirtualFile.getPath().endsWith(resourcePathDirectory));
  }

  @Override
  protected String getDefaultTemplateProperty() {
    return DEFAULT_HTML_TEMPLATE_PROPERTY;
  }

  @Override
  protected void buildDialog(@NotNull Project project, @NotNull PsiDirectory directory, CreateFileFromTemplateDialog.Builder builder) {
    builder
      .setTitle(XmlBundle.message("global.action.new.file.dialog.title"))
      .addKind(XmlBundle.message("global.action.new.file.item.html5.file"), AllIcons.FileTypes.Config, FileTemplateManager.INTERNAL_GLOBAL_TEMPLATE_NAME);
  }

  @Override
  protected String getActionName(PsiDirectory directory, @NotNull String newName, String templateName) {
    return XmlBundle.message("global.action.new.file.name");
  }
}
