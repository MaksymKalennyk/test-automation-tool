// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree;

import com.intellij.ide.CopyProvider;
import com.intellij.ide.PasteProvider;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.actionSystem.DataProvider;
import com.intellij.openapi.actionSystem.PlatformDataKeys;
import com.intellij.openapi.command.CommandProcessor;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.XmlNodePathBuilder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.dnd.DropLocationInfo;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.dnd.XmlTreeTransferHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.action.DeleteNodeClickAction;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.action.ImageAreaExclusionViewClickAction;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.action.RunRecorderClickAction;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.action.RunThisScenarioClickAction;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.action.ScenarioTreeClickAction;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.BeforeNodeRemovedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeAddedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeCopiedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeDoubleClickedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeMovedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeRemovedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeSelectedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.XmlPreviewTreeEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.XmlPreviewTreeListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.XmlTreeEventHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.impl.AddNodeEventHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.impl.BeforeNodeRemovedEventHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.impl.MoveNodeEventHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.impl.RemoveNodeEventHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.impl.CopyNodeEventHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.ui.CustomTreeSelectionModel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.ui.CustomTreeUI;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.TagRenderer;
import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.ui.MessageType;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.testlum.impl.TestlumIdeBundle;
import com.intellij.ui.KeyStrokeAdapter;
import com.intellij.ui.awt.RelativePoint;
import com.intellij.ui.treeStructure.Tree;
import com.intellij.util.ui.UIUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.DropMode;
import javax.swing.JTree;
import javax.swing.ToolTipManager;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree.XmlNodesTransferable.TREE_PATH_FLAVOR;

/**
 * Represents structure of scenario via UI
 * and provides to user ability to change scenario structure
 * (add/remove nodes, change their order etc.)
 * via UI
 *
 * @author Serhii Diakonov
 */
public class XmlPreviewTree extends Tree implements CopyProvider, PasteProvider, DataProvider {

  private static final Map<Class<? extends XmlPreviewTreeEvent>, XmlTreeEventHandler> EVENT_HANDLERS = Map.ofEntries(
    Map.entry(NodeMovedEvent.class, new MoveNodeEventHandler()),
    Map.entry(NodeAddedEvent.class, new AddNodeEventHandler()),
    Map.entry(NodeRemovedEvent.class, new RemoveNodeEventHandler()),
    Map.entry(BeforeNodeRemovedEvent.class, new BeforeNodeRemovedEventHandler()),
    Map.entry(NodeCopiedEvent.class, new CopyNodeEventHandler())
  );

  private final XmlTreeTransferHandler customTransferHandler;

  private final DefaultMutableTreeNode rootNode;

  private final XmlPreviewFileEditor fileEditor;

  private final Map<Class<? extends XmlPreviewTreeEvent>, List<XmlPreviewTreeListener<? extends XmlPreviewTreeEvent>>> listeners
    = new HashMap<>();

  private final Set<VirtualFile> watchedIncludedFiles = new HashSet<>();

  private DefaultMutableTreeNode hoveredNode;

  private DropLocationInfo dropLocationInfo;

  private static final Set<String> expandedNodeIds = new HashSet<>();

  private final Map<String, TagRenderer> cellRenderers = new HashMap<>();

  private TagRenderer cellRenderer(String tagName) {
    return cellRenderers.computeIfAbsent(tagName, n -> TagHolder.createTagRenderer(n, fileEditor));
  }

