// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.integrations;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.text.Strings;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.tags.SettingsTagHandler.GLOBAL_CONFIG_FILE_FALLBACK;

@Service(Service.Level.PROJECT)
public final class IntegrationXmlDataCollector {

  private static final String INTEGRATION_CONFIG_FILE = "integration.xml";

  private Path resourcesFolderPath;

  public Element parseGlobalConfigFileForActiveEnvNode(Project project) {
    Path globalConfigPath = getGlobalConfigPath();
    if (globalConfigPath == null || globalConfigPath.toString().isEmpty()) {
      globalConfigPath = Path.of(ActiveProjectHolder.getResourcePath(), GLOBAL_CONFIG_FILE_FALLBACK);
    }
    try {
      findResourcesFolderPath(globalConfigPath);
      Document globalConfigDocument = DOMUtil.parseStringIntoDocument(Files.readString(globalConfigPath));
      Node environments = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.environments"), globalConfigDocument.getDocumentElement(), true);
      for (Element node : XMLUtil.getChildElements(environments)) {
        if ("true".equals(node.getAttribute(TestlumAttributeNamesBundle.message("attribute.enabled")))) {
          return node;
        }
      }
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
    }
    return null;
  }

  private void findResourcesFolderPath(Path globalConfigPath) {
    VirtualFile globalConfigFile = FileUtils.getVirtualFileRepresentationFromPath(globalConfigPath);
    if (globalConfigFile != null) {
      resourcesFolderPath = globalConfigFile.getParent().toNioPath();
    }
  }

  private static Path getGlobalConfigPath() {
    return ActiveProjectHolder.getGlobalConfigPath();
  }

  public void parseIntegrationXmlFile(Element currentEnvNode) {
    String currentEnvFolderName = currentEnvNode.getAttribute(TestlumAttributeNamesBundle.message("attribute.folder"));
    if (Strings.isNotEmpty(currentEnvFolderName)) {
      Optional<Path> envDirectory = Optional.ofNullable(FileUtils.findDirectory(resourcesFolderPath, currentEnvFolderName));
      envDirectory.ifPresent(env -> {
        try {
          iterateAndProcessIntegrationsFile(env);
        }
        catch (Exception e) {
          System.err.println(e.getMessage());
        }
      });
    }
  }

  private void iterateAndProcessIntegrationsFile(Path env) throws IOException {
    try (Stream<Path> walk = Files.walk(env)) {
      walk.filter(Files::isRegularFile)
        .filter(file -> INTEGRATION_CONFIG_FILE.equals(file.getFileName().toString()))
        .map(path -> path.toFile())
        .forEach(file -> collectIntegrationParentTagsWithChildTags(file));
    }
  }

  public void collectIntegrationParentTagsWithChildTags(File file) {
    try {
      Document parsedDoc = DOMUtil.parseStringIntoDocument(Files.readString(file.toPath()));
      if (parsedDoc != null) {
        Element rootElement = parsedDoc.getDocumentElement();
        List<Element> allIntegrationParentNodes = XMLUtil.getChildElements(rootElement);
        for (Element element : allIntegrationParentNodes) {
          if (element.getNodeType() == Node.ELEMENT_NODE) {
            IntegrationsMapHolder.put(element.getLocalName(), XMLUtil.getChildElements(element));
          }
        }
      }
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
    }
  }
}
