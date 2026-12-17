// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.renderer;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.renderer.builder.DetailsPanelBuilder;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.suggestion.LocatorFilesSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.LocatorsDetailsPanel;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator.LocatorsUiPanelsCreator;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsUiUtils;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsXmlUtil;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsUiButtonsUtils;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBFont;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.stream.IntStream;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.*;
import static com.intellij.openapi.fileEditor.impl.shared.builder.DialogPanelBuilder.composeAttributeUsagePanel;
import static com.intellij.openapi.fileEditor.impl.shared.builder.DialogPanelBuilder.createRemoveIntegrationsDialog;
import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.*;
import static com.intellij.openapi.fileEditor.impl.shared.util.UiUtil.*;

public class LocatorDetailsPanelRenderer {

  private final Icon originalMinusIcon = AllIcons.Testlum.Icons.Minus_icon;
  protected final Disposable DISPOSABLE = Disposer.newDisposable();
  private final TextFieldValidator VALIDATOR = new TextFieldValidator(DISPOSABLE);

  private final LocatorsDetailsPanel detailsPanel;
  private JBPanel<?> contentWrapperPanel;
  private final Document domDocument;

  public LocatorDetailsPanelRenderer(LocatorsDetailsPanel detailsPanel, Document domDocument) {
    this.detailsPanel = detailsPanel;
    this.domDocument = domDocument;
    initUi();
  }

  public void initUi() {
    contentWrapperPanel = new JBPanel<>();
    contentWrapperPanel.setLayout(new BoxLayout(contentWrapperPanel, BoxLayout.Y_AXIS));
    contentWrapperPanel.setOpaque(false);
    addDetailsPanel();
    contentWrapperPanel.add(Box.createVerticalStrut(20));
    addOptionalPanel();
    this.detailsPanel.add(contentWrapperPanel, BorderLayout.NORTH);
  }

  private void addDetailsPanel() {
    Node detailsNode = XMLUtil.findNodeByName(LOCATOR_DETAILS_NODE, domDocument.getDocumentElement(), false);
    JBPanel<?> detailsPanel = LocatorsUiPanelsCreator.createDetailsPanel(detailsNode, VALIDATOR);
    contentWrapperPanel.add(detailsPanel);
  }

  private void addOptionalPanel() {
    JBPanel<?> optionalPanel = LocatorsUiPanelsCreator.createOptionalPanel(this::createIncludePanel);
    contentWrapperPanel.add(optionalPanel);
  }

  private void createIncludePanel(JBPanel<?> parentPanel) {
    List<Node> includeNodes = XMLUtil.findNodesByName(LOCATORS_INCLUDE_NODE_NAME, domDocument.getDocumentElement(), false);
    if (includeNodes.isEmpty()) {
      createPlaceholderForIncludePanel(parentPanel);
    } else {
      includeNodes.forEach(includeNode -> createIncludePanel(parentPanel, includeNodes.size(), includeNode));
    }
  }

  private void createPlaceholderForIncludePanel(JBPanel<?> parentPanel) {
    JLabel plusButton = LocatorsUiButtonsUtils.createPlusButton("Add first component");
    JBPanel<?> buttonsPanel = DetailsPanelBuilder.createButtonsPanelForInclude();
    buttonsPanel.add(plusButton);
    Box includeRow = DetailsPanelBuilder.createIncludeRow();
    JLabel placeholderLabel = DetailsPanelBuilder.createIncludePanelPlaceholder();
    includeRow.add(placeholderLabel);
    includeRow.add(Box.createHorizontalStrut(10));
    includeRow.add(buttonsPanel);
    includeRow.add(Box.createHorizontalGlue());
    parentPanel.add(includeRow);
    plusButton.addMouseListener(getMouseListenerForIncludePlaceholder(parentPanel));
  }

