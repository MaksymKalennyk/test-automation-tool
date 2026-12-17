// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.xml.parser;

import com.intellij.ide.recorder.dto.scenario.send.request.LocatorRequest;
import com.intellij.ide.recorder.dto.xml.Details;
import com.intellij.ide.recorder.dto.xml.Include;
import com.intellij.ide.recorder.dto.xml.Locator;
import com.intellij.ide.recorder.dto.xml.Locators;
import com.intellij.ide.recorder.dto.xml.Page;
import com.intellij.ide.recorder.file.FolderExtractor;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.Characters;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LocatorXMLParser {

    public Page read(final String locatorFilePath) {
        try {
            XMLInputFactory factory = XMLInputFactory.newInstance();
            XMLStreamReader reader = factory.createXMLStreamReader(new FileInputStream(locatorFilePath));

            Page page = new Page("http://www.w3.org/2001/XMLSchema-instance", "http://www.knubisoft.com/testlum/testing/model/pages", "http://www.knubisoft.com/testlum/testing/model/pages pages.xsd");
            Details details = new Details();
            Locator currentLocator = null;
            List<Include> includes = new ArrayList<>();
            List<Locator> locators = new ArrayList<>();
            String currentElement = null;

            while (reader.hasNext()) {
                int event = reader.next();

                switch (event) {
                    case XMLEvent.START_ELEMENT:
                        currentElement = reader.getLocalName();
                        if ("locator".equals(currentElement)) {
                            currentLocator = new Locator();
                            currentLocator.setLocatorId(reader.getAttributeValue(null, "locatorId"));
                        }
                        if ("include".equals(currentElement)) {
                          Include include = new Include();
                          include.setComponent(reader.getAttributeValue(null, "component"));
                          includes.add(include);
                        }
                        break;

                    case XMLEvent.CHARACTERS:
                        String value = reader.getText().trim();
                        if (!value.isEmpty()) {
                            if (currentLocator != null) {
                                switch (currentElement) {
                                    case "xpath":
                                        List<String> xpath = new ArrayList<>(currentLocator.getXpath());
                                        xpath.add(value);
                                        currentLocator.setXpath(xpath);
                                        break;
                                    case "id":
                                        List<String> id = new ArrayList<>(currentLocator.getId());
                                        id.add(value);
                                        currentLocator.setId(id);
                                        break;
                                    case "cssSelector":
                                        List<String> cssSelector = new ArrayList<>(currentLocator.getCssSelector());
                                        cssSelector.add(value);
                                        currentLocator.setCssSelector(cssSelector);
                                        break;
                                    case "className":
                                        List<String> className = new ArrayList<>(currentLocator.getClassName());
                                        className.add(value);
                                        currentLocator.setClassName(className);
                                        break;
                                    case "text":
                                        List<String> textValues = new ArrayList<>(currentLocator.getText());
                                        textValues.add(value);
                                        currentLocator.setText(textValues);
                                        break;
                                }
                            } else {
                                switch (currentElement) {
                                    case "name":
                                        details.setName(value);
                                        break;
                                    case "url":
                                        details.setUrl(value);
                                        break;
                                    case "description":
                                        details.setDescription(value);
                                        break;
                                }
                            }
                        }
                        break;

                    case XMLEvent.END_ELEMENT:
                        if ("locator".equals(reader.getLocalName())) {
                            locators.add(currentLocator);
                            currentLocator = null;
                        } else if ("details".equals(reader.getLocalName())) {
                            page.setDetails(details);
                        }
                        currentElement = null;
                        break;
                }

            }

            page.setIncludes(includes);
            page.setLocators(new Locators(locators));
            return page;
        } catch (XMLStreamException | FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public void write(final Page page, final String locatorFilePath) {
        try {
            JAXBContext context = JAXBContext.newInstance(Page.class);
            Marshaller mar = context.createMarshaller();
            mar.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            mar.marshal(page, new File(locatorFilePath));
        } catch (JAXBException e) {
            throw new RuntimeException(e);
        }
    }

  public List<LocatorRequest> parseLocatorXML(final String locatorPathFromResourceFolder) {
    String locatorPath = FolderExtractor.getInstance().getProjectBaseDir() + locatorPathFromResourceFolder;
    List<LocatorRequest> locatorRequests = new ArrayList<>();

    try {
      XMLInputFactory inputFactory = XMLInputFactory.newInstance();
      XMLEventReader eventReader = inputFactory.createXMLEventReader(new FileInputStream(locatorPath));
      String url = "";
      while (eventReader.hasNext()) {
        XMLEvent event = eventReader.nextEvent();

        if (event.isStartElement()) {
          StartElement startElement = event.asStartElement();
          String elementName = startElement.getName().getLocalPart();

          switch (elementName) {
            case "url":
              event = eventReader.nextEvent();
              if (event.isCharacters()) {
                Characters characters = event.asCharacters();
                url = characters.getData();
              }
              break;
            case "locator":
              Attribute locatorIdAttribute = startElement.getAttributeByName(new QName("id"));
              locatorRequests.add(
                new LocatorRequest(locatorPathFromResourceFolder, locatorIdAttribute.getValue(), collectLocatorTargets(locatorPath, locatorIdAttribute.getValue()), url, false));
              break;
            default:
              break;
          }
        }
      }
    }
    catch (XMLStreamException e) {
      throw new RuntimeException(e);
    }
    catch (FileNotFoundException e) {
      throw new RuntimeException(e);
    }
    return locatorRequests;
  }

  public static List<String> collectLocatorTargets(final String locatorFilePath, final String locatorIdToFind) {
    Document doc = parseXmlFile(locatorFilePath);
    Element locatorElem = findLocatorElement(doc, locatorIdToFind);
    return locatorElem != null ? extractLocatorValues(locatorElem) : List.of();
  }

  private static Document parseXmlFile(final String filePath) {
    try {
      DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
      dbFactory.setNamespaceAware(true);
      DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
      Document doc = dBuilder.parse(new File(filePath));
      doc.getDocumentElement().normalize();
      return doc;
    } catch (ParserConfigurationException | SAXException | IOException e) {
      throw new RuntimeException("Failed to parse XML file: " + filePath, e);
    }
  }

  private static Element findLocatorElement(final Document doc, final String locatorId) {
    NodeList locatorNodes = doc.getElementsByTagNameNS("*", "locator");
    for (int i = 0; i < locatorNodes.getLength(); i++) {
      Element elem = (Element) locatorNodes.item(i);
      if (locatorId.equals(elem.getAttribute("id"))) {
        return elem;
      }
    }
    return null;
  }

  private static List<String> extractLocatorValues(final Element locatorElem) {
    List<String> locatorValues = new ArrayList<>();
    NodeList children = locatorElem.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node child = children.item(i);
      if (child.getNodeType() != Node.ELEMENT_NODE) continue;

      String tagName = child.getLocalName();
      String textContent = child.getTextContent().trim();
      if (textContent.isEmpty()) continue;

      switch (tagName) {
        case "cssSelector" -> locatorValues.add("css=" + textContent);
        case "id"          -> locatorValues.add("id=" + textContent);
        case "xpath"       -> locatorValues.add("xpath=" + textContent);
        case "text"        -> locatorValues.add("text=" + textContent);
        case "className"   -> locatorValues.add("name=" + textContent);
      }
    }
    return locatorValues;
  }


}
