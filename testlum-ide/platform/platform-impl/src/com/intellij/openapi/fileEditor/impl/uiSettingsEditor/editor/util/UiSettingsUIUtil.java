// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigDialogUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.OrderedXmlInserter;
import com.intellij.openapi.fileEditor.impl.shared.control.PanelControl;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigComboBox;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.ui.ToggleSwitchButton;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.BrowserTypeContext;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.SavedXmlNodesHolder;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.UiConfigurationType;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.UiSettingsContext;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.enums.BrowserType;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.enums.UiSettingsPanel;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.service.UiSettingsService;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.DynamicRowCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.BrowserStackLoginTabCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.NativeConfigTabCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.CapabilitiesPanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.DevicePanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.WebPanelCreator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.ui.capabilities.CapabilityKey;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.ui.capabilities.DeviceCapabilitiesMetadataWriter;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.openapi.project.Project;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.IconUtil;
import com.intellij.util.ui.JBUI;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Optional;
import java.util.HashSet;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.IntStream;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.CONTROL_CLIENT_KEY;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.INTEGRATION_PANEL_TYPE_KEY;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.*;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.NodeOrderingUtil.WEB_GENERAL_ORDER_STRATEGY;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsXmlUtil.getArgumentsNodeNameByBrowserNode;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsXmlUtil.isSafariBrowser;

public class UiSettingsUIUtil {

  public static JBPanel<?> createToggleButtonForCapabilities(Node deviceNode,
                                                             Node capabilitiesNode,
                                                             JBPanel<?> capabilitiesPanel,
                                                             LinkedHashMap<JBPanel<?>, JLabel> capabilitiesMap,
                                                             JPanel configurationsListPanel,
                                                             TextFieldValidator VALIDATOR) {
    JBPanel<?> buttonWithLabel =
      createPanelWithToggleForCapabilities(deviceNode, capabilitiesNode, capabilitiesPanel, capabilitiesMap, configurationsListPanel,
                                           VALIDATOR);
    addCapabilitiesLabel(buttonWithLabel);
    return buttonWithLabel;
  }

  public static JBPanel<?> createToggleButtonForArguments(Node browserNode,
                                                          Node argumentsNode,
                                                          JBPanel<?> argumentsPanel,
                                                          LinkedHashMap<JBPanel<?>, JLabel> argumentsMap,
                                                          JPanel configurationsListPanel,
                                                          TextFieldValidator VALIDATOR) {
    JBPanel<?> buttonWithLabel =
      createPanelWithToggleForArguments(browserNode, argumentsNode, argumentsPanel, argumentsMap, configurationsListPanel, VALIDATOR);
    buttonWithLabel.setOpaque(false);
    buttonWithLabel.add(new JBLabel("Arguments"));
    buttonWithLabel.setBorder(JBUI.Borders.empty(0, 0, 10, 0));
    return buttonWithLabel;
  }

  public static JBPanel<?> createToggleButtonWithLabel(String label, Node node) {
    JBPanel<?> buttonWithLabel = createPanelWithToggle(node);
    buttonWithLabel.add(new JBLabel(label));
    return buttonWithLabel;
  }

  public static JBPanel<?> createEnabledConfigurationButtonPanel(String label, Node enabledNode) {
    boolean initialState = getToggleNodeBooleanValue(enabledNode);
    JToggleButton button = new ToggleSwitchButton(initialState);
    JBPanel<?> buttonWithLabel = composePanelWithToggle(button);
    buttonWithLabel.add(boldLabel(label));
    return buttonWithLabel;
  }

  public static JBPanel<?> createToggleButtonWithLabel(JBLabel label, Node node) {
    JBPanel<?> buttonWithLabelPanel = createPanelWithToggle(node);
    buttonWithLabelPanel.add(Box.createHorizontalStrut(5));
    buttonWithLabelPanel.add(label);
    return buttonWithLabelPanel;
  }

  private static void addCapabilitiesLabel(JBPanel<?> buttonWithLabel) {
    buttonWithLabel.setOpaque(false);
    buttonWithLabel.setBorder(JBUI.Borders.empty(0, 0, 10, 0));
    buttonWithLabel.add(new JBLabel(TestlumConfigurationUiLabelsBundle.message("ui-settings.capabilities")));
  }

  private static JBPanel<?> createPanelWithToggle(Node node) {
    boolean initialState = getToggleNodeBooleanValue(node);
    JToggleButton button = new ToggleSwitchButton(initialState);
    if (node != null) {
      node.setTextContent(String.valueOf(button.isSelected()));
    }
    button.addActionListener(e -> {
      button.setSelected(!button.isSelected());
      if (node != null) {
        node.setTextContent(String.valueOf(button.isSelected()));
      }
    });

    return composePanelWithToggle(button);
  }

  public static boolean getToggleNodeBooleanValue(Node node) {
    return (node != null && StringUtils.isNotBlank(node.getTextContent()))
           ? Boolean.parseBoolean(node.getTextContent())
           : Boolean.FALSE;
  }

  public static JBPanel<?> composePanelWithToggle(JToggleButton button) {
    JBPanel<?> panelWithToggle = new JBPanel<>();
    panelWithToggle.setOpaque(false);
    panelWithToggle.setLayout(new BoxLayout(panelWithToggle, BoxLayout.X_AXIS));

    panelWithToggle.add(UiUtil.createFixedSizeWrapper(button, 40, 22));
    panelWithToggle.add(Box.createHorizontalStrut(10));
    return panelWithToggle;
  }

