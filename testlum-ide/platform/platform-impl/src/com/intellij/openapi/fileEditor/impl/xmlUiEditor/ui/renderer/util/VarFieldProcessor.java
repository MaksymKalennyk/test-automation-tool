// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.util;

import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTracker;
import com.intellij.openapi.fileEditor.impl.shared.references.VariableRenameService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Node;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.concurrent.atomic.AtomicReference;

public final class VarFieldProcessor {

  private final XmlPreviewFileEditor fileEditor;

  public VarFieldProcessor(final XmlPreviewFileEditor editor) {
    fileEditor = editor;
  }

  public LabeledTextField createVariableNameField(final Node node, final String labelName, final String name, final Tag<?> tag) {
    SuggestionProvider provider = AggregatedSuggestionProvider
      .createProvidersAggregation(fileEditor.getProject(),
                                  AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER)
      .initProviders(fileEditor);
    LabeledTextField varNameField = new AutocompleteLabeledTextField(labelName, provider);
    varNameField.markLabelAsRequired();
    varNameField.setText(XMLUtil.getNodeAttributeValue(node, name));
    AtomicReference<String> prevValueRef = new AtomicReference<>();
    prevValueRef.set(XMLUtil.getNodeAttributeValue(node, name));
    UIFieldUtil.addChangeListener(varNameField, node, injectedValue -> {
      XMLUtil.setAttribute(node, name, injectedValue);
    }, fileEditor.getAttributesPanel().getListenersHolder());

    addFocusLostListenerOnVarNameField(node, prevValueRef, varNameField);
    UIFieldUtil.addFieldValidation(varNameField, name, tag);
    UIFieldUtil.addInjectedValuesValidation(provider, varNameField);
    return varNameField;
  }

  /**
   * To rename all variable usages on the focus lost event, not on
   * every document changed event.
   * <p>
   * {@link VariableRenameService#renameVariableUsages} makes the write operation
   * over the scenario's {@link com.intellij.openapi.editor.Document}
   * which makes {@link XmlPreviewFileEditor.ReparseContentDocumentListener#documentChanged}
   * to be triggered. It calls reparsing and updating the UI. That's why
   * we first need to call {@link XmlPreviewFileEditor#writeDOMDocument} to
   * save all unsaved changes
   *
   * @param node            the node of the variable
   * @param prevValueRef    previous value of the variable name
   * @param textField       the text field of the variable name
   */
  private void addFocusLostListenerOnVarNameField(final Node node,
                                                  final AtomicReference<String> prevValueRef,
                                                  final LabeledTextField textField) {
    textField.addFocusListener(new VarFieldFocusListener(fileEditor, node, prevValueRef));
  }

  private class VarFieldFocusListener extends FocusAdapter {
    private final XmlPreviewFileEditor editor;
    private final Node node;
    private final AtomicReference<String> prevValueRef;
    private final Project project = ActiveProjectHolder.getActiveProject();

    private VarFieldFocusListener(final XmlPreviewFileEditor fileEditor,
                                 final Node node,
                                 final AtomicReference<String> prevValueRef) {
      this.editor = fileEditor;
      this.node = node;
      this.prevValueRef = prevValueRef;
    }

    @Override
    public void focusLost(FocusEvent e) {
      editor.writeDOMDocument();
      String attrName = TestlumAttributeNamesBundle.message("attribute.variable.name");
      String newVarName = XMLUtil.getNodeAttributeValue(node, attrName);
      VirtualFile file = editor.getFile();
      LinkTracker linkTracker = LinkTracker.getInstance(project);
      if (StringUtils.isBlank(newVarName)) {
        rememberClearedVarName(linkTracker, file);
      } else {
        renameFromLastKnownName(linkTracker, file, newVarName);
      }
      ScenarioXmlValidator.getInstance().validate(node.getOwnerDocument());
    }

    private void rememberClearedVarName(final LinkTracker linkTracker, final VirtualFile file) {
      String lastKnownName = getLastKnownVarName(linkTracker, file);
      if (lastKnownName != null) {
        linkTracker.removeLinkForNode(file, node);
        linkTracker.createLink(file, node, lastKnownName);
      }
    }

    private void renameFromLastKnownName(final LinkTracker linkTracker, final VirtualFile file, final String newVarName) {
      String oldName = getLastKnownVarName(linkTracker, file);
      if (oldName != null && !oldName.equals(newVarName)) {
        VariableRenameService.getInstance(project).renameVariableUsages(oldName, newVarName, file);
      }
      linkTracker.removeLinkForNode(file, node);
      prevValueRef.set(newVarName);
    }

    private String getLastKnownVarName(final LinkTracker linkTracker, final VirtualFile file) {
      return StringUtils.isNotBlank(prevValueRef.get())
             ? prevValueRef.get()
             : linkTracker.findLinkFor(file, node);
    }
  }
}
