// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.openapi.util.Disposer;
import com.intellij.util.ConcurrencyUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import java.lang.annotation.Annotation;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DynamicFieldContainer<U extends JComponent & CloneableField<U>> extends JPanel {
  private static final Disposable DISPOSABLE = Disposer.newDisposable();
  private static final ScheduledExecutorService SCHEDULER = ConcurrencyUtil.newSingleScheduledThreadExecutor(DynamicFieldContainer.class.getSimpleName());

  private final Map<Node, FieldWrapper<U>> children;
  private final XmlPreviewFileEditor fileEditor;
  private final Node parentNode;
  private final int minimalAmountOfFields;
  private final Annotation[] annotations;
  private final JLabel error;
  private final JPanel fieldsWrapper;
  private final FieldFactory<U> fieldFactory;

  //TODO: add support of keyboard key navigation
  // (enter or down - next field, up - previous field)
  public DynamicFieldContainer(Node parentNode, XmlPreviewFileEditor fileEditor, Annotation[] annotations, int minimalAmountOfFields, FieldFactory<U> fieldFactory) {
    this.parentNode = parentNode;
    this.fileEditor = fileEditor;
    this.annotations = annotations;
    this.minimalAmountOfFields = minimalAmountOfFields;
    this.fieldFactory = fieldFactory;

    this.children = new TreeMap<>(Comparator.comparingInt(o -> XMLUtil.findNodeIndex(parentNode, o)));
    setLayout(new BorderLayout());

    error = new JLabel(AllIcons.General.NotificationError);
    addValidationForMinimalAmountOfFields(minimalAmountOfFields);

    JPanel errorWrapper = new JPanel(new BorderLayout());
    errorWrapper.add(error, BorderLayout.WEST);

    fieldsWrapper = new JPanel(new VerticalFlowLayout(0, 20));

    add(errorWrapper, BorderLayout.NORTH);
    add(fieldsWrapper, BorderLayout.CENTER);

    fieldsWrapper.addContainerListener(new ContainerAdapter() {
      @Override
      public void componentAdded(ContainerEvent e) {
        if (children.size() == minimalAmountOfFields + 1) {
          children.values().forEach(FieldWrapper::enableMinus);
        }
      }

      @Override
      public void componentRemoved(ContainerEvent e) {
        if (children.size() == minimalAmountOfFields) {
          children.values().forEach(FieldWrapper::disableMinus);
        }
      }
    });
  }

  public DynamicFieldContainer(Node parentNode, XmlPreviewFileEditor fileEditor, Annotation[] annotations, int minimalAmountOfFields) {
    this(parentNode, fileEditor, annotations, minimalAmountOfFields, null);
  }

  private void addValidationForMinimalAmountOfFields(int minimalAmountOfFields) {
    String errorMessage = String.format("Element(s) should occur at least %d times", minimalAmountOfFields);
    new ComponentValidator(DISPOSABLE)
      .withValidator(() -> new ValidationInfo(errorMessage, error))
      .installOn(error)
      .revalidate();
  }

  public void addField(Node node, U field) {
    FieldWrapper<U> fieldWrapper = new FieldWrapper<>(field);

    fieldWrapper.getPlus().addActionListener(event -> onPlusClicked(node, fieldWrapper));
    fieldWrapper.getMinus().addActionListener(event -> onMinusClicked(node, fieldWrapper));

    List<Node> nodes = XMLUtil.getElementNodes(parentNode);
    if (nodes.size() <= minimalAmountOfFields) {
      fieldWrapper.disableMinus();
    }

    children.put(node, fieldWrapper);
    error.setVisible(children.size() < minimalAmountOfFields);

    int insertIndex = nodes.indexOf(node);
    if (fieldsWrapper.getComponentCount() <= insertIndex) {
      fieldsWrapper.add(fieldWrapper);
    }
    else {
      fieldsWrapper.add(fieldWrapper, insertIndex);
    }
  }

  private void onPlusClicked(Node node, FieldWrapper<U> fieldWrapper) {
    Element newNode = fileEditor.getDOMDocument().createElement(node.getNodeName());
    U newField = createNewField(newNode, fieldWrapper);
    initializeNewField(newField, newNode);
    XMLUtil.insertAfter(parentNode, node, newNode);
    addField(newNode, newField);
    updateDynamicFieldPanel();
    ScenarioXmlValidator.getInstance().validate(fileEditor.getDOMDocument());
  }

  private void onMinusClicked(Node node, FieldWrapper<U> fieldWrapper) {
    if (children.size() > minimalAmountOfFields) {
      children.remove(node);
      XMLUtil.removeNodeFromParent(node);
      fieldsWrapper.remove(fieldWrapper);
      updateDynamicFieldPanel();
      ScenarioXmlValidator.getInstance().validate(fileEditor.getDOMDocument());
    }
  }

  private U createNewField(Node newNode, FieldWrapper<U> fieldWrapper) {
    if (fieldFactory != null) {
      return fieldFactory.createField(newNode);
    }
    return fieldWrapper.getField().cloneField();
  }

  private void initializeNewField(U newField, Node newNode) {
    if (newField instanceof CloneableAutocompleteField wrapper) {
      wrapper.getInnerField().setText("");
    }
    if (newField instanceof LabeledTextField f) {
      f.setText("");
      UIFieldUtil.addChangeListener(f, newNode, newNode::setTextContent, fileEditor.getAttributesPanel().getListenersHolder());
      UIFieldUtil.addFieldValidation(f, annotations);
    }
  }

  private void updateDynamicFieldPanel() {
    revalidate();
    SwingUtilities.invokeLater(() -> {
      fieldsWrapper.revalidate();
      SCHEDULER.schedule(() -> {
        JScrollPane scrollPane = (JScrollPane)SwingUtilities.getAncestorOfClass(JScrollPane.class, fieldsWrapper);
        if (scrollPane != null) {
          scrollPane.getVerticalScrollBar().setValue(Integer.MAX_VALUE);
        }
      }, 10, TimeUnit.MILLISECONDS);
    });
  }

  public static class FieldWrapper<T extends JComponent & CloneableField<T>> extends JPanel {
    private static final Dimension BUTTON_SIZE = new Dimension(30, 30);

    private final JButton plus = new JButton(AllIcons.Testlum.Icons.Plus_icon);
    private final JButton minus = new JButton(AllIcons.Testlum.Icons.Minus_icon);
    private final T field;

    private FieldWrapper(T field) {
      this.field = field;
      setLayout(new BorderLayout());
      add(field, BorderLayout.CENTER);

      JPanel buttonWrapper = new JPanel(new GridLayout(1, -1));

      configureButton(plus);
      configureButton(minus);

      buttonWrapper.add(minus);
      buttonWrapper.add(plus);

      add(buttonWrapper, BorderLayout.EAST);
    }

    public T getField() {
      return field;
    }

    public JButton getMinus() {
      return minus;
    }

    public JButton getPlus() {
      return plus;
    }

    public void disableMinus() {
      minus.setEnabled(false);
    }

    public void enableMinus() {
      minus.setEnabled(true);
    }

    private static void configureButton(JButton button) {
      button.setOpaque(false);
      button.setContentAreaFilled(false);
      button.setPreferredSize(BUTTON_SIZE);
      button.setBorderPainted(false);
    }
  }
}
