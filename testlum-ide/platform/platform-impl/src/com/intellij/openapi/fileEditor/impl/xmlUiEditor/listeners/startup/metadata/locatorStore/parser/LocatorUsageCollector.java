package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.parser;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util.DocumentUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LocatorUsageCollector {

  private static final String DEFAULT_STRATEGY = "locatorId";
  private static final String LOCATOR_ATTRIBUTE = "locator";
  private static final String LOCATOR_STRATEGY_ATTRIBUTE = "locatorStrategy";
  private static final String TO_LOCATOR_ATTRIBUTE = "toLocator";
  private static final String TO_LOCATOR_STRATEGY_ATTRIBUTE = "toLocatorStrategy";

  private static final String ELEMENT_WITH_LOCATOR_XPATH_EXPRESSION = "//*[@locator]";
  private static final String ELEMENT_WITH_TO_LOCATOR_XPATH_EXPRESSION = "//*[@toLocator]";
  private static final String FROM_LOCATOR_ELEMENT_XPATH_EXPRESSION = "./*[local-name() = 'fromLocator']";

  public static Map<Path, List<SimpleLocatorEntry>> collectUsedLocatorsFromScenarios(final List<Path> scenarioPaths,
                                                                                     final DocumentBuilderFactory factory) {
    return scenarioPaths.stream()
      .collect(Collectors.toMap(
        path -> path,
        path -> parseSingleScenarioFile(path, factory),
        (existing, replacement) -> replacement
      ));
  }

  private static List<SimpleLocatorEntry> parseSingleScenarioFile(final Path scenarioPath, final DocumentBuilderFactory factory) {
    try {
      DocumentBuilder builder = factory.newDocumentBuilder();
      Document domDocument = builder.parse(scenarioPath.toFile());
      domDocument.getDocumentElement().normalize();

      List<SimpleLocatorEntry> entries = new ArrayList<>();
      entries.addAll(extractGeneralLocators(domDocument));
      entries.addAll(extractDragAndDropLocators(domDocument));

      return entries;
    }
    catch (final Exception ignored) {
      return Collections.emptyList();
    }
  }

  private static List<SimpleLocatorEntry> extractGeneralLocators(final Document domDocument) {
    List<SimpleLocatorEntry> locatorEntries = new ArrayList<>();

    NodeList nodesWithLocator = DocumentUtil.findNodeListByXpathExpression(domDocument, ELEMENT_WITH_LOCATOR_XPATH_EXPRESSION);

    for (int i = 0; i < nodesWithLocator.getLength(); i++) {
      Element nodeWithLocator = (Element)nodesWithLocator.item(i);
      locatorEntries.add(extractLocatorEntry(nodeWithLocator, LOCATOR_ATTRIBUTE, LOCATOR_STRATEGY_ATTRIBUTE));
    }
    return locatorEntries;
  }

  private static List<SimpleLocatorEntry> extractDragAndDropLocators(final Document domDocument) {
    List<SimpleLocatorEntry> locatorEntries = new ArrayList<>();

    NodeList dragAndDropNodes = DocumentUtil.findNodeListByXpathExpression(domDocument, ELEMENT_WITH_TO_LOCATOR_XPATH_EXPRESSION);

    for (int i = 0; i < dragAndDropNodes.getLength(); i++) {
      Element dragAndDropNode = (Element)dragAndDropNodes.item(i);
      locatorEntries.add(extractLocatorEntry(dragAndDropNode, TO_LOCATOR_ATTRIBUTE, TO_LOCATOR_STRATEGY_ATTRIBUTE));

      Node fromLocatorNode = DocumentUtil.findNodeByXpathExpression(dragAndDropNode, FROM_LOCATOR_ELEMENT_XPATH_EXPRESSION);
      if (fromLocatorNode == null) {
        continue;
      }
      String fromValue = fromLocatorNode.getTextContent().trim();
      locatorEntries.add(new SimpleLocatorEntry(fromValue, DEFAULT_STRATEGY));
    }
    return locatorEntries;
  }

  private static SimpleLocatorEntry extractLocatorEntry(final Element node,
                                                        final String locatorAttributeName,
                                                        final String locatorStrategyAttributeName) {
    String locatorValue = node.getAttribute(locatorAttributeName);
    String locatorStrategy = getAttributeOrDefault(node, locatorStrategyAttributeName);
    return new SimpleLocatorEntry(locatorValue, locatorStrategy);
  }

  private static String getAttributeOrDefault(final Element element, final String attribute) {
    return element.hasAttribute(attribute) && !element.getAttribute(attribute).isEmpty()
           ? element.getAttribute(attribute)
           : DEFAULT_STRATEGY;
  }

}
