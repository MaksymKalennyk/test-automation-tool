// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ui.imageMask.util;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.vfs.VirtualFile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.awt.*;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import static com.intellij.ui.imageMask.util.ExcludeXmlConstants.*;

public class ImageExcludeXmlUtil {

  public static List<Rectangle> getScreenshotMaskRectangle(VirtualFile imageFile) {
    Path scenarioFilePath = findScenarioForScreenshot(imageFile);
    List<Node> byAreaNodes = getByAreaNodesWithScreenshot(scenarioFilePath, imageFile.toNioPath());
    return byAreaNodes.stream()
      .map(Element.class::cast)
      .map(element -> mapByAreaNodeToRectangle(element))
      .toList();
  }

  public static void saveImageMasks(List<Rectangle> imageMasks, VirtualFile imageFile) {
    Path scenarioFilePath = findScenarioForScreenshot(imageFile);
    List<Element> imageNodes = getNodesWithScreenshot(scenarioFilePath, imageFile.toNioPath());
    for(Element imageNode : imageNodes) {
      NodeList imageChildNodes = imageNode.getChildNodes();
      for(int i = 0; i < imageChildNodes.getLength(); i++) {
        Node imageChildNode = imageChildNodes.item(i);
        if(imageChildNode.getNodeType() == Node.ELEMENT_NODE && FULL_SCREEN_NODE_NAME.equals(imageChildNode.getNodeName())) {
          Element imageChildElement = (Element)imageChildNode;
          clearByAreaExcludeNodes(imageChildElement);
          addExcludeNodeWithByAreaType(imageMasks, imageChildElement);
        }
      }
    }
    if (!imageNodes.isEmpty()) {
      DOMUtil.writeDomIntoFile(imageNodes.get(0).getOwnerDocument(), scenarioFilePath, true);
    }
  }

  private static void clearByAreaExcludeNodes(Element imageTypeNode) {
    XMLUtil.findNodesByName(EXCLUDE_BY_AREA_NODE_NAME, imageTypeNode, true).stream()
      .map(Node::getParentNode)
      .forEach(XMLUtil::removeNodeFromParent);
  }

  private static void addExcludeNodeWithByAreaType(List<Rectangle> imageMasks, Element imageChildElement) {
    for (Rectangle mask : imageMasks) {
      Document document = imageChildElement.getOwnerDocument();
      Element newExcludeNode = document.createElement(EXCLUDE_NODE_NAME);
      Element newByAreaNode = document.createElement(EXCLUDE_BY_AREA_NODE_NAME);
      newExcludeNode.appendChild(newByAreaNode);
      imageChildElement.appendChild(newExcludeNode);
      setNodeAreaAttributes(newByAreaNode, mask);
    }
  }

  private static void setNodeAreaAttributes(Element node, Rectangle mask) {
    node.setAttribute(X_ATTR_NAME, Integer.toString((int)mask.getX()));
    node.setAttribute(Y_ATTR_NAME, Integer.toString((int)mask.getY()));
    node.setAttribute(WIDTH_ATTR_NAME, Integer.toString((int)mask.getWidth()));
    node.setAttribute(HEIGHT_ATTR_NAME, Integer.toString((int)mask.getHeight()));
  }

  public static Path findScenarioForScreenshot(VirtualFile imageFile) {
    VirtualFile scenarioDir = imageFile.getParent();
    if (scenarioDir == null) {
      return null;
    }
    return FileUtils.findFile(scenarioDir.toNioPath(), FileUtils.SCENARIO_FILE_NAME);
  }

  public static List<Element> getNodesWithScreenshot(Path scenarioFile, Path imageFile) {
    Document scenarioDocument = getDocumentFromPath(scenarioFile);
    if (scenarioDocument == null) {
      return Collections.emptyList();
    }
    Path imageFileName = imageFile.getFileName();

    return getImageNodesWithFile(scenarioDocument, imageFileName);
  }

  public static List<Node> getByAreaNodesWithScreenshot(Path scenarioFile, Path imageFile) {
    return getNodesWithScreenshot(scenarioFile, imageFile).stream()
      .flatMap(element -> XMLUtil.findNodesByName(EXCLUDE_BY_AREA_NODE_NAME, element, true).stream())
      .toList();
  }

  private static Rectangle mapByAreaNodeToRectangle(Element byAreaElement) {
    int xAttr = Integer.parseInt(byAreaElement.getAttribute(X_ATTR_NAME));
    int yAttr = Integer.parseInt(byAreaElement.getAttribute(Y_ATTR_NAME));
    int widthAttr = Integer.parseInt(byAreaElement.getAttribute(WIDTH_ATTR_NAME));
    int heightAttr = Integer.parseInt(byAreaElement.getAttribute(HEIGHT_ATTR_NAME));
    return new Rectangle(xAttr, yAttr, widthAttr, heightAttr);
  }

  private static List<Element> getImageNodesWithFile(Document scenarioDocument, Path imageFileName) {
    Element rootElement = scenarioDocument.getDocumentElement();
    return XMLUtil.findNodesByName(IMAGE_NODE_NAME, rootElement, true).stream()
      .filter(node -> node.getNodeType() == Node.ELEMENT_NODE)
      .map(Element.class::cast)
      .filter(element -> element.hasAttribute(FILE_ATTR_NAME))
      .filter(element -> element.getAttribute(FILE_ATTR_NAME).equals(imageFileName.toString()))
      .toList();
  }

  private static Document getDocumentFromPath(Path scenarioFile) {
    com.intellij.openapi.editor.Document uiDocument = FileUtils.getDocumentFromPath(scenarioFile);
    if (uiDocument == null) {
      return null;
    }
    try {
      return DOMUtil.parseStringIntoDocument(uiDocument.getText());
    } catch (Exception e) {
      System.err.println("Cannot read UI document: " + e.getMessage());
      return null;
    }
  }
}
