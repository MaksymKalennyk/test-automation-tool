// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.toolWindow;

import com.intellij.designer.LightToolWindow;
import com.intellij.icons.AllIcons;
import com.intellij.ide.DataManager;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.actionSystem.impl.ActionManagerImpl;
import com.intellij.openapi.actionSystem.impl.MenuItemPresentationFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel.AttributesPanel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.keymap.KeymapUtil;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ThreeComponentsSplitter;
import com.intellij.openapi.util.SystemInfo;
import com.intellij.openapi.wm.*;
import com.intellij.openapi.wm.impl.AnchoredButton;
import com.intellij.toolWindow.StripeButtonUi;
import com.intellij.ui.IdeBorderFactory;
import com.intellij.ui.InplaceButton;
import com.intellij.ui.SideBorder;
import com.intellij.ui.UIBundle;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.panels.Wrapper;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentManager;
import com.intellij.ui.tabs.TabsUtil;
import com.intellij.util.ui.EmptyIcon;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;

/**
 * Represents a tool window for {@link XmlPreviewFileEditor}
 * For now it's used for Palette panel and Attributes panel.
 * Any panel can be set inside this component. It's a wrapper for providing the following functionality:
 * <br><br>
 * 1. Placing this window wherever user wants (a separate floating window,
 * on the left/right side of the editor, in the top/bottom of the editor)
 * <br>
 * 2. Minimizing/maximizing the window
 * <br>
 * 3. Performing <b>search</b> operation above its content
 *
 * @see LightToolWindow
 */
public class EmbeddedToolWindow extends JPanel {
  private static final String EDITOR_MODE = "XML_EDITOR_MODE";
  private static final String PROPERTY_KEY_FORMAT = "%s.%s.%s.%s";
  private static final String SHOW_KEY = "SHOW";
  private static final String WIDTH_KEY = "WIDTH";
  private static final int MINIMIZE_WIDTH = 25;

  private final Project myProject;
  private final HeaderPanel myHeader;
  private final JLabel myTitleLabel;
  private final JPanel contentWrapper;
  private final PropertiesComponent myPropertiesComponent;
  private final String myShowStateKey;
  private final String myWidthKey;
  private final Icon myIcon;
  private final ThreeComponentsSplitter mySplitter;
  private final int defaultPreferredWidth;

  private AnchoredButton myMinimizeButton;
  private JPanel myMinimizeComponent;
  private ToolWindowAnchor myAnchor;
  private boolean myShowContent;
  private int myCurrentWidth;
  private JComponent myComponent;

