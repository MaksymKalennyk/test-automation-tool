// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard;

import com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants;
import com.intellij.ide.util.newProjectWizard.AbstractProjectWizard;
import com.intellij.ide.util.projectWizard.ModuleBuilder;
import com.intellij.ide.util.projectWizard.ModuleWizardStep;
import com.intellij.ide.util.projectWizard.SettingsStep;
import com.intellij.ide.util.projectWizard.WizardContext;
import com.intellij.java.ui.icons.JavaUIIcons;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.NlsContexts;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.jcef.JBCefApp;
import com.intellij.ui.jcef.JBCefBrowser;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import static com.intellij.ide.projectWizard.ProjectSettingsStep.addField;

public class TestlumFinalStep extends ModuleWizardStep implements SettingsStep {

  private static final String CONFETTI_HTML_PATH = "/assets/confetti/confetti.html";
  private static final Logger log = LoggerFactory.getLogger(TestlumFinalStep.class);

  private static final int CARD_MAX_WIDTH = 520;
  private static final int CARD_MIN_WIDTH = 280;
  private static final int CARD_MIN_HEIGHT = 260;
  private static final int CARD_SIDE_PADDING = 40;

  private final WizardContext myWizardContext;
  private final AbstractProjectWizard myWizard;
  private final Disposable parentDisposable = Disposer.newDisposable("TestlumFinalStep");

  private JPanel myPanel;
  private JPanel browserContainer;
  private JPanel centerPanel;
  private JBCefBrowser browser;
  private boolean wizardChromeInitialized = false;

  public TestlumFinalStep(WizardContext wizardContext, AbstractProjectWizard abstractWizard) {
    myWizardContext = wizardContext;
    myWizard = abstractWizard;
    buildStaticUI();
  }

  /* Method builds only static components without accessing
   *  wizard's base components that will be available only
   *  under 'updateStep()' method
   */
  private void buildStaticUI() {
    myPanel = new JPanel();
    myPanel.setLayout(new BorderLayout());

    JPanel animationPanel = new JPanel();
    animationPanel.setLayout(new OverlayLayout(animationPanel));

    browserContainer = new JPanel(new BorderLayout());
    browserContainer.setPreferredSize(new Dimension(800, 600));
    browserContainer.setOpaque(false);

    JPanel overlay = new JPanel(new GridBagLayout());
    overlay.setOpaque(false);

    JBLabel progressLabel = new JBLabel(JavaUIIcons.FinishStep);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.anchor = GridBagConstraints.NORTH;
    gbc.weightx = 1.0;
    gbc.weighty = 0.0;
    gbc.insets = new Insets(25, 0, 0, 0);
    overlay.add(progressLabel, gbc);
    centerPanel = createCenterPanel();
    JLabel rocketLabel = new JLabel(JavaUIIcons.Rocket);
    rocketLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel textLabel = new JLabel("Great job!");
    textLabel.setFont(new Font("Intel", Font.BOLD, 24));
    textLabel.setForeground(Color.WHITE);
    textLabel.setHorizontalAlignment(SwingConstants.CENTER);
    textLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    JTextPane subTextLabel = new JTextPane();
    subTextLabel.setText("You\u2019ve successfully finished setting up the project!");
    subTextLabel.setFont(new Font("Inter", Font.PLAIN, 16));
    subTextLabel.setForeground(Color.WHITE);
    subTextLabel.setOpaque(false);
    subTextLabel.setEditable(false);
    subTextLabel.setFocusable(false);
    subTextLabel.setHighlighter(null);
    subTextLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    subTextLabel.setBorder(BorderFactory.createEmptyBorder());
    subTextLabel.setMaximumSize(new Dimension(CARD_MAX_WIDTH, Integer.MAX_VALUE));
    centerSublabel(subTextLabel);

    centerPanel.add(rocketLabel);
    centerPanel.add(Box.createVerticalStrut(20));
    centerPanel.add(textLabel);
    centerPanel.add(Box.createVerticalStrut(20));
    centerPanel.add(subTextLabel);
    centerPanel.add(Box.createVerticalStrut(25));
    /* 'create test' button will be added inside 'updateStep()' method
    * because it's not available in such early initialization. Here we
    * have only placeholder for it
    */
    centerPanel.add(Box.createVerticalStrut(30));

    gbc.gridy = 1;
    gbc.anchor = GridBagConstraints.NORTH;
    gbc.weighty = 1.0;
    gbc.insets = new Insets(20, 0, 50, 0);
    overlay.add(centerPanel, gbc);

    animationPanel.add(overlay);
    animationPanel.add(browserContainer);
    myPanel.add(animationPanel, BorderLayout.CENTER);
  }

  private void centerSublabel(JTextPane subTextLabel) {
    StyledDocument doc = subTextLabel.getStyledDocument();
    SimpleAttributeSet center = new SimpleAttributeSet();
    StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
    doc.setParagraphAttributes(0, doc.getLength(), center, false);
  }

