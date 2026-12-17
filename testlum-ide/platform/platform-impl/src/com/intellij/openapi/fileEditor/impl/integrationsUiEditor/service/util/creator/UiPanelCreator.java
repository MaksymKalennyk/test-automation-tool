// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.XmlNodePathBuilder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory.IntegrationPanelCreationContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.ListenerUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.*;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.producer.TagProducerHolder;
import com.intellij.openapi.fileEditor.impl.shared.ui.*;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.ui.components.*;
import com.intellij.util.ui.GridBag;
import com.intellij.util.ui.JBUI;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil.createRow;

public class UiPanelCreator {

  public static final int FIELD_SPACING = 10;
  public static final int DEFAULT_FIELD_WIDTH = 500;
  public static final int CONFIG_BUILDER_FIELD_HEIGHT = 42;
  public static final int CONFIG_INPUT_TOP_PADDING = 8;
  public static final int CONFIG_TEXT_AREA_HEIGHT = 100;
  public static final int FIELD_HEIGHT = CONFIG_BUILDER_FIELD_HEIGHT + CONFIG_INPUT_TOP_PADDING;
  public static final Color CONFIG_SUBPANEL_COLOR = new Color(48, 50, 50);
  public static final RoundedLineBorder GENERAL_CONFIG_PANEL_BORDER = new RoundedLineBorder(Color.GRAY, 1, 15);

  public static JBPanel<?> composeGeneralIntegrationPanel(JBLabel title, JBPanel<?> rightPanel) {
    JBPanel<?> generalIntegrationPanel = buildGeneralIntegrationPanel();
    generalIntegrationPanel.add(title, BorderLayout.WEST);
    generalIntegrationPanel.add(rightPanel, BorderLayout.EAST);
    return generalIntegrationPanel;
  }

  public static JBPanel<?> composeGeneralIntegrationRightPanel(JBLabel viewAllLabel, ActionLink removeLink) {
    JBPanel<?> integrationRightPanel = new JBPanel<>(new GridBagLayout());
    integrationRightPanel.setOpaque(false);
    integrationRightPanel.add(viewAllLabel);
    integrationRightPanel.add(Box.createHorizontalStrut(15));
    integrationRightPanel.add(removeLink);
    return integrationRightPanel;
  }

  public static JBPanel<?> createGeneralIntegrationPanel(IntegrationPanelCreationContext context) {
    JBPanel<?> newGeneralIntegrationPanel = context.renderer().createGeneralIntegrationPanel(context.integrationNode(), context.integrationsListPanel());
    context.integrationsListPanel().add(newGeneralIntegrationPanel);
    return newGeneralIntegrationPanel;
  }

  public static ConfigRoundedPanel buildGeneralIntegrationWrapperPanel(JBPanel<?> allIntegrationsCentralPanel, UiTagSelectable panelType,
                                                                       Node integrationNode) {
    ConfigRoundedPanel generalIntegrationWrapperPanel = new ConfigRoundedPanel(new BorderLayout(), 15, 15, CONFIG_SUBPANEL_COLOR);
    Consumer<Component> switchNodesConsumer = IntegrationsXmlUtil.getSwapNodesConsumer(integrationNode);
    ListenerUtil.setMouseReorderListener((ConfigurationsListPanel)allIntegrationsCentralPanel, generalIntegrationWrapperPanel, switchNodesConsumer);
    generalIntegrationWrapperPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
    generalIntegrationWrapperPanel.putClientProperty(INTEGRATION_PANEL_TYPE_KEY, panelType);
    setGeneralIntegrationPanelBorder(generalIntegrationWrapperPanel);
    return generalIntegrationWrapperPanel;
  }

  public static JBPanel<?> createGeneralIntegrationExpandedPanel() {
    JBPanel<?> expandedPanelWithConfigurations = new JBPanel<>();
    expandedPanelWithConfigurations.setOpaque(false);
    expandedPanelWithConfigurations.setLayout(new BorderLayout(0, 15));
    expandedPanelWithConfigurations.putClientProperty(GENERAL_INTEGRATION_PANEL_TYPE_KEY, "generalExtantPanel");
    expandedPanelWithConfigurations.setVisible(false);
    return expandedPanelWithConfigurations;
  }

  public static JBPanel<?> createConfigurationsListPanel() {
    JBPanel<?> configurationListPanel = new JBPanel<>();
    configurationListPanel.putClientProperty(GENERAL_INTEGRATION_PANEL_TYPE_KEY, INTEGRATION_LIST_PANEL_VALUE);
    configurationListPanel.setOpaque(false);
    configurationListPanel.setLayout(new BoxLayout(configurationListPanel, BoxLayout.Y_AXIS));
    return configurationListPanel;
  }

