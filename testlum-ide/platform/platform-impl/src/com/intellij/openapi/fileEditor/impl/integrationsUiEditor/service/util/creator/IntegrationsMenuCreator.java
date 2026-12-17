// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.*;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.ui.popup.JBPopup;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.function.Consumer;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;

public class IntegrationsMenuCreator {

  private static final Map<Class<? extends UiTagSelectable>, String> MENU_CATEGORIES;

  static {
    MENU_CATEGORIES = new LinkedHashMap<>();
    MENU_CATEGORIES.put(DatabaseTag.class, "Databases");
    MENU_CATEGORIES.put(ApiTag.class, "API");
    MENU_CATEGORIES.put(AiTag.class, "AI");
    MENU_CATEGORIES.put(QueueTag.class, "Queue");
    MENU_CATEGORIES.put(MessagingTag.class, "Messaging");
    MENU_CATEGORIES.put(AwsTag.class, "AWS");
    MENU_CATEGORIES.put(SearchingTag.class, "Searching");
  }

  public static final int MENU_DEFAULT_HEIGHT = 100;
  public static final int MENU_DEFAULT_WIDTH = 100;

  public static void showPopup(JComponent sourceComponent, Consumer<UiTagSelectable> onItemSelected) {
    final JBPopup[] popupRef = new JBPopup[1];
    JComponent content = getTargetComponent(sourceComponent, onItemSelected, popupRef);
    popupRef[0] = createPopup(content);
    popupRef[0].showUnderneathOf(sourceComponent);
  }

  private static JComponent getTargetComponent(JComponent sourceComponent,
                                               Consumer<UiTagSelectable> onItemSelected,
                                               JBPopup[] popupRef) {
    return createContentPanel(sourceComponent, item -> {
      onItemSelected.accept(item);
      if (popupRef[0] != null) {
        popupRef[0].cancel();
      }
    });
  }

  private static JBPopup createPopup(JComponent content) {
    return JBPopupFactory.getInstance()
      .createComponentPopupBuilder(content, null)
      .setRequestFocus(true)
      .setFocusable(true)
      .setResizable(false)
      .setMovable(false)
      .setCancelOnClickOutside(true)
      .createPopup();
  }

  private static JComponent createContentPanel(JComponent sourceComponent, Consumer<UiTagSelectable> selectionAction) {
    JBPanel<?> mainPanel = createMenuPanel(sourceComponent);
    CardLayout cardLayout = new CardLayout();
    JBPanel<?> cardsPanel = new JBPanel<>(cardLayout);
    setMenuItems(selectionAction, cardsPanel);
    JBPanel<?> tabsPanel = createTabCategoriesPanel(cardLayout, cardsPanel);
    UiPanelUtil.composeWrapperPanel(mainPanel, tabsPanel, cardsPanel);
    return mainPanel;
  }

  private static JBPanel<?> createTabCategoriesPanel(CardLayout cardLayout, JBPanel<?> cardsPanel) {
    JBPanel<?> tabsPanel = new JBPanel<>(new FlowLayout(FlowLayout.LEFT, 15, 0));
    tabsPanel.setBorder(JBUI.Borders.emptyBottom(10));
    Map<String, JBLabel> tabLabels = setMenuCategories(cardLayout, cardsPanel, tabsPanel);
    String firstCategory = MENU_CATEGORIES.values().iterator().next();
    cardLayout.show(cardsPanel, firstCategory);
    updateTabStyles(tabLabels, firstCategory);
    return tabsPanel;
  }

  private static Map<String, JBLabel> setMenuCategories(CardLayout cardLayout, JBPanel<?> cardsPanel, JBPanel<?> tabsPanel) {
    Map<String, JBLabel> tabLabels = new HashMap<>();
    for (String category : MENU_CATEGORIES.values()) {
      JBLabel tabLabel = createTab(category);
      setTabLabelListener(cardLayout, cardsPanel, category, tabLabel, tabLabels);
      tabLabels.put(category, tabLabel);
      tabsPanel.add(tabLabel);
    }
    return tabLabels;
  }

