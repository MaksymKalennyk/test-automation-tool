// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FieldFiller;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel.PanelListenersHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.Comment;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.AbstractTagRenderer;
import com.intellij.openapi.options.FontSize;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.UIUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class OverviewRenderer extends AbstractTagRenderer {

  @Override
  public Tag<?> getTag() {
    return TagHolder.getTags().get("overview");
  }

  @Override
  public Component createAttributesComponent(DefaultMutableTreeNode uiTreeNode) {
    this.uiTreeNode = uiTreeNode;
    JComponent p = BasicComponentFactory.transparent();
    p.setLayout(UIConstant.Layout.VERTICAL_LAYOUT);

    LabeledTextField descriptionField = new LabeledTextField("Description*");
    LabeledTextField nameField = new LabeledTextField("Name*");
    LabeledTextField developerField = new LabeledTextField("Developer");
    LabeledTextField jiraField = new LabeledTextField("Jira");
    LabeledTextField linkField = new LabeledTextField("Link");

    Element xmlNode = fileEditor.getXmlNodeByUiNode(uiTreeNode);
    Node descriptionNode = XMLUtil.findNodeByName("description", xmlNode, false);
    Node nameNode = XMLUtil.findNodeByName("name", xmlNode, false);
    Node devNode = XMLUtil.findNodeByName("developer", xmlNode, false);
    Node jiraNode = XMLUtil.findNodeByName("jira", xmlNode, false);
    Node linkNode = XMLUtil.findNodeByName("link", xmlNode, false);

    FieldFiller.populateFields(new HashMap<>() {{
      put(descriptionField, descriptionNode);
      put(nameField, nameNode);
      put(developerField, devNode);
      put(jiraField, jiraNode);
      put(linkField, linkNode);
    }});

    PanelListenersHolder listenerHolder = fileEditor.getAttributesPanel().getListenersHolder();
    UIFieldUtil.addChangeListener(descriptionField, "description", xmlNode, createListener(xmlNode, "description", true), listenerHolder);
    UIFieldUtil.addChangeListener(nameField, "name", xmlNode, createListener(xmlNode, "name", true), listenerHolder);
    UIFieldUtil.addChangeListener(developerField, "developer", xmlNode, createListener(xmlNode, "developer", false), listenerHolder);
    UIFieldUtil.addChangeListener(jiraField, "jira", xmlNode, createListener(xmlNode, "jira", false), listenerHolder);
    UIFieldUtil.addChangeListener(linkField, "link", xmlNode, createListener(xmlNode, "link", false), listenerHolder);

    Tag<?> tag = getTag();
    UIFieldUtil.addFieldValidation(descriptionField, "description", tag);
    UIFieldUtil.addFieldValidation(nameField, "name", tag);
    UIFieldUtil.addFieldValidation(developerField, "developer", tag);
    UIFieldUtil.addFieldValidation(jiraField, "jira", tag);
    UIFieldUtil.addFieldValidation(linkField, "link", tag);

    p.add(descriptionField);
    p.add(nameField);
    p.add(developerField);
    p.add(jiraField);
    p.add(linkField);
    return new JBScrollPane(p);
  }

  private Consumer<String> createListener(Element parentNode, String nodeName, boolean isRequired) {
    return text -> {
      Node node = XMLUtil.getExistingNode(parentNode, nodeName);
      if (text != null) {
        if(text.isEmpty() && !isRequired){
          parentNode.removeChild(node);
        } else {
          node.setTextContent(text);
        }
      }
      else if (!isRequired) {
        parentNode.removeChild(node);
      }
    };
  }

  @Override
  protected JPanel addCommentToComponent(Node xmlNode, JComponent component) {
    List<String> names =  List.of("name", "description", "developer");
    Map<String, String> map = populateNodeValues((Element)xmlNode);
    JPanel panel = BasicComponentFactory.transparent();
    panel.setLayout(new SpringLayout());
    SpringLayout layout = (SpringLayout)panel.getLayout();
    panel.setPreferredSize(component.getPreferredSize());
    StringBuilder stringBuilder = new StringBuilder();
    int addedRows = 0;
    for (int i = 0; i < names.size(); i++) {
      String name = names.get(i);
      if (map.containsKey(name)) {
        String propertyName = StringUtil.capitalize(name);
        stringBuilder.append(propertyName).append(": ").append(map.get(name)).append("\n");
        addedRows++;
      }
    }
    stringBuilder.setLength(stringBuilder.lastIndexOf("\n"));
    Comment comment = new Comment(stringBuilder.toString(), addedRows, 50);
    comment.setFont(UIUtil.getLabelFont().deriveFont(Font.PLAIN, FontSize.X_SMALL.getSize()));
    panel.add(comment);
    layout.putConstraint(SpringLayout.NORTH, comment, panel.getPreferredSize().height / 2 - comment.getFont().getSize() * addedRows, SpringLayout.NORTH, panel);
    return panel;
  }

  private Map<String, String> populateNodeValues(Element element) {
    Map<String, String> map = new LinkedHashMap<>();
    XMLUtil.getElementNodes(element).forEach(node -> {
      map.put(node.getNodeName(), node.getTextContent());
    });
    return map;
  }
}