  /**
   * Toggle creation logic.
   * Important behavior to notice:
   * <p>
   * {@code if (!button.isSelected()) } -> handles deselect logic.
   */
  private static JBPanel<?> createPanelWithToggleForCapabilities(Node deviceNode,
                                                                 Node capabilitiesNode,
                                                                 JBPanel<?> capabilitiesPanel,
                                                                 LinkedHashMap<JBPanel<?>, JLabel> capabilitiesMap,
                                                                 JPanel configurationsListPanel,
                                                                 TextFieldValidator VALIDATOR) {
    boolean capabilitiesNodePresent = capabilitiesNode != null;
    JToggleButton button = new ToggleSwitchButton(capabilitiesNodePresent);
    AtomicReference<Node> capabilitiesNodeRef = new AtomicReference<>(capabilitiesNode);
    DeviceCapabilitiesMetadataWriter metadataCapabilitiesWriter =
      ActiveProjectHolder.getActiveProject().getService(DeviceCapabilitiesMetadataWriter.class);
    int configurationOrder = getPanelOrder(configurationsListPanel);
    button.addActionListener(e -> {
      String filePath = getUiSettingsFilePath(configurationsListPanel);
      button.setSelected(!button.isSelected());
      UiConfigurationType type = getConfigurationTypeByDeviceNode(deviceNode);
      SavedXmlNodesHolder xmlNodesHolder = getSavedNodesHolder(configurationsListPanel);
      CapabilityKey capabilityNodeKey = new CapabilityKey(filePath, configurationOrder, type);
      if (!button.isSelected()) {
        handleCapabilitiesUpdateOnDeselect(deviceNode, capabilitiesPanel, capabilitiesNodeRef, xmlNodesHolder, configurationOrder,
                                           type, metadataCapabilitiesWriter, capabilityNodeKey);
      }
      else {
        if (xmlNodesHolder != null) {
          if (getInSessionCapabilitiesFromHolder(deviceNode, capabilitiesPanel, capabilitiesMap, VALIDATOR, xmlNodesHolder,
                                                 configurationOrder, type, capabilitiesNodeRef)) {
            return;
          }
        }
        if (metadataCapabilitiesWriter != null) {
          Optional<Node> savedNode = metadataCapabilitiesWriter.loadCapabilities(capabilityNodeKey);
          if (savedNode.isPresent()) {
            updateCapabilitiesFromTheMetadata(deviceNode, capabilitiesPanel, capabilitiesMap, VALIDATOR, capabilitiesNodeRef,
                                              savedNode.get(),
                                              metadataCapabilitiesWriter, capabilityNodeKey);
            return;
          }
        }
        capabilitiesNodeRef.set(UiSettingsNodeHelper.createCapabilitiesNode(deviceNode));
        createNewCapabilityRow(capabilitiesPanel, capabilitiesMap, VALIDATOR, capabilitiesNodeRef);
      }
      UiUtil.updatePanel(capabilitiesPanel);
    });
    return composePanelWithToggle(button);
  }

  /**
   * In-session holder: capabilities saved earlier in the same IDE session (survives toggle off/on but not project reopen).
   */
  private static boolean getInSessionCapabilitiesFromHolder(Node deviceNode,
                                                            JBPanel<?> capabilitiesPanel,
                                                            LinkedHashMap<JBPanel<?>, JLabel> capabilitiesMap,
                                                            TextFieldValidator validator,
                                                            SavedXmlNodesHolder xmlNodesHolder,
                                                            int configurationOrder,
                                                            UiConfigurationType type,
                                                            AtomicReference<Node> capabilitiesNodeRef) {
    Node savedCapabilitiesNode = xmlNodesHolder.getCapabilitiesNode(configurationOrder, type);
    if (savedCapabilitiesNode == null) {
      return false;
    }
    capabilitiesMap.clear();
    Node importedCapabilitiesNode =
      restoreSavedCapabilities(deviceNode, capabilitiesPanel, capabilitiesMap, validator, savedCapabilitiesNode);
    capabilitiesNodeRef.set(importedCapabilitiesNode);
    UiUtil.updatePanel(capabilitiesPanel);
    return true;
  }

  /**
   * Toggle OFF: persist current capabilities to in-session holder and metadata, then clear the panel.
   */
  private static void handleCapabilitiesUpdateOnDeselect(Node deviceNode,
                                                         JBPanel<?> capabilitiesPanel,
                                                         AtomicReference<Node> capabilitiesNodeRef,
                                                         SavedXmlNodesHolder xmlNodesHolder,
                                                         int configurationOrder,
                                                         UiConfigurationType type,
                                                         DeviceCapabilitiesMetadataWriter metadataCapabilitiesWriter,
                                                         CapabilityKey capabilityNodeKey) {
    if (capabilitiesNodeRef.get() != null) {
      if (xmlNodesHolder != null) {
        xmlNodesHolder.addCapabilitiesNode(configurationOrder, capabilitiesNodeRef.get().cloneNode(true), type);
      }
      if (metadataCapabilitiesWriter != null) {
        metadataCapabilitiesWriter.saveCapabilities(capabilityNodeKey, capabilitiesNodeRef.get());
      }
    }
    UiSettingsXmlUtil.removeCapabilitiesNodeFromDevice(deviceNode);
    capabilitiesPanel.removeAll();
  }

