// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.ui.creator;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context.GlobalConfigContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context.GlobalConfigTag;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.DialogPanelCreator;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.NodeCreator;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.FieldUiHelper;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigFileHelper;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.PanelUiHelper;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.ActionLinkUtil;
import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.fileEditor.impl.shared.ui.ToggleSwitchButton;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.INTEGRATION_PANEL_TYPE_KEY;
import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.HIDE_DETAILS_LABEL;
import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.OPEN_DETAILS_LABEL;


public class ButtonCreator {

  public static JToggleButton createButton(Node node) {
    JToggleButton button = new ToggleSwitchButton(Boolean.parseBoolean(node != null ? node.getTextContent() : "false"));
    button.setMaximumSize(new Dimension(50, 25));

    button.addActionListener(new ToggleButtonListener(button, node));
    return button;
  }

  public static JBLabel createDetailsLabel(JBPanel<?> contentPanel, JSeparator separator, RestoredPanelStateHolder stateHolder,
                                           GlobalConfigTag sectionTag) {
    JBLabel detailsLabel = new JBLabel(OPEN_DETAILS_LABEL);
    detailsLabel.setIcon(AllIcons.General.ArrowDown);
    detailsLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    detailsLabel.setFont(detailsLabel.getFont().deriveFont(Font.PLAIN, 14f));

    detailsLabel.addMouseListener(
      new ToggleDetailsMouseListener(
        contentPanel,
        separator,
        detailsLabel,
        stateHolder,
        sectionTag
      )
    );
    return detailsLabel;
  }

  public static JButton createShowScenariosButton(Node tagNameNode, Project project, GlobalConfigFileHelper fileHelper) {
    JButton showScenariosBtn = new JButton(AllIcons.Testlum.Icons.Show_all);
    showScenariosBtn.setToolTipText("View scenarios");
    showScenariosBtn.setFocusPainted(false);
    showScenariosBtn.setOpaque(false);
    showScenariosBtn.setContentAreaFilled(false);
    showScenariosBtn.setBorderPainted(false);
    showScenariosBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    showScenariosBtn.setFont(showScenariosBtn.getFont().deriveFont(Font.PLAIN, 12f));

    showScenariosBtn.addActionListener(new ShowScenariosActionListener(tagNameNode, project, fileHelper));
    return showScenariosBtn;
  }

  public static JToggleButton createButtonForVault(Node vaultNode, Document dom, JBPanel<?> parentPanel) {
    JToggleButton toggle = new ToggleSwitchButton(vaultNode != null);
    toggle.addActionListener(new VaultToggleActionListener(toggle, dom, parentPanel));
    return toggle;
  }

  public static JToggleButton createButtonForKlovReport(JBPanel<?> reportContent, boolean enabled, Node klovReportEnabledNode, JComponent... components ) {
    JToggleButton button = new ToggleSwitchButton(enabled);
    button.setMaximumSize(GlobalConfigConstants.TOGGLE_BUTTON_SIZE);

    button.addActionListener(new KlovReportToggleActionListener(button, reportContent, klovReportEnabledNode, components));
    return button;
  }

  public static JBPanel<?> createButtonWithLabel(String label, Node node) {
    JBPanel<?> buttonWithLabel = new JBPanel<>();
    buttonWithLabel.setOpaque(false);
    buttonWithLabel.setLayout(new BoxLayout(buttonWithLabel, BoxLayout.X_AXIS));
    JToggleButton button = createButton(node);
    buttonWithLabel.add(button);
    buttonWithLabel.add(new JBLabel(label));
    return buttonWithLabel;
  }

  public static void togglePanel(boolean expanded, JPanel contentPanel, JSeparator separator, JBLabel label) {
    contentPanel.setVisible(expanded);
    separator.setVisible(expanded);

    label.setText(expanded ? HIDE_DETAILS_LABEL : OPEN_DETAILS_LABEL);
    label.setIcon(expanded ? AllIcons.General.ArrowUp : AllIcons.General.ArrowDown);

    separator.revalidate();
    separator.repaint();
    contentPanel.getParent().revalidate();
    contentPanel.getParent().repaint();
  }

  public static JToggleButton createButtonForRunScenarioByTags(Node enabled) {
    JToggleButton button = new ToggleSwitchButton(Boolean.parseBoolean(enabled.getTextContent()));
    button.setMaximumSize(GlobalConfigConstants.TOGGLE_BUTTON_SIZE);
    button.addActionListener(e -> {
      button.setSelected(!button.isSelected());
      enabled.setTextContent(String.valueOf(button.isSelected()));
    });
    return button;
  }

  private static class ToggleButtonListener implements ActionListener {
    private final JToggleButton button;
    private final Node node;

    public ToggleButtonListener(JToggleButton button, Node node) {
      this.button = button;
      this.node = node;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
      button.setSelected(!button.isSelected());
      if (node != null) {
        node.setTextContent(String.valueOf(button.isSelected()));
      }
    }
  }

