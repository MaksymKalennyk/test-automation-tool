// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.dto.ReportNodes;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.util.containers.ContainerUtil;
import org.w3c.dom.Attr;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.util.List;

public class NodeHelper {

  public static ReportNodes extracReportNodes(Element root) {
    Node reportNode = XMLUtil.getExistingNode(root, TestlumConfigurationTagNamesBundle.message("global.config.report"));
    Node extentReportsNode = XMLUtil.getExistingNode(reportNode, TestlumConfigurationTagNamesBundle.message("global.config.report.extent"));

    Node projectNameNode = findAttributeOrCreate(extentReportsNode, TestlumConfigurationTagNamesBundle.message("global.config.report.project.name"),
                                                 ActiveProjectHolder.getActiveProject().getName());
    Node onlyFailedNode = findAttributeOrCreate(extentReportsNode, TestlumConfigurationTagNamesBundle.message("global.config.only.failed"),
                                                GlobalConfigConstants.BOOLEAN_ATTRIBUTE_VALUE_DEFAULT);

    Node htmlNode = XMLUtil.getExistingNode(extentReportsNode, TestlumConfigurationTagNamesBundle.message("global.config.report.html"));
    Node htmlEnabledNode = findAttributeOrCreate(htmlNode, TestlumConfigurationTagNamesBundle.message("config.enabled"),
                                                 GlobalConfigConstants.BOOLEAN_ATTRIBUTE_VALUE_DEFAULT);

    Node klovReport = XMLUtil.getExistingNode(extentReportsNode, TestlumConfigurationTagNamesBundle.message("global.config.report.klov"));
    Node mongoDBNode = XMLUtil.getExistingNode(klovReport, TestlumConfigurationTagNamesBundle.message("global.config.report.mongodb"));
    Node mongoHostNode = findAttributeOrCreate(mongoDBNode, TestlumConfigurationTagNamesBundle.message("global.config.host"),
                                               GlobalConfigConstants.MONGO_DB_HOST_DEFAULT);
    Node mongoPortNode = findAttributeOrCreate(mongoDBNode, TestlumConfigurationTagNamesBundle.message("global.config.port"),
                                               GlobalConfigConstants.MONGO_DB_PORT_DEFAULT);
    Node klovServerNode = XMLUtil.getExistingNode(klovReport, TestlumConfigurationTagNamesBundle.message("global.config.report.klov.server"));
    Node klovServerUrlNode = findAttributeOrCreate(klovServerNode, TestlumConfigurationTagNamesBundle.message("global.config.url"),
                                                   GlobalConfigConstants.KLOV_REPORT_HOST_DEFAULT);
    Node klovReportEnabledNode = findAttributeOrCreate(klovReport, TestlumConfigurationTagNamesBundle.message("config.enabled"),
                                                       GlobalConfigConstants.BOOLEAN_ATTRIBUTE_VALUE_DEFAULT);

    return new ReportNodes(
      projectNameNode,
      onlyFailedNode,
      htmlEnabledNode,
      mongoHostNode,
      mongoPortNode,
      klovServerUrlNode,
      klovReportEnabledNode
    );
  }

  public static Node findAttributeOrCreate(Node parent, String attributeName, String defaultValue) {
    Node attribute = parent.getAttributes().getNamedItem(attributeName);
    if (attribute == null) {
      attribute = createAttributeWithDefaultValue(parent, attributeName, defaultValue);
    }
    return attribute;
  }

  public static Node createAttributeWithDefaultValue(Node parent, String attributeName, String defaultValue) {
    Node attribute = parent.getOwnerDocument().createAttribute(attributeName);
    ((Element)parent).setAttributeNode((Attr)attribute);
    attribute.setTextContent(defaultValue);
    return attribute;
  }

  public static List<String> getAllEnvs(Element dom) {
    return ContainerUtil.map(
      XMLUtil.findNodesByName(TestlumConfigurationTagNamesBundle.message("global.config.env"), dom, true),
      node -> node
        .getAttributes()
        .getNamedItem(TestlumConfigurationTagNamesBundle.message("global.config.env.folder"))
        .getTextContent());
  }

  public static List<String> getAllTagNames(Element dom) {
    return ContainerUtil.map(
      XMLUtil.findNodesByName(TestlumConfigurationTagNamesBundle.message("global.config.tag"), dom, true),
      node -> node
        .getAttributes()
        .getNamedItem(TestlumConfigurationTagNamesBundle.message("global.config.name"))
        .getTextContent());
  }
}