  public EmbeddedToolWindow(XmlPreviewFileEditor fileEditor,
                            JComponent component,
                            String title,
                            ToolWindowAnchor anchor,
                            ThreeComponentsSplitter splitter,
                            Icon icon,
                            int defaultPreferredWidth) {
    super(new BorderLayout());
    setBorder(BorderFactory.createLineBorder(JBUI.CurrentTheme.EditorTabs.borderColor()));
    this.myProject = fileEditor.getProject();
    this.myAnchor = anchor;
    this.mySplitter = splitter;
    this.myIcon = icon;
    this.myComponent = component;
    this.defaultPreferredWidth = defaultPreferredWidth;

    this.myPropertiesComponent = PropertiesComponent.getInstance(myProject);

    this.myShowStateKey = String.format(PROPERTY_KEY_FORMAT, EDITOR_MODE, fileEditor.getFile().getPath().hashCode(), title, SHOW_KEY);
    this.myWidthKey = String.format(PROPERTY_KEY_FORMAT, EDITOR_MODE, fileEditor.getFile().getPath().hashCode(), title, WIDTH_KEY);

    myHeader = new HeaderPanel();
    myHeader.setLayout(new BorderLayout());
    add(myHeader, BorderLayout.NORTH);

    myTitleLabel = BasicComponentFactory.label(title);
    myTitleLabel.setBorder(JBUI.Borders.empty(2, 12));
    myTitleLabel.setFont(UIUtil.getLabelFont(UIUtil.FontSize.SMALL));
    myHeader.add(myTitleLabel, BorderLayout.CENTER);

    JPanel actionPanel = BasicComponentFactory.centerFlowPanel(5, 0);
    actionPanel.setBorder(JBUI.Borders.empty(3, 0, 2, 0));
    myHeader.add(actionPanel, BorderLayout.EAST);

    //todo implement later
    //actionPanel.add(new ActionButton(new SearchAction()));
    //actionPanel.add(new ActionButton(new GearAction()));
    actionPanel.add(new ActionButton(new HideAction()));

    contentWrapper = BasicComponentFactory.transparent(new BorderLayout());
    contentWrapper.setBorder(IdeBorderFactory.createBorder(SideBorder.TOP));
    contentWrapper.add(myComponent == null ? BasicComponentFactory.transparent() : myComponent, BorderLayout.CENTER);
    add(contentWrapper, BorderLayout.CENTER);

    myMinimizeButton = new AnchoredButton(title, myIcon) {
      @Override
      public void updateUI() {
        setUI(new StripeButtonUi());
        setFont(UIUtil.getLabelFont(UIUtil.FontSize.SMALL));
      }

      @Override
      public int getMnemonic2() {
        return 0;
      }

      @Override
      public ToolWindowAnchor getAnchor() {
        return myAnchor;
      }
    };
    myMinimizeButton.addActionListener(e -> {
      myMinimizeButton.setSelected(false);
      updateContent(true);
    });
    myMinimizeButton.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 5));
    myMinimizeButton.setFocusable(false);

    myMinimizeButton.setRolloverEnabled(true);
    myMinimizeButton.setOpaque(false);

    myMinimizeComponent = new JPanel() {
      @Override
      public void doLayout() {
        Dimension size = myMinimizeButton.getPreferredSize();
        if (anchor == ToolWindowAnchor.BOTTOM) {
          myMinimizeButton.setBounds(0, 1, size.width, MINIMIZE_WIDTH);
        }
        else {
          myMinimizeButton.setBounds(0, 0, getWidth(), size.height);
        }
      }
    };
    myMinimizeComponent.add(myMinimizeButton);

    configureBorder();
    configureWidth(defaultPreferredWidth);
    restoreState();
  }

  public boolean isMinimized() {
    return !myShowContent;
  }

  public void restoreState() {
    if (isContentExistWithinAttributesPanel()) {
      updateContent(myPropertiesComponent.getBoolean(myShowStateKey));
    } else {
      setInitialState();
    }
  }

  /**
   * This method check the underlying contents from the attributes panel and ignores {@link com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.tagTree.PaletteTree}
   * component. If panel is empty we just remove its contents with minimize button, otherwise we refresh panel state normally
   */
  private boolean isContentExistWithinAttributesPanel() {
    if (isBottom()) {
      AttributesPanel attributesPanelWrapper = getContentFromWrapper();
      if (attributesPanelWrapper.getComponentCount() > 0) {
        return checkIfAttributesWrapperContainsComponentsInside(attributesPanelWrapper);
      }
      return false;
    }
    return true;
  }

  /**
   * We get component from attribute panel, that was added during {@link AttributesPanel#addNodeRenderer(DefaultMutableTreeNode)}
   * It gives us a possibility to check presence of any components of particular renderer within that panel
   *
   * @param attributesPanelWrapper panel that exists within content wrapper in {@link EmbeddedToolWindow}
   */
  private boolean checkIfAttributesWrapperContainsComponentsInside(AttributesPanel attributesPanelWrapper) {
    JBScrollPane addedNodeToTheAttributePanel = ((JBScrollPane)attributesPanelWrapper.getFirstComponent());
    JPanel panelWithExistingComponent = getPanelWithComponentsFromView(addedNodeToTheAttributePanel);
    return panelWithExistingComponent.getComponentCount() > 1;
  }

  private AttributesPanel getContentFromWrapper() {
    return ((AttributesPanel)contentWrapper.getComponent(0));
  }

  private JPanel getPanelWithComponentsFromView(JBScrollPane renderedComponentWithinPanel) {
    return (JPanel)renderedComponentWithinPanel.getViewport().getView();
  }

  /**
   * This method set {@link EmbeddedToolWindow#updateContent(boolean)} to refresh panel state with false flag, preventing showing empty panel
   * after removal. MinimizeParent is a component that holds panel {@link #myMinimizeButton} so we remove and update UIafter removal of selected node.
   *
   * @param attributesPanelWrapper panel that exists within content wrapper in {@link EmbeddedToolWindow}
   */
  public void setInitialState () {
    updateContent(false);
    JComponent minimizeParent = ((ThreeComponentsSplitter)mySplitter.getInnerComponent()).getInnerComponent();
    if (minimizeParent != null) {
      minimizeParent.remove(myMinimizeComponent);
      minimizeParent.revalidate();
      minimizeParent.repaint();
    }
  }

  public void openToolWindow() {
    updateContent(true);
  }

  private void configureWidth(int defaultWidth) {
    myCurrentWidth = myPropertiesComponent.getInt(myWidthKey, defaultWidth);
    updateWidth();
  }

  private void updateWidth() {
    if (isBottom()) {
      ((ThreeComponentsSplitter)mySplitter.getInnerComponent()).setLastSize(myCurrentWidth);
    }
    else if (isLeft()) {
      mySplitter.setFirstSize(myCurrentWidth);
    }
    else {
      mySplitter.setLastSize(myCurrentWidth);
    }
  }

  private void configureBorder() {
    int borderStyle;
    if (myAnchor == ToolWindowAnchor.LEFT) {
      borderStyle = SideBorder.RIGHT;
    }
    else if (myAnchor == ToolWindowAnchor.RIGHT) {
      borderStyle = SideBorder.LEFT;
    }
    else if (myAnchor == ToolWindowAnchor.BOTTOM) {
      borderStyle = SideBorder.TOP;
    }
    else {
      return;
    }

    setBorder(IdeBorderFactory.createBorder(borderStyle));
    myMinimizeComponent.setBorder(IdeBorderFactory.createBorder(borderStyle));
  }

  private boolean isActive() {
    IdeFocusManager fm = IdeFocusManager.getInstance(myProject);
    Component component = fm.getFocusedDescendantFor(this);
    if (component != null) {
      return true;
    }
    Component owner = fm.getLastFocusedFor(WindowManager.getInstance().getFrame(myProject));
    return owner != null && SwingUtilities.isDescendingFrom(owner, this);
  }

  private void updateContent(boolean show) {
    myShowContent = show;
    JComponent minimizeParent = ((ThreeComponentsSplitter)mySplitter.getInnerComponent()).getInnerComponent();
    if (show && minimizeParent != null) {
      minimizeParent.remove(myMinimizeComponent);
    }
    setContentComponent(show ? this : null);
    if (!show && minimizeParent != null) {
      minimizeParent.add(myMinimizeComponent, isBottom() ? BorderLayout.SOUTH : isLeft() ? BorderLayout.WEST : BorderLayout.EAST);
    }
    if (minimizeParent != null) {
      minimizeParent.revalidate();
    }
    myPropertiesComponent.setValue(myShowStateKey, show);
  }

  private void setContentComponent(JComponent component) {
    if (isBottom()) {
      ((ThreeComponentsSplitter)mySplitter.getInnerComponent()).setLastComponent(component);
    }
    else if (isLeft()) {
      mySplitter.setFirstComponent(component);
    }
    else {
      mySplitter.setLastComponent(component);
    }
    mySplitter.revalidate();
  }

  private boolean isBottom() {
    return myAnchor == ToolWindowAnchor.BOTTOM;
  }

  private boolean isLeft() {
    return myAnchor == ToolWindowAnchor.LEFT;
  }

  void updateAnchor(ToolWindowAnchor newAnchor) {
    JComponent minimizeParent = mySplitter.getInnerComponent();
    //minimizeParent.putClientProperty(IGNORE_WIDTH_KEY, Boolean.TRUE);

    if (myShowContent) {
      Object oldWindow = isLeft() ? mySplitter.getFirstComponent() : mySplitter.getLastComponent();
      if (oldWindow == this) {
        setContentComponent(null);
      }
    }
    else {
      //String key = getMinKey();
      //if (minimizeParent.getClientProperty(key) == myMinimizeComponent) {
      //  minimizeParent.putClientProperty(key, null);
      //}
      //minimizeParent.putClientProperty(isLeft() ? RIGHT_MIN_KEY : LEFT_MIN_KEY, myMinimizeComponent);
      minimizeParent.revalidate();
    }

    myAnchor = newAnchor;
    configureBorder();
    updateWidth();

    if (myShowContent) {
      setContentComponent(this);
    }

    //minimizeParent.putClientProperty(IGNORE_WIDTH_KEY, null);
  }

  private void setAnchor(ToolWindowAnchor anchor) {
    myAnchor = anchor;
  }

  private class HideAction extends AnAction {
    HideAction() {
      Presentation presentation = getTemplatePresentation();
      presentation.setText(UIBundle.messagePointer("tool.window.hide.action.name"));
      presentation.setIcon(AllIcons.General.HideToolWindow);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
      updateContent(false);
    }
  }

  private class SearchAction extends AnAction {
    SearchAction() {
      Presentation presentation = getTemplatePresentation();
      presentation.setText(UIBundle.messagePointer("tool.window.search.action.name"));
      presentation.setIcon(AllIcons.Actions.ShortcutFilter);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
      //todo implement
    }
  }

  private class GearAction extends AnAction {
    GearAction() {
      Presentation presentation = getTemplatePresentation();
      presentation.setText(UIBundle.messagePointer("tool.window.configure.action.name"));
      presentation.setIcon(AllIcons.General.GearPlain);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
      int x = 0;
      int y = 0;
      InputEvent inputEvent = e.getInputEvent();
      if (inputEvent instanceof MouseEvent) {
        x = ((MouseEvent)inputEvent).getX();
        y = ((MouseEvent)inputEvent).getY();
      }

      showGearPopup(inputEvent.getComponent(), x, y);
    }
  }

  private void showGearPopup(Component component, int x, int y) {
    DefaultActionGroup group = new DefaultActionGroup();

    group.add(new ChangeLayoutAction(isLeft(), "Left"));
    group.add(new ChangeLayoutAction(!isLeft(), "Right"));
    group.add(new ChangeLayoutAction(isBottom(), "Bottom"));
    group.addSeparator();
    group.add(new AnAction("None") {
      @Override
      public void actionPerformed(@NotNull AnActionEvent e) {
        ToolWindowManager instance = ToolWindowManager.getInstance(myProject);
        instance.invokeLater(() -> {
          String title = myTitleLabel.getText();
          ToolWindow toolWindow = instance.getToolWindow(title);
          if (toolWindow == null) {
            toolWindow = instance.registerToolWindow(title, false, ToolWindowAnchor.BOTTOM);
          }

          toolWindow.setIcon(EmbeddedToolWindow.this.myIcon);
          toolWindow.setTitle(title);

          ContentManager manager = toolWindow.getContentManager();
          Content content = manager.getFactory().createContent(myComponent, null, false);
          content.setCloseable(false);
          manager.addContent(content);

          EmbeddedToolWindow.this.setVisible(false);
          toolWindow.show(null);

          DefaultActionGroup actions = new DefaultActionGroup();
          actions.add(new ToEditorAction(toolWindow));
          toolWindow.setAdditionalGearActions(actions);
        });
      }
    });

    ActionPopupMenu popupMenu = ((ActionManagerImpl)ActionManager.getInstance())
      .createActionPopupMenu(ActionPlaces.TOOLWINDOW_POPUP, group, new MenuItemPresentationFactory());
    popupMenu.getComponent().show(component, x, y);
  }

  private class ChangeLayoutAction extends AnAction {
    private boolean isSelected = false;

    ChangeLayoutAction(boolean isSelected, String title) {
      Presentation presentation = getTemplatePresentation();
      presentation.setText(title);
      if (isSelected) {
        presentation.setIcon(AllIcons.Actions.Checked);
      }
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
      if (!isSelected) {
        //todo implement
      }
    }
  }

  private class ToEditorAction extends AnAction {
    private ToolWindow myWindow;

    ToEditorAction(ToolWindow window) {
      myWindow = window;
      Presentation presentation = getTemplatePresentation();
      presentation.setText(UIBundle.messagePointer("tool.window.toEditor.action.name"));
      presentation.setIcon(AllIcons.Actions.MoveTo1);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
      contentWrapper.add(myWindow.getComponent(), BorderLayout.CENTER);
      myWindow.remove();
      EmbeddedToolWindow.this.setVisible(true);
    }
  }

  private class ActionButton extends Wrapper implements ActionListener {
    private final AnAction myAction;

    ActionButton(AnAction action) {
      myAction = action;

      Presentation presentation = action.getTemplatePresentation();
      InplaceButton button = new InplaceButton(KeymapUtil.createTooltipText(presentation.getText(), action), EmptyIcon.ICON_16, this) {
        @Override
        public boolean isActive() {
          return EmbeddedToolWindow.this.isActive();
        }
      };
      button.setHoveringEnabled(!SystemInfo.isMac);
      setContent(button);

      Icon icon = presentation.getIcon();
      Icon hoveredIcon = presentation.getHoveredIcon();
      button.setIcons(icon, icon, hoveredIcon == null ? icon : hoveredIcon);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
      InputEvent inputEvent = e.getSource() instanceof InputEvent ? (InputEvent)e.getSource() : null;
      DataContext dataContext = DataManager.getInstance().getDataContext(this);
      myAction.actionPerformed(AnActionEvent.createFromAnAction(myAction, inputEvent, ActionPlaces.TOOLWINDOW_TITLE, dataContext));
    }
  }

  private static class HeaderPanel extends JPanel {
    @Override
    public Dimension getPreferredSize() {
      Dimension size = super.getPreferredSize();
      return new Dimension(size.width, TabsUtil.getTabsHeight());
    }

    @Override
    public Dimension getMinimumSize() {
      Dimension size = super.getMinimumSize();
      return new Dimension(size.width, TabsUtil.getTabsHeight());
    }
  }
}
