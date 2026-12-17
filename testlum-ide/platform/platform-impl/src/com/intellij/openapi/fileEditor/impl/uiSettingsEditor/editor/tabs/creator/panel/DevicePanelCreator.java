// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.PanelUiHelper;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.fileEditor.impl.shared.util.ButtonUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.SavedXmlNodesHolder;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.UiConfigurationType;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.service.UiSettingsService;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.PanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.mobile.MobileFieldCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsFieldUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.ui.capabilities.CapabilityKey;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.ui.capabilities.DeviceCapabilitiesMetadataWriter;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.CONFIG_SUBPANEL_COLOR;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.*;

public class DevicePanelCreator {

  public static JBPanel<?> createDeviceListPanel() {
    JBPanel<?> deviceList = new JBPanel<>();
    deviceList.setLayout(new BoxLayout(deviceList, BoxLayout.Y_AXIS));
    deviceList.setOpaque(false);
    deviceList.setMaximumSize(new Dimension(Integer.MAX_VALUE, deviceList.getPreferredSize().height));
    deviceList.setName("deviceList");
    deviceList.putClientProperty(UI_PANEL_TYPE_KEY, UI_PANEL_DEVICE_LIST_VALUE);
    return deviceList;
  }

  public static JPanel createDevicePanel(JPanel deviceList, UiSettingsService service) {
    JBPanel<?> devicePanel = new ConfigRoundedPanel(new BorderLayout(), 0, 15, CONFIG_SUBPANEL_COLOR);
    RoundedLineBorder roundedBorder = new RoundedLineBorder(Color.GRAY, 1, 15);
    devicePanel.setBorder(new CompoundBorder(roundedBorder, JBUI.Borders.empty(10)));
    devicePanel.add(devicesHead(service), BorderLayout.NORTH);
    devicePanel.add(deviceList, BorderLayout.CENTER);
    return devicePanel;
  }