  public XmlPreviewTree(XmlPreviewFileEditor fileEditor) {
    super(new DefaultMutableTreeNode(TagHolder.getTags().get("scenario")));

    setUI(new CustomTreeUI(this::getDropLocationInfo, this::getRoot));
    rootNode = (DefaultMutableTreeNode)getModel().getRoot();
    this.fileEditor = fileEditor;
    setRowHeight(-1);
    addKeyListener(new CustomKeyStrokeAdapter());
    CustomTreeSelectionModel selectionModel = new CustomTreeSelectionModel();
    selectionModel.setSelectionMode(TreeSelectionModel.DISCONTIGUOUS_TREE_SELECTION);
    this.setSelectionModel(selectionModel);

    setToggleClickCount(0);

    //todo remove motion listener after applying enhanced drop location rendering
    addMouseMotionListener(new CustomMouseAdapter());
    addMouseListener(new CustomMouseAdapter());
    addTreeExpansionListener(new CustomTreeExpansionListener());

    populateXmlTree();
    setCellRenderer(new CustomTreeCellRenderer());
    setRootVisible(true);

    //configure DnD (drag-and-drop)
    setDragEnabled(true);
    setDropMode(DropMode.ON_OR_INSERT);
    this.customTransferHandler = new XmlTreeTransferHandler(fileEditor);
    setTransferHandler(customTransferHandler);
    //addPropertyChangeListener("dropLocation", new DropLocationPainter());

    EVENT_HANDLERS.forEach((eventType, handler) -> {
      addXmlPreviewTreeListener(eventType, e -> handler.processXmlTreeEvent(e, fileEditor));
    });

    ToolTipManager.sharedInstance().registerComponent(this);
  }

  @Override
  public Dimension getPreferredSize() {
    Dimension original = super.getPreferredSize();
    return new Dimension(original.width, original.height + 200);
  }

  @Override
  public Cursor getCursor() {
    Cursor blankCursor = UIUtils.getWindowsDndBlankCursor();
    return blankCursor != null ? blankCursor : super.getCursor();
  }

  @Override
  public void scrollPathToVisible(@Nullable TreePath path) {
  }

  public void setDropLocationInfo(DropLocationInfo info) {
    this.dropLocationInfo = info;
    repaint();
  }

  public DropLocationInfo getDropLocationInfo() {
    return dropLocationInfo;
  }

  public void clearDropLocationInfo() {
    this.dropLocationInfo = null;
  }


  public void removeNodeFromParent(DefaultMutableTreeNode selectedNode) {
    if (!selectedNode.equals(getModel().getRoot())) {
      ((DefaultTreeModel)getModel()).removeNodeFromParent(selectedNode);
      Element removedElement = fileEditor.removeDocumentNodeByUiNode(selectedNode);
      XMLUtil.removeNodeFromParent(XmlNodePathBuilder.resolveLiveNode(fileEditor.getDOMDocument(), removedElement));
    }
  }

  private void populateXmlTree() {
    Document doc = fileEditor.getDOMDocument();
    if (doc == null || doc.getDocumentElement() == null) {
      return;
    }

    Element rootElement = doc.getDocumentElement();
    rootNode.removeAllChildren();
    addNodes(rootElement, rootNode, false);
    ScenarioXmlValidator.getInstance().validate(doc);
  }

  public DefaultMutableTreeNode getRoot() {
    return rootNode;
  }

  public Set<String> getExpandedNodeIds() {
    return expandedNodeIds;
  }

  public void removeNodeFromExpandedSet(DefaultMutableTreeNode selectedNode) {
    expandedNodeIds.remove(TagUtils.getParentHierarchyWithIndices(selectedNode));
  }

  @SuppressWarnings("unchecked")
  public <T extends XmlPreviewTreeEvent> void fireEvent(T event) {
    for (XmlPreviewTreeListener listener : listeners.get(event.getClass())) {
      listener.processEvent(event);
    }
  }

  public <T extends XmlPreviewTreeEvent> void addXmlPreviewTreeListener(Class<T> targetEventType, XmlPreviewTreeListener<T> listener) {
    listeners.putIfAbsent(targetEventType, new ArrayList<>());
    listeners.get(targetEventType).add(listener);
  }

  private void removeNode(DefaultMutableTreeNode treeNode) {
    CommandProcessor.getInstance().executeCommand(
      fileEditor.getProject(),
      () -> {
        Element nodeToRemove = fileEditor.getXmlNodeByUiNode(treeNode);
        fireEvent(new BeforeNodeRemovedEvent(treeNode, nodeToRemove));
        removeNodeFromParent(treeNode);
        fireEvent(new NodeRemovedEvent(treeNode, nodeToRemove));
      },
      "Remove Node",
      null);
  }

