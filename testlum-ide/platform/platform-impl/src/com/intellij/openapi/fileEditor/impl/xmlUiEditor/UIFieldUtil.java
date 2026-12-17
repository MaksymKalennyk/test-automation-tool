// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel.PanelListenersHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.CustomComponentValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.FieldValidatorHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.ValidationStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.injectedValues.VariableValidationUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.treeNodeSuccessExecution.XmlTreeNodeSuccessStateHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.fields.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variable.VariableSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.TagConstant;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.ui.DocumentAdapter;
import com.intellij.util.Alarm;
import com.intellij.util.ReflectionUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Predicate;


public class UIFieldUtil {
  public static final String DEFAULT = "##default";
  private static final Logger LOGGER = Logger.getInstance(UIFieldUtil.class);
  private static final Alarm pooledAlarm = new Alarm(Alarm.ThreadToUse.POOLED_THREAD, Disposer.newDisposable("UIFieldUtil.Alarm"));
  private static final long PARSING_CALL_TIMEOUT_MS = 100L;
  private static final String VALIDATION_LISTENER_KEY = "CustomValidationListenerKey";

  public static final Map<String, LocatorInfo> strategyMap = Map.of(
    TestlumComponentNamesBundle.message("locator.strategy.label"), new LocatorInfo(TestlumComponentNamesBundle.message("locator.label"), TestlumAttributeNamesBundle.message("locator.attribute")),
    TestlumComponentNamesBundle.message("to.locator.strategy.label"), new LocatorInfo(TestlumComponentNamesBundle.message("to.locator.label"), TestlumAttributeNamesBundle.message("toLocator.attribute")),
    TestlumComponentNamesBundle.message("from.locator.strategy.label"), new LocatorInfo(TestlumComponentNamesBundle.message("from.locator.label"), TestlumAttributeNamesBundle.message("fromLocator.attribute"))
  );

  public static void addFieldValidation(JComponent comp, String fieldName, Tag<?> tag) {
    try {
      Field field = ReflectionUtil.findField(tag.getClazz(), null, fieldName);
      ValidationStrategy strategy = FieldValidatorHolder.getValidationStrategies().get(comp.getClass());
      if (strategy != null) {
        strategy.addValidation(comp, field.getAnnotations());
      }
    }
    catch (Exception e) {
      LOGGER.error(e);
    }
  }

  public static void addAdditionalValidation(final JTextField textField, final Predicate<String> validationTest,
                                             final String errorMessage, final XmlPreviewFileEditor editor) {
    installValidatorOnField(textField, validationTest, errorMessage, editor);
    textField.getDocument().addDocumentListener(createValidationListener(textField));
    ComponentValidator.getInstance(textField).ifPresent(ComponentValidator::revalidate);
  }

  public static void replaceValidationAttachedAsProperty(final JTextField textField, final Predicate<String> newValidationTest,
                                                         final String errorMessage, final XmlPreviewFileEditor editor) {
    ComponentValidator.getInstance(textField).ifPresent(validator -> validator.updateInfo(null));
    installValidatorOnField(textField, newValidationTest, errorMessage, editor);
    javax.swing.event.DocumentListener oldListener = (javax.swing.event.DocumentListener) textField.getClientProperty(VALIDATION_LISTENER_KEY);
    if (oldListener != null) {
      textField.getDocument().removeDocumentListener(oldListener);
    }
    DocumentAdapter newDocumentListener = createValidationListener(textField);
    textField.getDocument().addDocumentListener(newDocumentListener);
    textField.putClientProperty(VALIDATION_LISTENER_KEY, newDocumentListener);
    ComponentValidator.getInstance(textField).ifPresent(ComponentValidator::revalidate);
  }

  private static DocumentAdapter createValidationListener(JTextField textField) {
    return new DocumentAdapter() {
      @Override
      protected void textChanged(DocumentEvent e) {
        ComponentValidator.getInstance(textField).ifPresent(ComponentValidator::revalidate);
      }
    };
  }

