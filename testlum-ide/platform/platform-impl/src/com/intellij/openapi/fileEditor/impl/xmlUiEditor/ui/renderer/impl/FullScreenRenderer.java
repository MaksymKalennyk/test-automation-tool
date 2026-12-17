// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.ByArea;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.ByLocator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.LocatorStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.containers.ContainerUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class FullScreenRenderer extends DefaultTagRenderer {

  private static final int DEFAULT_PERCENTAGE = 100;

  private static final Dimension BUTTON_SIZE = new Dimension(30, 30);
  public static final String EXCLUDE_PANEL_TYPE_KEY = "ExcludePanelType";
  public static final String LOCATOR_EXCLUDE_PANEL_TYPE_VALUE = "LocatorExcludes";
  public static final String AREA_EXCLUDE_PANEL_TYPE_VALUE = "AreaExcludes";

  private final List<RowWrapper> rows = new ArrayList<>();

  @Override
  public Component createAttributesComponent(DefaultMutableTreeNode uiTreeNode) {
    this.uiTreeNode = uiTreeNode;
    JPanel panel = BasicComponentFactory.transparent(UIConstant.Layout.VERTICAL_LAYOUT);
    rows.clear();

    Node fullScreenNode = fileEditor.getXmlNodeByUiNode(uiTreeNode);
    Tag<?> excludeTag = TagHolder.getTags().get(TestlumNodeNamesBundle.message("node.exclude"));
    LabeledSpinner percentage = getPercentageField(fullScreenNode, TagHolder.getTags().get(TestlumNodeNamesBundle.message("node.fullScreen")),
                                                   fileEditor);
    panel.add(percentage);

    Node parentNode = fullScreenNode.getParentNode().getParentNode();
    if (parentNode.getNodeName().equals(TestlumNodeNamesBundle.message("node.web"))) {
      List<Node> excludeNodes = XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.exclude"), fullScreenNode, false);
      createExcludeSubpanels(panel, fullScreenNode, fileEditor, excludeTag, excludeNodes);
      for (Node excludeNode : excludeNodes) {
        processExcludeNode(excludeNode, panel, fileEditor);
      }
    }

    return new JBScrollPane(panel);
  }

  private void createExcludeSubpanels(JPanel panel, Node fullScreenNode, XmlPreviewFileEditor fileEditor, Tag<?> excludeTag, List<Node> excludeNodes) {
    JPanel excludeLocatorsPanel = createExcludeLocatorsPanel(fullScreenNode, excludeTag, excludeNodes, fileEditor);
    JPanel excludeAreasPanel = createExcludeAreaPanel(fullScreenNode, excludeTag, excludeNodes, fileEditor);
    panel.add(excludeLocatorsPanel);
    panel.add(excludeAreasPanel);
  }

  private JPanel createExcludeLocatorsPanel(Node fullScreenNode, Tag<?> excludeTag, List<Node> excludeNodes, XmlPreviewFileEditor fileEditor) {
    JPanel excludeLocatorsPanel = createExcludePanel(fullScreenNode, excludeTag, excludeNodes, ExcludeType.LOCATOR, fileEditor);
    excludeLocatorsPanel.putClientProperty(EXCLUDE_PANEL_TYPE_KEY, LOCATOR_EXCLUDE_PANEL_TYPE_VALUE);
    return excludeLocatorsPanel;
  }

  private JPanel createExcludeAreaPanel(Node fullScreenNode, Tag<?> excludeTag, List<Node> excludeNodes, XmlPreviewFileEditor fileEditor) {
    JPanel excludeAreasPanel = createExcludePanel(fullScreenNode, excludeTag, excludeNodes, ExcludeType.AREA, fileEditor);
    excludeAreasPanel.putClientProperty(EXCLUDE_PANEL_TYPE_KEY, AREA_EXCLUDE_PANEL_TYPE_VALUE);
    return excludeAreasPanel;
  }

  private JPanel createExcludePanel(Node fullScreenNode, Tag<?> excludeTag,List<Node> excludeNodes,
                                    ExcludeType excludeType, XmlPreviewFileEditor fileEditor) {
    String excludePanelLabel = excludeType == ExcludeType.LOCATOR ? "Exclude Locator" : "Exclude Area";
    JPanel excludePanel = PanelFactory.createRoundedPanel(excludePanelLabel);
    JPanel panelWrapper = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 20));
    addListenerToOptionalPanel(panelWrapper);
    if (!isAnyExcludeNodesPresent(excludeNodes, excludeType)) {
      attachAddExcludeButton(excludePanel, fullScreenNode, excludeTag, excludeType, fileEditor);
    }
    return excludePanel;
  }

  private boolean isAnyExcludeNodesPresent(List<Node> excludeNodes, ExcludeType excludeType) {
    return ContainerUtil.exists(excludeNodes, node ->
      XMLUtil.findNodeByName(excludeType.getNodeName(), node, false) != null);
  }

  private void processExcludeNode(Node excludeNode, JPanel panel, XmlPreviewFileEditor fileEditor) {
    NodeList excludeChildNodes = excludeNode.getChildNodes();
    for (int i = 0; i < excludeChildNodes.getLength(); i++) {
      Node excludeChild = excludeChildNodes.item(i);
      if (excludeChild.getNodeType() != Node.ELEMENT_NODE) {
        continue;
      }
      createExcludeRow(panel, excludeChild, fileEditor);
    }
  }

  private void createExcludeRow(JPanel panel, Node excludeChild, XmlPreviewFileEditor fileEditor) {
    ExcludeType excludeType = ExcludeType.from(excludeChild.getNodeName());
    if (excludeType == null) {
      return;
    }
    Tag<?> excludeTypeTag = TagHolder.getTags().get(excludeType.getNodeName());
    String excludePanelPropertyValue = getExcludePanelPropertyValueByType(excludeType);
    Optional.ofNullable(UIUtils.findComponentWithClientProperty(panel, EXCLUDE_PANEL_TYPE_KEY, excludePanelPropertyValue))
      .ifPresent(excludePanel -> excludePanel.add(
        getExcludeRow(excludeChild, excludeTypeTag, (JPanel)excludePanel, excludeType, fileEditor)));
  }

  private String getExcludePanelPropertyValueByType(ExcludeType excludeType) {
    return excludeType == ExcludeType.AREA ? AREA_EXCLUDE_PANEL_TYPE_VALUE : LOCATOR_EXCLUDE_PANEL_TYPE_VALUE;
  }

  private LabeledSpinner getPercentageField(Node imageTypeXmlNode, Tag<?> tag, XmlPreviewFileEditor fileEditor) {
    LabeledSpinner percentageSpinner = new LabeledSpinner("Percentage");
    String percent = XMLUtil.getNodeAttributeValue(imageTypeXmlNode, TestlumAttributeNamesBundle.message("percentage.attribute"));
    setSpinnerComponentValue(percentageSpinner, percent.isEmpty() ? DEFAULT_PERCENTAGE : Integer.parseInt(percent));
    setXmlAttributeValueForSpinner(imageTypeXmlNode, percent.isEmpty() ? String.valueOf(DEFAULT_PERCENTAGE): percent);
    UIFieldUtil.addFieldValidation(percentageSpinner, TestlumAttributeNamesBundle.message("percentage.attribute"), tag);
    UIFieldUtil.addChangeListener(percentageSpinner, imageTypeXmlNode, newValue ->  {
      XMLUtil.setAttribute(imageTypeXmlNode, TestlumAttributeNamesBundle.message("percentage.attribute"), String.valueOf(newValue));
    }, fileEditor.getAttributesPanel().getListenersHolder());
    return percentageSpinner;
  }

  private void setSpinnerComponentValue(LabeledSpinner percentageSpinner, int valueToSetToSpinner) {
    percentageSpinner.setValue(valueToSetToSpinner);
  }

  private void setXmlAttributeValueForSpinner(Node percentageNode, String value) {
    XMLUtil.setAttribute(percentageNode, TestlumAttributeNamesBundle.message("percentage.attribute"), value);
  }

  private JComponent getExcludeRow(Node byTypeExcludeNode, Tag<?> excludeTag, JPanel parentPanel, ExcludeType excludeType, XmlPreviewFileEditor fileEditor) {
    Node excludeNode = byTypeExcludeNode.getParentNode();
    JPanel rowContent = BasicComponentFactory.transparent(new GridLayout(1, -1));
    RowWrapper rowWrapper = new RowWrapper();
    rowWrapper.setBackground(UIConstant.Colors.SECONDARY_BACKGROUND_COLOR);
    rows.add(XMLUtil.findNodeIndex(excludeNode.getParentNode(), excludeNode), rowWrapper);

    setRowButtons(byTypeExcludeNode, excludeTag, parentPanel, excludeType, fileEditor, rowWrapper);

    composeExcludeRow(byTypeExcludeNode, excludeTag, excludeType, rowContent, fileEditor);
    rowWrapper.add(rowContent, BorderLayout.CENTER);
    return rowWrapper;
  }

  private void setRowButtons(Node byTypeExcludeNode, Tag<?> excludeTag, JPanel parentPanel, ExcludeType excludeType,
                             XmlPreviewFileEditor fileEditor, RowWrapper rowWrapper) {
    Node excludeNode = byTypeExcludeNode.getParentNode();

    rowWrapper.getPlus().addActionListener(e -> {
      int visualIndex = parentPanel.getComponentZOrder(rowWrapper);
      int insertIndex = rows.indexOf(rowWrapper) + 1;
      Node newByTypeNode = createNewByTypeExcludeNode(excludeNode.getParentNode(), excludeType, insertIndex);
      JComponent newRow = getExcludeRow(newByTypeNode, excludeTag, parentPanel, excludeType, fileEditor);
      parentPanel.add(newRow, visualIndex + 1);
      JButton prevMinus = rows.get(0).getMinus();
      if (!prevMinus.isEnabled()) {
        prevMinus.setEnabled(true);
      }
      scheduleUIRefresh(parentPanel);
    });

    rowWrapper.getMinus().addActionListener(e -> {
      Node fullScreenNode = excludeNode.getParentNode();
      parentPanel.remove(rowWrapper);
      fullScreenNode.removeChild(excludeNode);
      rows.remove(rowWrapper);
      if (rows.isEmpty()) {
        Tag<?> excludeRootTag = TagHolder.getTags().get(TestlumNodeNamesBundle.message("node.exclude"));
        attachAddExcludeButton(parentPanel, fullScreenNode, excludeRootTag, excludeType, fileEditor);
      }
      scheduleUIRefresh(parentPanel);
    });
  }

  private void composeExcludeRow(Node byTypeExcludeNode, Tag<?> excludeTag, ExcludeType excludeType, JPanel rowContent, XmlPreviewFileEditor fileEditor) {
    if (excludeType == ExcludeType.LOCATOR) {
      composeLocatorExcludeRow(byTypeExcludeNode, excludeTag, fileEditor, rowContent);
    } else {
      composeAreaExcludeRow(byTypeExcludeNode, excludeTag, rowContent, fileEditor);
    }
  }

  private void composeLocatorExcludeRow(Node byTypeExcludeNode, Tag<?> excludeTag, XmlPreviewFileEditor fileEditor, JPanel rowContent) {
    AutocompleteLabeledTextField locator = getLocatorField(byTypeExcludeNode, excludeTag, fileEditor);
    LabeledComboBox locatorStrategy = getLocatorStrategyField(byTypeExcludeNode, excludeTag, fileEditor);
    rowContent.add(locator);
    rowContent.add(locatorStrategy);
    processFullScreenLocatorStrategy(byTypeExcludeNode, excludeTag, rowContent, locatorStrategy);
  }

  private void processFullScreenLocatorStrategy(Node byTypeExcludeNode,
                                                Tag<?> excludeTag,
                                                JPanel rowContent,
                                                LabeledComboBox locatorStrategy) {
    String strategyFieldName = locatorStrategy.getName();
    if (!UIFieldUtil.strategyMap.containsKey(strategyFieldName)) {
      return;
    }
    UIFieldUtil.LocatorInfo locatorInfo = UIFieldUtil.strategyMap.get(strategyFieldName);
    processLocatorFieldForStrategy(
      locatorInfo,
      excludeTag,
      String.valueOf(locatorStrategy.getSelectedItem()),
      rowContent
    );
    locatorStrategy.addActionListener(e ->
                                        processLocatorFieldForStrategy(
                                          locatorInfo,
                                          excludeTag,
                                          String.valueOf(locatorStrategy.getSelectedItem()),
                                          rowContent
                                        )
    );
  }

  private void composeAreaExcludeRow(Node byTypeExcludeNode, Tag<?> excludeTag, JPanel rowContent, XmlPreviewFileEditor fileEditor) {
    LabeledTextField xField = getAreaField(byTypeExcludeNode, excludeTag, TestlumAttributeNamesBundle.message("attribute.exclude.byArea.x"), "X", fileEditor);
    LabeledTextField yField = getAreaField(byTypeExcludeNode, excludeTag, TestlumAttributeNamesBundle.message("attribute.exclude.byArea.y"), "Y", fileEditor);
    LabeledTextField widthField = getAreaField(byTypeExcludeNode, excludeTag, TestlumAttributeNamesBundle.message("attribute.exclude.byArea.width"), "Width", fileEditor);
    LabeledTextField heightField = getAreaField(byTypeExcludeNode, excludeTag, TestlumAttributeNamesBundle.message("attribute.exclude.byArea.height"), "Height", fileEditor);
    rowContent.add(xField);
    rowContent.add(yField);
    rowContent.add(widthField);
    rowContent.add(heightField);
  }

  private LabeledTextField getAreaField(Node byAreaNode, Tag<?> tag, String attributeName, String uiLabel, XmlPreviewFileEditor fileEditor) {
    LabeledTextField textField = new LabeledTextField(uiLabel);
    String attributeValue = XMLUtil.getNodeAttributeValue(byAreaNode, attributeName);
    textField.setText(attributeValue);
    UIFieldUtil.addFieldValidation(textField, attributeName, tag);
    UIFieldUtil.addChangeListener(textField, byAreaNode, newTextValue -> {
      XMLUtil.setAttribute(byAreaNode, attributeName, newTextValue);
    }, fileEditor.getAttributesPanel().getListenersHolder());
    return textField;
  }

  private AutocompleteLabeledTextField getLocatorField(Node imageTypeXmlNode, Tag<?> tag, XmlPreviewFileEditor fileEditor) {
    String locatorAttributeName = TestlumAttributeNamesBundle.message("locator.attribute");
    String fieldName = formatFieldName(locatorAttributeName, true);
    SuggestionProvider provider = AggregatedSuggestionProvider
      .createProvidersAggregation(fileEditor.getProject(), SuggestionProviderHolder.getProviderKey(SuggestionProvider.Keys.LOCATOR),
                                  AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER)
      .initProviders(fileEditor);
    AutocompleteLabeledTextField locator = new AutocompleteLabeledTextField(fieldName, provider);
    locator.setName(fieldName);
    String locatorValue = XMLUtil.getNodeAttributeValue(imageTypeXmlNode, locatorAttributeName);
    XMLUtil.setAttribute(imageTypeXmlNode, locatorAttributeName, locatorValue);
    locator.setText(locatorValue);
    UIFieldUtil.addFieldValidation(locator, locatorAttributeName, tag);
    UIFieldUtil.addChangeListener(locator, imageTypeXmlNode, newTextValue -> {
      XMLUtil.setAttribute(imageTypeXmlNode, locatorAttributeName, newTextValue);
    }, fileEditor.getAttributesPanel().getListenersHolder());
    UIFieldUtil.addInjectedValuesValidation(provider, locator);
    return locator;
  }

  private LabeledComboBox getLocatorStrategyField(Node imageTypeXmlNode, Tag<?> tag, XmlPreviewFileEditor fileEditor) {
    String strategyAttributeName = TestlumAttributeNamesBundle.message("locatorStrategy.attribute");
    String fieldName = formatFieldName(strategyAttributeName, false);
    LabeledComboBox locatorStrategy = new LabeledComboBox(fieldName);
    locatorStrategy.setName(fieldName);
    locatorStrategy.setModel(new DefaultComboBoxModel<>(getLocatorStrategies()));
    String strategy = XMLUtil.getNodeAttributeValue(imageTypeXmlNode, strategyAttributeName);
    locatorStrategy.setSelectedItem(strategy.isEmpty() ? TestlumComponentNamesBundle.message("default.locator.strategy") : strategy);
    UIFieldUtil.addFieldValidation(locatorStrategy, strategyAttributeName, tag);
    UIFieldUtil.addChangeListener(locatorStrategy, imageTypeXmlNode, newTextValue -> {
      if (TestlumComponentNamesBundle.message("default.locator.strategy").equals(newTextValue)) {
        XMLUtil.removeAttribute(imageTypeXmlNode, strategyAttributeName);
      }
      else {
        XMLUtil.setAttribute(imageTypeXmlNode, strategyAttributeName, newTextValue);
      }
    }, fileEditor.getAttributesPanel().getListenersHolder());
    return locatorStrategy;
  }

  private String[] getLocatorStrategies(){
    return Arrays.stream(LocatorStrategy.values())
      .map(LocatorStrategy::value)
      .toArray(String[]::new);
  }

  private void attachAddExcludeButton(JPanel parentPanel, Node parentNode, Tag<?> excludeTag, ExcludeType excludeType, XmlPreviewFileEditor fileEditor) {
    JButton addButton = BasicComponentFactory.button(TestlumComponentNamesBundle.message("add.exclude.label"), AllIcons.Testlum.Icons.Plus_icon);
    addButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    addButton.addActionListener(e -> {
      excludeTag.getSubTagClasses().stream()
        .filter(childTag -> {
          Class<?> excludeTypeClass = excludeType == ExcludeType.LOCATOR ? ByLocator.class : ByArea.class;
          return childTag.getClazz() == excludeTypeClass;
        })
        .findAny()
        .ifPresent(excludeTypeTag -> {
          JComponent newRow = createExcludeRowWithNode(parentPanel, parentNode, fileEditor, excludeType, excludeTypeTag);
          parentPanel.remove(addButton);
          parentPanel.add(newRow);
        });
      scheduleUIRefresh(parentPanel);
    });
    parentPanel.add(addButton);
  }

  private JComponent createExcludeRowWithNode(JPanel parentPanel, Node parentNode, XmlPreviewFileEditor fileEditor, ExcludeType excludeType, Tag<?> excludeTag) {
    Node byTypeExcludeNode = createNewByTypeExcludeNode(parentNode, excludeType, parentNode.getChildNodes().getLength());
    return getExcludeRow(byTypeExcludeNode, excludeTag, parentPanel, excludeType, fileEditor);
  }

  private Node createNewByTypeExcludeNode(Node parentNode, ExcludeType excludeType, int insertIndex) {
    Node newExcludeNode = XMLUtil.createChildAtIndex(parentNode, TestlumNodeNamesBundle.message("node.exclude"), insertIndex);
    return XMLUtil.getExistingNode(newExcludeNode, excludeType.getNodeName());
  }

  private static class RowWrapper extends JPanel {
    private final JButton plus;
    private final JButton minus;

    private RowWrapper() {
      JPanel buttonsPanel = BasicComponentFactory.transparent(new GridLayout(1, -1));
      setLayout(new BorderLayout());

      plus = BasicComponentFactory.button(AllIcons.Testlum.Icons.Plus_icon);
      minus = BasicComponentFactory.button(AllIcons.Testlum.Icons.Minus_icon);
      configureButtons(plus, minus);
      buttonsPanel.add(minus);
      buttonsPanel.add(plus);

      add(buttonsPanel, BorderLayout.EAST);
    }

    private JButton getPlus() {
      return plus;
    }

    private JButton getMinus() {
      return minus;
    }

    private static void configureButtons(JButton... buttons) {
      for (JButton button : buttons) {
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setBorderPainted(false);
        button.setPreferredSize(BUTTON_SIZE);
        button.setFocusable(false);
      }
    }
  }
}

enum ExcludeType {
  LOCATOR(TestlumNodeNamesBundle.message("node.exclude.byLocator")),
  AREA(TestlumNodeNamesBundle.message("node.exclude.byArea"));

  final String nodeName;

  ExcludeType(String nodeName) {
    this.nodeName = nodeName;
  }

  String getNodeName() {
    return nodeName;
  }

  static ExcludeType from(String nodeName) {
    return ContainerUtil.find(values(), e -> e.nodeName.equals(nodeName));
  }
}