  private void addNodes(Element xmlNode, DefaultMutableTreeNode uiNode, boolean hideChildren) {
    fileEditor.putUiNodeToXmlNode(uiNode, xmlNode);
    for (Node childXmlNode : XMLUtil.getElementNodes(xmlNode)) {
      Tag<?> tag = TagHolder.tryFindTagByContext(childXmlNode);
      if (tag == null) {
        tag = TagHolder.tryFindTagByXmlNode(childXmlNode);
      }
      if (tag != null) {
        DefaultMutableTreeNode childUiNode = new DefaultMutableTreeNode(childXmlNode.getNodeName());
        childUiNode.setUserObject(tag);
        if (!hideChildren) {
          uiNode.add(childUiNode);
        }
        addNodes((Element)childXmlNode, childUiNode, hideChildren || TagUtils.areChildrenHidden(tag.getClazz()));
      }
    }
  }

  /**
   * Processes mouse events occurring on the tree. The method is overridden because basic mouse listener
   * gets executed before {@code CustomMouseAdapter} and always updates tree selection - thus it made
   * it impossible to swallow selection whenever the user clicks the "Run This Scenario" button area
   * (https://jira.knubisoft.com/browse/TBE-2712). But with this overriden implementation, we skip
   * node's selection in this case.
   */
  @Override
  protected void processMouseEvent(MouseEvent e) {
    if (e.getID() == MouseEvent.MOUSE_PRESSED || e.getID() == MouseEvent.MOUSE_RELEASED || e.getID() == MouseEvent.MOUSE_CLICKED) {
      TreePath path = getPathForLocation(e.getX(), e.getY());
      if (path != null) {
        Rectangle nodeBounds = getPathBounds(path);
        DefaultMutableTreeNode node = (DefaultMutableTreeNode)path.getLastPathComponent();
        RunThisScenarioClickAction runAction = new RunThisScenarioClickAction();
        if (nodeBounds != null && runAction.isHit(e, nodeBounds, node)) {
          runAction.execute(e, node, fileEditor);
          return;
        }
      }
    }
    super.processMouseEvent(e);
  }

  /**
   * Copies the currently selected nodes of this XML preview tree to the clipboard.
   *
   * <p>The payload placed on the clipboard contains a list of {@link TreePath} instances
   * representing the selection.</p>
   *
   */
  @Override
  public void performCopy(@NotNull DataContext dataContext) {
    TreePath[] selectedPaths = getSelectionPaths();
    if (selectedPaths == null || selectedPaths.length == 0) {
      return;
    }
    CopyPasteManager.getInstance().setContents(new XmlNodesTransferable(List.of(selectedPaths)));
  }

