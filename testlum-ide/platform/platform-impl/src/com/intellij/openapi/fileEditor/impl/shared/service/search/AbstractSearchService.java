// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.service.search;

import com.intellij.openapi.fileEditor.impl.shared.service.dto.FoundSearchResult;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.openapi.ui.popup.JBPopup;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.openapi.ui.popup.JBPopupListener;
import com.intellij.openapi.ui.popup.LightweightWindowEvent;
import com.intellij.ui.JBColor;
import com.intellij.ui.SearchTextField;
import com.intellij.ui.awt.RelativePoint;
import com.intellij.ui.components.JBList;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.AWTEventListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;
import java.util.*;
import java.util.List;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.FIELD_WIDTH;

public abstract class AbstractSearchService {

  private static final Border STANDARD_PANEL_BORDER = new RoundedLineBorder(Color.GRAY, 1, 15);
  protected static final Border HIGHLIGHTED_BORDER = new RoundedLineBorder(JBColor.ORANGE, 2, 15);

  protected Map<FoundSearchResult, JBPanel<?>> currentMatches = new LinkedHashMap<>();
  protected JBPopup activeSearchPopup = null;
  protected JBList<FoundSearchResult> activeSearchList = null;
  protected boolean isUpdatingProgrammatically = false;
  protected JBPanel<?> currentlyHighlightedPanel = null;
  protected Border savedOriginalBorder = null;
  protected AWTEventListener outsideClickListener;

  protected SearchTextField searchTextField;
  protected String lastSearchText = null;
  protected FoundSearchResult lastSelectedSearchResult = null;

  protected abstract JBPanel<?> getMainPanel();

  protected abstract void findFieldMatches(JBPanel<?> containerPanel, String searchText);

  protected abstract void highlightAndScrollToPanel(JBPanel<?> panelToHighlight);

  protected abstract String getResourceSearchMessage();

  public SearchTextField initSearchField(final JBPanel<?> containerPanel) {
    searchTextField = UiPanelUtil.createSearchTextField(getPlaceholderMessage());
    updateSearchFieldWithHighlight(containerPanel);
    searchTextField.getTextEditor().addActionListener(e -> performHighlightOnEnter());
    addFieldChangedListener(containerPanel);
    addKeyPressedListener();
    return searchTextField;
  }

  private void updateSearchFieldWithHighlight(JBPanel<?> containerPanel) {
    if (lastSearchText != null) {
      isUpdatingProgrammatically = true;
      searchTextField.setText(lastSearchText);
      isUpdatingProgrammatically = false;
      SwingUtilities.invokeLater(() -> {
        if (lastSelectedSearchResult != null) {
          findFieldMatches(containerPanel, lastSearchText);
          JBPanel<?> panelToHighlight = currentMatches.get(lastSelectedSearchResult);
          if (panelToHighlight != null) {
            highlightAndScrollToPanel(panelToHighlight);
          }
        }
      });
    }
  }

  protected abstract String getPlaceholderMessage();

  private void addKeyPressedListener() {
    searchTextField.getTextEditor().addKeyListener(new KeyAdapter() {
      @Override
      public void keyPressed(KeyEvent e) {
        handleArrowNavigation(e);
      }
    });
  }

  private JBPopup createSearchPopup(int searchFieldWidth, String popupTitle) {
    JComponent content = getPopupContent();
    return JBPopupFactory.getInstance()
      .createComponentPopupBuilder(content, null)
      .setTitle(popupTitle)
      .setMovable(false)
      .setResizable(false)
      .setRequestFocus(false)
      .setMinSize(new Dimension(searchFieldWidth, 1))
      .addListener(new JBPopupListener() {
        @Override
        public void onClosed(@NotNull LightweightWindowEvent event) {
          activeSearchList = null;
          activeSearchPopup = null;
        }
      })
      .createPopup();
  }

  private JComponent getPopupContent() {
    JComponent content = (currentMatches.isEmpty()) ? new JPanel() : activeSearchList;
    if (currentMatches.isEmpty()) {
      content.setPreferredSize(new Dimension(0, 0));
    }
    return content;
  }

