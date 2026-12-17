package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.XmlValidatorUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.locator.LocatorSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variable.VariableParser;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.containers.ContainerUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.FieldValidatorHolder.hasUnquotedInvalidChars;

public class ValidVarRule implements XmlValidationRule {

  private static final Set<String> VAR_TAGS = ContainerUtil.newHashSet(TestlumNodeNamesBundle.message("node.var"),
                                                                       TestlumNodeNamesBundle.message("node.webVar"),
                                                                       TestlumNodeNamesBundle.message("node.nativeVar"),
                                                                       TestlumNodeNamesBundle.message("node.ai"));

  private static final Pattern EXPECTED_FILE_PATTERN = Pattern.compile("expected_\\d+\\..+");
  private static final Pattern VARIABLE_PATTERN = Pattern.compile("^\\{\\{.+}}$");
  private final LocatorSuggestionProvider locatorProvider;
  private final XmlPreviewFileEditor xmlPreviewFileEditor;
  private final VariableParser variableParser = new VariableParser(true, ScenarioXmlValidator.getInstance());

  public ValidVarRule(LocatorSuggestionProvider provider, XmlPreviewFileEditor xmlPreviewFileEditor) {
    this.locatorProvider = provider;
    this.xmlPreviewFileEditor = xmlPreviewFileEditor;
  }

  @Override
  public void validate(Document doc,
                       Document normamizedDocument,
                       Map<Document, Set<Node>> invalidNodesMap,
                       Map<Node, String> errorMessageMap) {
    if (doc == null) {
      return;
    }

    for (String tagName : VAR_TAGS) {
      NodeList varNodes = doc.getElementsByTagName(tagName);
      for (int i = 0; i < varNodes.getLength(); i++) {
        Element varElement = (Element) varNodes.item(i);
        validatePathElements(doc, varElement, invalidNodesMap, errorMessageMap);
        validateLocatorForDom(doc, varElement, invalidNodesMap, errorMessageMap);
        validateDate(doc, varElement, invalidNodesMap, errorMessageMap);
      }
    }
  }

  private void validatePathElements(Document doc,
                                       Element varElement,
                                       Map<Document, Set<Node>> invalidNodesMap,
                                       Map<Node, String> errorMessageMap) {
    NodeList pathNodes = varElement.getElementsByTagName(TestlumNodeNamesBundle.message("node.path"));
    for (int j = 0; j < pathNodes.getLength(); j++) {
      Element pathElement = (Element) pathNodes.item(j);
      validateFromFile(doc, pathElement, invalidNodesMap, errorMessageMap);
      validateFromVar(doc, pathElement, invalidNodesMap, errorMessageMap);
    }
  }

  private void validateFromFile(final Document doc, final Element pathElement,
                                final Map<Document, Set<Node>> invalidNodesMap,
                                final Map<Node, String> errorMessageMap) {
    String fromFile = pathElement.getAttribute(TestlumAttributeNamesBundle.message("fromFile.attribute"));
    if (!fromFile.isEmpty() && !XmlValidatorUtil.getPathVarFileValidationTest(xmlPreviewFileEditor).test(fromFile)) {
      addValidationError(doc, pathElement, invalidNodesMap, errorMessageMap, "File name is not valid");
    }
  }

  private void validateFromVar(final Document doc, final Element pathElement,
                               final Map<Document, Set<Node>> invalidNodesMap,
                               final Map<Node, String> errorMessageMap) {
    String fromVar = pathElement.getAttribute(TestlumAttributeNamesBundle.message("fromVar.attribute"));
    if (fromVar.isEmpty()) {
      return;
    }
    boolean exists = ContainerUtil.exists(
      variableParser.getVariablesFromScenario(
        ActiveProjectHolder.getActiveProject().getBasePath(),
        doc,
        pathElement),
      item -> fromVar.equals(item.getSuggestion())
              || formatInjectedValue(fromVar).equals(item.getSuggestion()));
    if (!exists) {
      addValidationError(doc, pathElement, invalidNodesMap, errorMessageMap,
                         String.format("Variable '%s' cannot be found", fromVar));
    }
  }

  private void validateLocatorForDom(Document doc,
                                     Element varElement,
                                     Map<Document, Set<Node>> invalidNodesMap,
                                     Map<Node, String> errorMessageMap) {
    NodeList domNodes = varElement.getElementsByTagName(TestlumNodeNamesBundle.message("node.dom"));
    List<String> allLocators = this.locatorProvider.getLocatorIds();
    for (int j = 0; j < domNodes.getLength(); j++) {
      Element domElement = (Element)domNodes.item(j);
      String locatorStrategy = domElement.getAttribute("locatorStrategy");
      if (TestlumAttributeNamesBundle.message("locatorId.attribute").equals(locatorStrategy)) {
        String locator = domElement.getAttribute(TestlumAttributeNamesBundle.message("locator.attribute"));
        if (locator.trim().isEmpty()) {
          addValidationError(doc, varElement, invalidNodesMap, errorMessageMap, "Locator should be provided");
        } else if (!allLocators.contains(locator)) {
          addValidationError(doc, varElement, invalidNodesMap, errorMessageMap, "Provided locator doesn't exist");
        }
      }
    }
  }

