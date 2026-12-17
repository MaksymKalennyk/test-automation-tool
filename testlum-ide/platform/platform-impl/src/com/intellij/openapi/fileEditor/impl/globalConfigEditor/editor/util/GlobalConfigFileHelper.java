// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.WriteAction;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context.GlobalConfigContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.event.ConfigTagsListener;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsFileUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.DocumentWriteService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ProgramArgumentsCollector;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.tags.SettingsTagsHolder;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VfsUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.util.JavaXmlDocumentKt;
import com.intellij.util.containers.ContainerUtil;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class GlobalConfigFileHelper {

  private final GlobalConfigContext editorContext;
  private final DocumentWriteService documentWriteService;
  private final ParsingService parsingService;
  private final DocumentBuilder docBuilder = JavaXmlDocumentKt.createDocumentBuilder();

  private static final String NS =
    "http://www.knubisoft.com/testlum/testing/model/global-config";
  private static final String XSI_NS =
    "http://www.w3.org/2001/XMLSchema-instance";
  private static final String SCHEMA_LOCATION =
    "http://www.knubisoft.com/testlum/testing/model/global-config global-config.xsd";

  public GlobalConfigFileHelper(GlobalConfigContext editorContext,
                                DocumentWriteService documentWriteService,
                                ParsingService parsingService) {
    this.editorContext = editorContext;
    this.documentWriteService = documentWriteService;
    this.parsingService = parsingService;
  }

  private Path resourcePath() {
    if (ActiveProjectHolder.getResourcePath() == null) {
      ProgramArgumentsCollector.collectProgramArguments(editorContext.getProject());
    }
    return Path.of(ActiveProjectHolder.getResourcePath());
  }

  private Path scenariosRoot() {
    return resourcePath().resolve(GlobalConfigConstants.SCENARIOS_DIRECTORY);
  }

  private Path envRoot() {
    return resourcePath().resolve(GlobalConfigConstants.ENVIRONMENTS_DIRECTORY);
  }

  private Path globalConfigPath() {
    return resourcePath().resolve(GlobalConfigConstants.GLOBAL_CONFIG_FILE_NAME);
  }

  private Document parseXml(Path path) {
    try {
      return docBuilder.parse(path.toFile());
    } catch (IOException | SAXException e) {
      throw new RuntimeException(e);
    }
  }

  private Element child(Node parent, String name) {
    return (Element) XMLUtil.findNodeByName(name, parent, false);
  }

  private Element existingChild(Node parent, String name) {
    return (Element)UiSettingsNodeHelper.findNodeOrCreate(name, parent);
  }

  private Document loadFreshXml(Path path) {
    VirtualFile vf = LocalFileSystem.getInstance().refreshAndFindFileByIoFile(path.toFile());

    if (vf == null) {
      return parseXml(path);
    }

    com.intellij.openapi.editor.@Nullable Document doc = FileDocumentManager.getInstance().getDocument(vf);
    if (doc != null) {
      String xmlText = doc.getText();
      try {
        return docBuilder.parse(new InputSource(new StringReader(xmlText)));
      }
      catch (SAXException | IOException e) {
        throw new RuntimeException(e);
      }
    }

    vf.refresh(false, false);
    return parseXml(path);
  }

  private List<String> parseTags(String text) {
    return Arrays.stream(text.split(","))
      .map(String::trim)
      .filter(s -> !s.isEmpty())
      .collect(Collectors.toList());
  }

  private String joinTags(List<String> tags) {
    return String.join(",", tags);
  }

  public void saveConfigDocument() {
    documentWriteService.writeDom(parsingService.getDom(), editorContext.getUiDocument());
  }

  private void writeDom(Document doc, com.intellij.openapi.editor.Document fileDoc) {
    documentWriteService.writeDom(doc, fileDoc);
  }

  public List<String> findAllScenariosRelativePaths() {
    return ContainerUtil.map(findAllScenariosPaths(), path -> FileUtils.toRelativeUnixPath(scenariosRoot().relativize(path)));
  }

  private List<Path> findAllScenariosPaths() {
    try (Stream<Path> stream = Files.walk(scenariosRoot())) {
      return stream
        .filter(Files::isRegularFile)
        .filter(p -> p.getFileName().toString().equalsIgnoreCase(FileUtils.SCENARIO_FILE_NAME))
        .collect(Collectors.toList());
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private List<String> readScenarioTags(Path path) {
    Document xml = loadFreshXml(path);
    Element settings = child(xml.getDocumentElement(), TestlumConfigurationTagNamesBundle.message("global.config.settings"));
    Element tagsNode = child(settings, TestlumConfigurationTagNamesBundle.message("global.config.tags"));
    List<String> tagsList = new ArrayList<>();
    if (tagsNode != null) {
      tagsList = parseTags(tagsNode.getTextContent());
    }
    return tagsList;
  }

  /**
   * <a href="https://jira.knubisoft.com/browse/TBE-2604/">
   * Write to DOM and physical file executed during changed of tags to avoid overwriting by another listener#writeToDom#
   *
   */
  private void writeScenarioTags(Path path, List<String> tags) {
    try {
      Document document = IntegrationsFileUtil.getDomDocumentFromPath(path);
      if (document == null || document.getDocumentElement() == null) {
        return;
      }
      Element settings = existingChild(document.getDocumentElement(), TestlumConfigurationTagNamesBundle.message("global.config.settings"));
      Element tagsNode = existingChild(settings, TestlumConfigurationTagNamesBundle.message("global.config.tags"));
      tagsNode.setTextContent(joinTags(tags));

      com.intellij.openapi.editor.Document uiDocument = FileUtils.getDocumentFromPath(path);
      String xmlContent = DOMUtil.getFormatterDocumentContent(document);

      Runnable writeTask = () -> WriteAction.run(() -> uiDocument.setText(StringUtil.convertLineSeparators(xmlContent)));
      if (ApplicationManager.getApplication().isDispatchThread()) {
        writeTask.run();
      } else {
        ApplicationManager.getApplication().invokeLater(writeTask);
      }
      DOMUtil.writeDomIntoFile(document, path, true);
    }
    catch (Exception e) {
      System.err.println("Exception while parsing xml: " + e.getMessage());
    }

  }

  public List<String> findAllScenariosWithTag(String tagName) {
    refreshScenarios();
    return findAllScenariosPaths().stream()
      .filter(path -> readScenarioTags(path).contains(tagName))
      .map(path -> FileUtils.toRelativeUnixPath(scenariosRoot().relativize(path)))
      .collect(Collectors.toList());
  }

  public long countAllScenariosWithTag(String tagName) {
    return findAllScenariosPaths().stream()
      .filter(path -> readScenarioTags(path).contains(tagName))
      .count();
  }

  public void replaceTagInScenarios(String oldTag, String newTag, List<String> paths) {
    paths.forEach(p -> replaceTagInScenario(oldTag, newTag, toFullScenarioPath(p)));
  }

  public void replaceTagInScenario(String oldTag, String newTag, String scenarioPath) {
    Path path = Path.of(scenarioPath);
    List<String> tags = readScenarioTags(path);

    Set<String> uniqueTags = new LinkedHashSet<>();
    for (String tag : tags) {
      if (tag.equals(oldTag)) {
        uniqueTags.add(newTag);
      } else {
        uniqueTags.add(tag);
      }
    }
    writeScenarioTags(path, new ArrayList<>(uniqueTags));
  }

  public void addNewTagToScenarios(String newTag, List<String> paths) {
    for (String p : paths) {
      Path path = Path.of(p);
      List<String> tags = readScenarioTags(path);
      if (!tags.contains(newTag)) {
        List<String> updated = new ArrayList<>(tags);
        updated.add(newTag);
        writeScenarioTags(path, updated);
      }
    }
  }

  public void removeTagFromAllScenarios(String tagName) {
    for (Path path : findAllScenariosPaths()) {
      removeTagFromScenario(tagName, path);
    }
  }

  public void removeTagFromScenario(String tagName, Path scenarioPath) {
    List<String> tags = readScenarioTags(scenarioPath);

    if (tags.contains(tagName)) {
      List<String> updated = new ArrayList<>(tags);
      updated.remove(tagName);
      writeScenarioTags(scenarioPath, updated);
    }
  }

  public void updateSettingsTagsHolder(String oldTag, String newTag) {
    List<String> currentTags = new ArrayList<>(SettingsTagsHolder.getTags());
    if (oldTag != null) {
      currentTags.remove(oldTag);
    }
    if (!currentTags.contains(newTag) && newTag != null) {
      currentTags.add(newTag);
    }
    SettingsTagsHolder.setTags(currentTags);
  }

  public List<String> findAllEnvRelativePaths() {
    refreshEnvConfigs();
    return findAllEnvsPaths().stream()
      .map(path -> FileUtils.toRelativeUnixPath(envRoot().relativize(path)))
      .collect(Collectors.toList());
  }

  private List<Path> findAllEnvsPaths() {
    try (Stream<Path> stream = Files.walk(envRoot(), 1)) {
      return stream
        .filter(Files::isDirectory)
        .filter(path -> !path.equals(envRoot()))
        .collect(Collectors.toList());
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private Path getEnvFolderPath(String envName) {
    return findAllEnvsPaths().stream()
      .filter(p -> p.getFileName().toString().equals(envName))
      .findFirst()
      .orElse(null);
  }

  private void createEnvDirectory(String envName) {
    Path newEnv = envRoot().resolve(envName);
    if (!Files.exists(newEnv)) {
      try {
        Files.createDirectory(newEnv);
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
  }

  private void createEnvFiles(String envName) {
    Path dir = envRoot().resolve(envName);

    createFileIfNotExist(dir.resolve(GlobalConfigConstants.UI_SETTINGS_FILE_NAME));
    createFileIfNotExist(dir.resolve(GlobalConfigConstants.INTEGRATION_SETTINGS_FILE_NAME));
  }

  private void createFileIfNotExist(Path file) {
    if (!Files.exists(file)) {
      try {
        Files.createFile(file);
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
  }

  private void copyEnvConfigs(Path from, Path to) {
    copyConfig(from, to, GlobalConfigConstants.UI_SETTINGS_FILE_NAME);
    copyConfig(from, to, GlobalConfigConstants.INTEGRATION_SETTINGS_FILE_NAME);
  }

  private void copyConfig(Path fromDir, Path toDir, String fileName) {
    Path src = fromDir.resolve(fileName);
    Path dest = toDir.resolve(fileName);

    Document xml = loadFreshXml(src);
    com.intellij.openapi.editor.Document destDoc = FileUtils.getDocumentFromPath(dest);

    writeDom(xml, destDoc);
  }

  public void copyEnvironment(String fromEnvName, String newEnvName) {
    createEnvDirectory(newEnvName);
    createEnvFiles(newEnvName);

    Path to = getEnvFolderPath(newEnvName);

    if (fromEnvName == null) {
      createDefaultConfigs(to);
      return;
    }

    Path from = getEnvFolderPath(fromEnvName);

    copyEnvConfigs(from, to);
  }

  private void createDefaultConfigs(Path envDir) {
    writeDefaultConfig(
      envDir.resolve(GlobalConfigConstants.UI_SETTINGS_FILE_NAME),
      "uiConfig"
    );

    writeDefaultConfig(
      envDir.resolve(GlobalConfigConstants.INTEGRATION_SETTINGS_FILE_NAME),
      "integrations"
    );
  }

  private void writeDefaultConfig(Path file, String rootTagName) {
    Document doc = createDefaultDocument(rootTagName);
    writeDom(doc, FileUtils.getDocumentFromPath(file));
  }

  private Document createDefaultDocument(String rootTagName) {
    try {
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      factory.setNamespaceAware(true);

      Document doc = factory.newDocumentBuilder().newDocument();

      Element root = doc.createElementNS(NS, rootTagName);
      root.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns", NS);
      root.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:xsi", XSI_NS);
      root.setAttributeNS(XSI_NS, "xsi:schemaLocation", SCHEMA_LOCATION);

      root.appendChild(doc.createTextNode("\n"));

      doc.appendChild(root);
      return doc;
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public void renameEnvFolder(String previousEnvName, String newEnvName) {
    Path oldPath = envRoot().resolve(previousEnvName);
    try {
      VirtualFile oldFolder = VfsUtil.findFile(oldPath, true);
      if (oldFolder == null) {
        return;
      }
      WriteAction.run(() -> {
        oldFolder.rename(this, newEnvName);
      });
    } catch (FileAlreadyExistsException e) {

    } catch (IOException e) {
      System.err.println("Cannot rename " + previousEnvName + " to " + newEnvName + " because " + e.getMessage());
    }
  }

  public void removeEnvFolder(String envName) {
    if (StringUtil.isEmptyOrSpaces(envName)) {
      return;
    }
    try {
      Files.walk(envRoot().resolve(envName))
        .sorted(Comparator.reverseOrder())
        .forEach(path -> {
          try {
            Files.delete(path);
          } catch (IOException e) {
            throw new RuntimeException(e);
          }
        });
    } catch (IOException e) {

    }
  }

  public List<String> getAllTagsFromGlobalConfig() {

    VirtualFile globalConfigVf = VfsUtil.findFile(globalConfigPath(), true);
    if (globalConfigVf != null) {
      globalConfigVf.refresh(false, true);
    }

    Document xml = parsingService.getDom();
      //parseXml(globalConfigPath());
    Element root = xml.getDocumentElement();
    Element runByTag = child(root, TestlumConfigurationTagNamesBundle.message("global.config.run.scenarios.by.tag"));

    List<String> tags = new ArrayList<>();
    NodeList list = runByTag.getChildNodes();

    for (int i = 0; i < list.getLength(); i++) {
      Node node = list.item(i);
      if (node.getNodeType() == Node.ELEMENT_NODE &&
          TestlumConfigurationTagNamesBundle.message("global.config.tag").equals(node.getNodeName())) {

        String name = node.getAttributes()
            .getNamedItem(TestlumConfigurationTagNamesBundle.message("global.config.name"))
            .getTextContent();

        tags.add(name);
      }
    }
    return tags;
  }

  public void refreshEnvConfigs() {
    VfsUtil.markDirtyAndRefresh(
      true,
      true,
      false,
      envRoot().toFile()
    );
  }

  public void refreshScenarios() {
    VfsUtil.markDirtyAndRefresh(
      true,
      true,
      false,
      scenariosRoot().toFile()
    );
    ApplicationManager.getApplication().getMessageBus()
      .syncPublisher(ConfigTagsListener.TOPIC)
      .onTagsUpdated();
  }

  public String toFullScenarioPath(String shortPath) {
    return String.format(ActiveProjectHolder.getResourcePath() + GlobalConfigConstants.SCENARIOS_PATH_FORMAT,
                         shortPath.trim());
  }
}
