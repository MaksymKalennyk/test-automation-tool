// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.util;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigAutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.fields.TextFieldNodeChangeDocumentListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.StartupUiUtil;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.Optional;
import java.util.function.Supplier;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.*;

public class UiUtil {

  public static void addDocumentListener(JTextComponent textField, Node node) {
    textField.getDocument().addDocumentListener(
      new TextFieldNodeChangeDocumentListener(textField, node, node::setTextContent));
  }

  public static void addDocumentListenerWithLiveNodeResolving(JTextComponent field, Supplier<? extends Node> liveNodeSupplier) {
    field.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(@NotNull DocumentEvent e) {
        Node liveNode =  liveNodeSupplier.get();
        try {
          Document document = e.getDocument();
          liveNode.setTextContent(document.getText(0, document.getLength()));
        } catch (BadLocationException ex) {
          liveNode.setTextContent(field.getText());
        } finally {
          if (liveNode != null) {
            UIFieldUtil.afterValueChange(field, liveNode);
          }
        }
      }
    });
  }

  public static void createFixedSizeComponent(JComponent component, JComponent parentPanel, int width, int height) {
    Box boxField = Box.createHorizontalBox();
    JComponent wrappedNameField = createFixedSizeWrapper(component, width, height);
    boxField.add(wrappedNameField);
    boxField.add(Box.createHorizontalGlue());
    boxField.setAlignmentX(Component.LEFT_ALIGNMENT);
    parentPanel.add(boxField);
    parentPanel.add(Box.createVerticalStrut(FIELD_SPACING));
  }

  public static JComponent createFixedSizeWrapper(JComponent component, int width, int height) {
    if (component instanceof JTextComponent && checkSystemFont()) {
      height +=10;
    }
    JPanel wrapper = new JPanel(new BorderLayout());
    wrapper.add(component, BorderLayout.CENTER);

    Dimension fixedSize = new Dimension(width, height);
    wrapper.setPreferredSize(fixedSize);
    wrapper.setMaximumSize(fixedSize);

    wrapper.setOpaque(false);
    wrapper.setBackground(null);
    return wrapper;
  }

  public static JComponent createFlexibleWrapper(JComponent component, int prefWidth, int height, Color color) {
    JPanel wrapper = new JPanel(new BorderLayout());
    wrapper.add(component, BorderLayout.CENTER);
    wrapper.setPreferredSize(new Dimension(prefWidth, height));
    wrapper.setMaximumSize(new Dimension(Short.MAX_VALUE, height));
    wrapper.setMinimumSize(new Dimension(50, height));
    wrapper.setBackground(color);
    wrapper.setBorder(JBUI.Borders.emptyBottom(7));
    return wrapper;
  }

  public static JComponent createFixedSizeWrapper(JComponent component, int height) {
    if (component instanceof JTextComponent && checkSystemFont()) {
      height +=10;
    }
    JPanel wrapper = new JPanel(new BorderLayout());
    wrapper.add(component, BorderLayout.CENTER);
    wrapper.setOpaque(false);
    Dimension fixedHeightSize = new Dimension(1, height);
    wrapper.setPreferredSize(fixedHeightSize);
    wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    return wrapper;
  }

  public static JComponent createFixedSizeWrapper(JComponent component, int height, Color panelBackground) {
    JComponent wrapper = createFixedSizeWrapper(component, height);
    wrapper.setBackground(panelBackground);
    return wrapper;
  }

  public static JBPanel<?> createExtendableWrapper(JComponent component, int height, Color panelBackground) {
    if (checkSystemFont()) {
      height += 15;
    }
    JBPanel<?> wrapper = new JBPanel<>(new BorderLayout());
    wrapper.setBackground(panelBackground);
    wrapper.add(component, BorderLayout.CENTER);
    wrapper.setMinimumSize(new Dimension(0, height));
    wrapper.setPreferredSize(new Dimension(0, height));
    wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    wrapper.setOpaque(false);
    return wrapper;
  }

  public static JComponent createFixedSizeWrapper(JComponent component, int width, int height,Color panelBackground) {
    JComponent wrapper = createFixedSizeWrapper(component, width, height);
    wrapper.setBackground(panelBackground);
    return wrapper;
  }

  public static JComponent createFixedSizeWrapperForField(JComponent component, int width, int height, Color color) {
    JComponent fieldComponent = createFixedSizeWrapper(component, width, height, color);
    fieldComponent.setBorder(JBUI.Borders.emptyBottom(7));
    return fieldComponent;
  }

  public static Border createCompoundBorderForConfigField() {
    return getCompoundBorder(Color.GRAY);
  }

  public static Border createCompoundInfoBorderForConfigField() {
    return getCompoundBorder(new Color(74, 144, 226));
  }

  private static Border getCompoundBorder(Color color) {
    Border coloredBorder = new RoundedLineBorder(color, 1, 15);
    Border outerPadding = new EmptyBorder(CONFIG_INPUT_TOP_PADDING, 0, 0, 0);
    return new CompoundBorder(outerPadding, coloredBorder);
  }

  public static TextFieldValidator createNewTextValidator() {
    Disposable disposable = Disposer.newDisposable();
    return new TextFieldValidator(disposable);
  }

  public static void updatePanel(Container panel) {
    panel.revalidate();
    panel.repaint();
  }

  public static void setContainerEnabled(Container container, boolean enabled, boolean recursively) {
    container.setEnabled(enabled);
    for (Component child : container.getComponents()) {
      if (child instanceof Container childContainer) {
        setContainerEnabled(childContainer, enabled, recursively);
      }
      child.setEnabled(enabled);
    }
  }

  public static void scheduleScrollPaneUpdate(JBPanel<?> childPanel) {
    if (SwingUtilities.isEventDispatchThread()) {
      updateScrollPane(childPanel);
    } else {
      SwingUtilities.invokeLater(() -> updateScrollPane(childPanel));
    }
  }

  private static void updateScrollPane(JBPanel<?> childPanel) {
    Optional.ofNullable(SwingUtilities.getAncestorOfClass(JBScrollPane.class, childPanel)).ifPresent(UiUtil::updatePanel);
  }

  public static Border createCompoundBorderForConfigField(Color color, int thickness) {
    Border grayBorder = new RoundedLineBorder(color, thickness, 15);
    Border outerPadding = new EmptyBorder(CONFIG_INPUT_TOP_PADDING, 0, 0, 0);
    return new CompoundBorder(outerPadding, grayBorder);
  }

  public static JComponent createFixedSizeWrapper(JComponent component, Dimension size, Color panelBackground) {
    JComponent wrapper = createFixedSizeWrapper(component, (int) size.getWidth(), (int) size.getHeight());
    wrapper.setBackground(panelBackground);
    return wrapper;
  }

  public static boolean checkSystemFont() {
    return checkSystemFontBiggerThan(14);
  }

  public static boolean checkSystemFontBiggerThan(int font) {
    if (StartupUiUtil.getLabelFont().getSize() > font) {
      return true;
    } else {
      return false;
    }
  }

  public static void processTextSettingsWithDisabledProvider(JTextComponent field, String text) {
    ConfigAutocompleteLabeledTextField autocompleteField = (ConfigAutocompleteLabeledTextField)field;
    SuggestionProvider provider = autocompleteField.getSuggestionProvider();
    if (provider != null) {
      provider.deregisterListeners(autocompleteField);
    }
    field.setText(text);
    if (provider != null) {
      autocompleteField.setSuggestionProvider(provider);
    }
  }

  public static JBScrollPane getTopmostScrollPane(Component component) {
    JBScrollPane mainScrollPane = null;
    Component currentComponent = component;
    while (currentComponent != null) {
      JBScrollPane foundScrollPane = (JBScrollPane) SwingUtilities.getAncestorOfClass(JBScrollPane.class, currentComponent);
      if (foundScrollPane != null) {
        mainScrollPane = foundScrollPane;
        currentComponent = foundScrollPane.getParent();
      } else {
        break;
      }
    }
    return mainScrollPane;
  }
}