  private static JBPanel<?> devicesHead(UiSettingsService service) {
    JBPanel<?> devicesLabel = UiSettingsUIUtil.createBorderWestWrapper(
      UiSettingsUIUtil.boldLabel(TestlumConfigurationUiLabelsBundle.message("ui-settings.devices"))
    );
    JSeparator separator = UiSettingsUIUtil.createSeparator();
    JBPanel<?> addNewDeviceButton = UiSettingsUIUtil.createAddNewButton(TestlumConfigurationUiLabelsBundle.message("ui-settings.device.add"), service);
    addNewDeviceButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, addNewDeviceButton.getPreferredSize().height));

    JBPanel<?> devicesHead = new JBPanel<>();
    devicesHead.setLayout(new BoxLayout(devicesHead, BoxLayout.Y_AXIS));
    devicesHead.setOpaque(false);
    devicesHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, devicesHead.getPreferredSize().height));
    devicesHead.setAlignmentX(Component.LEFT_ALIGNMENT);

    UiSettingsUIUtil.addComponentWithVerticalStrut(devicesHead, devicesLabel);
    UiSettingsUIUtil.addComponentWithVerticalStrut(devicesHead, separator, 20);
    UiSettingsUIUtil.addComponentWithVerticalStrut(devicesHead, addNewDeviceButton, 20);
    return devicesHead;
  }

  public static JBPanel<?> createDeviceConfigurationHeadPanel(JPanel settingsPanel, Node deviceNode, String alias,
                                                              JBPanel<?> parentPanel, UiSettingsService service) {
    Node enabledNode = UiSettingsNodeHelper.findBooleanAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("config.enabled"), deviceNode);

    JPanel deviceName = UiSettingsUIUtil.createToggleButtonWithLabel(createDeviceLabelPanel(parentPanel), enabledNode);

    JBPanel<?> deviceHeadPanel = UiPanelUtil.createContentWrapper();
    deviceHeadPanel.setPreferredSize(new Dimension(Integer.MAX_VALUE, 30));
    deviceHeadPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

    deviceHeadPanel.add(deviceName, BorderLayout.WEST);
    deviceHeadPanel.add(createRightPanel(settingsPanel, deviceNode, alias, parentPanel, service),
                        BorderLayout.EAST);
    deviceHeadPanel.putClientProperty(UI_PANEL_TYPE_KEY, UI_PANEL_DEVICE_VALUE);
    return deviceHeadPanel;
  }

  public static JBPanel<?> createRightPanel(JPanel settingsPanel, Node deviceNode, String alias,
                                            JBPanel<?> deviceListPanel, UiSettingsService service) {
    JLabel remove = ButtonUtil.createRemoveButton("Remove device");

    remove.addMouseListener(
      new RemoveDeviceMouseListener(settingsPanel, deviceNode, deviceListPanel, service, alias)
    );

    JBPanel<?> rightPanel = PanelUiHelper.createBoxLayoutXAxisPanel();

    JSeparator separator = UiSettingsUIUtil.createSeparator();
    JButton detailsButton = UiSettingsUIUtil.createDetailsButton(settingsPanel, separator);
    RestoredPanelStateHolder stateHolder = service.getEditorContext().getRestoredPanelStateHolder();
    if (stateHolder != null) {
      String expansionKey = getDeviceExpansionKey(deviceNode);
      boolean isExpanded = stateHolder.isBrowserExpanded(expansionKey);
      detailsButton.setSelected(isExpanded);
      detailsButton.setText(isExpanded ? "Hide details" : "Open details");
      separator.setVisible(isExpanded);

      detailsButton.addActionListener(e -> {
        SwingUtilities.invokeLater(() -> {
          boolean newState = settingsPanel.isVisible();
          stateHolder.setBrowserExpanded(expansionKey, newState);
        });
      });
    }

    rightPanel.add(detailsButton);
    rightPanel.add(remove);
    return rightPanel;
  }

  public static JBLabel createDeviceLabelPanel(JPanel parentPanel) {
    int deviceNumber = getDeviceNumber(parentPanel);
    String deviceLabel = TestlumConfigurationUiLabelsBundle.message("ui-settings.device").concat(" ").concat(String.valueOf(deviceNumber));
    JBLabel deviceTitle = new JBLabel(deviceLabel);
    deviceTitle.putClientProperty(DEVICE_PANEL_KEY, DEVICE_PANEL_LABEL);
    deviceTitle.setIcon(AllIcons.Testlum.BigTags.Mobilebrowser);
    deviceTitle.setIconTextGap(10);
    deviceTitle.setFont(deviceTitle.getFont().deriveFont(Font.PLAIN, 16f));
    deviceTitle.setForeground(ORANGE_LABELS_COLOR);
    deviceTitle.setOpaque(false);

    return deviceTitle;
  }

  private static int getDeviceNumber(JPanel parentPanel) {
    return Optional.ofNullable(UIUtils.findParentWithClientProperty(parentPanel, UI_PANEL_TYPE_KEY, UI_PANEL_DEVICE_LIST_VALUE))
             .map(deviceListPanel -> UIUtils.findComponentsWithProperty(
               deviceListPanel, UI_PANEL_TYPE_KEY, UI_PANEL_DEVICE_VALUE).size()).orElse(0) + 1;
  }

  public static void fillDevicesFromExisting(Node parentNode, JBPanel<?> deviceList, UiSettingsService service) {
    Node devicesNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.devices"),
                                              parentNode, false);
    if (devicesNode != null) {
      NodeList devicesList = devicesNode.getChildNodes();

      for (int i = 0; i < devicesList.getLength(); i++) {
        Node deviceNode = devicesList.item(i);
        if (deviceNode != null && deviceNode.getNodeName().equals(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device"))) {
          deviceList.add(createDeviceConfigurationPanel(deviceNode, deviceList, service));
        }
      }
    }
  }

  public static JBPanel<?> createDeviceConfigurationPanel(Node deviceNode, JBPanel<?> deviceListPanel, UiSettingsService service) {
    JPanel deviceSettings = createDeviceSettingsPanel(deviceNode, deviceListPanel);
    deviceSettings.setOpaque(false);
    String alias = XMLUtil.getNodeAttributeValue(deviceNode, TestlumConfigurationTagNamesBundle.message("ui-settings.alias"));
    if (StringUtils.isBlank(alias)) {
      alias = getDeviceExpansionKey(deviceNode);
    }

    boolean isExpanded = false;
    RestoredPanelStateHolder stateHolder = service.getEditorContext().getRestoredPanelStateHolder();
    if (stateHolder != null) {
      isExpanded = stateHolder.isBrowserExpanded(getDeviceExpansionKey(deviceNode));
    }
    deviceSettings.setVisible(isExpanded);
    deviceSettings.setName("settings");

    JBPanel<?> deviceConfigurationHead = createDeviceConfigurationHeadPanel(deviceSettings, deviceNode, alias, deviceListPanel, service);

    JBPanel<?> deviceConfig = UiSettingsUIUtil.createConfigRoundedSubpanel(CONFIG_PANELS_COLOR);

    deviceConfig.add(deviceConfigurationHead);
    deviceConfig.add(deviceSettings);

    JBPanel<?> wrapper = UiPanelUtil.createYAxisOpaquePanel();
    wrapper.setBorder(JBUI.Borders.emptyBottom(10));

    wrapper.add(deviceConfig);
    return wrapper;
  }

  public static String getDeviceExpansionKey(Node deviceNode) {
    Node devicesNode = deviceNode.getParentNode();
    Node configNode = devicesNode != null ? devicesNode.getParentNode() : null;
    String prefix = UiSettingsNodeHelper.resolvePrefix(configNode);
    return prefix + XMLUtil.findNodeIndex(devicesNode, deviceNode);
  }

  public static JBPanel<?> createDeviceSettingsPanel(Node deviceNode, JPanel deviceListPanel) {
    Disposable disposable = Disposer.newDisposable();
    TextFieldValidator VALIDATOR = new TextFieldValidator(disposable);

    JSeparator separator = UiSettingsUIUtil.createSeparator();

    JBPanel<?> capabilityChoosing = CapabilitiesPanelCreator.capabilityChoosingPanel(deviceNode, VALIDATOR);
    capabilityChoosing.setOpaque(false);
    JBPanel<?> otherCapabilities = CapabilitiesPanelCreator.otherCapabilitiesPanel(deviceNode, deviceListPanel, VALIDATOR);
    otherCapabilities.setOpaque(false);
    otherCapabilities.setMaximumSize(new Dimension(Integer.MAX_VALUE, otherCapabilities.getPreferredSize().height));

    JBPanel<?> deviceSettingsPanel = com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil.createEmptyRowPanel();
    deviceSettingsPanel.setBorder(JBUI.Borders.emptyTop(10));

    deviceSettingsPanel.add(separator);
    UiSettingsUIUtil.addComponentWithVerticalStrut(deviceSettingsPanel, separator);
    UiSettingsUIUtil.addComponentWithVerticalStrut(deviceSettingsPanel, createAliasPlatformNameRow(deviceNode, (JBPanel<?>)deviceListPanel, VALIDATOR), 20);
    UiSettingsUIUtil.addComponentWithVerticalStrut(deviceSettingsPanel, capabilityChoosing, 20);
    deviceSettingsPanel.add(otherCapabilities);
    return deviceSettingsPanel;
  }

  public static JBPanel<?> createAliasPlatformNameRow(Node node, JBPanel deviceListPanel, TextFieldValidator VALIDATOR) {
    Node aliasNode = UiSettingsNodeHelper.findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.alias"), node, StringUtils.EMPTY);
    Node platformNameNode = UiSettingsNodeHelper.findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device.platform-name"), node, StringUtils.EMPTY);

    JComponent aliasField = MobileFieldCreator.createAliasField(aliasNode, deviceListPanel, VALIDATOR, node);
    JComponent platformNameComboBox = UiSettingsUIUtil.createPlatformNameComboBox(platformNameNode, platformNameNode.getTextContent());
    JBPanel<?> aliasPlatformNameRow = PanelCreator.createHorizontalRow(aliasField, platformNameComboBox);
    aliasPlatformNameRow.setOpaque(false);
    aliasPlatformNameRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, aliasPlatformNameRow.getPreferredSize().height));
    return  aliasPlatformNameRow;
  }

  public static JBPanel<?> createDeviceNameAndPlatformVersion(Node deviceName, Node platformVersion, TextFieldValidator VALIDATOR) {
    JComponent deviceNameField = UiSettingsFieldUtil.configFieldSized(deviceName, TestlumConfigurationUiLabelsBundle.message("ui-settings.device.name"), VALIDATOR, ValidationRule.NOT_EMPTY);
    JComponent platformVersionField =  UiSettingsFieldUtil.configFieldSized(platformVersion, TestlumConfigurationUiLabelsBundle.message("ui-settings.device.platform-version"), VALIDATOR, ValidationRule.NOT_EMPTY);

    JBPanel<?> deviceNameAndPlatformVersionPanel = PanelCreator.createHorizontalRow(deviceNameField, platformVersionField);
    deviceNameAndPlatformVersionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    deviceNameAndPlatformVersionPanel.setOpaque(false);
    return deviceNameAndPlatformVersionPanel;
  }

  //THERE REVALIDATE DEVICES ALIASES
  private static class RemoveDeviceMouseListener extends MouseAdapter {

    private final JPanel settingsPanel;
    private final Node deviceNode;
    private final JBPanel<?> deviceListPane;
    private final int deviceCapabilitiesOrder;
    private final UiSettingsService service;
    private final String alias;

    RemoveDeviceMouseListener(JPanel settingsPanel, Node deviceNode, JBPanel<?> devicesPanel, UiSettingsService service, String alias) {
      this.settingsPanel = settingsPanel;
      this.deviceNode = deviceNode;
      this.deviceListPane = devicesPanel;
      this.deviceCapabilitiesOrder = UiSettingsUIUtil.getPanelOrder(devicesPanel);
      this.service = service;
      this.alias = alias;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
      CustomEditorDialog dialog = showRemoveDeviceDialog();
      if (dialog.showAndGet()) {
        Container parent = settingsPanel.getParent().getParent().getParent();
        if (parent == null) {
          return;
        }
        UiConfigurationType type = UiSettingsUIUtil.getConfigurationTypeByDeviceNode(this.deviceNode);
        DeviceCapabilitiesMetadataWriter metadataCapabilitiesWriter =
          ActiveProjectHolder.getActiveProject().getService(DeviceCapabilitiesMetadataWriter.class);
        clearSavedCapabilitiesForPanel(metadataCapabilitiesWriter, type);

        Optional<Node> actualConfigNodeOpt = getConfigNodeFromSavedNodes();

        Node devicesNode = null;
        if (actualConfigNodeOpt.isPresent()) {
          devicesNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.devices"), actualConfigNodeOpt.get(), false);
        }

        RestoredPanelStateHolder stateHolder = service.getEditorContext().getRestoredPanelStateHolder();

        if (stateHolder != null) {
          stateHolder.setBrowserExpanded(getDeviceExpansionKey(deviceNode), false);
        }

        XMLUtil.removeNodeFromParent(deviceNode);
        if (actualConfigNodeOpt.isPresent() && devicesNode != null) {
          boolean hasDeviceChildren = false;
          NodeList children = devicesNode.getChildNodes();
          for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE
                && TestlumConfigurationTagNamesBundle.message("ui-settings.capabilities.device").equals(child.getNodeName())) {
              hasDeviceChildren = true;
              break;
            }
          }
          if (!hasDeviceChildren) {
            XMLUtil.removeNodeFromParent(devicesNode);
          }
        }
        parent.remove(settingsPanel.getParent().getParent());

        Container deviceListPanel = parent.getParent().getParent().getParent();
        if (deviceListPanel != null) {
          deviceListPanel.revalidate();
          deviceListPanel.repaint();
        }
        reassignCapabilitiesInMetadata(metadataCapabilitiesWriter, type);
        reassignDeviceNumbers(parent.getParent().getParent());
        ApplicationManager.getApplication().invokeLater(() -> MobileFieldCreator.revalidateAliasFields(deviceListPane));
      }
    }

    private static CustomEditorDialog showRemoveDeviceDialog() {
      return new CustomEditorDialog(
        ActiveProjectHolder.getActiveProject(),
        TestlumConfigurationUiLabelsBundle.message("global.config.button.submit"),
        TestlumConfigurationUiLabelsBundle.message("global.config.button.cancel"),
        TestlumConfigurationUiLabelsBundle.message("ui-settings.device.remove"),
        UiSettingsUIUtil.createRemovePanel(TestlumConfigurationUiLabelsBundle.message("ui-settings.device.remove"),
                                           TestlumConfigurationUiLabelsBundle.message("ui-settings.device.remove.message"))
      );
    }

    /**
     * This method is used to get actual config node from saved XML nodes.
     * Current deviceNode may be detached from actual DOM Document
     */
    private Optional<Node> getConfigNodeFromSavedNodes() {
      Node documentDevicesNode = deviceNode.getParentNode();
      if (documentDevicesNode == null) {
        return Optional.empty();
      }
      Node documentConfigNode = documentDevicesNode.getParentNode();
      if (documentConfigNode == null) {
        return Optional.empty();
      }
      SavedXmlNodesHolder savedXmlNodesHolder = service.getEditorContext().getSavedXmlNodesHolder();
      return savedXmlNodesHolder.getSavedNode(deviceNode.getParentNode().getParentNode());
    }

    private void clearSavedCapabilitiesForPanel(final DeviceCapabilitiesMetadataWriter metadataCapabilitiesWriter,
                                                final UiConfigurationType type) {
      SavedXmlNodesHolder xmlNodesHolder = UiSettingsUIUtil.getSavedNodesHolder(this.deviceListPane);
      if (xmlNodesHolder != null) {
        int currentOrder = getCapabilitiesOrderFromLabel();
        clearCapabilitiesFromMetadata(metadataCapabilitiesWriter, type, currentOrder);
        xmlNodesHolder.removeCapabilitiesNode(currentOrder, type);
      }
    }

    private void clearCapabilitiesFromMetadata(final DeviceCapabilitiesMetadataWriter metadataCapabilitiesWriter,
                                               final UiConfigurationType type, final int order) {
      String filePath = UiSettingsUIUtil.getUiSettingsFilePath(settingsPanel);
      CapabilityKey capabilityNodeKey = new CapabilityKey(filePath, order, type);
      metadataCapabilitiesWriter.removeCapabilities(capabilityNodeKey);
    }

    /**
     * Navigates to devices block and gets devices containers with labels return INDEX as per label in container because #deviceCapabilitiesOrder can hold stale data
     */
    private int getCapabilitiesOrderFromLabel() {
      Container deviceBlock = settingsPanel.getParent() != null ? settingsPanel.getParent().getParent() : null;
      if (deviceBlock != null) {
        List<JComponent> myLabel = UIUtils.findComponentsWithProperty(deviceBlock, DEVICE_PANEL_KEY, DEVICE_PANEL_LABEL);
        if (!myLabel.isEmpty()) {
          List<JComponent> allLabels = UIUtils.findComponentsWithProperty(this.deviceListPane, DEVICE_PANEL_KEY, DEVICE_PANEL_LABEL);
          int idx = allLabels.indexOf(myLabel.get(0));
          if (idx >= 0) {
            return idx;
          }
        }
      }
      return this.deviceCapabilitiesOrder;
    }

    private void reassignCapabilitiesInMetadata(final DeviceCapabilitiesMetadataWriter metadataCapabilitiesWriter,
                                                final UiConfigurationType type) {
      metadataCapabilitiesWriter.refreshCapabilitiesOrderForType(type);
    }

    private void reassignDeviceNumbers(Container deviceListPanel) {
      List<JComponent> panels = UIUtils.findComponentsWithProperty(deviceListPanel, DEVICE_PANEL_KEY, DEVICE_PANEL_LABEL);
      IntStream.range(0, panels.size())
        .forEach(index -> {
          if (panels.get(index) instanceof JBLabel label) {
            label.setText(TestlumConfigurationUiLabelsBundle.message("ui-settings.device").concat(" ").concat(String.valueOf(index + 1)));
          }
        });
    }
  }
}