  /**
   * Persistent metadata: capabilities written to .idea/testlumMetadata.xml on a previous toggle-off or project close.
   * After restoring, the entry is removed from metadata because the live node in deviceNode becomes the source of truth.
   */
  private static void updateCapabilitiesFromTheMetadata(Node deviceNode,
                                                        JBPanel<?> capabilitiesPanel,
                                                        LinkedHashMap<JBPanel<?>, JLabel> capabilitiesMap,
                                                        TextFieldValidator VALIDATOR,
                                                        AtomicReference<Node> capabilitiesNodeRef,
                                                        Node savedNode,
                                                        DeviceCapabilitiesMetadataWriter metadataCapabilitiesWriter,
                                                        CapabilityKey capabilityNodeKey) {
    capabilitiesMap.clear();
    capabilitiesNodeRef.set(restoreSavedCapabilities(deviceNode, capabilitiesPanel, capabilitiesMap, VALIDATOR, savedNode));
    metadataCapabilitiesWriter.removeCapabilities(capabilityNodeKey);
    UiUtil.updatePanel(capabilitiesPanel);
  }

  /**
   * @return path to the UI file based on current project
   */
   public static String getUiSettingsFilePath(JPanel configurationsListPanel) {
    JComponent mainPanel = UIUtils.findParentWithClientProperty(configurationsListPanel, UI_SETTINGS_CONTEXT_KEY);
    if (mainPanel == null) {
      return null;
    }
    UiSettingsContext context = (UiSettingsContext)mainPanel.getClientProperty(UI_SETTINGS_CONTEXT_KEY);
    if (context == null) {
      return null;
    }
    return context.getVirtualFile().getPath();
  }

  private static Node restoreSavedCapabilities(Node deviceNode,
                                               JBPanel<?> capabilitiesPanel,
                                               LinkedHashMap<JBPanel<?>, JLabel> capabilitiesMap,
                                               TextFieldValidator VALIDATOR,
                                               Node savedCapabilitiesNode) {
    Node importedCapabilitiesNode = deviceNode.getOwnerDocument().importNode(savedCapabilitiesNode, true);
    new OrderedXmlInserter(WEB_GENERAL_ORDER_STRATEGY).insert(deviceNode, (Element)importedCapabilitiesNode);
    CapabilitiesPanelCreator.fillRowsFromExistingCapabilities(capabilitiesPanel, importedCapabilitiesNode, capabilitiesMap, VALIDATOR);
    return importedCapabilitiesNode;
  }

  private static Node restoreSavedArguments(Node browserNode, JBPanel<?> argumentsPanel, LinkedHashMap<JBPanel<?>, JLabel> argumentsMap,
                                            TextFieldValidator VALIDATOR, Node savedArgumentsNode) {
    if (isSafariBrowser(browserNode)) {
      return null;
    }
    if (checkIfArgumentsMatches(browserNode, savedArgumentsNode)) {
      Node importedArgumentsNode = browserNode.getOwnerDocument().importNode(savedArgumentsNode, true);
      browserNode.appendChild(importedArgumentsNode);
      WebPanelCreator.fillRowsFromExistingArguments(argumentsPanel, importedArgumentsNode, argumentsMap, VALIDATOR);
      return importedArgumentsNode;
    }
    return null;
  }

  private static boolean checkIfArgumentsMatches(Node browserNode, Node savedArgumentsNode) {
    String correctArgumentsNodeName = getArgumentsNodeNameByBrowserNode(browserNode);
    String foundArgumentsNodeName = savedArgumentsNode.getNodeName();
    return correctArgumentsNodeName != null && correctArgumentsNodeName.equals(foundArgumentsNodeName);
  }

  private static void createNewCapabilityRow(JBPanel<?> capabilitiesPanel, LinkedHashMap<JBPanel<?>, JLabel> capabilitiesMap,
                                             TextFieldValidator VALIDATOR, AtomicReference<Node> capabilitiesNodeRef) {
    Node newCapabilityNode = UiSettingsNodeHelper.createAndAppendNode(capabilitiesNodeRef.get(), TestlumConfigurationTagNamesBundle.message("ui-settings.capability"));
    JBPanel<?> capabilityRow = CapabilitiesPanelCreator.createCapabilityRow(newCapabilityNode, VALIDATOR);
    DynamicRowCreator.createDetailRow(capabilitiesPanel, capabilitiesNodeRef.get(), 0, 0, capabilitiesMap, capabilityRow, VALIDATOR);
  }

  private static void createNewArgumentRow(JBPanel<?> argumentsPanel, LinkedHashMap<JBPanel<?>, JLabel> argumentsMap,
                                           TextFieldValidator VALIDATOR, AtomicReference<Node> argumentsNodeRef) {
    Node newArgumentNode = UiSettingsNodeHelper.createAndAppendNode(argumentsNodeRef.get(), "argument");
    JBPanel<?> argumentRow = WebPanelCreator.createArgumentRow(newArgumentNode, VALIDATOR);
    DynamicRowCreator.createDetailRow(argumentsPanel, argumentsNodeRef.get(), 0, 0, argumentsMap, argumentRow, VALIDATOR);
  }