  private static void setTabLabelListener(CardLayout cardLayout, JBPanel<?> cardsPanel, String category,
                                          JBLabel tabLabel, Map<String, JBLabel> tabLabels) {
    tabLabel.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        cardLayout.show(cardsPanel, category);
        updateTabStyles(tabLabels, category);
      }
    });
  }

  private static JBLabel createTab(String category) {
    JBLabel tabLabel = new JBLabel(category);
    tabLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    return tabLabel;
  }

  private static void setMenuItems(Consumer<UiTagSelectable> selectionAction, JBPanel<?> cardsPanel) {
    MENU_CATEGORIES.forEach((category, label) ->
      cardsPanel.add(createGridPanel(selectionAction, category), label));
  }

  private static Dimension getCorrectMenuSize(JComponent sourceComponent) {
    JComponent mainIntegrationsPanel = UIUtils.findParentWithClientProperty(sourceComponent, MAIN_CONFIG_PANEL_KEY, MAIN_CONFIG_PANEL_VALUE);
    if (mainIntegrationsPanel != null) {
      return new Dimension(mainIntegrationsPanel.getWidth() - 10, MENU_DEFAULT_HEIGHT);
    } else {
      return new Dimension(MENU_DEFAULT_WIDTH, MENU_DEFAULT_HEIGHT);
    }
  }

  private static JBPanel<?> createMenuPanel(JComponent sourceComponent) {
    JBPanel<?> mainPanel = new JBPanel<>(new BorderLayout());
    Dimension defaultPopupSize = getCorrectMenuSize(sourceComponent);
    mainPanel.setPreferredSize(defaultPopupSize);
    mainPanel.setBorder(JBUI.Borders.empty(10));
    mainPanel.setBackground(UIUtil.getPanelBackground());
    return mainPanel;
  }

  private static JBScrollPane createGridPanel(Consumer<UiTagSelectable> action, Class<? extends UiTagSelectable> enumTag) {
    JBPanel<?> panel = new MenuScrollablePanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
    for (UiTagSelectable item : enumTag.getEnumConstants()) {
      JBLabel label = createMenuItemLabel(item);
      label.addMouseListener(new MenuItemMouseListener(label, item, action));
      panel.add(label);
    }
    JBScrollPane menuScrollPane = new JBScrollPane(panel);
    menuScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    return menuScrollPane;
  }

  private static <T extends UiTagSelectable> @NotNull JBLabel createMenuItemLabel(T item) {
    JBLabel label = new JBLabel(item.getUiLabel());
    label.setIcon(item.getIcon());
    label.setIconTextGap(8);
    label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    return label;
  }

  private static void updateTabStyles(Map<String, JBLabel> labels, String activeCategory) {
    labels.forEach((name, label) -> {
      if (name.equals(activeCategory)) {
        setLabelStyle(label, UIUtil.getLabelForeground(), Font.BOLD);
      } else {
        setLabelStyle(label, UIUtil.getContextHelpForeground(), Font.PLAIN);
      }
    });
  }

  private static void setLabelStyle(JBLabel label, Color foreground, int fontStyle) {
    label.setForeground(foreground);
    label.setFont(label.getFont().deriveFont(fontStyle));
  }

  private static class MenuItemMouseListener extends MouseAdapter {

    private final JBLabel label;
    private final UiTagSelectable uiTag;
    private final Consumer<UiTagSelectable> clickAction;

    MenuItemMouseListener(JBLabel label, UiTagSelectable uiTag, Consumer<UiTagSelectable> clickAction) {
      this.label = label;
      this.uiTag = uiTag;
      this.clickAction = clickAction;
    }

    @Override
    public void mouseEntered(MouseEvent e) {
      label.setForeground(JBColor.link());
    }
    @Override
    public void mouseExited(MouseEvent e) {
      label.setForeground(UIUtil.getLabelForeground());
    }
    @Override
    public void mouseClicked(MouseEvent e) {
      clickAction.accept(uiTag);
    }
  }

  private static class MenuScrollablePanel extends JBPanel<MenuScrollablePanel> implements Scrollable {

    public static final int DEFAULT_MENU_WIDTH = 600;
    public static final int SCROLL_UNIT = 10;
    public static final int SCROLL_BLOCK = 100;

    private MenuScrollablePanel(LayoutManager layout) {
      super(layout);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
      return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
      return SCROLL_UNIT;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
      return SCROLL_BLOCK;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
      return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
      return false;
    }

    @Override
    public Dimension getPreferredSize() {
      if (!(getLayout() instanceof FlowLayout layout)) {
        return getPreferredSize();
      }
      int width = getParent() != null ? getParent().getWidth() : DEFAULT_MENU_WIDTH;
      if (width == 0) {
        width = super.getPreferredSize().width;
      }
      int hgap = layout.getHgap();
      int vgap = layout.getVgap();
      int maxWidth = width - (hgap * 2);
      return calculateWrappedHeight(vgap, hgap, maxWidth, width);
    }

    private Dimension calculateWrappedHeight(int vgap, int hgap, int maxWidth, int width) {
      int x = 0;
      int y = vgap;
      int rowHeight = 0;
      for (Component child : getComponents()) {
        Dimension d = child.getPreferredSize();
        if (x + d.width > maxWidth) {
          x = 0;
          y += vgap + rowHeight;
          rowHeight = 0;
        }
        x += d.width + hgap;
        rowHeight = Math.max(rowHeight, d.height);
      }
      return new Dimension(width, y + rowHeight + vgap);
    }
  }
}
