package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.parser;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.holder.UsedLocatorsContextHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util.DocumentUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util.FilesUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LocatorDefinitionCollector {

  private static final String COMPONENT_DIRECTORY_NAME = "component";
  private static final String PAGES_DIRECTORY_NAME = "pages";
  private static final String LOCATORS_FILE_EXTENSION = ".xml";

  private static final String COMPONENT_FILE_ATTRIBUTE_NAME = "component";

  private static final String LOCATOR_VALUES_BY_ID_XPATH_EXPRESSION = "//*[@locatorId='%s']//*";
  private static final String INCLUDED_COMPONENTS_XPATH_EXPRESSION = "//include";
  private static final UsedLocatorsContextHolder LOCATOR_CONTEXT = UsedLocatorsContextHolder.getInstance();

  private static final Predicate<SimpleLocatorEntry> LOCATORS_IN_FILES_PREDICATE = entry -> entry.getStrategy().equals("locatorId");

  public static Set<SimpleLocatorEntry> collectLocatorsDefinitions(final DocumentBuilderFactory factory,
                                                                   final Map<Path, List<SimpleLocatorEntry>> locatorsInUse,
                                                                   final Path locatorsDirPath) {
    Set<SimpleLocatorEntry> locatorsDefinedInPlace = new HashSet<>();
    Set<LocatorEntryWithLocatorId> normalizedLocatorsDefinedInFiles = new HashSet<>();
    for (Map.Entry<Path, List<SimpleLocatorEntry>> entry : locatorsInUse.entrySet()) {
      Set<SimpleLocatorEntry> simpleLocatorEntries = computeLocatorsDefinedInPlace(entry.getValue());
      locatorsDefinedInPlace.addAll(simpleLocatorEntries);
      LOCATOR_CONTEXT.putDefinedInPlaceLocators(entry.getKey(), simpleLocatorEntries);

      Set<LocatorEntryWithLocatorId> locatorsDefinedInFiles = computeLocatorsDefinedInFiles(entry.getValue());
      normalizedLocatorsDefinedInFiles
        .addAll(collectLocatorValuesFromFiles(factory, locatorsDirPath, locatorsDefinedInFiles, entry.getKey()));
    }

    return Stream.concat(locatorsDefinedInPlace.stream(), normalizedLocatorsDefinedInFiles.stream())
      .collect(Collectors.toSet());
  }

  private static Set<SimpleLocatorEntry> computeLocatorsDefinedInPlace(final List<SimpleLocatorEntry> locatorsInUse) {
    return filterLocatorEntries(locatorsInUse, LOCATORS_IN_FILES_PREDICATE.negate());
  }

  private static Set<LocatorEntryWithLocatorId> computeLocatorsDefinedInFiles(final List<SimpleLocatorEntry> locatorsInUse) {
    return filterLocatorEntries(locatorsInUse, LOCATORS_IN_FILES_PREDICATE)
      .stream()
      .map(simpleEntry ->
             new LocatorEntryWithLocatorId(simpleEntry.getValue(), simpleEntry.getStrategy(), simpleEntry.getValue())
      )
      .collect(Collectors.toSet());
  }

  private static Set<SimpleLocatorEntry> filterLocatorEntries(final List<SimpleLocatorEntry> locatorsInUse,
                                                              final Predicate<SimpleLocatorEntry> filter) {
    return locatorsInUse.stream()
      .filter(filter)
      .collect(Collectors.toSet());
  }

  private static Set<LocatorEntryWithLocatorId> collectLocatorValuesFromFiles(final DocumentBuilderFactory factory,
                                                                              final Path locatorsDirPath,
                                                                              final Set<LocatorEntryWithLocatorId> locatorsDefinedInFiles,
                                                                              final Path scenarioPath) {
    Path pagesDirPath = FilesUtil.buildPath(locatorsDirPath.toString(), PAGES_DIRECTORY_NAME);
    List<Path> pagePaths = FilesUtil.findFilesRecursivelyWithinDirectoryByExtension(pagesDirPath, LOCATORS_FILE_EXTENSION);
    return pagePaths.stream()
      .map(path -> parseSinglePageFile(
        factory, path, extractLocatorAttributeValuesForSpecificFile(path, locatorsDefinedInFiles),
        locatorsDirPath, scenarioPath
      ))
      .flatMap(Set::stream)
      .collect(Collectors.toSet());
  }

  private static Set<LocatorEntryWithLocatorId> parseSinglePageFile(final DocumentBuilderFactory factory,
                                                                    final Path pageFilePath,
                                                                    final Set<String> locatorAttributeValues,
                                                                    final Path locatorsDirPath,
                                                                    final Path scenarioPath) {
    try {
      DocumentBuilder builder = factory.newDocumentBuilder();
      Document domDocument = builder.parse(pageFilePath.toFile());
      domDocument.getDocumentElement().normalize();

      Set<LocatorEntryWithLocatorId> entries = new HashSet<>();
      for (String locatorAttributeValue : locatorAttributeValues) {
        entries.addAll(
          extractLocatorValues(factory, domDocument, locatorAttributeValue, locatorsDirPath, pageFilePath, scenarioPath)
        );
      }

      return entries;
    }
    catch (final Exception ignored) {
      return Collections.emptySet();
    }
  }

  private static Set<LocatorEntryWithLocatorId> extractLocatorValues(final DocumentBuilderFactory factory,
                                                                     final Document domDocument,
                                                                     final String locatorAttributeValue,
                                                                     final Path locatorsDirPath,
                                                                     final Path pageFilePath,
                                                                     final Path scenarioFilePath) {

    String locatorId = FilesUtil.computeLocatorIdFromLocatorAttribute(locatorAttributeValue);
    String xpathExpression = String.format(LOCATOR_VALUES_BY_ID_XPATH_EXPRESSION, locatorId);
    NodeList locatorValueNodes = DocumentUtil.findNodeListByXpathExpression(domDocument, xpathExpression);

    if (locatorValueNodes.getLength() == 0) {
      Set<LocatorEntryWithLocatorId> entries = parseComponentFiles(factory, domDocument, locatorsDirPath, locatorId, locatorAttributeValue);
      LOCATOR_CONTEXT.putDefinedInFilesLocators(scenarioFilePath, pageFilePath, entries);
      return entries;
    }

    Set<LocatorEntryWithLocatorId> entries = new HashSet<>();
    for (int i = 0; i < locatorValueNodes.getLength(); i++) {
      Node locatorValue = locatorValueNodes.item(i);
      entries.add(new LocatorEntryWithLocatorId(locatorValue.getTextContent(), locatorValue.getNodeName(), locatorAttributeValue));
    }
    LOCATOR_CONTEXT.putDefinedInFilesLocators(scenarioFilePath, pageFilePath, entries);
    return entries;
  }

  private static Set<LocatorEntryWithLocatorId> parseComponentFiles(final DocumentBuilderFactory factory,
                                                                    final Document pageDomDocument,
                                                                    final Path locatorsDirPath,
                                                                    final String locatorId,
                                                                    final String locatorAttributeValue) {
    NodeList includedComponents = DocumentUtil.findNodeListByXpathExpression(pageDomDocument, INCLUDED_COMPONENTS_XPATH_EXPRESSION);
    Set<LocatorEntryWithLocatorId> entries = new HashSet<>();
    for (int i = 0; i < includedComponents.getLength(); i++) {
      Element includedComponent = (Element)includedComponents.item(i);
      String componentFileName = includedComponent.getAttribute(COMPONENT_FILE_ATTRIBUTE_NAME);
      Path componentFilePath = FilesUtil.buildPath(locatorsDirPath.toString(), COMPONENT_DIRECTORY_NAME, componentFileName);
      entries.addAll(parseSingleComponentFile(factory, componentFilePath, locatorId, locatorAttributeValue));
    }
    return entries;
  }

  private static Collection<LocatorEntryWithLocatorId> parseSingleComponentFile(final DocumentBuilderFactory factory,
                                                                                final Path componentFilePath,
                                                                                final String locatorId,
                                                                                final String locatorAttributeValue) {
    try {
      DocumentBuilder builder = factory.newDocumentBuilder();
      Document domDocument = builder.parse(componentFilePath.toFile());
      domDocument.getDocumentElement().normalize();

      String xpathExpression = String.format(LOCATOR_VALUES_BY_ID_XPATH_EXPRESSION, locatorId);
      NodeList locatorValueNodes = DocumentUtil.findNodeListByXpathExpression(domDocument, xpathExpression);

      Set<LocatorEntryWithLocatorId> entries = new HashSet<>();

      for (int i = 0; i < locatorValueNodes.getLength(); i++) {
        Node locatorValue = locatorValueNodes.item(i);
        entries.add(new LocatorEntryWithLocatorId(locatorValue.getTextContent(), locatorValue.getNodeName(), locatorAttributeValue));
      }

      return entries;
    }
    catch (final Exception ignored) {
      return Collections.emptySet();
    }
  }

  private static Set<String> extractLocatorAttributeValuesForSpecificFile(final Path processingLocatorFilePath,
                                                                          final Set<LocatorEntryWithLocatorId> locatorsDefinedInFiles) {
    String locatorFileName = FilesUtil.getFileNameWithoutExtension(processingLocatorFilePath);
    return locatorsDefinedInFiles.stream()
      .map(entry -> entry.getValue())
      .filter(locatorAttribute -> locatorFileName.equals(FilesUtil.computeFileNameFromLocatorAttribute(locatorAttribute)))
      .collect(Collectors.toSet());
  }
}