  public static UiConfigurationType getConfigurationTypeByDeviceNode(final Node deviceNode) {
    if (deviceNode == null || deviceNode.getParentNode() == null) {
      return null;
    }
    Node devicesNode = deviceNode.getParentNode();
    Node configurationNode = devicesNode.getParentNode();
    return getTypeByNodeName(configurationNode.getNodeName());
  }

  public static UiConfigurationType getTypeByNodeName(String configurationType) {
    return switch (configurationType) {
      case "mobilebrowser" -> UiConfigurationType.MOBILE_BROWSER;
      case "native" -> UiConfigurationType.NATIVE;
      default -> UiConfigurationType.WEB;
    };
  }

  public static int getPanelOrder(final JPanel configurationsListPanel) {
    return UIUtils.findComponentsWithProperty(configurationsListPanel, UI_PANEL_TYPE_KEY, UI_PANEL_DEVICE_VALUE).size();
  }

  private static JBPanel<?> createPanelWithToggleForArguments(Node browserNode, Node argumentsNode, JBPanel<?> argumentsPanel,
                                                              LinkedHashMap<JBPanel<?>, JLabel> argumentsMap, JPanel browsersListPanel,
                                                              TextFieldValidator VALIDATOR) {
    boolean capabilitiesNodePresent = argumentsNode != null;
    JToggleButton button = new ToggleSwitchButton(capabilitiesNodePresent);
    AtomicReference<Node> argumentsNodeRef = new AtomicReference<>(argumentsNode);
    int configurationOrder = browserNode != null
                             ? XMLUtil.findNodeIndex(browserNode.getParentNode(), browserNode)
                             : getPanelOrder(browsersListPanel);
    button.addActionListener(e -> {
      button.setSelected(!button.isSelected());
      SavedXmlNodesHolder xmlNodesHolder = getSavedNodesHolder(browsersListPanel);
      if (!button.isSelected()) {
        if (argumentsNodeRef.get() != null && xmlNodesHolder != null) {
          xmlNodesHolder.addWebArgumentsNode(configurationOrder, argumentsNodeRef.get().cloneNode(true));
        }
        UiSettingsXmlUtil.removeArgumentsNodeFromBrowser(browserNode);
        argumentsPanel.removeAll();
      }
      else {
        if (xmlNodesHolder != null) {
          Node savedArgumentsNode = xmlNodesHolder.getWebArgumentsNode(configurationOrder);
          if (savedArgumentsNode != null && checkIfArgumentsMatches(browserNode, savedArgumentsNode)) {
            argumentsMap.clear();
            Node importedCapabilitiesNode = restoreSavedArguments(browserNode, argumentsPanel, argumentsMap, VALIDATOR, savedArgumentsNode);
            argumentsNodeRef.set(importedCapabilitiesNode);
            return;
          }
        }
        argumentsNodeRef.set(UiSettingsXmlUtil.createArgumentsNode(browserNode));
        createNewArgumentRow(argumentsPanel, argumentsMap, VALIDATOR, argumentsNodeRef);
      }
      argumentsPanel.revalidate();
      argumentsPanel.repaint();
    });

    return composePanelWithToggle(button);
  }

  public static SavedXmlNodesHolder getSavedNodesHolder(JPanel browsersListPanel) {
    JComponent mainPanel = UIUtils.findParentWithClientProperty(browsersListPanel, UI_SETTINGS_CONTEXT_KEY);
    if (mainPanel == null) {
      return null;
    }
    UiSettingsContext context = (UiSettingsContext)mainPanel.getClientProperty(UI_SETTINGS_CONTEXT_KEY);
    if (context == null) {
      return null;
    }
    return context.getSavedXmlNodesHolder();
  }

  public static void addComponentWithHorizontalStrut(JBPanel<?> parent, JComponent component) {
    addComponentWithHorizontalStrut(parent, component, 10);
  }

  public static void addComponentWithHorizontalStrut(JBPanel<?> parent, JComponent component, int width) {
    parent.add(component);
    parent.add(Box.createHorizontalStrut(width));
  }

  public static void addComponentWithVerticalStrut(JBPanel<?> parent, JComponent component) {
    addComponentWithVerticalStrut(parent, component, 10);
  }

  public static void addComponentWithVerticalStrut(JBPanel<?> parent, JComponent component, int height) {
    parent.add(component);
    parent.add(Box.createVerticalStrut(height));
  }

  public static JSeparator createSeparator() {
    JSeparator separator = new JSeparator();
    separator.setForeground(Color.LIGHT_GRAY);
    separator.setPreferredSize(new Dimension(500, 2));
    separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
    separator.setMinimumSize(new Dimension(1, 2));
    separator.setBorder(JBUI.Borders.empty(50, 0, 0, 0));
    return separator;
  }