  private void validateDate(Document doc,
                            Element varElement,
                            Map<Document, Set<Node>> invalidNodesMap,
                            Map<Node, String> errorMessageMap) {
    NodeList dateNodes = varElement.getElementsByTagName(TestlumNodeNamesBundle.message("node.date"));

    for (int j = 0; j < dateNodes.getLength(); j++) {
      Element dateElement = (Element) dateNodes.item(j);
      String format = getFormatOrDefault(dateElement);
      String formatError = getFormatPatternError(format);

      if (formatError != null) {
        addValidationError(doc, dateElement.getParentNode(), invalidNodesMap, errorMessageMap, formatError);
        continue;
      }
      NodeList childNodes = dateElement.getChildNodes();
      for (int k = 0; k < childNodes.getLength(); k++) {
        Node childNode = childNodes.item(k);
        if (childNode instanceof Element childElement) {
          String tagName = childElement.getNodeName();
          if (TestlumNodeNamesBundle.message("node.constant").equals(tagName)) {
            validateConstantValue(doc, childElement, invalidNodesMap, errorMessageMap);
          }
          else if (TestlumNodeNamesBundle.message("node.afterNow").equals(tagName) ||
                   TestlumNodeNamesBundle.message("node.beforeNow").equals(tagName)) {
            validateShiftValue(doc, childElement, invalidNodesMap, errorMessageMap);
          }
        }
      }
    }
  }

  private static String getFormatPatternError(String formatPattern) {
    if (StringUtil.isEmpty(formatPattern)) {
      return "Format cannot be empty";
    }

    if (VARIABLE_PATTERN.matcher(formatPattern.trim()).matches()) {
      return null;
    }

    if (hasUnquotedInvalidChars(formatPattern)) {
      return "Format contains invalid characters: unsupported letters or unquoted digits";
    }

    try {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formatPattern)
        .withResolverStyle(ResolverStyle.STRICT);
      ZonedDateTime now = ZonedDateTime.now();
      String formatted = formatter.format(now);
      formatter.parse(formatted);
    } catch (RuntimeException e) {
      return "Invalid pattern syntax: " + e.getMessage();
    }

    if (formatPattern.contains("mm") && !formatPattern.contains("MM") &&
        (formatPattern.contains("yyyy") || formatPattern.contains("dd"))) {
      return "Suspicious format: 'mm' stands for MINUTES. Did you mean 'MM' for MONTHS?";
    }
    return null;
  }

  private static String getFormatOrDefault(Element dateElement) {
    String format = dateElement.getAttribute(TestlumAttributeNamesBundle.message("attribute.format"));
    return StringUtil.isEmpty(format) ? "yyyy-MM-dd HH:mm:ss" : format;
  }

  private void validateConstantValue(Document doc,
                                     Element constantElement,
                                     Map<Document, Set<Node>> invalidNodesMap,
                                     Map<Node, String> errorMessageMap) {
    String value = constantElement.getAttribute(TestlumAttributeNamesBundle.message("value.attribute"));
    if (StringUtil.isEmpty(value)) {
      addValidationError(doc, constantElement.getParentNode().getParentNode(), invalidNodesMap, errorMessageMap, "Value is required");
    }
  }

  private void validateShiftValue(Document doc,
                                  Element shiftElement,
                                  Map<Document, Set<Node>> invalidNodesMap,
                                  Map<Node, String> errorMessageMap) {
    String value = shiftElement.getAttribute(TestlumAttributeNamesBundle.message("value.attribute"));

    if (StringUtil.isEmpty(value)) {
      addValidationError(doc, shiftElement.getParentNode().getParentNode(), invalidNodesMap, errorMessageMap, "Value is required");
      return;
    }

    if (VARIABLE_PATTERN.matcher(value.trim()).matches()) {
      return;
    }
    try {
      Long.parseLong(value);
    } catch (NumberFormatException e) {
      addValidationError(doc, shiftElement, invalidNodesMap, errorMessageMap,
                         "Value must be a valid number or variable {{var}}.");
    }
  }

  private String formatInjectedValue(final String fromVar) {
    return CommonSuggestionConstants.DOUBLE_CURLY_BRACES_BEGINNING + fromVar + CommonSuggestionConstants.DOUBLE_CURLY_BRACES_ENDING;
  }
}