  private static void installValidatorOnField(final JTextField textField, final Predicate<String> validationTest,
                                              final String errorMessage, final XmlPreviewFileEditor editor) {
    new CustomComponentValidator(editor)
      .withValidator(() -> {
        boolean isValid = validationTest.test(textField.getText());
        if (!isValid) {
          return new ValidationInfo(errorMessage, textField);
        } else {
          return null;
        }
      })
      .installOn(textField);
  }

  public static void addFieldValidationWithClass(JComponent comp, String fieldName, Class<?> rootClassToBeValidated) {
    try {
      Field field = ReflectionUtil.findField(rootClassToBeValidated, null, fieldName);
      ValidationStrategy strategy = FieldValidatorHolder.getValidationStrategies().get(comp.getClass());
      if (strategy != null) {
        strategy.addValidation(comp, field.getAnnotations());
      }
    }
    catch (Exception e) {
      LOGGER.error(e);
    }
  }

  public static void addFieldValidation(JComponent comp, Annotation[] annotations) {
    try {
      ValidationStrategy strategy = FieldValidatorHolder.getValidationStrategies().get(comp.getClass());
      if (strategy != null && annotations != null) {
        strategy.addValidation(comp, annotations);
      }
    }
    catch (Exception e) {
      LOGGER.error(e);
    }
  }

  public static void addValidationForSubClass(Tag<?> tag, String name, LabeledTextField field) {
    tag.getSubTagClasses().stream()
      .filter(subTag -> subTag.getName().equalsIgnoreCase(name))
      .findFirst()
      .ifPresent(subTag -> {
        addFieldValidation(field, subTag.getFieldAnnotations());
      });
  }

  public static void addValidationForAttribute(Tag<?> tag, String name, LabeledTextField field) {
    tag.getAttributes().stream()
      .filter(attr -> attr.getName().equalsIgnoreCase(name))
      .findFirst()
      .ifPresent(attr -> {
        addFieldValidation(field, attr.getAnnotations().toArray(new Annotation[0]));
      });
  }

  public static void addMouseListenerToFieldsRecursively(Container container, MouseListener listener, PanelListenersHolder listenersHolder) {
    for (Component component : container.getComponents()) {
      component.addMouseListener(listener);
      listenersHolder.addMouseListener(component, listener);
      if (component instanceof Container c) {
        addMouseListenerToFieldsRecursively(c, listener, listenersHolder);
      }
    }
  }

  public static void addChangeListener(JTextField textField, Node node, Consumer<String> consumer) {
    DocumentAdapter listener = new TextFieldNodeChangeDocumentListener(textField, node, consumer);
    textField.getDocument().addDocumentListener(listener);
  }

  public static void addChangeListener(JTextField textField, Node node, Consumer<String> consumer, PanelListenersHolder listenerHolder) {
    DocumentAdapter listener = new TextFieldNodeChangeDocumentListener(textField, node, consumer);
    textField.getDocument().addDocumentListener(listener);
    listenerHolder.addDocumentListener(textField.getDocument(), listener);
  }

  public static void addChangeListener(JTextField textField, String nodeName, Element xmlTreeNode, Consumer<String> consumer,
                                       PanelListenersHolder listenerHolder) {
    DocumentAdapter listener = new TextFieldNamedNodeDocumentListener(textField, nodeName, xmlTreeNode, consumer);
    textField.getDocument().addDocumentListener(listener);
    listenerHolder.addDocumentListener(textField.getDocument(), listener);
  }

  public static void addChangeListener(JCheckBox checkBox, Node node, Consumer<Boolean> consumer, PanelListenersHolder listenerHolder) {
    ChangeListener listener = new CheckBoxNodeChangeListener(checkBox, node, consumer);
    checkBox.addChangeListener(listener);
    listenerHolder.addChangeListener(checkBox, listener);
  }