  /**
   * Pastes previously copied XML tree nodes from the clipboard into this tree.
   *
   * <p>Copied nodes are inserted as siblings immediately after the currently selected
   * node, under the same parent, preserving their original order. Before insertion,
   * each candidate node is validated whether the target location allows the node.
   * In case of error, user will see an error balloon under the target location.</p>
   *
   */
  @Override
  public void performPaste(@NotNull DataContext dataContext) {
    Transferable contents = CopyPasteManager.getInstance().getContents();
    if (contents == null || !contents.isDataFlavorSupported(TREE_PATH_FLAVOR)) {
      return;
    }
    try {
      List<TreePath> copiedPaths = (List<TreePath>)contents.getTransferData(TREE_PATH_FLAVOR);
      TreePath targetPath = getSelectionPath();
      if (targetPath == null) {
        return;
      }
      DefaultMutableTreeNode targetSibling = (DefaultMutableTreeNode)targetPath.getLastPathComponent();
      DefaultMutableTreeNode targetParent = (DefaultMutableTreeNode)targetSibling.getParent();
      if (targetParent == null) {
        return;
      }
      pastePathsToTargetNode(copiedPaths, targetParent, targetSibling, targetPath);
      fileEditor.getFileEditorState().markUiAsDirty();
      revalidate();
      repaint();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void pastePathsToTargetNode(List<TreePath> copiedPaths, DefaultMutableTreeNode targetParent,
                                      DefaultMutableTreeNode targetSibling, TreePath targetPath) {
    for (int i = 0; i < copiedPaths.size(); i++) {
      int childIndex = targetParent.getIndex(targetSibling) + 1 + i;
      DefaultMutableTreeNode copyNode = (DefaultMutableTreeNode)copiedPaths.get(i).getLastPathComponent();
      if (!customTransferHandler.isDropAllowedForTargetTag(this, targetParent, copyNode, childIndex)) {
        createPasteErrorBalloon(targetSibling);
        continue;
      }
      customTransferHandler.copyTagFromXmlPreviewTree(this, targetPath, childIndex, copyNode);
    }
  }

  private void createPasteErrorBalloon(DefaultMutableTreeNode targetSibling) {
    Rectangle bounds = this.getPathBounds(new TreePath(targetSibling.getPath()));
    if (bounds != null) {
      Point balloonAppearPoint = new Point(bounds.x + bounds.width / 2, bounds.y + bounds.height);
      JBPopupFactory.getInstance()
        .createHtmlTextBalloonBuilder(TestlumIdeBundle.message("tree.error.paste"), MessageType.ERROR, null)
        .setFadeoutTime(700)
        .createBalloon()
        .show(new RelativePoint(this, balloonAppearPoint), Balloon.Position.above);
    }
  }

  @Override
  public @Nullable Object getData(@NotNull String dataId) {
    if (PlatformDataKeys.COPY_PROVIDER.is(dataId) || PlatformDataKeys.PASTE_PROVIDER.is(dataId)) {
      return this;
    }
    return null;
  }

  @Override
  public boolean isCopyEnabled(@NotNull DataContext dataContext) {
    return getSelectionPaths() != null;
  }

  @Override
  public boolean isCopyVisible(@NotNull DataContext dataContext) {
    return true;
  }

  @Override
  public boolean isPasteEnabled(@NotNull DataContext dataContext) {
    return getSelectionPath() != null && isPastePossible(dataContext);
  }

  @Override
  public boolean isPastePossible(@NotNull DataContext dataContext) {
    return CopyPasteManager.getInstance().areDataFlavorsAvailable(TREE_PATH_FLAVOR);
  }

  public void recollectExpandedStates() {
    expandedNodeIds.clear();
    expandedNodeIds.addAll(TreeExpansionManager.trackExpandedStates(this, rootNode));
  }

  @Override
  public String getToolTipText(MouseEvent e) {
    return Optional.ofNullable(getPathForLocation(e.getX(), e.getY()))
      .flatMap(path -> {
        DefaultMutableTreeNode node = (DefaultMutableTreeNode)path.getLastPathComponent();
        Rectangle bounds = getPathBounds(path);
        if (bounds == null) {
          return Optional.empty();
        }

        return getClickActions().stream()
          .filter(action -> action.isHit(e, bounds, node))
          .map(ScenarioTreeClickAction::getToolTipText)
          .flatMap(Optional::stream)
          .findFirst();
      })
      .orElseGet(() -> super.getToolTipText(e));
  }

  /**
   * Provides the available specialized click actions on nodes in scenario tree.
   */
  private List<ScenarioTreeClickAction> getClickActions() {
    return List.of(
      new DeleteNodeClickAction(this),
      new ImageAreaExclusionViewClickAction(),
      new RunRecorderClickAction()
    );
  }

  private class CustomKeyStrokeAdapter extends KeyStrokeAdapter {
    @Override
    public void keyPressed(KeyEvent event) {
      super.keyPressed(event);

      //todo add validation to forbid deletion of a node
      // and a part of another sibling node which breaks XML structure
      if (event.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
        DefaultMutableTreeNode[] selectedNodes = getSelectedNodes(DefaultMutableTreeNode.class, null);
        if (selectedNodes.length > 0) {
          Arrays.stream(selectedNodes).forEach(XmlPreviewTree.this::removeNodeFromParent);
        }
      }
    }
  }

  private class CustomMouseAdapter extends MouseAdapter {
    @Override
    public void mouseMoved(MouseEvent e) {
      TreePath path = getPathForLocation(e.getX(), e.getY());
      hoveredNode = path != null ? (DefaultMutableTreeNode) path.getLastPathComponent() : null;
      UIUtil.repaintViewport(XmlPreviewTree.this);
    }

    @Override
    public void mouseClicked(final MouseEvent e) {
      Optional.ofNullable(getPathForLocation(e.getX(), e.getY()))
        .ifPresent(path -> handlePathInteraction(e, path));
    }

    private void handlePathInteraction(final MouseEvent e, final TreePath path) {
      DefaultMutableTreeNode node = (DefaultMutableTreeNode)path.getLastPathComponent();

      if (e.getClickCount() == 2) {
        fireEvent(new NodeDoubleClickedEvent(node));
        return;
      }

      if (e.getClickCount() == 1) {
        Optional.ofNullable(getPathBounds(path))
          .ifPresent(bounds -> dispatchSingleClick(e, bounds, node));
      }
    }

    /**
     * Dispatches the click to the first matching specialized action,
     * or fires a selection event if no hit-box was targeted.
     */
    private void dispatchSingleClick(MouseEvent e, Rectangle bounds, DefaultMutableTreeNode node) {
      getClickActions().stream()
        .filter(action -> action.isHit(e, bounds, node))
        .findFirst()
        .ifPresentOrElse(
          action -> action.execute(e, node, fileEditor),
          () -> fireEvent(new NodeSelectedEvent(node))
        );
    }
  }

  public Set<VirtualFile> getWatchedIncludedFiles() {
    return watchedIncludedFiles;
  }

  private class CustomTreeCellRenderer extends DefaultTreeCellRenderer {
    @Override
    public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected,
                                                  boolean expanded, boolean leaf, int row,
                                                  boolean hasFocus) {
      DefaultMutableTreeNode treeNode = (DefaultMutableTreeNode)value;
      Object userObject = treeNode.getUserObject();
      if (userObject instanceof Tag<?> tag) {
        return cellRenderer(tag.getName()).createXmlTreeComponent(treeNode, selected, value == hoveredNode);
      }
      return null;
    }
  }

  private static class CustomTreeExpansionListener implements TreeExpansionListener {

    @Override
    public void treeExpanded(TreeExpansionEvent event) {
      TreePath path = event.getPath();
      DefaultMutableTreeNode node = (DefaultMutableTreeNode)path.getLastPathComponent();
      String nodeId = TagUtils.getParentHierarchyWithIndices(node);
      expandedNodeIds.add(nodeId);
    }

    @Override
    public void treeCollapsed(TreeExpansionEvent event) {
      TreePath path = event.getPath();
      DefaultMutableTreeNode node = (DefaultMutableTreeNode)path.getLastPathComponent();
      String nodeId = TagUtils.getParentHierarchyWithIndices(node);
      expandedNodeIds.remove(nodeId);
    }
  }

  /**
   * A Transferable implementation to transfer a list of tree selection paths
   * specific to the XML preview tree.
   *
   * <p>This flavor is used by copy/paste operations.</p>
   *
   */
  static class XmlNodesTransferable implements Transferable {

    public static final DataFlavor TREE_PATH_FLAVOR = new DataFlavor(List.class, "List of TreePaths");

    private final List<TreePath> paths;

    XmlNodesTransferable(List<TreePath> paths) {
      this.paths = paths;
    }

    @Override
    public DataFlavor[] getTransferDataFlavors() {
      return new DataFlavor[]{TREE_PATH_FLAVOR};
    }

    @Override
    public boolean isDataFlavorSupported(DataFlavor flavor) {
      return TREE_PATH_FLAVOR.equals(flavor);
    }

    @Override
    public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
      if (TREE_PATH_FLAVOR.equals(flavor)) {
        return paths;
      }
      throw new UnsupportedFlavorException(flavor);
    }
  }
}
