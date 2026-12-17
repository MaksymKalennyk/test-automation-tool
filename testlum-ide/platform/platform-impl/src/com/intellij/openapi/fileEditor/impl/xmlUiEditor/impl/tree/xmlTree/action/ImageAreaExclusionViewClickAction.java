package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.action;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Image;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.util.TreeUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumIdeBundle;
import org.w3c.dom.Element;

import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.Optional;

/**
 * Handles clicks on the "Show Image" button area for nodes representing images.
 * <p>This action validates that the targeted node is an {@link Image} and that the
 * click occurs within a specific hit-box defined by a right-hand margin offset.
 * Upon execution, it opens the associated screenshot file in the IDE editor.</p>
 *
 * @author Bohdan Shakhov
 */
public final class ImageAreaExclusionViewClickAction implements ScenarioTreeClickAction {

  @Override
  public boolean isHit(final MouseEvent event, final Rectangle bounds, final DefaultMutableTreeNode clickedNode) {
    return isClickInsideShowImageButtonArea(event.getX(), event.getY(), bounds, clickedNode);
  }

  @Override
  public void execute(final MouseEvent e, final DefaultMutableTreeNode clickedNode, final XmlPreviewFileEditor fileEditor) {
    openImagePreviewEditor(e.getPoint(), clickedNode, fileEditor);
  }

  @Override
  public Optional<String> getToolTipText() {
    return Optional.of(TestlumComponentNamesBundle.message("tooltip.image.show"));
  }

  /**
   * Validates if the click is within the horizontal range defined by the
   * button width and right margin, and within the vertical range of the node.
   */
  private static boolean isClickInsideShowImageButtonArea(final int clickX, final int clickY, final Rectangle bounds,
                                                          final DefaultMutableTreeNode clickedNode) {
    if (!isImageNode(clickedNode)) {
      return false;
    }
    int nodeRightX = bounds.x + bounds.width;
    int rightMargin = 68;
    int buttonWidth = 20;
    int xMax = nodeRightX - rightMargin;
    int xMin = xMax - buttonWidth;
    boolean insideByX = clickX >= xMin && clickX <= xMax;
    boolean insideByY = clickY >= bounds.y && clickY <= (bounds.y + bounds.height);
    return insideByX && insideByY;
  }

  /**
   * Determines if the node represents an Image tag.
   */
  private static boolean isImageNode(final DefaultMutableTreeNode clickedNode) {
    Tag<?> currentTag = (Tag<?>)clickedNode.getUserObject();
    return currentTag.getClazz() == Image.class;
  }

  /**
   * Locates the screenshot file on the virtual file system and opens it in the editor.
   */
  private static void openImagePreviewEditor(final Point clickedPoint,
                                             final DefaultMutableTreeNode clickedNode,
                                             final XmlPreviewFileEditor fileEditor) {
    String imagePath = getImageName(clickedNode, fileEditor);
    if (imagePath.isEmpty()) {
      return;
    }
    FileUtils.getScreenshotFile(imagePath, fileEditor)
      .ifPresentOrElse(file -> {
        FileEditorManager.getInstance(ActiveProjectHolder.getActiveProject()).openFile(file, true);
        fileEditor.disposeAttributesPanel(clickedNode);
      }, () -> ApplicationManager.getApplication().invokeLater(() -> {
        TreeUtils.showWarningPopupOnXmlTree(fileEditor.getXmlTree(), clickedPoint, TestlumIdeBundle.message("image.masks.path"));
      }));
  }

  /**
   * Extracts the file attribute from the underlying XML element.
   */
  private static String getImageName(final DefaultMutableTreeNode clickedNode, final XmlPreviewFileEditor fileEditor) {
    Element xmlElement = fileEditor.getXmlNodeByUiNode(clickedNode);
    return xmlElement.getAttribute(TestlumAttributeNamesBundle.message("attribute.file"));
  }
}
