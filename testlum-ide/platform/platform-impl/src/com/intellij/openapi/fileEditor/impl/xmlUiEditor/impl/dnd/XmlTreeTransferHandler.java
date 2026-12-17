// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.dnd;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Relation;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.relation.Choice;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.NumberOfChildElementsAllowed;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.tagTree.PaletteTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.TreeExpansionManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeAddedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeCopiedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeMovedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducerHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.util.TreeUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PaletteTagDragComponent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.StarredLabel;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.ArrayUtil;
import com.intellij.util.containers.ContainerUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.InputEvent;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Manages specific DnD (Drag and Drop) logic performed
 * for {@link Tag} instances
 * <p>
 * <h4>High-level description of DnD for XmlTree</h4>
 * There are 3 places to perform DnD from which are handled in different way:
 * <li>Tab "All commands" from Palette panel</li>
 * <li>Tab "Starred commands" from Palette panel</li>
 * <li>{@link XmlPreviewTree} itself</li>
 * <p>
 *
 * <b>1. "All commands" from Palette panel</b>
 * <br>
 * Components from this tab can only be copied to XmlPreviewTree.
 * <br>
 * Components from "All commands" are {@link PaletteTree} instances,
 * so during copying its overriden TransferHandler is called.
 * <p>
 *
 * <b>2. "Starred commands" from Palette panel</b>
 * <br>
 * Components from this tab can only be copied to XmlPreviewTree.
 * <br>
 * Components from "Starred commands" are {@link StarredLabel} instances,
 * so during copying its overriden TransferHandler is called.
 * <p>
 *
 * <b>3. XmlPreviewTree</b>
 * <br>
 * Components from XmlPreviewTree can be copied, moved, cut and pasted.
 * This class is used for handling all of these operations
 * <p>
 *
 * <h4>Key points of DnD</h4>
 * During DnD method {@link XmlTreeTransferHandler#canImport} is called first.
 * If it returns true then the transferred object can be imported to XmlPreviewTree.
 * So it should perform some kind of validation and decide which elements can be imported.
 * This validation is performed based on Tag model.
 * Import is rejected when transferred tag isn't suitable for its parent tag (e.g. attempt to import Click to Overview)
 * Import is rejected when parent tag can include only one tag of transferred type and the parent already includes a tag of this type
 * <br>
 * Then method {@link XmlTreeTransferHandler#importData} is called which performs actual import.
 * For import the following high-level algorithm should be performed:
 * <br>
 * 1. Location for insert should be found (parent node)
 * <br>
 * 2. New node for XmlPreviewTree should be created from Tag
 * <br>
 * 3. New element should be created for DOM document
 * <br>
 * 4. Created element should be inserted in appropriate parent of DOM document
 * <br>
 * 5. Created node should be populated
 * <br>
 * 6. Created node should be inserted in appropriate parent of XmlPreviewTree
 * <br>
 * 7. Document update should be fired
 * <p>
 * If <b>move</b> operation was performed then old node should be removed from tree and DOM document.
 * It's done in {@link XmlTreeTransferHandler#exportDone} method
 *
 * @author Serhii Diakonov
 */
public class XmlTreeTransferHandler extends TransferHandler {
  private static final List<Class<?>> IGNORED_TAG_CLASSES = Arrays.asList(Overview.class, Settings.class);

  private final XmlPreviewFileEditor fileEditor;
  private DefaultMutableTreeNode[] transferredNodes;
  private XmlPreviewTree xmlTree;

  private static final List<BiPredicate<Tag<?>, Tag<?>>> additionalRelationshipRules = List.of(
    (newTag, dropTargetTag) -> newTag.getClazz().equals(MobileImage.class) && dropTargetTag.getClazz().equals(MobilebrowserRepeat.class)
  );

  public XmlTreeTransferHandler(XmlPreviewFileEditor fileEditor) {
    this.fileEditor = fileEditor;
  }

  @Override
  public boolean canImport(TransferSupport info) {
    xmlTree = (XmlPreviewTree) info.getComponent();
    DropLocationInfo dropInfo = getDropLocationInfo(info);
    TreePath path = dropInfo.getPath();

    if (path == null) {
      xmlTree.clearDropLocationInfo();
      return false;
    }
    xmlTree.setDropLocationInfo(dropInfo);

    if (!info.isDataFlavorSupported(TagDataFlavor.getInstance())) {
      xmlTree.clearDropLocationInfo();
      return false;
    }

    try {
      DefaultMutableTreeNode parentNode = (DefaultMutableTreeNode) path.getLastPathComponent();
      if (!isMouseOverEmptyNode(parentNode, xmlTree, path)) {
        xmlTree.clearDropLocationInfo();
        return false;
      }

      if (!isValidDropTarget(parentNode, info)) {
        xmlTree.clearDropLocationInfo();
        return false;
      }

      Set<DefaultMutableTreeNode> validDropTargets = new HashSet<>();
      Tag<?> newTag = getTagFromTransferable(info);
      collectValidDropTargets(parentNode, newTag, validDropTargets);

      xmlTree.setDropLocationInfo(dropInfo);
      return !validDropTargets.isEmpty();
    } catch (Exception e) {
      xmlTree.clearDropLocationInfo();
      return false;
    }
  }

  @Override
  public boolean importData(TransferHandler.TransferSupport info) {
    if (!canImport(info)) {
      return false;
    }

    XmlPreviewTree tree = (XmlPreviewTree)info.getComponent();
    DropLocationInfo dropInfo = getDropLocationInfo(info);
    TreePath path = dropInfo.getPath();
    int childIndex = dropInfo.getChildIndex();

    if (childIndex == -1) {
      childIndex = tree.getModel().getChildCount(path.getLastPathComponent());
    }

    try {
      if (transferredNodes == null || transferredNodes.length == 0) {
        return importTagFromPalette(info, tree, path, childIndex);
      }
      else {
        return importTagFromXmlPreviewTree(tree, path, childIndex);
      }
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
      return false;
    }
    finally {
      transferredNodes = null;
      xmlTree.clearDropLocationInfo();
    }
  }

  private void collectValidDropTargets(DefaultMutableTreeNode parentNode, Tag<?> newTag, Set<DefaultMutableTreeNode> validDropTargets) {
    validDropTargets.add(parentNode);

    Enumeration<TreeNode> children = parentNode.children();
    while (children.hasMoreElements()) {
      DefaultMutableTreeNode childNode = (DefaultMutableTreeNode)children.nextElement();
      if (isValidDropTarget(childNode, newTag)) {
        validDropTargets.add(childNode);
      }
    }
  }

  private boolean isValidDropTarget(DefaultMutableTreeNode node, Tag<?> newTag) {
    Tag<?> currentTag = (Tag<?>)node.getUserObject();
    return !currentTag.equals(newTag);
  }

  private boolean importTagFromPalette(TransferSupport info, XmlPreviewTree tree, TreePath path, int childIndex)
    throws UnsupportedFlavorException, IOException {
    Tag<?> newTag = getTagFromTransferable(info);

    DefaultMutableTreeNode parentNode = (DefaultMutableTreeNode)path.getLastPathComponent();
    if (TagUtils.isSwipeNativeTag(newTag)) {
      newTag = TagUtils.getCorrectSwipeTag(((Tag<?>)parentNode.getUserObject()));
    }
    int actualChildCount = parentNode.getChildCount();
    childIndex = Math.min(childIndex, actualChildCount);
    DefaultMutableTreeNode newNode = convertTagToUiNode(newTag, parentNode, childIndex);
    ((DefaultTreeModel)tree.getModel()).insertNodeInto(newNode, parentNode, childIndex);

    tree.fireEvent(new NodeAddedEvent(fileEditor.getXmlNodeByUiNode(newNode), newNode));

    scrollToNewNode(tree, path, newNode);
    return true;
  }

  private Tag<?> getTagFromTransferable(TransferSupport info) throws UnsupportedFlavorException, IOException {
    return (Tag<?>)info.getTransferable().getTransferData(TagDataFlavor.getInstance());
  }

  private boolean importTagFromXmlPreviewTree(XmlPreviewTree tree, TreePath path, int childIndex) {
    DefaultMutableTreeNode parentUiNode = (DefaultMutableTreeNode)path.getLastPathComponent();
    for (DefaultMutableTreeNode transferredNode : ArrayUtil.reverseArray(transferredNodes)) {
      importTagFromXmlPreviewTreeWithItsState(transferredNode, parentUiNode, tree, path, childIndex)
        .ifPresent(newUiNode -> scrollToNewNode(tree, path, newUiNode));
    }
    return true;
  }

  public void copyTagFromXmlPreviewTree(XmlPreviewTree tree, TreePath path, int childIndex, DefaultMutableTreeNode transNode) {
    DefaultMutableTreeNode parentUiNode = ((DefaultMutableTreeNode)path.getParentPath().getLastPathComponent());
    Element parentElement = fileEditor.getXmlNodeByUiNode(parentUiNode);
    Optional<Element> sourceXmlNode = getCopyNode(transNode, new TreePath(transNode.getPath()), parentElement);
    if (sourceXmlNode.isEmpty()) {
      return;
    }
    Optional<DefaultMutableTreeNode> newUiNodeOpt = moveTagFromXmlPreviewTreeWithItsState(transNode, parentUiNode, tree, childIndex, false);
    if (newUiNodeOpt.isPresent()) {
      DefaultMutableTreeNode newUiNode = newUiNodeOpt.get();
      Element newXmlNode = fileEditor.getXmlNodeByUiNode(newUiNode);
      tree.fireEvent(new NodeCopiedEvent(sourceXmlNode.get(), newXmlNode, newUiNode));
      scrollToNewNode(tree, path.getParentPath(), newUiNode);
    }
  }

  private void scrollToNewNode(XmlPreviewTree tree, TreePath path, DefaultMutableTreeNode newUiNode) {
    tree.makeVisible(path.pathByAddingChild(newUiNode));
    tree.scrollRectToVisible(tree.getPathBounds(path.pathByAddingChild(newUiNode)));
  }

  private Optional<DefaultMutableTreeNode> importTagFromXmlPreviewTreeWithItsState(DefaultMutableTreeNode transNode, DefaultMutableTreeNode parentUiNode, XmlPreviewTree tree, TreePath path, int childIndex) {
    fileEditor.getXmlTree().removeNodeFromExpandedSet(transNode);
    Element oldXmlNode = fileEditor.getXmlNodeByUiNode(transNode);

    Optional<DefaultMutableTreeNode> newUiNodeOpt = moveTagFromXmlPreviewTreeWithItsState(transNode, parentUiNode, tree, childIndex, true);
    if (newUiNodeOpt.isEmpty()) {
      return Optional.empty();
    }
    Element newXmlNode = fileEditor.getXmlNodeByUiNode(newUiNodeOpt.get());
    tree.fireEvent(new NodeMovedEvent(oldXmlNode, newXmlNode, transNode, newUiNodeOpt.get()));
    return newUiNodeOpt;
  }

  private void moveChildrenToNewNode(DefaultMutableTreeNode newUiNode, Element newXmlNode) {
    NodeList nodes = newXmlNode.getChildNodes();
    for (int i = 0; i < nodes.getLength(); i++) {
      if (nodes.item(i).getNodeType() == Node.ELEMENT_NODE) {
        Element currentElement = (Element) nodes.item(i);
        Tag<?> tag = TagHolder.tryFindTagByContext(currentElement);
        if (tag == null) {
          tag = TagHolder.tryFindTagByXmlNode(currentElement);
        }
        if (tag != null && !TagUtils.areChildrenHidden(((Tag<?>)newUiNode.getUserObject()).getClazz())) {
          DefaultMutableTreeNode childUiNode = new DefaultMutableTreeNode(currentElement.getNodeName());
          childUiNode.setUserObject(tag);
          newUiNode.add(childUiNode);
          fileEditor.putUiNodeToXmlNode(childUiNode, currentElement);
          moveChildrenToNewNode(childUiNode, currentElement);
        }
      }
    }
  }

  private Optional<DefaultMutableTreeNode> moveTagFromXmlPreviewTreeWithItsState(DefaultMutableTreeNode transNode, DefaultMutableTreeNode parentUiNode,
                                                                                 XmlPreviewTree tree, int childIndex, boolean removeNode) {
    Set<String> expandedStateSet = TreeExpansionManager.trackExpandedStates(tree, transNode);
    boolean expanded = tree.isExpanded(new TreePath(transNode.getPath()));
    Optional<DefaultMutableTreeNode> newUiNodeOpt = insertNewChildNode(transNode, parentUiNode, tree, childIndex);
    if (newUiNodeOpt.isEmpty()) {
      return Optional.empty();
    }
    DefaultMutableTreeNode newUiNode = newUiNodeOpt.get();
    Element newXmlNode = fileEditor.getXmlNodeByUiNode(newUiNode);
    if (removeNode) {
      tree.removeNodeFromParent(transNode);
    }
    moveChildrenToNewNode(newUiNode, newXmlNode);
    expandPathAndRecollectStates(tree, expanded, newUiNode, expandedStateSet);
    return newUiNodeOpt;
  }

  private Optional<DefaultMutableTreeNode> insertNewChildNode(DefaultMutableTreeNode transNode, DefaultMutableTreeNode parentUiNode,
                                                    XmlPreviewTree tree, int childIndex) {
    Optional<DefaultMutableTreeNode> newUiNodeOpt = createNodeFromExisting(transNode, parentUiNode, new TreePath(transNode.getPath()), childIndex);
    newUiNodeOpt.ifPresent(newUiNode -> {
      ((DefaultTreeModel)tree.getModel()).insertNodeInto(newUiNode, parentUiNode, childIndex);
    });
    return newUiNodeOpt;
  }

  private void expandPathAndRecollectStates(XmlPreviewTree tree, boolean expanded, DefaultMutableTreeNode newUiNode, Set<String> expandedStateSet) {
    if (expanded) {
      tree.expandPath(new TreePath(newUiNode.getPath()));
    }
    TreeExpansionManager.expandTree(tree, newUiNode, newUiNode, expandedStateSet);
    fileEditor.getXmlTree().recollectExpandedStates();
  }

  private DefaultMutableTreeNode convertTagToUiNode(Tag<?> tag, DefaultMutableTreeNode parentUiNode, int insertIndex) {
    Element parentXmlElement = fileEditor.getXmlNodeByUiNode(parentUiNode);
    DefaultMutableTreeNode newUiNode = new DefaultMutableTreeNode(tag);
    Element newXmlElement = TagStructureProducerHolder.getPopulatedXmlElement(tag, parentXmlElement, fileEditor.getProject());
    XMLUtil.insertToParent(newXmlElement, parentXmlElement, insertIndex);
    fileEditor.putUiNodeToXmlNode(newUiNode, newXmlElement);
    return newUiNode;
  }

  private Optional<DefaultMutableTreeNode> createNodeFromExisting(DefaultMutableTreeNode xmlTreeNode, DefaultMutableTreeNode parentNode,
                                                        TreePath copyNodePath, int insertIndex) {
    Element parentElement = fileEditor.getXmlNodeByUiNode(parentNode);
    Optional<Element> element = getCopyNode(xmlTreeNode, copyNodePath, parentElement);
    if (element.isEmpty()) {
      return Optional.empty();
    }
    Element newElement = (Element)element.get().cloneNode(true);
    XMLUtil.insertToParent(newElement, parentElement, insertIndex);
    Tag<?> nodeTag = (Tag<?>)xmlTreeNode.getUserObject();
    if (TagUtils.isSwipeNativeTag(nodeTag)) {
      nodeTag = TagUtils.getCorrectSwipeTag(((Tag<?>)parentNode.getUserObject()));
    }
    DefaultMutableTreeNode newXmlTreeNode = new DefaultMutableTreeNode(nodeTag);
    fileEditor.putUiNodeToXmlNode(newXmlTreeNode, newElement);
    return Optional.of(newXmlTreeNode);
  }

  private Optional<Element> getCopyNode(DefaultMutableTreeNode xmlTreeNode, TreePath copyNodePath, Element parentElement) {
    Element element = fileEditor.getXmlNodeByUiNode(xmlTreeNode);
    if (element == null) {
      element = (Element)TreeUtils.findXmlNodeByPath(copyNodePath, parentElement.getOwnerDocument());
    }
    Tag<?> nodeTag = (Tag<?>)xmlTreeNode.getUserObject();
    if (TagUtils.isSwipeNativeTag(nodeTag)) {
      element = getCorrectSwipeXmlNode(parentElement, element);
    }
    return Optional.ofNullable(element);
  }

  @Override
  public void exportAsDrag(JComponent comp, InputEvent e, int action) {
    UIUtils.installBlankDragCursor();
    super.exportAsDrag(comp, e, action);
  }

  @Override
  public int getSourceActions(JComponent c) {
    return COPY_OR_MOVE;
  }

  @Override
  protected Transferable createTransferable(JComponent c) {
    if (c instanceof XmlPreviewTree tree) {
      TreePath[] paths = tree.getSelectionPaths();
      if (paths == null || paths.length == 0) {
        return null;
      }
      transferredNodes = new DefaultMutableTreeNode[paths.length];
      IntStream.range(0, transferredNodes.length).forEach(i -> {
        transferredNodes[i] = (DefaultMutableTreeNode)paths[i].getLastPathComponent();
      });
      setDragImageFromNode(transferredNodes[0]);
      return (Tag<?>)transferredNodes[0].getUserObject();
    }
    return null;
  }

  private void setDragImageFromNode(final DefaultMutableTreeNode draggedNode) {
    Tag<?> tag = (Tag<?>)draggedNode.getUserObject();
    PaletteTagDragComponent dragComponent =
      new PaletteTagDragComponent(tag, TagHolder.getTagIcons().get(tag.getClazz().getSimpleName()));
    setDragImage(UIUtils.createDragImage(dragComponent));
    setDragImageOffset(new Point());
  }

  /**
   * Calculates the appropriate drop location (TreePath and index)
   * when a drag-and-drop action occurs within the tree.
   *
   * @param info Information about the drag-and-drop operation.
   * @return DropLocationInfo containing the target path and insertion index.
   */
  private DropLocationInfo getDropLocationInfo(TransferSupport info) {
    if (!info.isDrop()) {
      return getNonDropLocationInfo(info);
    }

    JTree.DropLocation dropLocation = (JTree.DropLocation)info.getDropLocation();
    Point point = dropLocation.getDropPoint();

    TreePath exactPath = getExactPathForDrop(point);
    if (exactPath == null) {
      return new DropLocationInfo(dropLocation.getPath(), -1);
    }

    DefaultMutableTreeNode targetNode = (DefaultMutableTreeNode)exactPath.getLastPathComponent();

    if (isRepeatNode(targetNode) && isValidDropTarget(targetNode, info)) {
      return getRepeatNodeDropLocationInfo(targetNode, dropLocation, point);
    }

    if (!isValidDropTarget(targetNode, info)) {
      targetNode = findValidParentNode(targetNode, info, point);
      if (targetNode == null) {
        return new DropLocationInfo(dropLocation.getPath(), -1);
      }
      exactPath = new TreePath(targetNode.getPath());
    }

    int childIndex = calculateChildIndex(targetNode, dropLocation, point);

    return new DropLocationInfo(exactPath, childIndex);
  }

  /**
   * Determines if the given tree node is a "repeat" node type.
   *
   * @param node The tree node to check.
   * @return true if the node is a repeat node; false otherwise.
   */
  private boolean isRepeatNode(DefaultMutableTreeNode node) {
    Tag<?> tag = (Tag<?>)node.getUserObject();
    return tag.getClazz().equals(Repeat.class)
           || tag.getClazz().equals(MobilebrowserRepeat.class)
           || tag.getClazz().equals(WebRepeat.class)
           || tag.getClazz().equals(NativeRepeat.class);
  }

  /**
   * Calculates the drop location specifically for "repeat" nodes, considering the horizontal mouse position (X coordinate)
   * to determine the desired nesting level.
   *
   * @param targetNode   Node under the cursor.
   * @param dropLocation The original drop location provided by JTree.
   * @param point        Mouse cursor position.
   * @return DropLocationInfo with the determined parent node and insertion index.
   */
  private DropLocationInfo getRepeatNodeDropLocationInfo(DefaultMutableTreeNode targetNode,
                                                         JTree.DropLocation dropLocation,
                                                         Point point) {
    int desiredLevel = calculateLevelByXCoordinate(point.x);
    DefaultMutableTreeNode parentNode = findParentNodeByLevel(targetNode, desiredLevel);
    if(parentNode == null){
      parentNode = targetNode;
      while (parentNode.getParent() != null && parentNode.getParent() instanceof DefaultMutableTreeNode) {
        parentNode = (DefaultMutableTreeNode)parentNode.getParent();
      }
    }
    int childIndex = calculateChildIndex(parentNode, dropLocation, point);
    return new DropLocationInfo(new TreePath(parentNode.getPath()), childIndex);
  }

  /**
   * Calculates the desired nesting level based on the horizontal position of the cursor.
   *
   * @param xCoordinate The horizontal position of the cursor.
   * @return Calculated nesting level (0-based).
   */
  private int calculateLevelByXCoordinate(int xCoordinate) {
    int indentPerLevel = 20;
    return Math.max(xCoordinate / indentPerLevel, 0);
  }

  /**
   * Finds the appropriate parent node at the given desired nesting level.
   * Adjusts the target node up or down the tree to match the desired level.
   *
   * @param targetNode   Node currently targeted by cursor.
   * @param desiredLevel The level of nesting desired.
   * @return Parent node matching the desired nesting level.
   */
  private DefaultMutableTreeNode findParentNodeByLevel(DefaultMutableTreeNode targetNode, int desiredLevel) {
    if (targetNode.getLevel() == desiredLevel) {
      return (DefaultMutableTreeNode)targetNode.getParent();
    }
    else if (targetNode.getLevel() < desiredLevel) {
      return targetNode;
    }
    else {
      DefaultMutableTreeNode parent = targetNode;
      while (parent != null && parent.getLevel() > desiredLevel) {
        parent = (DefaultMutableTreeNode)parent.getParent();
      }
      return parent != null ? (DefaultMutableTreeNode)parent.getParent() : (DefaultMutableTreeNode)xmlTree.getModel().getRoot();
    }
  }

  /**
   * Calculates drop location info when there is no actual drop event (e.g., copy-paste operation).
   *
   * @param info TransferSupport containing details of the transfer operation.
   * @return DropLocationInfo with selection path and default index.
   */
  private DropLocationInfo getNonDropLocationInfo(TransferSupport info) {
    XmlPreviewTree tree = (XmlPreviewTree)info.getComponent();
    TreePath selection = tree.getSelectionPath();
    return new DropLocationInfo(selection, -1);
  }

  /**
   * Retrieves the exact tree path at the given cursor position, or the nearest path if exact is not found.
   *
   * @param point Cursor position.
   * @return TreePath closest to the provided cursor point.
   */
  private TreePath getExactPathForDrop(Point point) {
    int margin = 20;
    TreePath path = xmlTree.getPathForLocation(point.x, point.y - margin);
    return (path != null) ? path : xmlTree.getClosestPathForLocation(point.x, point.y);
  }

  /**
   * Calculates the insertion index for the new node under the specified target node.
   *
   * @param targetNode   Parent node under which the new node will be placed.
   * @param dropLocation Original drop location from JTree.
   * @param point        Cursor position.
   * @return Index at which the new node should be inserted.
   */
  private int calculateChildIndex(DefaultMutableTreeNode targetNode, JTree.DropLocation dropLocation, Point point) {
    int childIndex = dropLocation.getChildIndex();
    int childCount = targetNode.getChildCount();

    if (childCount == 0) {
      return 0;
    }

    if (isDropPointBelowLastChild(targetNode, point)) {
      return childCount;
    }

    if (childIndex < 0 || childIndex > childCount) {
      return childCount;
    }

    return childIndex;
  }

  /**
   * Checks whether the cursor drop-point is positioned below the last child of the target node.
   *
   * @param targetNode Node whose children are checked.
   * @param point      Cursor position.
   * @return true if drop-point is below the last child; false otherwise.
   */
  private boolean isDropPointBelowLastChild(DefaultMutableTreeNode targetNode, Point point) {
    int childCount = targetNode.getChildCount();
    if (childCount == 0) return false;

    for (int i = 0; i < childCount; i++) {
      DefaultMutableTreeNode child = (DefaultMutableTreeNode) targetNode.getChildAt(i);
      TreePath childPath = new TreePath(child.getPath());
      Rectangle bounds = xmlTree.getPathBounds(childPath);

      if (bounds != null && point.y < bounds.y + bounds.height / 2) {
        return false;
      }
    }
    return true;
  }


  /**
   * Finds a valid parent node for drop operation by traversing up from the initial target node.
   *
   * @param node    Initial node at cursor position.
   * @param support TransferSupport providing transfer data.
   * @param point   Cursor position.
   * @return Closest valid parent node or null if none found.
   */
  private DefaultMutableTreeNode findValidParentNode(DefaultMutableTreeNode node, TransferSupport support, Point point) {
    while (node != null) {
      if (isNodeWithinBoundsAndValid(node, support, point)) {
        return node;
      }
      node = (DefaultMutableTreeNode)node.getParent();
    }
    return null;
  }

  /**
   * Checks whether a node is valid for dropping based on its bounds and internal validation logic.
   *
   * @param node    Node to validate.
   * @param support TransferSupport object with transfer details.
   * @param point   Cursor position.
   * @return true if node is valid for drop; false otherwise.
   */
  private boolean isNodeWithinBoundsAndValid(DefaultMutableTreeNode node, TransferSupport support, Point point) {
    TreePath path = new TreePath(node.getPath());
    Rectangle bounds = xmlTree.getPathBounds(path);

    return bounds != null && isPointWithinBounds(point, bounds) && isValidDropTarget(node, support);
  }

  /**
   * Determines whether the provided cursor position (point) is within the given rectangle (bounds).
   *
   * @param point  Cursor position.
   * @param bounds Rectangle defining the bounds of the node.
   * @return true if cursor is within bounds; false otherwise.
   */
  private static boolean isPointWithinBounds(Point point, Rectangle bounds) {
    return point.x >= bounds.x && point.x <= (bounds.x + bounds.width);
  }

  private boolean isValidDropTarget(DefaultMutableTreeNode uiNode, TransferSupport support) {
    if (uiNode != null) {
      try {
        Tag<?> newTag = getTagFromTransferable(support);
        int insertIndex = ((JTree.DropLocation)support.getDropLocation()).getChildIndex();
        return isDropAllowedForTargetTag(uiNode, insertIndex, newTag);
      }
      catch (UnsupportedFlavorException | IOException e) {
        throw new RuntimeException(e);
      }
    }
    return false;
  }

  public boolean isDropAllowedForTargetTag(XmlPreviewTree tree, DefaultMutableTreeNode uiNode,
                                           DefaultMutableTreeNode copiedNode, int insertIndex) {
    this.xmlTree = tree;
    Tag<?> newTag = (Tag<?>)copiedNode.getUserObject();
    return isDropAllowedForTargetTag(uiNode, insertIndex, newTag);
  }

  private boolean isDropAllowedForTargetTag(DefaultMutableTreeNode uiNode, int insertIndex, Tag<?> newTag) {
    Tag<?> dropTargetTag = (Tag<?>)uiNode.getUserObject();
    if (childTransferIsNotAllowedForParentTag(uiNode, dropTargetTag)){
      return false;
    }
    if (isTagImportForbidden(newTag, dropTargetTag, insertIndex)) {
      return false;
    }
    return isDropAllowedForTargetTag(uiNode, dropTargetTag, newTag);
  }

  private boolean isDropAllowedForTargetTag(DefaultMutableTreeNode uiNode, Tag<?> dropTargetTag, Tag<?> newTag) {
    Relation relation = dropTargetTag.getSubTagRelationMap().get(newTag.getClazz());
    if (relation != null || isDropAllowedDueToAdditionalRules(newTag, dropTargetTag)) {
      List<? extends Class<?>> choiceRestrictedFields = getFieldsRestrictedWithChoiceAnnotation(dropTargetTag);
      Set<? extends Class<?>> uiNodeChildClasses = getFieldsAlreadyPresentInUiNode(uiNode);
      return !ContainerUtil.exists(uiNodeChildClasses, choiceRestrictedFields::contains);
    }
    return false;
  }

  /**
   * Checks of there any custom dropping rules that allows to drop new tag to target tag.
   *
   * @param newTag        tag that needs to be dropped
   * @param dropTargetTag target tag to which user wants to drop new tag
   * @return true if some rule allows dropping
   */
  private static boolean isDropAllowedDueToAdditionalRules(Tag<?> newTag, Tag<?> dropTargetTag) {
    return ContainerUtil.exists(additionalRelationshipRules, p -> p.test(newTag, dropTargetTag));
  }

  /**
   * Restricts dropping of child element in parent node, if child element already exists. Annotation on parent class is used
   * to determine the number of child node elements allowed (default is 1). Used in commands, where child nodes are created in Palette
   * for dropping in parent tree node elements
   *
   * @param uiNode        node representing the drop location
   * @param dropTargetTag tag at which drop calculation is performed
   * @return true if it is not allowed to add child node to parent node in xml tree
   */
  private boolean childTransferIsNotAllowedForParentTag(DefaultMutableTreeNode uiNode, Tag<?> dropTargetTag) {
    if (dropTargetTag.getXmlTagName() != null && dropTargetTag.getClazz().isAnnotationPresent(NumberOfChildElementsAllowed.class)) {
      int maxChildAllowed = dropTargetTag.getClazz().getAnnotation(NumberOfChildElementsAllowed.class).value();
      if (uiNode.getChildCount() >= maxChildAllowed) {
        return true;
      }
    }
    return false;
  }

  private boolean isTagImportForbidden(Tag<?> tag, Tag<?> parentTag, int pasteIndex) {
    if (IGNORED_TAG_CLASSES.contains(tag.getClazz())) {
      return true;
    }
    return parentTag != null && parentTag.getClazz().equals(Scenario.class) && pasteIndex >= 0 && pasteIndex < 2;
  }

  private List<? extends Class<?>> getFieldsRestrictedWithChoiceAnnotation(Tag<?> dropTargetTag) {
    return Arrays.stream(dropTargetTag.getClazz().getDeclaredFields())
      .filter(f -> f.isAnnotationPresent(Choice.class))
      .map(Field::getType)
      .toList();
  }

  private Set<? extends Class<?>> getFieldsAlreadyPresentInUiNode(DefaultMutableTreeNode uiNode) {
    return IntStream.range(0, uiNode.getChildCount())
      .mapToObj(i -> xmlTree.getModel().getChild(uiNode, i))
      .map(node -> ((DefaultMutableTreeNode)node).getUserObject())
      .map(tag -> ((Tag<?>)tag).getClazz())
      .collect(Collectors.toSet());
  }

  private boolean isMouseOverEmptyNode(DefaultMutableTreeNode parentNode, XmlPreviewTree xmlTree, TreePath path) {
    if (parentNode.getChildCount() == 0) {
      Point mouse = MouseInfo.getPointerInfo().getLocation();
      SwingUtilities.convertPointFromScreen(mouse, xmlTree);

      Rectangle parentBounds = xmlTree.getPathBounds(path);
      if (parentBounds == null) {
        xmlTree.clearDropLocationInfo();
        return false;
      }

      boolean inWidth = mouse.x >= parentBounds.x && mouse.x <= (parentBounds.x + parentBounds.width);
      boolean belowOrOnParent = mouse.y >= parentBounds.y;

      if (!inWidth || !belowOrOnParent) {
        xmlTree.clearDropLocationInfo();
        return false;
      }
    }
    return true;
  }

  private static Element getCorrectSwipeXmlNode(Element parentElement, Element element) {
    if (parentElement.getTagName().equals(TestlumNodeNamesBundle.message("node.repeat"))) {
      return XMLUtil.copyElementWithNewName(element, TestlumNodeNamesBundle.message("node.swipeNative"));
    } else {
      return XMLUtil.copyElementWithNewName(element, TestlumNodeNamesBundle.message("node.swipe"));
    }
  }

}