  public static MouseListener attachListenerOnAddConfigButton(JBPanel<?> listPanel, JBPanel<?> expandedPanel,
                                                              AbstractIntegrationTagModifier<?> modifier,
                                                              UiTagSelectable integrationTag,
                                                              Function<Node, JComponent> createNewConfigPanelConsumer) {
    return new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (modifier != null) {
          Node configNode = modifier.createConfigNode();
          TagProducerHolder.setDefaultsForNode(integrationTag, configNode);
          listPanel.add(createNewConfigPanelConsumer.apply(configNode));
          modifier.flushDocumentWithPsiUpdate();
          SwingUtilities.invokeLater(() -> UiUtil.updatePanel(expandedPanel));
          UiUtil.scheduleScrollPaneUpdate(expandedPanel);
        }
      }
    };
  }

  public static JBPanel<?> createAddConfigButtonPanel() {
    JBPanel<?> addConfigPanel = new JBPanel<>(new FlowLayout(FlowLayout.LEFT));
    addConfigPanel.setOpaque(false);
    JBLabel addConfigButton = new JBLabel(CONFIGURATION_ADD_LABEL);
    addConfigButton.putClientProperty(CONFIG_BUTTON_KEY, ADD_CONFIG_BUTTON_VALUE);
    addConfigButton.setIcon(AllIcons.Testlum.Icons.Plus_icon);
    addConfigButton.setForeground(new Color(253, 131, 0));
    addConfigButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    addConfigPanel.add(addConfigButton);
    return addConfigPanel;
  }

  private static void setGeneralIntegrationPanelBorder(ConfigRoundedPanel generalIntegrationWrapperPanel) {
    CompoundBorder border = BorderFactory.createCompoundBorder(
      JBUI.Borders.emptyBottom(15),
      GENERAL_CONFIG_PANEL_BORDER
    );
    generalIntegrationWrapperPanel.setBorder(border);
  }

  public static JBPanel<?> buildGeneralIntegrationPanel() {
    JBPanel<?> integrationPanel = new JBPanel<>(new BorderLayout(5, 0));
    Dimension dimension = new Dimension(Integer.MAX_VALUE, 75);
    integrationPanel.setPreferredSize(dimension);
    integrationPanel.setMaximumSize(dimension);
    integrationPanel.setOpaque(false);
    return integrationPanel;
  }

  public static JBPanel<?> createEnabledCellPanel(Node configNode, IntegrationsPreviewFileEditor fileEditor) {
    GridBag bag = getEnablePanelBag();
    AbstractIntegrationTagModifier.getExistingEnabledAttribute(configNode);
    return createEnabledCheckbox(configNode, bag, fileEditor);
  }

  private static JBPanel<?> createEnabledCheckbox(Node configNode, GridBag bag, IntegrationsPreviewFileEditor fileEditor) {
    boolean isConfigEnabled = IntegrationsXmlUtil.getEnabledAttributeValue(configNode);
    ToggleSwitchButton enableCheckbox = new ToggleSwitchButton(isConfigEnabled);
    JBPanel<?> enableBox = addEnabledBoxPanel(bag, enableCheckbox);
    JBLabel toggleLabel = addEnabledLabel(bag, isConfigEnabled, enableBox);
    setEnabledCheckboxListener(configNode, enableCheckbox, toggleLabel, fileEditor);
    return enableBox;
  }

  private static JBLabel addEnabledLabel(GridBag bag, boolean isConfigEnabled, JBPanel<?> enableBox) {
    JBLabel toggleLabel = new JBLabel(IntegrationsUiUtil.getToggleLabel(isConfigEnabled));
    enableBox.add(toggleLabel, bag.next());
    return toggleLabel;
  }

  private static void setEnabledCheckboxListener(Node configNode, ToggleSwitchButton enableCheckbox,
                                                 JBLabel toggleLabel, IntegrationsPreviewFileEditor fileEditor) {
    enableCheckbox.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        Node liveConfigNode = XmlNodePathBuilder.resolveLiveNode(fileEditor.getDomDocument(), configNode);
        if (liveConfigNode == null) {
          return;
        }
        enableCheckbox.setSelected(!enableCheckbox.isSelected());
        toggleLabel.setText(IntegrationsUiUtil.getToggleLabel(enableCheckbox.isSelected()));
        XMLUtil.setAttribute(liveConfigNode, "enabled", String.valueOf(enableCheckbox.isSelected()));
      }
    });
  }

  private static JBPanel<?> addEnabledBoxPanel(GridBag bag, ToggleSwitchButton enableCheckbox) {
    JBPanel<?> enableBox = new JBPanel<>(new GridBagLayout());
    enableBox.setOpaque(false);
    enableBox.add(enableCheckbox, bag.next());
    enableBox.setAlignmentX(Component.LEFT_ALIGNMENT);
    return enableBox;
  }

  private static GridBag getEnablePanelBag() {
    return new GridBag()
      .setDefaultInsets(JBUI.insetsRight(10))
      .setDefaultWeightX(0.0)
      .setDefaultFill(GridBagConstraints.NONE);
  }

  public static JBPanel<?> createConfigRowWithStrut(JComponent ... components) {
    JBPanel<?> expandedIntegrationPanel = UiPanelUtil.createEmptyRowPanel();
    expandedIntegrationPanel.add(createRow(components));
    expandedIntegrationPanel.add(Box.createVerticalStrut(15));
    return  expandedIntegrationPanel;
  }

  public static JBLabel createAddIntegrationLabel() {
    JBLabel addIntegrationLabel = new JBLabel();
    addIntegrationLabel.setText(INTEGRATION_ADD_LABEL);
    addIntegrationLabel.setForeground(new Color(253, 131, 0));
    addIntegrationLabel.setIcon(AllIcons.Testlum.Icons.Plus_icon);
    addIntegrationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    return addIntegrationLabel;
  }
}