  public static void addChangeListener(ComboBox<String> comboBox, Node node, Consumer<String> consumer, PanelListenersHolder listenerHolder) {
    ActionListener listener = new ComboBoxNodeChangeActionListener(comboBox, node, consumer);
    comboBox.addActionListener(listener);
    listenerHolder.addActionListener(comboBox, listener);
  }

  public static void addChangeListener(JSpinner spinner, Node node, Consumer<Integer> consumer, PanelListenersHolder listenerHolder) {
    ChangeListener listener = new SpinnerNodeChangeListener(spinner, node, consumer);
    spinner.addChangeListener(listener);
    listenerHolder.addChangeListener(spinner, listener);
  }

  public static void addChangeListener(VirtualFile file, FileEditor editor, DefaultMutableTreeNode uiTreeNode, Node node, Consumer<String> consumer) {
    Document ideaDoc = FileDocumentManager.getInstance().getDocument(file);
    if (ideaDoc != null) {
      DocumentListener
        listener = new FileDocumentNodeChangeListener(file, editor, uiTreeNode, node, consumer, pooledAlarm, PARSING_CALL_TIMEOUT_MS);
      ideaDoc.addDocumentListener(listener);
    }
  }

  public static void setText(VirtualFile file, String text, Project project) {
    Document document = FileDocumentManager.getInstance().getDocument(file);
    if (document != null) {
      WriteCommandAction.runWriteCommandAction(project, () -> {
        document.setText(text);
      });
    }
  }

  public static void changeNodeValue(Node treeNode,
                               Node node,
                               String text,
                               String name,
                               boolean isRequired) {
    if(text.isEmpty() && !isRequired){
      if(node != null) {
        XMLUtil.removeNodeFromParent(node);
      }
    } else {
      Node targetName = (node != null) ? node : XMLUtil.getExistingNode(treeNode, name);
      targetName.setTextContent(text);
    }
  }

  public static String formatFieldName(String labelName, boolean isRequired) {
    labelName = isRequired ? labelName + "*" : labelName;
    return formatTagName(labelName);
  }

  public static String formatTagName(String tagName) {
    String formattedName = String.join(" ", tagName.split(TagConstant.TAG_NAME_SPLIT_REGEX));
    return StringUtil.capitalize(formattedName);
  }

  public static void afterValueChange(JComponent comp, Node node) {
    ComponentValidator.getInstance(comp).ifPresent(v -> v.revalidate());
    ScenarioXmlValidator.getInstance().reset(node.getOwnerDocument(), false);
    ScenarioXmlValidator.getInstance().validate(node.getOwnerDocument());

    if (!(comp instanceof LabeledTextField) || !((LabeledTextField)comp).getLabelText().equals("Comment*")) {
      NodeNumerator.getAllNodeStepNumbers(node).forEach(stepNumber -> {
        XmlTreeNodeSuccessStateHolder.getSuccessfulStepNumbersState().remove(stepNumber);
      });
    }
  }

  public static StringBuilder getPathToComponent(Component componentToFind, Container targetContainer) {
    Component component = componentToFind;
    StringBuilder pathToComponent = new StringBuilder();
    while (component != null && component.getParent() != null) {
      pathToComponent.append(component.getParent().getComponentZOrder(component)).append(",");
      component = component.getParent();
      if (component == targetContainer) {
        pathToComponent.setLength(pathToComponent.length() - 1);
        break;
      }
    }
    return pathToComponent.reverse();
  }

  public static void addInjectedValuesValidation(final SuggestionProvider provider, final LabeledTextField textField) {
    Optional<VariableSuggestionProvider> variableProvider = provider instanceof VariableSuggestionProvider varProvider
                                                            ? Optional.of(varProvider)
                                                            : Optional.empty();
    if (provider instanceof AggregatedSuggestionProvider aggregatedSuggestionProvider) {
      variableProvider = aggregatedSuggestionProvider.getProvider(VariableSuggestionProvider.class);
    }
    variableProvider.ifPresent(varProvider ->
                                 VariableValidationUtil.attachVariableValidation(textField, varProvider));
  }

  public record LocatorInfo(String fieldName, String attributeName) {}
}
