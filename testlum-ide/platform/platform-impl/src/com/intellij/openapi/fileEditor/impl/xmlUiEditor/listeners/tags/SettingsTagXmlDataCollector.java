// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.tags;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.application.TransactionGuard;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SettingsTagXmlDataCollector {

  /**
   * Collects all tags stated in {@code <runScenariosByTag>} tag
   * from global configuration file by retrieving values
   * of attribute {@code name} for each {@code <tag>} tag
   *
   * @param globalConfigPath path to global configuration file
   * @return list of all found tags inside {@code <runScenariosByTag>} tag
   * from global configuration passed as {@code globalConfigPath}
   */
  public static List<String> retrieveTagsFromGlobalConfig(Path globalConfigPath) {
    saveAndGetConfigFile(globalConfigPath);
    File globalConfig = new File(globalConfigPath.toAbsolutePath().toString());
    List<String> settingsTags = new ArrayList<>();

    if (!globalConfig.exists()) {
      return Collections.emptyList();
    }

    try {
      Document document = XMLUtil.getDocument(globalConfig);
      Node runScenariosByTag = XMLUtil.findNodeByName("runScenariosByTag", document.getDocumentElement(), true);
      if (runScenariosByTag == null) {
        return Collections.emptyList();
      }
      populateSettingsTags(runScenariosByTag.getChildNodes(), settingsTags);
    } catch (Exception e) {
      System.err.println(e.getMessage());
    }

    return settingsTags;
  }

  private static void populateSettingsTags(NodeList tags, List<String> settingsTags) {
    for (int i = 0; i < tags.getLength(); i++) {
      Node tag = tags.item(i);
      if (tag instanceof Element) {
        settingsTags.add(XMLUtil.getNodeAttributeValue(tag, "name"));
      }
    }
  }

  private static void saveAndGetConfigFile(Path globalConfigPath) {
    if (!SwingUtilities.isEventDispatchThread()) {
      ApplicationManager.getApplication().invokeAndWait(() -> {
        try {
          TransactionGuard.getInstance().submitTransactionAndWait(() -> {
            FileUtils.saveAndGetFile(globalConfigPath).getPath();
          });
        } catch (Exception e) {
          e.printStackTrace();
        }
      }, ModalityState.defaultModalityState());
    } else {
      FileUtils.saveAndGetFile(globalConfigPath).getPath();
    }
  }
}
