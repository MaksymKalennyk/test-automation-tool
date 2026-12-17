// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator;

import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

public class NodeCreator {

  public static Node createNewTagNode(String tagName, Document dom) {
    Element newTag = dom.createElement(TestlumConfigurationTagNamesBundle.message("global.config.tag"));
    Attr newTagEnabled = dom.createAttribute(TestlumConfigurationTagNamesBundle.message("config.enabled"));
    newTagEnabled.setTextContent("false");
    Attr newTagName = dom.createAttribute(TestlumConfigurationTagNamesBundle.message("global.config.name"));
    newTagName.setTextContent(tagName);
    newTag.setAttributeNode(newTagEnabled);
    newTag.setAttributeNode(newTagName);
    Node runByTagNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("global.config.run.scenarios.by.tag"),
                                              dom.getDocumentElement(), false);
    runByTagNode.appendChild(newTag);
    return newTag;
  }

  public static Node createNewEnvNode(String folder, String threads, Document dom) {
    Element newEnv = dom.createElement(TestlumConfigurationTagNamesBundle.message("global.config.env"));
    Attr newEnvEnabled = dom.createAttribute(TestlumConfigurationTagNamesBundle.message("config.enabled"));
    newEnvEnabled.setTextContent("false");
    Attr newEnvFolder = dom.createAttribute(TestlumConfigurationTagNamesBundle.message("global.config.env.folder"));
    newEnvFolder.setTextContent(folder);
    newEnv.setAttributeNode(newEnvEnabled);
    newEnv.setAttributeNode(newEnvFolder);
    if (StringUtils.isNotBlank(threads)) {
      Attr newEnvThreads = dom.createAttribute(TestlumConfigurationTagNamesBundle.message("global.config.env.threads"));
      newEnvThreads.setTextContent(threads);
      newEnv.setAttributeNode(newEnvThreads);
    }
    Node environmentsNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("global.config.environments"),
                                                  dom.getDocumentElement(), false);
    environmentsNode.appendChild(newEnv);
    return newEnv;
  }

  public static void createVaultNodes(Node vaultNode, Document dom, Element elem) {
    Node vaultHost = dom.createElement(TestlumConfigurationTagNamesBundle.message("global.config.host"));
    Node vaultPort = dom.createElement(TestlumConfigurationTagNamesBundle.message("global.config.port"));
    Node vaultScheme = dom.createElement(TestlumConfigurationTagNamesBundle.message("global.config.scheme"));
    Node vaultToken = dom.createElement(TestlumConfigurationTagNamesBundle.message("global.config.token"));

    vaultNode.appendChild(vaultHost);
    vaultNode.appendChild(vaultPort);
    vaultNode.appendChild(vaultScheme);
    vaultNode.appendChild(vaultToken);

    elem.appendChild(vaultNode);
  }
}