  public static JButton createDetailsButton(JPanel configurationsPanel, JSeparator separator) {
    JButton detailsButton = new JButton("Open details");
    detailsButton.setIcon(AllIcons.General.ArrowDown);
    detailsButton.setIconTextGap(10);
    detailsButton.setHorizontalTextPosition(SwingConstants.LEADING);
    detailsButton.setFocusPainted(false);
    detailsButton.setOpaque(false);
    detailsButton.setContentAreaFilled(false);
    detailsButton.setBorderPainted(false);
    detailsButton.setForeground(Color.WHITE);
    detailsButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    detailsButton.setFont(detailsButton.getFont().deriveFont(Font.PLAIN, 13.5f));

    detailsButton.addActionListener(e -> {
      detailsButton.setSelected(!detailsButton.isSelected());
      detailsButton.setText(detailsButton.isSelected() ? "Hide details" : "Open details");
      detailsButton.setIcon(detailsButton.isSelected() ? AllIcons.General.ArrowUp : AllIcons.General.ArrowDown);
      configurationsPanel.setVisible(detailsButton.isSelected());
      separator.setVisible(detailsButton.isSelected());
    });

    return detailsButton;
  }

  public static JButton createDetailsButton(JPanel targetPanel,
                                            JSeparator separator,
                                            RestoredPanelStateHolder stateHolder,
                                            UiTagSelectable panelTag) {

    JButton detailsButton = new JButton();
    detailsButton.setFocusPainted(false);
    detailsButton.setOpaque(false);
    detailsButton.setContentAreaFilled(false);
    detailsButton.setBorderPainted(false);
    detailsButton.setForeground(Color.WHITE);
    detailsButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    boolean isExpanded = stateHolder.isExpanded(panelTag);
    targetPanel.setVisible(isExpanded);
    if (separator != null) {
      separator.setVisible(isExpanded);
    }
    detailsButton.setSelected(isExpanded);
    detailsButton.setHorizontalTextPosition(SwingConstants.LEADING);
    detailsButton.setIconTextGap(10);
    detailsButton.setText(isExpanded ? "Hide details" : "Open details");
    detailsButton.setIcon(isExpanded ? AllIcons.General.ArrowUp : AllIcons.General.ArrowDown);

    detailsButton.addActionListener(e -> {
      boolean newState = !detailsButton.isSelected();
      detailsButton.setSelected(newState);
      detailsButton.setText(newState ? "Hide details" : "Open details");
      detailsButton.setIcon(newState ? AllIcons.General.ArrowUp : AllIcons.General.ArrowDown);
      targetPanel.setVisible(newState);
      if (separator != null) {
        separator.setVisible(newState);
      }
      stateHolder.toggleGeneralPanelExpandedState(panelTag, newState);
    });

    return detailsButton;
  }

