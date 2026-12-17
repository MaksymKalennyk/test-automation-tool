// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.locator;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Utility class responsible for parsing locator files within a project directory.
 * This class provides methods to find locator IDs from XML files in "component" and "pages" folders,
 * as well as to handle the merging of locators from components included in page files.
 */
public class LocatorFilesParser {

  private static final String COMPONENT_FOLDER = "component";
  private static final String PAGES_FOLDER = "pages";

  /**
   * Finds all locator IDs within the "locators" directory in the project.
   * It looks for locator files in the "component" and "pages" folders, parses the XML files, and
   * returns a list of all locator IDs found.
   *
   * @param projectBasePath the base path of the project where the "locators" directory is located
   * @return a list of all locator IDs found in the project
   */
  public static List<String> findLocatorIds(final String projectBasePath) {
    List<String> locatorIds = new ArrayList<>();
    Path locatorsDirectory = FileUtils.findDirectory(Path.of(projectBasePath), "locators");
    Path componentDir = Paths.get(String.valueOf(locatorsDirectory), COMPONENT_FOLDER);
    Map<String, List<String>> componentLocators = collectComponentLocators(componentDir);
    Path pagesDir = Paths.get(String.valueOf(locatorsDirectory), PAGES_FOLDER);
    collectPageLocators(pagesDir, componentLocators, locatorIds);
    return locatorIds;
  }

  /**
   * Collects all locator IDs from the "component" folder.
   * This method traverses the "component" folder, finds all XML files, and parses each file
   * to extract the locator IDs. The locator IDs are stored in a map where the key is the component file name.
   *
   * @param componentDir the directory path for the "component" folder
   * @return a map with found locators, where the key is the file name
   */
  private static Map<String, List<String>> collectComponentLocators(Path componentDir) {
    Map<String, List<String>> componentLocatorsMap = new HashMap<>();
    try (Stream<Path> pathStream = Files.walk(componentDir)) {
      pathStream
        .filter(Files::isRegularFile)
        .filter(path -> path.toString().endsWith(".xml"))
        .forEach(path -> {
          List<String> locators = parseLocatorIdsFromFile(path.toFile());
          String componentFileName = path.getFileName().toString();
          componentLocatorsMap.put(componentFileName, locators);
        });
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
    }
    return componentLocatorsMap;
  }

  /**
   * Collects all locator IDs from the "pages" folder, including locators from included component files.
   * This method parses each page file, extracts the locator IDs, and merges them with locators from
   * any component files referenced via <include> tags.
   *
   * @param pagesDir          the directory path for the "pages" folder
   * @param componentLocators a map of component file locators
   * @param locatorIds        the list to which all parsed locator IDs are added
   */
  private static void collectPageLocators(Path pagesDir, Map<String, List<String>> componentLocators, List<String> locatorIds) {
    try (Stream<Path> pathStream = Files.walk(pagesDir)) {
      pathStream
        .filter(Files::isRegularFile)
        .filter(path -> path.toString().endsWith(".xml"))
        .forEach(path -> {
          List<String> pageLocators = parseLocatorIdsFromFile(path.toFile());
          List<String> includedComponentLocators = parseIncludedComponents(path.toFile(), componentLocators);
          pageLocators.addAll(includedComponentLocators);

          String fileName = path.getFileName().toString().replaceFirst("[.][^.]+$", "");
          pageLocators.forEach(locator -> locatorIds.add(fileName.concat(".").concat(locator)));
        });
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
    }
  }

  /**
   * Parses included components in a page file and merges their locators.
   * This method looks for <include> tags in the XML file, retrieves the corresponding component file locators,
   * and adds them to the result list.
   *
   * @param xmlFile           the page XML file
   * @param componentLocators a map of component file locators
   * @return a list of locators from the included components
   */
  private static List<String> parseIncludedComponents(File xmlFile, Map<String, List<String>> componentLocators) {
    List<String> includedLocators = new ArrayList<>();
    try {
      Document document = DOMUtil.parseStringIntoDocument(Files.readString(xmlFile.toPath()));
      if (document != null) {
        for (Node include : XMLUtil.findNodesByName("include", document.getDocumentElement(), false)) {
          String componentFileName = XMLUtil.getNodeAttributeValue(include, "component");
          if (componentLocators.containsKey(componentFileName)) {
            includedLocators.addAll(componentLocators.get(componentFileName));
          }
        }
      }
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
    }
    return includedLocators;
  }

  /**
   * Parses locator IDs from a given XML file.
   * This method retrieves all <locator> elements from the XML file and extracts their locatorId attributes.
   *
   * @param xmlFile the XML file to parse
   * @return a list of locator IDs found in the file
   */
  private static List<String> parseLocatorIdsFromFile(final File xmlFile) {
    List<String> locatorIds = new ArrayList<>();
    try {
      Document document = DOMUtil.parseStringIntoDocument(Files.readString(xmlFile.toPath()));
      if (document != null) {
        for (Node locator : XMLUtil.findNodesByName("locator", document.getDocumentElement(), true)) {
          String locatorId = XMLUtil.getNodeAttributeValue(locator, "locatorId");
          if (!locatorId.isBlank()) {
            locatorIds.add(locatorId);
          }
        }
      }
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
    }
    return locatorIds;
  }
}