  private static final class ToggleDetailsMouseListener extends MouseAdapter {

    private boolean expanded;

    private final JBPanel<?> contentPanel;
    private final JSeparator separator;
    private final JBLabel label;
    private final RestoredPanelStateHolder stateHolder;
    private final GlobalConfigTag sectionTag;

    ToggleDetailsMouseListener(
      JBPanel<?> contentPanel,
      JSeparator separator,
      JBLabel label,
      RestoredPanelStateHolder stateHolder,
      GlobalConfigTag sectionTag
    ) {
      this.contentPanel = contentPanel;
      this.separator = separator;
      this.label = label;
      this.stateHolder = stateHolder;
      this.sectionTag = sectionTag;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
      expanded = !expanded;
      togglePanel(expanded, contentPanel, separator, label);
      stateHolder.toggleGeneralPanelExpandedState(sectionTag, expanded);
    }
  }

  private static class ShowScenariosActionListener implements ActionListener {
    private final Node tagNameNode;
    private final Project project;
    private final GlobalConfigFileHelper fileHelper;

    public ShowScenariosActionListener(Node tagNameNode, Project project, GlobalConfigFileHelper fileHelper) {
      this.tagNameNode = tagNameNode;
      this.project = project;
      this.fileHelper = fileHelper;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
      String tagName = tagNameNode.getTextContent();

      JPanel tagUsagePanel = DialogPanelCreator.createTagUsagePanel(tagName, fileHelper.findAllScenariosWithTag(tagName));

      CustomEditorDialog tagUsageDialog = new CustomEditorDialog(
        project,
        "OK",
        null,
        TestlumConfigurationUiLabelsBundle.message("global.config.tag.usage"),
        tagUsagePanel
      );
      tagUsageDialog.show();
    }
  }

  private static class VaultToggleActionListener implements ActionListener {
    private final JToggleButton toggle;
    private final Document dom;
    private final JBPanel<?> parentPanel;

    public VaultToggleActionListener(JToggleButton toggle, Document dom, JBPanel<?> parentPanel) {
      this.toggle = toggle;
      this.dom = dom;
      this.parentPanel = parentPanel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
      toggle.setSelected(!toggle.isSelected());
      Element elem = dom.getDocumentElement();
      TextFieldValidator VALIDATOR = new TextFieldValidator(Disposer.newDisposable());
      JPanel section = (JPanel) parentPanel.getParent().getParent().getParent();
      JPanel content = (JPanel) section.getComponent(1);

      Node vaultNode;
      if (toggle.isSelected()) {
        vaultNode = dom.createElement(TestlumConfigurationTagNamesBundle.message("global.config.vault"));
        NodeCreator.createVaultNodes(vaultNode, dom, elem);

        JBPanel<?> oldVaultPanel = (JBPanel<?>)UIUtils.findComponentWithClientProperty(
          section, GlobalConfigConstants.VAULT_CONTENT_PROPERTY_KEY, GlobalConfigConstants.VAULT_CONTENT_PROPERTY_VALUE);

        FieldUiHelper.restoreVaultNodeValue(TestlumConfigurationTagNamesBundle.message("global.config.host"), vaultNode, oldVaultPanel);
        FieldUiHelper.restoreVaultNodeValue(TestlumConfigurationTagNamesBundle.message("global.config.port"), vaultNode, oldVaultPanel);
        FieldUiHelper.restoreVaultNodeValue(TestlumConfigurationTagNamesBundle.message("global.config.scheme"), vaultNode, oldVaultPanel);
        FieldUiHelper.restoreVaultNodeValue(TestlumConfigurationTagNamesBundle.message("global.config.token"), vaultNode, oldVaultPanel);

        JBPanel<?> newVaultPanel = PanelUiHelper.createVaultContentPanel(vaultNode, VALIDATOR);

        content.removeAll();
        content.add(newVaultPanel);
      } else {
        Node vaultToRemove = XMLUtil.findNodeByName(
          TestlumConfigurationTagNamesBundle.message("global.config.vault"),
          elem, false
        );
        XMLUtil.removeNodeFromParent(vaultToRemove);
      }

      content.revalidate();
      content.repaint();

      section.revalidate();
      section.repaint();
    }
  }

  private static class KlovReportToggleActionListener implements ActionListener {
    private final JToggleButton button;
    private final JBPanel<?> reportContent;
    private final Node klovReportEnabledNode;
    private final JComponent[] components;

    public KlovReportToggleActionListener(JToggleButton button,
                                          JBPanel<?> reportContent,
                                          Node klovReportEnabledNode,
                                          JComponent... components) {
      this.button = button;
      this.reportContent = reportContent;
      this.klovReportEnabledNode = klovReportEnabledNode;
      this.components = components;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
      button.setSelected(!button.isSelected());
      PanelUiHelper.updateComponentsVisibility(button.isSelected(), components);
      klovReportEnabledNode.setTextContent(String.valueOf(button.isSelected()));
      reportContent.revalidate();
      reportContent.repaint();
    }
  }
}