  private MouseAdapter getMouseListenerForIncludePlaceholder(JBPanel<?> parentPanel) {
    return new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        LocatorsXmlUtil.createIncludeNode(domDocument);
        createIncludePanel(parentPanel);
        rebuildComponentsPanel(parentPanel);
      }
    };
  }

  private void rebuildComponentsPanel(JBPanel<?> parentPanel) {
    parentPanel.removeAll();
    Element rootElement = domDocument.getDocumentElement();
    List<Node> includeNodes = XMLUtil.findNodesByName(LOCATORS_INCLUDE_NODE_NAME, rootElement, false);
    if (includeNodes.isEmpty()) {
      createPlaceholderForIncludePanel(parentPanel);
    } else {
      for (int i = 0; i < includeNodes.size(); i++) {
        createIncludePanel(parentPanel, i, includeNodes.size(), includeNodes.get(i));
      }
    }
    updatePanel(parentPanel);
  }

  private void createIncludePanel(JBPanel<?> parentPanel, int locatorsCount, Node includeNode) {
    createIncludePanel(parentPanel, -1, locatorsCount, includeNode);
  }

  private void createIncludePanel(JBPanel<?> parentPanel, int index, int xmlIncludeNodesCount, Node includeNode) {
    JLabel minusButton = new JLabel(originalMinusIcon);
    minusButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    JLabel plusButton = LocatorsUiButtonsUtils.createPlusButton("Add include component");
    JBPanel<?> buttonsPanel = composeButtonsPanel(minusButton, plusButton);
    Box fieldRow = composeIncludeBox(parentPanel, index, includeNode, buttonsPanel);
    plusButton.addMouseListener(getPlusButtonMouseListenerForInclude(parentPanel, xmlIncludeNodesCount, includeNode, fieldRow));
    minusButton.addMouseListener(getMinusButtonMouseListenerForInclude(parentPanel, includeNode, fieldRow));
    parentPanel.revalidate();
  }

  private static JBPanel<?> composeButtonsPanel(JLabel minusButton, JLabel plusButton) {
    JBPanel<?> buttonsPanel = DetailsPanelBuilder.createButtonsPanelForInclude();
    buttonsPanel.setBackground(null);
    buttonsPanel.add(minusButton);
    buttonsPanel.add(Box.createHorizontalStrut(10));
    buttonsPanel.add(plusButton);
    return buttonsPanel;
  }

  private Box composeIncludeBox(JBPanel<?> parentPanel, int index, Node includeNode, JBPanel<?> buttonsPanel) {
    Box fieldRow = DetailsPanelBuilder.createIncludeRow();
    parentPanel.add(fieldRow, index);
    createComponentField(fieldRow, includeNode);
    fieldRow.add(Box.createHorizontalStrut(10));
    fieldRow.add(buttonsPanel);
    fieldRow.add(Box.createHorizontalGlue());
    return fieldRow;
  }

  private MouseAdapter getPlusButtonMouseListenerForInclude(JBPanel<?> parentPanel, int xmlIncludeNodesCount, Node includeNode, Box fieldRow) {
    return new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        int currentIndex = IntStream.range(0, parentPanel.getComponentCount())
          .filter(i -> parentPanel.getComponent(i) == fieldRow)
          .findFirst().orElse(-1);
        if (currentIndex != -1) {
          Node parentNode = includeNode.getParentNode();
          if (parentNode != null) {
            Node newIncludeNode = LocatorsXmlUtil.createIncludeNode(domDocument);
            createIncludePanel(parentPanel, currentIndex + 1, xmlIncludeNodesCount + 1, newIncludeNode);
          }
          updatePanel(parentPanel);
        }
      }
    };
  }

  private MouseAdapter getMinusButtonMouseListenerForInclude(JBPanel<?> parentPanel, Node includeNode, Box fieldRow) {
    return new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        CustomEditorDialog
          dialog = createRemoveIntegrationsDialog(getRemoveIncludePanel(), REMOVE_INCLUDED_COMPONENT_DIALOG_LABEL);
        if (dialog.showAndGet()) {
          LocatorsXmlUtil.removeIncludeNode(includeNode, parentPanel, fieldRow);
          rebuildComponentsPanel(parentPanel);
          updatePanel(parentPanel);
        }
      }
    };
  }

  private JPanel getRemoveIncludePanel() {
    JBLabel titleLabel = createRemoveIncludeTitleLabel();
    JBLabel descriptionLabel = createDescriptionLabel();
    return composeAttributeUsagePanel(titleLabel, descriptionLabel);
  }

  private JBLabel createRemoveIncludeTitleLabel() {
    JBLabel titleLabel = new JBLabel(TestlumConfigurationUiLabelsBundle.message("locators.buttons.include.title"));
    titleLabel.setFont(JBFont.label().deriveFont(Font.BOLD, 20f));
    titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    titleLabel.setOpaque(false);
    return titleLabel;
  }

  private JBLabel createDescriptionLabel() {
    JBLabel descriptionLabel = new JBLabel(TestlumConfigurationUiLabelsBundle.message("locators.buttons.include.question"));
    descriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    descriptionLabel.setOpaque(false);
    return descriptionLabel;
  }

  private void createComponentField(JComponent panel, Node includeNode) {
    Node componentAttribute = XMLUtil.getNodeAttribute(includeNode, LOCATORS_INCLUDE_COMPONENT_ATTRIBUTE);
    if (componentAttribute != null) {
      LocatorFilesSuggestionProvider locatorFilesSuggestionProvider =
        new LocatorFilesSuggestionProvider(ActiveProjectHolder.getActiveProject());
      JTextComponent field = new ConfigFieldBuilder()
        .createAutocompleteField(TestlumConfigurationUiLabelsBundle.message("locators.details.include.component"), componentAttribute.getTextContent(), locatorFilesSuggestionProvider)
        .withDocumentListener(componentAttribute)
        .build();
      panel.add(createFixedSizeWrapper(field, DEFAULT_FIELD_WIDTH, FIELD_HEIGHT, CONFIG_SUBPANEL_COLOR));
      LocatorsUiUtils.addCustomValidationOnSuggestionItems(field, VALIDATOR);
    }
  }
}
