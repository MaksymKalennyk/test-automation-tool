// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.errorHandler;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXNotRecognizedException;
import org.xml.sax.SAXNotSupportedException;
import org.xml.sax.SAXParseException;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.xml.validation.Validator;
import java.util.Map;
import java.util.Set;

/**
 * This class performs collection of errors found by {@code validator} during validation of
 * DOM document (which is normalized version of {@code originalDocument}) and maps these
 * errors to proper elements which belong to {@code originalDocument}.
 * <p>
 * It relies on {@code elementsBindedToUiNodes} for convenient retrieving of errors by nodes in other places
 * (e.g. in {@link com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.AbstractTagRenderer}),
 * so it's crucial for correct work of the error handler to have {@code XmlPreviewTree} populated.
 * <p>
 * Mapping of errors caused by elements of normalized DOM document to elements of original DOM document
 * is performed by comparison of main properties of elements from different DOM documents
 * (check {@link XMLUtil#areNodesEqual} and {@link XMLUtil#findEqualNode}). Then an error is associated
 * with found element from {@code originalDocument} or with one of its parent elements if {@code XmlPreviewTree}
 * doesn't have UI node representing the element. In such case parent element is selected recursively until
 * parent element which is represented in {@code XmlPreviewTree} found.
 *
 * @param validator          Validator which performs validation and for which this error handler
 *                           was set as an error handler
 * @param invalidNodesMap    Map which contains list of all invalid nodes found in {@code originalDocument}
 * @param errorMessageMap    Map which contains error messages mapped to invalid element which caused them
 * @param originalDocument   Document which nodes should be matched to nodes of normalized DOM document for
 *                           further error retrieving by nodes
 * @param uiNodeToXmlNodeMap Map of all elements which are binded to UI nodes in {@code XmlPreviewTree}
 *                           (namely to {@code DefaultMutableTreeNode} nodes) and thus which are represented in UI
 * @author Serhii Diakonov
 */
public record ErrorHandlerImpl(Validator validator,
                               Map<Document, Set<Node>> invalidNodesMap,
                               Map<Node, String> errorMessageMap,
                               Document originalDocument,
                               Map<DefaultMutableTreeNode, Element> uiNodeToXmlNodeMap) implements ErrorHandler {
  private static final String CURRENT_ELEMENT_PROPERTY = "http://apache.org/xml/properties/dom/current-element-node";

  @Override
  public void warning(final SAXParseException e) {
  }

  @Override
  public void error(final SAXParseException e) throws SAXNotSupportedException, SAXNotRecognizedException {
    collectErrors(e);
  }

  @Override
  public void fatalError(final SAXParseException e) throws SAXNotSupportedException, SAXNotRecognizedException {
    collectErrors(e);
  }

  private void collectErrors(SAXParseException e) throws SAXNotRecognizedException, SAXNotSupportedException {
    Element curNode = (Element)validator.getProperty(CURRENT_ELEMENT_PROPERTY);
    Node originalNode = XMLUtil.findEqualNode(curNode, originalDocument);
    if (originalNode != null) {
      DefaultMutableTreeNode uiNode = findUiNodeByXmlNode(originalNode, uiNodeToXmlNodeMap);
      while ((uiNode == null || uiNode.getParent() == null) && !originalDocument.equals(originalNode.getParentNode())) {
        originalNode = originalNode.getParentNode();
        uiNode = findUiNodeByXmlNode(originalNode, uiNodeToXmlNodeMap);
      }
      invalidNodesMap.get(originalDocument).add(originalNode);
      errorMessageMap.put(originalNode, e.getMessage().split("cvc-.+: ")[1]);
    }
  }

  private DefaultMutableTreeNode findUiNodeByXmlNode(Node xmlNode, Map<DefaultMutableTreeNode, Element> uiNodeToXmlNodeMap) {
    return uiNodeToXmlNodeMap.entrySet().stream()
      .filter(e -> e.getValue().equals(xmlNode))
      .findFirst()
      .map(Map.Entry::getKey)
      .orElse(null);
  }
}