  public void showMatchesPopup() {
    int matchesCount = currentMatches.size();
    final List<FoundSearchResult> idStrings = new ArrayList<>(currentMatches.keySet());
    activeSearchList = new JBList<>(idStrings);
    activeSearchList.setCellRenderer(new SearchListCellRenderer());
    if (matchesCount > 0) {
      activeSearchList.setSelectedIndex(0);
    }
    setMouseClickListenerOnPopup();
    updateSearchPopup(TestlumConfigurationUiLabelsBundle.message("search.matches.found", matchesCount));
  }

  private void setMouseClickListenerOnPopup() {
    activeSearchList.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseReleased(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e)) {
          FoundSearchResult selectedValue = activeSearchList.getSelectedValue();
          if (selectedValue != null) {
            updateSearchField(selectedValue);
            cancelSearchingIfDisposed();
          }
        }
      }
    });
  }

  private void updateSearchPopup(String popupTitle) {
    int searchFieldWidth = searchTextField.getWidth();
    if (searchFieldWidth <= 0) {
      searchFieldWidth = FIELD_WIDTH;
    }
    activeSearchPopup = createSearchPopup(searchFieldWidth, popupTitle);
    int yOffset = searchTextField.getHeight();
    int xOffset = 0;
    activeSearchPopup.show(new RelativePoint(searchTextField, new Point(xOffset, yOffset)));
  }

  public void handleArrowNavigation(KeyEvent e) {
    if (activeSearchList != null && activeSearchPopup != null && activeSearchPopup.isVisible()) {
      int code = e.getKeyCode();
      int currentIndex = activeSearchList.getSelectedIndex();
      int listSize = activeSearchList.getModel().getSize();
      if (listSize == 0) {
        return;
      }
      int newIndex = getIndexBasedOnKeyAction(e, currentIndex, code, listSize);
      if (newIndex != currentIndex) {
        activeSearchList.setSelectedIndex(newIndex);
        activeSearchList.ensureIndexIsVisible(newIndex);
      }
    }
  }

  private static int getIndexBasedOnKeyAction(KeyEvent e, int currentIndex, int code, int listSize) {
    int newIndex = currentIndex;
    if (code == KeyEvent.VK_DOWN) {
      e.consume();
      newIndex = getNextSearchItemIndex(currentIndex, listSize);
    } else if (code == KeyEvent.VK_UP) {
      e.consume();
      newIndex = getPrevSearchItemIndex(currentIndex, listSize);
    }
    return newIndex;
  }

  private static int getPrevSearchItemIndex(int currentIndex, int listSize) {
    int newIndex;
    newIndex = (currentIndex - 1 + listSize) % listSize;
    return newIndex;
  }

  private static int getNextSearchItemIndex(int currentIndex, int listSize) {
    return (currentIndex + 1) % listSize;
  }

  public void performHighlightOnEnter() {
    FoundSearchResult selectedValue = getSelectedValue();
    cancelSearchingIfDisposed();
    setSearchFieldValue(selectedValue);
  }

  private FoundSearchResult getSelectedValue() {
    if (activeSearchList != null && activeSearchList.getSelectedValue() != null) {
      return activeSearchList.getSelectedValue();
    }
    return null;
  }

  private void setSearchFieldValue(FoundSearchResult selectedValue) {
    if (selectedValue != null) {
      updateSearchField(selectedValue);
    } else if (!currentMatches.isEmpty()) {
      updateSearchField(currentMatches.keySet().iterator().next());
    } else {
      resetPanel();
    }
  }

  private void resetPanel() {
    if (currentlyHighlightedPanel != null) {
      removeHighlight();
      getMainPanel().repaint();
    }
  }

  private void updateSearchField(FoundSearchResult selectedValue) {
    isUpdatingProgrammatically = true;
    String lastSearchResult = selectedValue.searchResult();
    searchTextField.setText(lastSearchResult);
    lastSearchText = lastSearchResult;
    lastSelectedSearchResult = selectedValue;
    isUpdatingProgrammatically = false;
    highlightSelectedPanel(selectedValue);
  }

  private void cancelSearchingIfDisposed() {
    if (activeSearchPopup != null && !activeSearchPopup.isDisposed()) {
      activeSearchPopup.cancel();
    }
  }

  public void removeHighlight() {
    releaseHighlighting();
    setFocusLostListener();
  }

  private void releaseHighlighting() {
    if (currentlyHighlightedPanel != null) {
      currentlyHighlightedPanel.setBorder(savedOriginalBorder);
      currentlyHighlightedPanel.repaint();
      currentlyHighlightedPanel = null;
      getMainPanel().repaint();
    }
  }

  private void setFocusLostListener() {
    if (outsideClickListener != null) {
      Toolkit.getDefaultToolkit().removeAWTEventListener(outsideClickListener);
      outsideClickListener = null;
    }
  }

  private void highlightSelectedPanel(FoundSearchResult selectedValue) {
    JBPanel<?> panelToHighlight = currentMatches.get(selectedValue);
    if (panelToHighlight != null) {
      highlightAndScrollToPanel(panelToHighlight);
    }
  }

  protected void registerOutsideClickListener() {
    outsideClickListener = event -> {
      if (event.getID() == MouseEvent.MOUSE_PRESSED) {
        if (currentlyHighlightedPanel == null || !currentlyHighlightedPanel.isShowing()) {
          removeHighlight();
          return;
        }
        removeHighlight();
      }
    };
    Toolkit.getDefaultToolkit().addAWTEventListener(outsideClickListener, AWTEvent.MOUSE_EVENT_MASK);
  }

  private void addFieldChangedListener(JBPanel<?> configurationsContainerPanel) {
    searchTextField.getTextEditor().getDocument()
      .addDocumentListener(new SearchFieldChangedListener(configurationsContainerPanel));
  }

  public static List<JBPanel<?>> findPanelsWithProperty(Container parent, String key) {
    List<JBPanel<?>> foundPanels = new ArrayList<>();
    UiPanelUtil.findPanelsRecursive(parent, key, foundPanels);
    return foundPanels;
  }

  private void resetSearchHighLighting() {
    if (currentlyHighlightedPanel != null) {
      currentlyHighlightedPanel.setBorder(STANDARD_PANEL_BORDER);
      currentlyHighlightedPanel = null;
    }
    getMainPanel().repaint();
  }

  protected void performLiveSearch(final JBPanel<?> locatorsContainerPanel) {
    if (isUpdatingProgrammatically) {
      return;
    }
    String searchText = searchTextField.getText();
    lastSearchText = searchText;
    lastSelectedSearchResult = null;
    currentMatches.clear();
    cancelSearchingIfDisposed();
    if (searchText.isEmpty() || searchText.equals(getResourceSearchMessage())) {
      resetSearchHighLighting();
      return;
    }
    findFieldMatches(locatorsContainerPanel, searchText);
    showMatchesPopup();
  }

  protected static void highlightPanel(JBPanel<?> panelToHighlight) {
    SwingUtilities.invokeLater(() -> {
      int paddingBottom = 40;
      Rectangle rectToView = new Rectangle(
        0, 0,
        panelToHighlight.getWidth(),
        panelToHighlight.getHeight() + paddingBottom
      );
      panelToHighlight.scrollRectToVisible(rectToView);
      panelToHighlight.repaint();
    });
  }

  private class SearchFieldChangedListener implements DocumentListener {

    private final JBPanel<?> configurationsContainerPanel;

    private SearchFieldChangedListener(JBPanel<?> panel) {
      configurationsContainerPanel = panel;
    }

    @Override
    public void insertUpdate(DocumentEvent e) {
      performLiveSearch(configurationsContainerPanel);
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
      performLiveSearch(configurationsContainerPanel);
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
      performLiveSearch(configurationsContainerPanel);
    }

  }
}
