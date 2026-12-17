// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.settingsTag;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Retrieves information from default Testlum run configuration which is stored
 * in {@code workspace.xml} file inside {@code .idea} dir by default
 */
public class WorkspaceFileParser {

  private static final String DEFAULT_TESTLUM_RUN_CONFIG_NAME = "Testlum";
  private static final String JAR_RUN_CONFIG_TYPE = "JarApplication";
  private static final String RUN_MANAGER = "RunManager";
  private static final String PROGRAM_PARAMETERS = "PROGRAM_PARAMETERS";
  private static final String PARAMS_DELIMITER = " ";
  private static final String KEY_VALUE_PARAM_DELIMITER = "=";

  /**
   * Retrieves program arguments which are passed to default run configuration
   * for Testlum (this run configuration has name {@code Testlum})
   * as a key-value pairs from file passed as a {@code workspaceFile} parameter
   *
   * @param workspaceFile file representation of {@code workspace.xml} file which contains
   *                      settings for saved run configurations
   * @return map of program arguments' names to their values which are passed
   * to default Testlum run configuration
   */
  public static Map<String, String> parseProgramArguments(File workspaceFile) {
    Map<String, String> programArguments = new HashMap<>();
    try {
      Document document = XMLUtil.getDocument(workspaceFile);
      List<Node> components = XMLUtil.findNodesByName("component", document.getDocumentElement(), true);
      Node runManagerNode = findRunManagerNode(components);
      Node configuration = findDefaultConfiguration(runManagerNode);
      String parameters = retrieveProgramParameters(configuration);
      for (String keyValuePair : parameters.split(PARAMS_DELIMITER)) {
        String[] keyValues = keyValuePair.split(KEY_VALUE_PARAM_DELIMITER);
        programArguments.put(keyValues[0], keyValues[1]);
      }
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
    }
    return programArguments;
  }

  private static Node findDefaultConfiguration(Node runManagerNode) {
    return XMLUtil.findNodesByName("configuration", runManagerNode, false).stream()
      .filter(config -> DEFAULT_TESTLUM_RUN_CONFIG_NAME.equals(XMLUtil.getNodeAttributeValue(config, "name"))
                        && JAR_RUN_CONFIG_TYPE.equals(XMLUtil.getNodeAttributeValue(config, "type")))
      .findFirst()
      .orElseThrow(() -> new RuntimeException(String.format("Configuration with name [%s] not found", DEFAULT_TESTLUM_RUN_CONFIG_NAME)));
  }

  private static Node findRunManagerNode(List<Node> components) {
    return components.stream()
      .filter(component -> RUN_MANAGER.equals(XMLUtil.getNodeAttributeValue(component, "name")))
      .findFirst()
      .orElseThrow(() -> new RuntimeException("RunManager not found"));
  }

  private static String retrieveProgramParameters(Node configuration) {
    Node parametersNode = XMLUtil.findNodesByName("option", configuration, false).stream()
      .filter(option -> PROGRAM_PARAMETERS.equals(XMLUtil.getNodeAttributeValue(option, "name")))
      .findFirst()
      .orElseThrow(() -> new RuntimeException("Program parameters are not defined in target run configuration"));
    return XMLUtil.getNodeAttributeValue(parametersNode, "value");
  }
}