  public static JButton createCollapseButton() {
    JButton collapseButton = new JButton("Collapse") {
      @Override
      protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D)g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(SAVE_BUTTON_COLOR);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(getText(), x, y);

        g2.dispose();
      }
    };
    collapseButton.setFocusPainted(false);
    collapseButton.setBorderPainted(false);
    collapseButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    return collapseButton;
  }

  public static JBPanel<?> createAddNewButton(String title, UiSettingsService service) {
    JBPanel<?> addNewButton = new JBPanel<>();
    addNewButton.setOpaque(false);
    addNewButton.setLayout(new BoxLayout(addNewButton, BoxLayout.X_AXIS));

    JBLabel titleLabel = new JBLabel(title);
    titleLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    addNewButton.add(titleLabel);
    addNewButton.add(Box.createHorizontalStrut(10));
    JLabel whitePlus = createWhitePlusButton();
    addNewButton.add(whitePlus);

    MouseAdapter clickListener = new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        JPanel panel = (JPanel)whitePlus.getParent().getParent().getParent();

        Object parent = panel.getClientProperty("deviceListPanel");
        JBPanel<?> parentPanel = (JBPanel<?>)parent;

        Node node = (Node)panel.getClientProperty("configNode");
        Document dom = (Document)panel.getClientProperty("domDocument");
        if (node != null && node.getParentNode() == null && dom != null) {
          Node attached = dom.importNode(node, true);
          dom.getDocumentElement().appendChild(attached);
          node = attached;
          panel.putClientProperty("configNode", node);
          service.getEditorContext().getSavedXmlNodesHolder().saveNodeInNodeHolder(node);
        }
        Node devicesNode = UiSettingsNodeHelper.findNodeOrCreate(
          TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.devices"),
          node, new OrderedXmlInserter(WEB_GENERAL_ORDER_STRATEGY)
        );
        Node deviceNode = UiSettingsNodeHelper.createAndAppendNode(
          devicesNode,
          TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device")
        );
        String sectionName = node.getNodeName();

        String base;
        if (sectionName.equals(TestlumConfigurationTagNamesBundle.message("ui-settings.mobilebrowser"))) {
          base = UiSettingsConstants.MOBILE_BROWSER_ALIAS_DEFAULT;
        }
        else {
          base = UiSettingsConstants.NATIVE_ALIAS_DEFAULT;
        }

        Set<String> existing = collectAliases(
          devicesNode,
          TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device")
        );
        String alias = getNextAliasFromExisting(base, existing);

        UiSettingsNodeHelper.findAttributeOrCreate(
          TestlumConfigurationTagNamesBundle.message("ui-settings.alias"),
          deviceNode,
          alias
        );

        parentPanel.add(DevicePanelCreator.createDeviceConfigurationPanel(deviceNode, parentPanel, service));
        parentPanel.revalidate();
        parentPanel.repaint();
      }
    };

    whitePlus.addMouseListener(clickListener);
    titleLabel.addMouseListener(clickListener);

    return addNewButton;
  }

  public static JLabel createWhitePlusButton() {
    JLabel whitePlus = new JBLabel(AllIcons.Testlum.Icons.Plus_icon_white);
    whitePlus.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    return whitePlus;
  }

  public static ConfigComboBox createComboBox(String[] items) {
    ConfigComboBox combo = new ConfigComboBox(items);
    combo.setOpaque(false);
    combo.setMaximumSize(new Dimension(200, 50));
    combo.setPreferredSize(new Dimension(200, 40));
    return combo;
  }

  public static JComponent createComboBox(Map<String, JPanel> panels) {
    ConfigComboBox combo = createComboBox(panels.keySet().toArray(new String[0]));
    combo.addActionListener(e -> {
      panels.forEach((name, panel) ->
                       panel.setVisible(name.equals(
                         combo.getSelectedItem().toString()
                       )));
    });

    return createBorderWestWrapper(combo);
  }

  public static JComponent createBrowserTypeComboBox(Node browserType, Map<BrowserType, Function<Node, JBPanel<?>>> browserCreationMap,
                                                     JBPanel<?> parentPanel, String selectedType, BrowserTypeContext browserTypeContext) {
    ConfigComboBox combo = createComboBox(Arrays.stream(BrowserType.values())
                                            .map(BrowserType::getLabel)
                                            .toArray(String[]::new));

    combo.setSelectedItem(BrowserType.fromNodeName(selectedType).getLabel());

    combo.addActionListener(e -> {
      parentPanel.removeAll();
      if (browserType != null) {
        XMLUtil.removeAllChildren(browserType);
      }

      BrowserType type = BrowserType.fromLabel(combo.getSelectedItem().toString());
      Node browserTypeNode = UiSettingsNodeHelper.findNodeOrCreate(type.getNodeName(), browserType);
      JBPanel<?> browserConfigPanel = browserCreationMap.get(type).apply(browserTypeNode);
      parentPanel.add(browserConfigPanel);
      parentPanel.revalidate();
      parentPanel.repaint();
    });

    browserTypeContext.setComboBox(combo);
    return createBorderWestWrapper(combo);
  }

  public static JComponent createComboBox(Map<String, JPanel> panels, JPanel parent) {
    ConfigComboBox combo = createComboBox(panels.keySet().toArray(new String[0]));

    combo.addActionListener(e -> {
      panels.forEach((name, panel) ->
                       panel.setVisible(name.equals(
                         combo.getSelectedItem().toString()
                       )));
      parent.revalidate();
      parent.repaint();
    });

    return createBorderWestWrapper(combo);
  }

  public static JComponent createPlatformNameComboBox(final Node platformNameAttribute, final String currentPlatformName) {
    ConfigComboBox combo = createComboBox(new String[]{ANDROID_PLATFORM_NAME, IOS_PLATFORM_NAME});
    String currentPlatformNameData = StringUtils.isEmpty(currentPlatformName)
                                     ? ANDROID_PLATFORM_NAME : currentPlatformName;
    combo.setSelectedItem(currentPlatformNameData);
    platformNameAttribute.setTextContent(currentPlatformNameData);
    Dimension preferredSize = new Dimension(200, 25);
    combo.setMinimumSize(preferredSize);
    combo.setPreferredSize(preferredSize);

    combo.addActionListener(e -> {
      platformNameAttribute.setTextContent(combo.getSelectedItem().toString());
    });

    JPanel wrapper = new JPanel(new BorderLayout());
    wrapper.setOpaque(false);

    wrapper.setBorder(JBUI.Borders.emptyTop(8));
    wrapper.add(combo, BorderLayout.WEST);

    return wrapper;
  }

  public static JComponent createCapabilitiesComboBox(Node deviceNode,
                                                      JPanel parent,
                                                      String currentCapability,
                                                      TextFieldValidator VALIDATOR) {
    ConfigComboBox combo =
      createComboBox(new String[]{UiSettingsConstants.APPIUM_CAPABILITIES, UiSettingsConstants.BROWSERSTACK_CAPABILITIES});

    combo.setSelectedItem(currentCapability);

    combo.addActionListener(e -> {
      parent.removeAll();

      JPanel capabilitySettingsPanel;
      if (combo.getSelectedItem().toString().equals(UiSettingsConstants.APPIUM_CAPABILITIES)) {
        Node browserStackCapabilities =
          XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.browserstack"), deviceNode, false);
        if (browserStackCapabilities != null) {
          XMLUtil.removeNodeFromParent(browserStackCapabilities);
        }
        capabilitySettingsPanel = CapabilitiesPanelCreator.createAppiumCapabilitiesPanel(deviceNode, VALIDATOR);
      }
      else {
        Node appiumCapabilities =
          XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.appium"), deviceNode, false);
        if (appiumCapabilities != null) {
          XMLUtil.removeNodeFromParent(appiumCapabilities);
        }
        capabilitySettingsPanel = CapabilitiesPanelCreator.createBrowserStackCapabilitiesPanel(deviceNode, VALIDATOR);
      }

      parent.add(capabilitySettingsPanel);
      parent.revalidate();
      parent.repaint();
    });

    return createBorderWestWrapper(combo);
  }

  public static JComponent createAppConfigsComboBox(Node appiumCapabilitiesNode,
                                                    JPanel parent,
                                                    String currentConfig,
                                                    TextFieldValidator VALIDATOR) {
    ConfigComboBox combo = createComboBox(new String[]{UiSettingsConstants.APPIUM_APP_NAME_KEY,
      UiSettingsConstants.APPIUM_APP_CONFIGS_KEY});
    combo.setMaximumSize(new Dimension(200, 50));
    combo.setPreferredSize(new Dimension(200, 40));
    combo.setSelectedItem(currentConfig);

    combo.addActionListener(e -> {
      parent.removeAll();

      JComponent appConfigs;
      if (combo.getSelectedItem().toString().equals(UiSettingsConstants.APPIUM_APP_NAME_KEY)) {
        Node appPackageNode =
          XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.app.package"), appiumCapabilitiesNode,
                                 false);
        Node appActivityNode =
          XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.app.activity"),
                                 appiumCapabilitiesNode,
                                 false);
        if (appPackageNode != null && appActivityNode != null) {
          XMLUtil.removeNodeFromParent(appPackageNode);
          XMLUtil.removeNodeFromParent(appActivityNode);
        }
        appConfigs = NativeConfigTabCreator.createAppField(appiumCapabilitiesNode, VALIDATOR);
      }
      else {
        Node appNode =
          XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.app"), appiumCapabilitiesNode, false);
        if (appNode != null) {
          XMLUtil.removeNodeFromParent(appNode);
        }
        appConfigs = NativeConfigTabCreator.createAppConfigsField(appiumCapabilitiesNode, VALIDATOR);
      }

      appConfigs.setAlignmentX(Component.LEFT_ALIGNMENT);
      appConfigs.setOpaque(false);
      parent.add(appConfigs);
      parent.revalidate();
      parent.repaint();
    });

    return combo;
  }

  public static void setSelected(JComponent component, boolean selected) {
    if (component instanceof JPanel) {
      if (selected) {
        component.setBorder(new RoundedLineBorder(Color.WHITE, 1, 15));
        component.getComponent(2).setForeground(Color.WHITE);
      }
      else {
        component.getComponent(2).setForeground(Color.LIGHT_GRAY);
        component.setBorder(new RoundedLineBorder(Color.LIGHT_GRAY, 1, 15));
      }
      component.putClientProperty("BrowserTab.isSelected", selected);
    }
  }

  public static void setConfigTabSelected(JComponent component, boolean selected) {
    if (component instanceof JPanel) {
      if (selected) {
        component.setBorder(new CompoundBorder(
          new com.intellij.ui.RoundedLineBorder(UiSettingsConstants.ORANGE_LABELS_COLOR, 10, 1),
          JBUI.Borders.empty(5, 8)
        ));
      }
      else {
        component.setBorder(JBUI.Borders.empty(10, 10));
      }
    }
  }

  public static String getNextAliasFromExisting(String base, Collection<String> existing) {
    if (!existing.contains(base)) {
      return base;
    }
    int i = 1;
    while (existing.contains(base + "_" + i)) {
      i++;
    }
    return base + "_" + i;
  }

  public static Set<String> collectAliases(Node parent, String itemTagName) {
    Set<String> result = new HashSet<>();
    NodeList children = parent.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node n = children.item(i);
      if (n.getNodeType() == Node.ELEMENT_NODE && itemTagName.equals(n.getNodeName())) {
        Node aliasAttr = n.getAttributes() != null
                         ? n.getAttributes().getNamedItem(TestlumConfigurationTagNamesBundle.message("ui-settings.alias"))
                         : null;
        if (aliasAttr != null && StringUtils.isNotBlank(aliasAttr.getNodeValue())) {
          result.add(aliasAttr.getNodeValue());
        }
      }
    }
    return result;
  }

  public static JLabel boldLabel(String text) {
    JLabel boldLabel = new JLabel(text);
    boldLabel.setFont(boldLabel.getFont().deriveFont(Font.BOLD, 15f));
    return boldLabel;
  }

  public static JBPanel<?> createBorderWestWrapper(JComponent component) {
    JBPanel<?> wrapper = new JBPanel<>(new BorderLayout());
    wrapper.setOpaque(false);
    wrapper.add(component, BorderLayout.WEST);
    return wrapper;
  }

  public static JPanel createBorderNorthWrapper(JComponent component) {
    JPanel wrapper = new JPanel(new BorderLayout());
    wrapper.setOpaque(false);
    wrapper.setMaximumSize(
      new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height)
    );
    wrapper.add(component, BorderLayout.NORTH);
    return wrapper;
  }

  public static Icon scaleIcon(Icon icon, float scale) {
    return IconUtil.scale(icon, null, scale);
  }

  public static JBPanel<?> findChildJBPanel(JBPanel<?> parent) {
    for (Component child : parent.getComponents()) {
      if (child instanceof JBPanel<?>) {
        return (JBPanel<?>)child;
      }
    }
    return null;
  }

  public static int findComponentIndex(JBPanel<?> parentPanel, Component component) {
    return IntStream.range(0, parentPanel.getComponentCount())
      .filter(i -> parentPanel.getComponent(i) == component)
      .findFirst()
      .orElse(-1);
  }

  public static boolean shouldDisplayBrowserStackLoginTab(Component parent) {
    boolean shouldBeVisible = false;
    if (UIUtils.findComponentWithClientProperty(
      parent, UiSettingsConstants.BROWSERSTACK_LOGIN_PROPERTY_KEY, true) != null) {
      shouldBeVisible = true;
    }
    return shouldBeVisible;
  }

  public static void updateBrowserStackLoginTabVisibility(JComponent browserStackLogin, Component parent) {
    browserStackLogin.setVisible(shouldDisplayBrowserStackLoginTab(parent));
  }

  public static JBPanel<?> createConfigRoundedSubpanel(Color bgColor) {
    JBPanel<?> deviceConfig = new ConfigRoundedPanel(0, 15, bgColor);
    deviceConfig.setLayout(new BoxLayout(deviceConfig, BoxLayout.Y_AXIS));
    RoundedLineBorder roundedBorder = new RoundedLineBorder(Color.GRAY, 1, 15);
    deviceConfig.setBorder(new CompoundBorder(roundedBorder, JBUI.Borders.empty(10)));
    return deviceConfig;
  }

  public static JTextComponent getConfigFieldFromWrapper(JComponent fieldWrapper) {
    return Arrays.stream(fieldWrapper.getComponents())
      .map(component -> (JTextComponent)component)
      .findFirst().orElse(null);
  }

  public static JToggleButton getToggleButtonFromWrapper(JComponent buttonWrapper) {
    for (Component c : buttonWrapper.getComponents()) {
      if (c instanceof JToggleButton button) {
        return button;
      }
      else {
        return getToggleButtonFromWrapper((JComponent)c);
      }
    }
    return null;
  }

  public static JBPanel<?> comboBoxPanelsWrapper() {
    JBPanel<?> wrapper = new JBPanel<>(new FlowLayout(FlowLayout.LEFT, 0, 0));
    wrapper.setOpaque(false);
    return wrapper;
  }

  public static void setActionControlForPanel(JPanel browsersPanel,
                                              JButton detailsButton,
                                              JPanel configurationsPanel,
                                              JSeparator separator) {
    PanelControl control = expand ->
      togglePanel(expand, detailsButton, configurationsPanel, separator);
    browsersPanel.putClientProperty(CONTROL_CLIENT_KEY, control);
    browsersPanel.putClientProperty(INTEGRATION_PANEL_TYPE_KEY, UiSettingsPanel.BROWSERS_PANEL);
  }

  private static void togglePanel(boolean expand, JButton detailsButton, JPanel configurationsPanel, JSeparator separator) {
    detailsButton.setText(expand ? "Hide details" : "Open details");
    configurationsPanel.setVisible(expand);
    separator.setVisible(expand);
  }

  public static void replaceBrowserStackLoginCredentialsPanel(JScrollPane mainPane, Node connectionNode) {
    JBPanel<?> browserStackLoginPanel =
      (JBPanel<?>)UIUtils.findComponentWithClientProperty(mainPane, "browserstack_login", "credentials_PANEL");

    JBPanel<?> credentialsPanel = (JBPanel<?>)browserStackLoginPanel.getClientProperty(BROWSERSTACK_CREDENTIALS_PANEL_PROPERTY_KEY);
    JBPanel<?> usernameAccessKeyPanel = findChildJBPanel(credentialsPanel);

    JComponent usernamePanel = (JComponent)usernameAccessKeyPanel.getClientProperty(BROWSERSTACK_USERNAME_PANEL_PROPERTY_KEY);
    JComponent accessKeyPanel = (JComponent)usernameAccessKeyPanel.getClientProperty(BROWSERSTACK_ACCESS_KEY_PANEL_PROPERTY_KEY);
    JTextField usernameTextField = UiSettingsFieldUtil.findTextFieldInWrapper(usernamePanel);
    JTextField accessKeyTextField = UiSettingsFieldUtil.findTextFieldInWrapper(accessKeyPanel);

    String oldUsername = usernameTextField.getText();
    String oldAccessKey = accessKeyTextField.getText();

    Node root = XMLUtil.findParent(connectionNode, TestlumConfigurationTagNamesBundle.message("ui-settings.config"));
    Node browserstackLogin =
      UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack-login"), root);

    Node usernameNode =
      UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack-login.username"),
                                            browserstackLogin);
    usernameNode.setTextContent(oldUsername);
    Node accessKeyNode =
      UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack-login.access-key"),
                                            browserstackLogin);
    accessKeyNode.setTextContent(oldAccessKey);

    JBPanel<?> newUserNameAccessKeyPanel = BrowserStackLoginTabCreator.createUsernameAccessKeyPanel(usernameNode, accessKeyNode);

    credentialsPanel.remove(usernameAccessKeyPanel);
    credentialsPanel.add(newUserNameAccessKeyPanel);

    credentialsPanel.revalidate();
    credentialsPanel.repaint();
  }

  public static JBPanel<?> createRemovePanel(String titleText, String labelText) {
    JLabel title = GlobalConfigDialogUtil.styledLabel(
      titleText,
      20f,
      true
    );
    JLabel warning = new JBLabel(labelText);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    warning.setAlignmentX(Component.CENTER_ALIGNMENT);

    JBPanel<?> wrapper = GlobalConfigDialogUtil.composeRemovePanel(title, warning);
    wrapper.setBorder(JBUI.Borders.empty(30, 60));
    return wrapper;
  }
}