  private JPanel createCenterPanel() {
    JPanel panel = new JPanel() {
      @Override
      public Dimension getPreferredSize() {
        Dimension parentSize = getParent() == null
                               ? new Dimension(CARD_MAX_WIDTH, CARD_MIN_HEIGHT)
                               : getParent().getSize();

        int availableWidth = parentSize.width > 0
                             ? parentSize.width - 40
                             : CARD_MAX_WIDTH;

        int targetWidth = Math.min(CARD_MAX_WIDTH, availableWidth);
        targetWidth = Math.max(CARD_MIN_WIDTH, targetWidth);

        Dimension preferredSize = super.getPreferredSize();

        return new Dimension(
          targetWidth,
          Math.max(preferredSize.height, CARD_MIN_HEIGHT)
        );
      }

      @Override
      public Dimension getMinimumSize() {
        return getPreferredSize();
      }

      @Override
      public Dimension getMaximumSize() {
        return getPreferredSize();
      }

      @Override
      protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(76, 76, 76, 80));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 25, 25);

        g2.dispose();

        super.paintComponent(g);
      }
    };

    panel.setOpaque(false);
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBorder(new EmptyBorder(30, CARD_SIDE_PADDING, 30, CARD_SIDE_PADDING));

    return panel;
  }

  @Override
  public void updateStep() {
    if (wizardChromeInitialized) {
      return;
    }
    wizardChromeInitialized = true;

    initWizardChrome();
    initConfettiBrowser();

    myPanel.revalidate();
    myPanel.repaint();
  }

  private void initWizardChrome() {
    removeUnusedButtons();
    JButton createButton = myWizard.getNextButton();
    if (createButton != null) {
      Container parent = createButton.getParent();
      if (parent != null) {
        parent.remove(createButton);
        parent.revalidate();
        parent.repaint();
      }
      configureCreateButton(createButton);
      myWizard.updateCreateButtonText("button.start.test", GeneralWizardConstants.INTEL_PLAIN_LARGE_FONT);
      centerPanel.add(createButton, centerPanel.getComponentCount() - 1);
      centerPanel.revalidate();
      centerPanel.repaint();
    } else {
      log.warn("Create button not found in wizard footer");
    }
  }

  private void initConfettiBrowser() {
    if (!JBCefApp.isSupported()) {
      log.warn("JCEF is not supported in this environment");
      return;
    }

    URL resourceUrl = getClass().getResource(CONFETTI_HTML_PATH);
    if (resourceUrl == null) {
      log.error("Resource not found: " + CONFETTI_HTML_PATH);
      return;
    }

    try (InputStream in = resourceUrl.openStream()) {
      Path tempFile = Files.createTempFile("confetti", ".html");
      tempFile.toFile().deleteOnExit();
      Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);

      browser = new JBCefBrowser(tempFile.toUri().toString());
      Disposer.register(parentDisposable, browser);
      browserContainer.add(browser.getComponent(), BorderLayout.CENTER);
      browserContainer.revalidate();
      browserContainer.repaint();
    } catch (IOException e) {
      log.error("Failed to load confetti", e);
    }
  }

  @Override
  public void disposeUIResources() {
    Disposer.dispose(parentDisposable);
    browser = null;
    myPanel = null;
  }

  protected static void configureCreateButton(JButton button) {
    button.setAlignmentX(Component.CENTER_ALIGNMENT);
    button.setBackground(new Color(0x3A8DE1));
    button.setForeground(Color.WHITE);
    button.setFont(GeneralWizardConstants.ARIAL_PLAIN_MEDIUM_FONT);
    button.setFocusPainted(false);
    button.setBorder(new LineBorder(new Color(0x1A6FB0), 1, true));

    button.setBorder(BorderFactory.createCompoundBorder(
      button.getBorder(),
      BorderFactory.createEmptyBorder(5, 15, 5, 15)
    ));

    button.addMouseListener(new MouseAdapter() {
      public void mouseEntered(MouseEvent evt) {
        button.setBackground(new Color(0x3376A5));
      }

      public void mouseExited(MouseEvent evt) {
        button.setBackground(new Color(0x3A8DE1));
      }
    });

  }

  private void removeUnusedButtons() {
    JComponent previousButton = UIUtils.findComponentWithClientProperty(myWizard.getRootPane(), "JButton.buttonType", "previous");
    if (previousButton != null && previousButton.getParent() != null) {
      previousButton.getParent().remove(previousButton);
    }

    JComponent cancelButton = UIUtils.findComponentWithClientProperty(myWizard.getRootPane(), "JButton.buttonType", "cancel");
    if (cancelButton != null && cancelButton.getParent() != null && cancelButton.getParent().getParent() != null) {
      cancelButton.getParent().getParent().remove(cancelButton.getParent());
    }
  }

  @Override
  public JComponent getComponent() {
    return myPanel;
  }

  @Override
  public void onStepLeaving() {
    super.onStepLeaving();
  }

  @Override
  public void updateDataModel() {
  }

  @Override
  public void addSettingsField(String label, JComponent field) {
    myPanel.add(new JLabel(label));
    myPanel.add(field);
  }

  @Override
  public void addExpertPanel(JComponent panel) {
    myPanel.add(panel);
  }

  @Override
  public void addSettingsComponent(JComponent component) {
    myPanel.add(component);
  }

  public void addSettingsComponent(String label, JComponent component) {
    addSettingsField(label, component);
  }

  public ModuleBuilder getModuleBuilder() {
    return null;
  }

  @Override
  public boolean validate() {
    return true;
  }

  @Override
  public String getName() {
    return "Testlum Final Step";
  }

  @Override
  public WizardContext getContext() {
    return myWizardContext;
  }

  @Override
  public void addExpertField(@NotNull @NlsContexts.Label String label, @NotNull JComponent field) {
    addField(label, field, myPanel);
  }
}
