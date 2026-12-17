// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.event.ConfigTagsListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FieldFiller;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.FieldValidatorHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.Comment;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.AbstractTagRenderer;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.options.FontSize;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.messages.MessageBusConnection;
import com.intellij.util.ui.UIUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.util.HashMap;
import java.util.function.Consumer;

public class SettingsRenderer extends AbstractTagRenderer {
  @Override
  public Tag<?> getTag() {
    return TagHolder.getTags().get("settings");
  }

  @Override
  public Component createAttributesComponent(DefaultMutableTreeNode uiTreeNode) {
    this.uiTreeNode = uiTreeNode;
    JPanel p = BasicComponentFactory.transparent();
    p.setLayout(new VerticalFlowLayout(14, 16));
    Project project = fileEditor.getProject();
    Element xmlTreeNode = fileEditor.getXmlNodeByUiNode(uiTreeNode);
    Node variationsNode = XMLUtil.findNodeByName("variations", xmlTreeNode, false);
    Node tagsNode = XMLUtil.findNodeByName("tags", xmlTreeNode, false);

    JPanel grid = BasicComponentFactory.transparent(new GridLayout(2, 2));
    LabeledTextField variationsField =
      new AutocompleteLabeledTextField("Variations", AggregatedSuggestionProvider.createProvidersAggregation(
                                                              project, SuggestionProviderHolder.getProviderKey(SuggestionProvider.Keys.VARIATIONS)));
    //todo make field with labels as in Jira
    LabeledTextField tagsField =
      new AutocompleteLabeledTextField("Tags", AggregatedSuggestionProvider.createProvidersAggregation(
                                                        project, SuggestionProviderHolder.getProviderKey(SuggestionProvider.Keys.TAGS)));
    setupTagsChangedListener(tagsField, fileEditor);
    tagsField.markLabelAsRequired();
    JBCheckBox truncateField = new JBCheckBox("Truncate Storages");
    JBCheckBox activeField = new JBCheckBox("Active");
    JBCheckBox onlyThisField = new JBCheckBox("Only This");

    FieldFiller.populateFields(new HashMap<>() {{
      put(variationsField, variationsNode);
      put(tagsField, tagsNode);
    }});

    activeField.setSelected(getAttributeValueOrDefault(xmlTreeNode.getAttribute("active"), true));
    onlyThisField.setSelected(getAttributeValueOrDefault(xmlTreeNode.getAttribute("onlyThis"), false));
    truncateField.setSelected(getAttributeValueOrDefault(xmlTreeNode.getAttribute("truncateStorages"), false));

    UIFieldUtil.addChangeListener(variationsField, "variations", xmlTreeNode, createTextFieldListener(xmlTreeNode, "variations", 0, variationsField),
                                  fileEditor.getAttributesPanel().getListenersHolder());
    UIFieldUtil.addChangeListener(tagsField, "tags", xmlTreeNode, createTextFieldListener(xmlTreeNode, "tags", 1, tagsField),
                                  fileEditor.getAttributesPanel().getListenersHolder());
    UIFieldUtil.addChangeListener(activeField, xmlTreeNode, createCheckBoxListener(xmlTreeNode, "active", true),
                                  fileEditor.getAttributesPanel().getListenersHolder());
    UIFieldUtil.addChangeListener(onlyThisField, xmlTreeNode, createCheckBoxListener(xmlTreeNode, "onlyThis", false),
                                  fileEditor.getAttributesPanel().getListenersHolder());
    UIFieldUtil.addChangeListener(truncateField, xmlTreeNode, createCheckBoxListener(xmlTreeNode, "truncateStorages", false),
                                  fileEditor.getAttributesPanel().getListenersHolder());

    Tag<?> tag = getTag();
    super.uiTreeNode = uiTreeNode;
    UIFieldUtil.addFieldValidation(variationsField, "variations", tag);
    UIFieldUtil.addFieldValidation(tagsField, "tags", tag);

    grid.add(activeField);
    grid.add(onlyThisField);
    grid.add(truncateField);

    p.add(tagsField);
    p.add(variationsField);
    p.add(grid);
    return new JBScrollPane(p);
  }

  @Override
  protected JPanel addCommentToComponent(Node xmlNode, JComponent component) {

    JPanel panel = BasicComponentFactory.transparent();
    panel.setLayout(new SpringLayout());
    SpringLayout layout = (SpringLayout)panel.getLayout();
    panel.setPreferredSize(component.getPreferredSize());

    StringBuilder stringBuilder = new StringBuilder();
    Node variationsNode = XMLUtil.findNodeByName("variations", xmlNode, false);
    Node tagsNode = XMLUtil.findNodeByName("tags", xmlNode, false);

    String variations = variationsNode != null ? variationsNode.getTextContent() : "<no variations provided>";
    stringBuilder.append("Variations: ").append(variations).append("\n");

    String tags = tagsNode != null ? tagsNode.getTextContent().trim() : "";
    stringBuilder.append("Tags: ").append(tags);

    Comment comment = new Comment(stringBuilder.toString(), 2, UIConstant.COMMENT_COLUMNS);
    comment.setFont(UIUtil.getLabelFont().deriveFont(Font.PLAIN, FontSize.X_SMALL.getSize()));
    panel.add(comment);
    layout.putConstraint(SpringLayout.NORTH, comment,
                         panel.getPreferredSize().height / 2 - comment.getFont().getSize() * comment.getRows(),
                         SpringLayout.NORTH, panel);

    return panel;
  }

  private Consumer<Boolean> createCheckBoxListener(Element xmlTreeNode,
                                                   String attributeName,
                                                   boolean defaultValue) {
    return selected -> {
      xmlTreeNode.setAttribute(attributeName, String.valueOf(selected));
      if (selected == defaultValue) {
        xmlTreeNode.removeAttribute(attributeName);
      }
    };
  }

  private static boolean getAttributeValueOrDefault(String value, boolean defaultValue) {
    return !value.isBlank() ? Boolean.parseBoolean(value) : defaultValue;
  }

  private static Consumer<String> createTextFieldListener(Element xmlTreeNode,
                                                          String nodeName,
                                                          int index,
                                                          LabeledTextField field) {
    return text -> {
      Node node = XMLUtil.getExistingNodeAtIndex(xmlTreeNode, nodeName, index);
      if (text != null && !text.isBlank()) {
        node.setTextContent(text);
      }
      else {
        xmlTreeNode.removeChild(node);
        FieldValidatorHolder.removeAllFieldValidators(field);
        ScenarioXmlValidator.getInstance().validate(xmlTreeNode.getOwnerDocument());
      }
    };
  }

  private void setupTagsChangedListener(JTextField myTextField, Disposable parentDisposable) {
    MessageBusConnection connection = ApplicationManager.getApplication().getMessageBus().connect(parentDisposable);
    connection.subscribe(ConfigTagsListener.TOPIC, new ConfigTagsListener() {
      @Override
      public void onTagsUpdated() {
        ApplicationManager.getApplication().invokeLater(
          () -> ComponentValidator.getInstance(myTextField).ifPresent(ComponentValidator::revalidate));
      }
    });
  }
}
