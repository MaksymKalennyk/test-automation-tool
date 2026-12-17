// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceChangeListener;
import com.intellij.openapi.fileEditor.impl.shared.util.ValidatorUtil;
import com.intellij.icons.ExpUiIcons;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Number;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.LocatorAppearanceDependsOn;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.FillWithDefaultValue;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Highlight;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Paste;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.WebAssert;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.WebsocketStomp;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Attribute;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Relation;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.AttributeConfig;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.rendering.MinimalRequiredAmountOfFields;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel.PanelListenersHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.FieldValidatorHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.treeNodeSuccessExecution.StepState;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.treeNodeSuccessExecution.XmlTreeNodeSuccessStateHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.CloneableAutocompleteField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.Comment;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.DropdownSection;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.DynamicFieldContainer;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.Label;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledSpinner;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedPanel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.util.NodeColoringHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.util.TagNodeHelper;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.options.FontSize;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.openapi.ui.ThreeComponentsSplitter;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.util.concurrency.AppExecutorUtil;
import com.intellij.recorder.RecorderController;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ReflectionUtil;
import com.intellij.util.containers.ContainerUtil;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil.changeNodeValue;

/**
 * Provides a default implementation of TagRenderer
 * for those tags which don't require customized renderers
 */
public abstract class AbstractTagRenderer implements TagRenderer {

  protected XmlPreviewFileEditor fileEditor;
  private final RecorderController recorderController = ApplicationManager.getApplication().getService(RecorderController.class);

  private final List<Component> filledFields = new ArrayList<>();

  private final List<Component> emptyFields = new ArrayList<>();

  private static final List<? extends Class<?>> classesToIgnoreForStepCountingMarking = List.of(WebAssert.class, WebsocketStomp.class);

  protected DefaultMutableTreeNode uiTreeNode;

  private final NodeColoringHandler nodeColoringHandler = new NodeColoringHandler();

  @Override
  public void init(XmlPreviewFileEditor editor) {
    this.fileEditor = editor;
    if (fileEditor == null) {
      System.err.println("Renderer not initialized for " + this.getClass().getSimpleName());
    }
  }

  @Override
  public Component createAttributesComponent(DefaultMutableTreeNode uiTreeNode) {
    JPanel p = BasicComponentFactory.transparent();
    p.setLayout(UIConstant.Layout.VERTICAL_LAYOUT);
    Element xmlTreeNode = fileEditor.getXmlNodeByUiNode(uiTreeNode);
    this.uiTreeNode = uiTreeNode;

    createAttributeFields(p, xmlTreeNode);
    createSubTagFields(p, xmlTreeNode);
    addAllOptionalAttributeFieldsToDropDownSection(p);
    subscribeToReferenceChanges(p);

    // todo: Currently, updates to the JPanel 'p' (like adding/removing components or changing their sizes)
    //  do not automatically reflect in the JScrollPane. The JScrollPane does not detect these changes,
    //  resulting in incorrect or delayed viewport updates.
    //  A proper solution would be to implement a listener mechanism or custom layout manager
    //  that ensures the JScrollPane viewport recalculates sizes and revalidates/repaints whenever
    //  JPanel contents are modified. Possible fixes:
    //    1. Add component listeners on JPanel to trigger JScrollPane viewport revalidation.
    //    2. Wrap JPanel in a custom component that fires property change events on layout modifications.
    //    3. Implement a custom Scrollable JPanel subclass that explicitly recalculates preferred size on changes.
    return new JBScrollPane(p);
  }

  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    Tag<?> tag = getTag();
    Class<?> tagClazz = tag.getClazz();
    Map<Class<?>, Relation> subTagRelationMap = tag.getSubTagRelationMap();

    Deque<Component> componentQueue = new ArrayDeque<>();
    if (tag.getSubTagClasses() != null && useDefaultRendererForSubTags(tagClazz)) {
      tag.getSubTagClasses().stream()
        .filter(Tag::isTerminalTag)
        .sorted(Comparator.comparing(Tag::getXmlTagName))
        .forEach(subTag -> {
          if (subTagRelationMap.get(subTag.getClazz()).equals(Relation.UNBOUNDED)) {
            componentQueue.addLast(createDynamicFieldContainerFromTag(subTag, xmlTreeNode));
          }
          else {
            componentQueue.addFirst(createFieldFromTag(subTag, xmlTreeNode));
          }
        });
    }
    componentQueue.forEach(panel::add);
  }

  protected void createAttributeFields(JPanel panel,
                                       Element xmlTreeNode) {
    Tag<?> tag = getTag();
    boolean addLocatorFieldToRequiredPanel = isLocatorRelatedAnnotationPresent(tag);
    if (tag.getAttributes() != null) {
      // todo: Add the label name to TestlumComponentsNamesBundle after the PR with this functionality is merged into the main branch
      filledFields.clear();
      emptyFields.clear();

      createAttributeField(panel, xmlTreeNode, tag, addLocatorFieldToRequiredPanel);
    }
  }

  private static boolean isLocatorRelatedAnnotationPresent(Tag<?> tag) {
    if (tag.getClazz().isAnnotationPresent(LocatorAppearanceDependsOn.class)) {
      return tag.getClazz().getAnnotation(LocatorAppearanceDependsOn.class).enabled();
    }
    return false;
  }

  private void createAttributeField(JPanel panel,
                                    Element xmlTreeNode,
                                    Tag<?> tag,
                                    boolean addLocatorFieldToRequiredPanel) {
    tag.getAttributes().stream()
      .sorted()
      .filter(this::shouldAttributeBeAdded)
      .forEach(attr -> {
        Component field = createFieldFromAttribute(panel, attr, xmlTreeNode, tag);
        if (attr.isRequired() || (addLocatorFieldToRequiredPanel && isLocatorOrStrategyAttribute(attr))) {
          panel.add(field);
        }
        else {
          Node attrNode = XMLUtil.getNodeAttribute(xmlTreeNode, attr.getName());
          boolean isFilled = attrNode != null && !StringUtil.isEmptyOrSpaces(attrNode.getNodeValue());
          if (isFilled) {
            filledFields.add(field);
          }
          else {
            emptyFields.add(field);
          }
        }
      });
  }

  protected boolean shouldAttributeBeAdded(Attribute<?> attr) {
    return true;
  }

  private static boolean isLocatorOrStrategyAttribute(Attribute<?> attr) {
    return attr.getName().equals(TestlumAttributeNamesBundle.message("locator.attribute"));
  }

  protected void addAllOptionalAttributeFieldsToDropDownSection(JPanel panel) {
    if (!filledFields.isEmpty() || !emptyFields.isEmpty()) {
      JPanel optionalPanel = PanelFactory.createRoundedPanel("Optional Attributes");
      JPanel optionalWrapper = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 20));
      addListenerToOptionalPanel(optionalWrapper);

      filledFields.forEach(optionalWrapper::add);
      emptyFields.forEach(optionalWrapper::add);

      // todo: Add the label name to TestlumComponentsNamesBundle after the PR with this functionality is merged into the main branch
      DropdownSection dropdownSection = new DropdownSection("Attributes", optionalWrapper);
      optionalPanel.add(dropdownSection);
      panel.add(optionalPanel);

      filledFields.clear();
      emptyFields.clear();
    }
  }

  protected void addListenerToOptionalPanel(JPanel optionalWrapper) {
    optionalWrapper.addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        optionalWrapper.revalidate();
        optionalWrapper.repaint();
        JScrollPane scrollPane = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, optionalWrapper);
        if (scrollPane != null) {
          scrollPane.revalidate();
          scrollPane.repaint();
        }
      }
    });
  }

  public boolean useDefaultRendererForSubTags(Class<?> tagClazz) {
    return !tagClazz.isAnnotationPresent(AttributeConfig.class)
           || tagClazz.getAnnotation(AttributeConfig.class).useDefaultRendererForSubTags();
  }

  @Override
  public Component createXmlTreeComponent(DefaultMutableTreeNode uiTreeNode,
                                          boolean selected,
                                          boolean isHovered) {
    int componentHeight = UIConstant.XML_NODE_HEIGHT + UIConstant.XML_NODE_HEIGHT_PADDING;
    int treePanelWidth = ((ThreeComponentsSplitter) fileEditor.getComponent()).getInnerComponent().getWidth();
    int nodeWidth = TagNodeHelper.calculateNodeWidth(uiTreeNode, treePanelWidth);

    Element xmlNode = fileEditor.getXmlNodeByUiNode(uiTreeNode);
    Tag<?> tag = (Tag<?>) uiTreeNode.getUserObject();
    Class<?> clazz = tag.getClazz();

    JPanel nodeComponent = createBaseNodeComponent(nodeWidth, componentHeight, selected, xmlNode);
    SpringLayout layout = (SpringLayout) nodeComponent.getLayout();

    JPanel mainRectangle = TagNodeHelper.createMainRectangle(nodeComponent, layout);
    JPanel rightPanel = TagNodeHelper.createRightPanel(componentHeight, nodeComponent, layout, mainRectangle);

    addPinIfNeeded(clazz, nodeComponent);
    addButtonToScenarioNode(clazz, nodeComponent);
    addCustomButtonForStep(clazz, nodeComponent);
    JLabel title = addTitle(tag, nodeComponent, layout, mainRectangle);
    JLabel errorIcon = TagNodeHelper.addErrorIcon(nodeComponent, layout, mainRectangle, rightPanel);

    if (isHovered && TagUtils.isDeletableBaseClassForTag(clazz)) {
      TagNodeHelper.addDeleteButton(nodeComponent, layout);
    }

    if (xmlNode != null) {
      addComment(xmlNode, nodeComponent, layout, mainRectangle, title);
      addStepNumber(uiTreeNode, xmlNode, nodeComponent, mainRectangle);
    }

    TagNodeHelper.updateErrorState(xmlNode, nodeComponent, errorIcon);

    return nodeComponent;
  }

  private void addCustomButtonForStep(Class<?> clazz, JPanel component) {
    if (clazz.getSimpleName().equals("Image")) {
      addShowImageIcon(component);
    }
  }

  protected JPanel addCommentToComponent(Node xmlNode, JComponent component) {
    JPanel panel = BasicComponentFactory.transparent();
    panel.setLayout(new SpringLayout());
    Dimension componentSize = component.getPreferredSize();
    panel.setPreferredSize(componentSize);
    SpringLayout layout = (SpringLayout)panel.getLayout();
    Node node = xmlNode.getAttributes().getNamedItem(TestlumAttributeNamesBundle.message("attribute.comment"));
    if (node != null) {
      Comment comment = new Comment(node.getTextContent(), 1, Math.max(15, componentSize.width / 15));
      panel.add(comment);
      layout.putConstraint(SpringLayout.NORTH, comment, componentSize.height / 2 - comment.getPreferredSize().height, SpringLayout.NORTH, panel);
    }
    return panel;
  }

  public abstract Tag<?> getTag();

  public Icon getIcon() {
    return TagHolder.getTagIcons().getOrDefault(getTag().getClazz().getSimpleName(), AllIcons.Actions.Star);
  }

  private Component createDynamicFieldContainerFromTag(Tag<?> tag, Element parentXmlNode) {
    int minimalRequiredNumberOfFields = getMinimalRequiredNumberOfFields(tag);

    DynamicFieldContainer<CloneableAutocompleteField> dynamicFieldContainer =
      new DynamicFieldContainer<>(parentXmlNode, fileEditor, tag.getFieldAnnotations(), minimalRequiredNumberOfFields,
                                  node -> new CloneableAutocompleteField(PanelFactory.createAutocompleteLabeledTextField(tag, fileEditor, node, "")));

    List<Node> childNodes = XMLUtil.findNodesByName(tag.getXmlTagName(), parentXmlNode, false);
    childNodes.forEach(node -> {
      CloneableAutocompleteField wrapper =
        new CloneableAutocompleteField(PanelFactory.createAutocompleteLabeledTextField(tag, fileEditor, node, node.getTextContent()));
      dynamicFieldContainer.addField(node, wrapper);
    });
    return dynamicFieldContainer;
  }

  protected Component createFieldFromTag(Tag<?> subTag, Node treeNode) {
    String name = subTag.getXmlTagName();
    boolean isRequired = subTag.isRequired();
    String fieldName = UIFieldUtil.formatFieldName(name, isRequired);
    AggregatedSuggestionProvider provider = AggregatedSuggestionProvider
      .createProvidersAggregation(fileEditor.getProject(), SuggestionProviderHolder.getProviderKey(name),
                                  AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER)
      .initProviders(fileEditor);
    LabeledTextField textField = new AutocompleteLabeledTextField(fieldName, provider);
    textField.setName(fieldName);
    Node node = XMLUtil.findNodeByName(name, treeNode, false);
    if (node != null) {
      textField.setText(node.getTextContent());
    }
    UIFieldUtil.addFieldValidation(textField, name, getTag());
    UIFieldUtil.addInjectedValuesValidation(provider, textField);
    UIFieldUtil.addChangeListener(textField, node, text -> changeNodeValue(treeNode, node, text, name, isRequired),
                                  fileEditor.getAttributesPanel().getListenersHolder());
    return textField;
  }

  protected Component createFieldFromAttribute(JPanel panel, Attribute<?> attr, Node node, Tag<?> tag) {
    String name = attr.getName();
    if (isLocatorRelatedAnnotationPresent(tag) && TestlumAttributeNamesBundle.message("locator.attribute").equals(name)) {
      attr.setRequired(!isPasteOrHighlightTag(tag));
    }
    String labelName = formatFieldName(name, attr.isRequired());
    AtomicReference<Node> nodeValue = new AtomicReference<>(XMLUtil.getNodeAttribute(node, name));

    Map<Class<?>, Function<AtomicReference<Node>, Component>> componentCreators = new HashMap<>();
    componentCreators.put(Boolean.class, ref -> createCheckBox(ref, labelName, node, name));
    componentCreators.put(Integer.class, ref -> createSpinner(ref, attr, node));
    componentCreators.put(Long.class, ref -> createSpinner(ref, attr, node));
    componentCreators.put(Enum.class, ref -> createComboBoxForEnum(ref, labelName, attr, node, name, tag, panel));

    boolean isEnum = (Enum.class).equals(((Class<?>)attr.getValueType()).getSuperclass());

    return componentCreators.getOrDefault(isEnum ? ((Class)attr.getValueType()).getSuperclass() : attr.getValueType(),
                                          ref -> createTextField(ref, labelName, node, name, tag, attr)).apply(nodeValue);
  }

  protected String formatFieldName(String labelName, boolean isRequired) {
    labelName = isRequired ? labelName + "*" : labelName;
    return UIFieldUtil.formatTagName(labelName);
  }

  private JCheckBox createCheckBox(AtomicReference<Node> nodeValue,
                                   String fieldName,
                                   Node node,
                                   String name) {
    JCheckBox checkBox = BasicComponentFactory.checkBox(fieldName);
    checkBox.setName(fieldName);
    checkBox.setPreferredSize(new Dimension(UIConstant.FIELD_WIDTH, UIConstant.CHECKBOX_HEIGHT));

    if (nodeValue.get() != null) {
      checkBox.setSelected(Boolean.parseBoolean(nodeValue.get().getNodeValue()));
    } else {
      Object defaultValue = getDefaultValue(fieldName, Boolean.class);
      if(defaultValue instanceof Boolean boolValue) {
        checkBox.setSelected(boolValue);
      }
    }

    UIFieldUtil.addChangeListener(checkBox, node,
                                  isSelected -> handleNodeValueUpdate(node, name, isSelected ? "true" : "false"),
                                  fileEditor.getAttributesPanel().getListenersHolder());
    return checkBox;
  }

  private LabeledSpinner createSpinner(AtomicReference<Node> nodeValue,
                                       Attribute<?> attribute,
                                       Node node) {
    String name = attribute.getName();
    String labelName = formatFieldName(name, attribute.isRequired());
    LabeledSpinner spinner = new LabeledSpinner(labelName);
    spinner.setPreferredSize(new Dimension(UIConstant.FIELD_WIDTH, UIConstant.FIELD_HEIGHT));

    if (nodeValue.get() != null) {
      if (nodeValue.get().getNodeValue() != null && !nodeValue.get().getNodeValue().isEmpty()) {
        spinner.setValue(Integer.parseInt(nodeValue.get().getNodeValue()));
      }
    }
    else {
      Object defaultValue = getDefaultValue(name, String.class);
      if(defaultValue instanceof Integer || defaultValue instanceof Long) {
        spinner.setValue(defaultValue);
      } else {
      attribute.getAnnotations().stream()
        .filter(a -> a instanceof Number)
        .findFirst()
        .ifPresent(a -> {
          applyDefaultValueToAnnotatedAttribute((Number)a, spinner);
        });
      }
    }
    UIFieldUtil.addFieldValidation(spinner, name, getTag());
    UIFieldUtil.addChangeListener(spinner, node, value -> handleNodeValueUpdate(node, name, value.toString()),
                                  fileEditor.getAttributesPanel().getListenersHolder());
    return spinner;
  }

  private Object getDefaultValue(String fieldName, Class<?> type) {
    try {
      String prefix = type.equals(Boolean.class) ? "is" : "get";
      String methodName = prefix + StringUtil.capitalize(fieldName);
      Method method = ReflectionUtil.getMethod(getTag().getClazz(), methodName);
      if (method != null) {
        Object classInstance = ReflectionUtil.newInstance(getTag().getClazz());
        return method.invoke(classInstance);
      }
    } catch (Exception e){
      e.printStackTrace();
    }
    return null;
  }

  private static void applyDefaultValueToAnnotatedAttribute(Number number, LabeledSpinner spinner) {
    int value = number.min() == 0 ? number.defaultValue() : number.min();
    spinner.setValue(value);
  }

  private LabeledComboBox createComboBoxForEnum(AtomicReference<Node> nodeValue,
                                                String fieldName,
                                                Attribute<?> attr,
                                                Node node,
                                                String name,
                                                Tag<?> tag,
                                                JPanel panel) {
    LabeledComboBox comboBox = new LabeledComboBox(fieldName);
    comboBox.setName(fieldName);
    comboBox.setPreferredSize(new Dimension(UIConstant.FIELD_WIDTH, UIConstant.FIELD_HEIGHT));

    try {
      Class<?> enumType = (Class<?>)attr.getValueType();
      Method values = enumType.getDeclaredMethod("values");
      Method getValue = enumType.getDeclaredMethod("value");
      Object[] enumValues = (Object[])values.invoke(enumType);
      for (Object value : enumValues) {
        comboBox.addItem((String)getValue.invoke(value));
      }
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }

    if (nodeValue.get() != null && nodeValue.get().getNodeValue() != null
        && !StringUtil.isEmptyOrSpaces(nodeValue.get().getNodeValue())) {
      comboBox.setSelectedItem(nodeValue.get().getNodeValue());
    }
    else {
      try {
        Class<?> clazz = tag.getClazz();
        Method getter = clazz.getMethod("get" + StringUtil.capitalize(name));
        Object defaultEnumValue = getter.invoke(clazz.getDeclaredConstructor().newInstance());
        if (defaultEnumValue != null) {
          comboBox.setSelectedItem(defaultEnumValue.getClass().getDeclaredMethod("value").invoke(defaultEnumValue));
        }
        else {
          comboBox.setSelectedIndex(0);
        }
      }
      catch (Exception e) {
        comboBox.setSelectedIndex(0);
      }
    }

    handleNodeValueUpdate(node, name, comboBox.getSelectedItem().toString());
    UIFieldUtil.addChangeListener(comboBox, node, selectedItem -> handleNodeValueUpdate(node, name, selectedItem),
                                  fileEditor.getAttributesPanel().getListenersHolder());
    UIFieldUtil.addFieldValidation(comboBox, name, getTag());
    processLocatorStrategyAttribute(fieldName, nodeValue.get(), node, tag, panel, comboBox);
    return comboBox;
  }

  protected void processLocatorStrategyAttribute(String fieldName, Node nodeValue, Node node, Tag<?> tag, JPanel panel, LabeledComboBox comboBox) {
    if(UIFieldUtil.strategyMap.containsKey(fieldName)) {
      UIFieldUtil.LocatorInfo locatorInfo = UIFieldUtil.strategyMap.get(fieldName);
      if (nodeValue != null) {
        processLocatorFieldForStrategy(locatorInfo, tag, nodeValue.getNodeValue(), panel);
      }
      UIFieldUtil.addChangeListener(comboBox, node, selectedItem -> {
        processLocatorFieldForStrategy(locatorInfo, tag, selectedItem, panel);
      }, fileEditor.getAttributesPanel().getListenersHolder());
    }
  }

  protected void processLocatorFieldForStrategy(UIFieldUtil.LocatorInfo locatorInfo, Tag<?> tag, String selectedItem, JPanel panel) {
    Optional<Annotation> locatorAnnotationOpt = findLocatorAnnotation(tag, locatorInfo);

    Optional<Component> componentOpt = Arrays.stream(panel.getComponents())
      .filter(c -> c instanceof AutocompleteLabeledTextField)
      .filter(c -> c.getName() != null && c.getName().startsWith(locatorInfo.fieldName()))
      .findFirst();

    componentOpt.ifPresent(component -> {
      AutocompleteLabeledTextField field = (AutocompleteLabeledTextField)component;
      field.putClientProperty(UIUtils.TAG_RENDERER_COMPONENT, UIUtils.TAG_RENDERER_COMPONENT_LOCATOR_FIELD);
      boolean isDefaultStrategy = selectedItem.equals(TestlumComponentNamesBundle.message("default.locator.strategy"));
      if(isDefaultStrategy){
        locatorAnnotationOpt.ifPresent(annotation ->
                                         FieldValidatorHolder.addFieldValidator(component, annotation));
        field.enableSuggestionProvider(SuggestionProvider.Keys.LOCATOR, true);
      } else {
        FieldValidatorHolder.removeFieldValidator(component, Locator.class);
        field.enableSuggestionProvider(SuggestionProvider.Keys.LOCATOR, false);
      }
      field.setText(field.getText());
    });
  }

  private Optional<Annotation> findLocatorAnnotation(Tag<?> tag, UIFieldUtil.LocatorInfo locatorInfo) {
    if (tag.getAttributes() == null) {
      return Optional.empty();
    }
    return TagUtils.getAttributeAnnotations(tag, locatorInfo.attributeName()).stream()
      .filter(anno -> Locator.class.equals(anno.annotationType()))
      .findFirst();
  }

  private LabeledTextField createTextField(AtomicReference<Node> nodeValue,
                                           String fieldName,
                                           Node node,
                                           String name,
                                           Tag<?> tag,
                                           Attribute<?> attribute) {
    SuggestionProvider provider = AggregatedSuggestionProvider
      .createProvidersAggregation(fileEditor.getProject(), SuggestionProviderHolder.getProviderKey(name),
                                  AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER)
      .initProviders(fileEditor);
    LabeledTextField textField = new AutocompleteLabeledTextField(fieldName, provider);
    textField.setName(fieldName);
    UIFieldUtil.addInjectedValuesValidation(provider, textField);

    if (nodeValue.get() != null) {
      textField.setText(nodeValue.get().getNodeValue());
    } else {
      attribute.getAnnotations().stream()
         .filter(annotation -> annotation instanceof FillWithDefaultValue)
         .findFirst()
         .ifPresentOrElse(val -> textField.setText(((FillWithDefaultValue)val).defaultText()), () -> {
           if (getDefaultValue(fieldName, String.class) instanceof String strValue) {
             textField.setText(strValue);
           }
         });
      if (name.equals(TestlumAttributeNamesBundle.message("attribute.alias"))) {
        textField.setText("DEFAULT");
      }
    }
    UIFieldUtil.addChangeListener(textField, node, text -> handleNodeValueUpdate(node, name, text, tag),
                                  fileEditor.getAttributesPanel().getListenersHolder());
    boolean locator = isLocatorAttribute(attribute);
    boolean pasteOrHighlight = isPasteOrHighlightTag(tag);
    if (locator && pasteOrHighlight) {
      setupOptionalLocatorValidationForPasteHighlight(textField, attribute, node);
    } else {
      UIFieldUtil.addFieldValidation(textField, name, tag);
    }
   return textField;
  }

  private void handleNodeValueUpdate(Node node,
                                     String name,
                                     String value) {
    XMLUtil.setAttribute(node, name, value);
  }

  protected void handleNodeValueUpdate(Node node,
                                       String name,
                                       String value,
                                       Tag<?> tag) {
    Attribute<?> attribute = getAttributeByName(name, tag);
    if(attribute != null) {
      if (value.isEmpty() && !attribute.isRequired()) {
        XMLUtil.removeAttribute(node, name);
      }
      else {
        XMLUtil.setAttribute(node, name, value);
      }
    }
  }

  protected Attribute<?> getAttributeByName(String name, Tag<?> tag) {
    return ContainerUtil.find(tag.getAttributes(), a -> a.getName().equals(name));
  }

  protected int getMinimalRequiredNumberOfFields(Tag<?> tag) {
    Annotation[] annotations = tag.getFieldAnnotations();
    if (annotations != null && annotations.length > 0) {
      Optional<Annotation> minimalRequiredAmountOfFieldsAnnotation = Arrays.stream(annotations)
        .filter(a -> a.annotationType().equals(MinimalRequiredAmountOfFields.class))
        .findFirst();
      if (minimalRequiredAmountOfFieldsAnnotation.isPresent()) {
        return ((MinimalRequiredAmountOfFields)minimalRequiredAmountOfFieldsAnnotation.get()).value();
      }
    }
    return 1;
  }

  protected void scheduleUIRefresh(JComponent panel) {
    SwingUtilities.invokeLater(() -> {
      updatePanel(panel);
    });
  }

  protected void ensurePanelUpdateOnEdt(JPanel panel) {
    if (SwingUtilities.isEventDispatchThread()) {
      updatePanel(panel);
    } else {
      scheduleUIRefresh(panel);
    }
  }

  //todo: This method will be removed when we implement the panel changing logic in the abstract class.
  /**This method forces to recalculate layout of parent components and the panel itself. It fixes the problem with layout calculation
   * for custom layout. Changing preferred size is needed to force layout updates with custom layout like {@link VerticalFlowLayout}
   *
   * + 48 - to fix rendering of var -> generate -> randomRegexp -> pattern field. For some reason it doesn't affect all other places where it is called
   * @param panel panel for which UI update is required
   **/
  private static void updatePanel(JComponent panel) {
    panel.revalidate();
    panel.repaint();

    JScrollPane scrollPane = (JScrollPane)SwingUtilities.getAncestorOfClass(JScrollPane.class, panel);
    if (scrollPane != null) {
      scrollPane.getViewport().revalidate();
      scrollPane.getViewport().repaint();
    }

    panel.setPreferredSize(new Dimension(panel.getWidth(), panel.getHeight() + 48));
    SwingUtilities.invokeLater(() -> {
      panel.setPreferredSize(null);
      panel.revalidate();
    });
  }

  private JPanel getStepNumberComponent(NodeNumerator.NodeNumberMetadata metadata) {
    JPanel stepNumberWrapper = BasicComponentFactory.rightFlowPanel(0, 0);
    List<Integer> stepNumbers = new ArrayList<>();
    stepNumbers.add(metadata.stepNumber());
    stepNumbers.addAll(metadata.alternativeStepNumbers());
    String fullText = Arrays.toString(stepNumbers.toArray());
    String shortText = formatStepNumbers(stepNumbers);
    JLabel stepNumber = BasicComponentFactory.label(shortText);
    stepNumber.setToolTipText(fullText);
    stepNumber.setForeground(UIConstant.Colors.INACTIVE_COLOR);
    stepNumberWrapper.setOpaque(false);
    stepNumberWrapper.add(stepNumber);
    stepNumberWrapper.setPreferredSize(stepNumberWrapper.getPreferredSize());
    return stepNumberWrapper;
  }

  private static String formatStepNumbers(List<Integer> stepNumbers) {
    if (stepNumbers.isEmpty()) {
      return "";
    }
    if (stepNumbers.size() <= 3) {
      return Arrays.toString(stepNumbers.toArray());
    }
    return "[" + stepNumbers.get(0)
           + ", " + stepNumbers.get(1)
           + ", ..., "
           + stepNumbers.get(stepNumbers.size() - 1) + "]";
  }

  private void addPinIcon(JPanel comp) {
    JLabel pinIcon = BasicComponentFactory.label(AllIcons.General.Pin_tab);
    SpringLayout layout = (SpringLayout)comp.getLayout();
    layout.putConstraint(SpringLayout.NORTH, pinIcon, 0, SpringLayout.NORTH, comp);
    layout.putConstraint(SpringLayout.EAST, pinIcon, 0, SpringLayout.EAST, comp);
    comp.add(pinIcon);
  }

  private void addLaunchRecorderIcon(final JPanel scenarioNode) {
    Icon recorderIcon = isRecorderRunningForCurrentScenario()
                ? ExpUiIcons.Run.RecorderStop
                : ExpUiIcons.Run.Recorder;
    UIUtils.addRightSecondNodeButton(scenarioNode, recorderIcon);
  }

  private static void addRunThisScenarioIcon(JPanel comp) {
    UIUtils.addRightNodeButton(comp, AllIcons.Testlum.Tags.RunThisScenario);
  }

  private void addShowImageIcon(JPanel comp) {
    UIUtils.addRightNodeButton(comp, AllIcons.Testlum.Tags.ShowImage);
  }

  protected void addResizedListener(Component component){
    component.addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        SwingUtilities.invokeLater(() -> {
          e.getComponent().revalidate();
          e.getComponent().repaint();
        });
      }
    });
  }

  private static boolean isPasteOrHighlightTag(Tag<?> tag) {
    Class<?> c = tag.getClazz();
    return c.equals(Paste.class) || c.equals(Highlight.class);
  }

  private static boolean isLocatorAttribute(Attribute<?> attribute) {
    return ContainerUtil.exists(attribute.getAnnotations(), Locator.class::isInstance);
  }

  private static Annotation getLocatorAnnotation(Attribute<?> attribute) {
    return ContainerUtil.find(attribute.getAnnotations(), a -> a.annotationType().equals(Locator.class));
  }

  private void setupOptionalLocatorValidationForPasteHighlight(LabeledTextField textField,
                                                               Attribute<?> attribute,
                                                               Node node) {
    Annotation locatorAnno = getLocatorAnnotation(attribute);
    if (locatorAnno != null) {
      UIFieldUtil.addFieldValidation(textField, new Annotation[]{ locatorAnno });
    }
    installLocatorToggle(textField, locatorAnno, node);
  }

  private void installLocatorToggle(LabeledTextField textField,
                                    Annotation locatorAnno,
                                    Node node) {
    AtomicBoolean locatorAttached = new AtomicBoolean(locatorAnno != null);

    Runnable reToggle = () -> {
      String content = textField.getText();
      if (StringUtil.isEmptyOrSpaces(content)) {
        if (locatorAttached.get()) {
          FieldValidatorHolder.removeFieldValidator(textField, Locator.class);
          locatorAttached.set(false);
        }
      } else {
        if (!locatorAttached.get() && locatorAnno != null) {
          FieldValidatorHolder.addFieldValidator(textField, locatorAnno);
          locatorAttached.set(true);
        }
      }
      ComponentValidator.getInstance(textField).ifPresent(v -> v.revalidate());
    };

    reToggle.run();
    DocumentAdapter toggleValidators = new DocumentAdapter() {
      @Override protected void textChanged(@NotNull DocumentEvent e) {
        reToggle.run();
      }
    };
    textField.getDocument().addDocumentListener(toggleValidators);
    fileEditor.getAttributesPanel().getListenersHolder()
      .addDocumentListener(textField.getDocument(), toggleValidators);
  }

  private JPanel createBaseNodeComponent(int nodeWidth, int componentHeight,
                                         boolean selected, Element xmlNode) {
    Color background = nodeColoringHandler.getBackgroundColorBasedOnStepSuccessState(xmlNode, fileEditor.getFile().getPath());
    JPanel panel = new RoundedPanel(
      UIConstant.XML_NODE_RADIUS,
      background,
      selected ? UIConstant.Colors.PRIMARY_COLOR : UIConstant.Colors.BORDER_COLOR,
      selected ? UIConstant.PRIMARY_STROKE_WIDTH : UIConstant.COMMON_STROKE_WIDTH,
      10, 9
    );
    panel.setOpaque(false);
    panel.setLayout(new SpringLayout());
    panel.setPreferredSize(new Dimension(nodeWidth, componentHeight));
    return panel;
  }

  private void addPinIfNeeded(Class<?> clazz, JPanel nodeComponent) {
    if (!TagUtils.isDeletableBaseClassForTag(clazz)) {
      addPinIcon(nodeComponent);
    }
  }

  private void addButtonToScenarioNode(final Class<?> clazz, final JPanel nodeComponent) {
    if (clazz.getSimpleName().equals("Scenario")) {
      addRunThisScenarioIcon(nodeComponent);
      addLaunchRecorderIcon(nodeComponent);
    }
  }

  private JLabel addTitle(Tag<?> tag, JPanel nodeComponent,
                          SpringLayout layout, JPanel mainRectangle) {
    String tagName = tag.getXmlTagName() != null ? tag.getXmlTagName() : tag.getName();
    JLabel title = new Label(StringUtil.capitalize(tagName), FontSize.LARGE, getIcon());
    nodeComponent.add(title);

    layout.putConstraint(SpringLayout.NORTH, title, 0, SpringLayout.NORTH, mainRectangle);
    layout.putConstraint(SpringLayout.SOUTH, title, 0, SpringLayout.SOUTH, mainRectangle);
    layout.putConstraint(SpringLayout.WEST, title, 20, SpringLayout.WEST, mainRectangle);

    return title;
  }

  private void addComment(Element xmlNode, JPanel nodeComponent,
                          SpringLayout layout, JPanel mainRectangle, JLabel title) {
    JPanel comment = addCommentToComponent(xmlNode, nodeComponent);
    if (comment != null) {
      comment.setOpaque(false);
      nodeComponent.add(comment);

      layout.putConstraint(SpringLayout.NORTH, comment, 0, SpringLayout.NORTH, mainRectangle);
      layout.putConstraint(SpringLayout.SOUTH, comment, 0, SpringLayout.SOUTH, mainRectangle);
      layout.putConstraint(SpringLayout.WEST, comment, 20, SpringLayout.EAST, title);
    }
  }

   private void addStepNumber(DefaultMutableTreeNode uiTreeNode,
                             Element xmlNode,
                             JPanel nodeComponent,
                             JPanel mainRectangle) {
    NodeNumerator.NodeNumberMetadata metadata = NodeNumerator.getNodeNumberMetadata(xmlNode);
    Class<?> currentTagModel = ((Tag<?>) uiTreeNode.getUserObject()).getClazz();

    if (metadata != null && metadata.stepNumber() > 0
        && !classesToIgnoreForStepCountingMarking.contains(currentTagModel)) {
      JPanel nodeNumber = getStepNumberComponent(metadata);
      nodeComponent.add(nodeNumber);

      SpringLayout layout = (SpringLayout) nodeComponent.getLayout();
      layout.putConstraint(SpringLayout.SOUTH, nodeNumber, -6, SpringLayout.SOUTH, mainRectangle);
      layout.putConstraint(SpringLayout.EAST, nodeNumber, -12, SpringLayout.EAST, mainRectangle);
    }
  }

  private void subscribeToReferenceChanges(final JPanel panel) {
    fileEditor.getProject().getMessageBus().connect(ActiveProjectHolder.getActiveProject())
      .subscribe(CrossReferenceChangeListener.TOPIC, typeId -> {
        if ("locator".equals(typeId)) {
          SwingUtilities.invokeLater(() -> revalidateLocatorFields(panel));
          Document domDocument = fileEditor.getDOMDocument();
          ReadAction.nonBlocking(() -> {
              ScenarioXmlValidator.getInstance().validate(domDocument);
              return null;
            })
            .expireWith(ActiveProjectHolder.getActiveProject())
            .coalesceBy(domDocument)
            .submit(AppExecutorUtil.getAppExecutorService());
        }
      });
  }

  private void revalidateLocatorFields(final JPanel panel) {
    UIUtils.findComponentsWithProperty(panel, UIUtils.TAG_RENDERER_COMPONENT, UIUtils.TAG_RENDERER_COMPONENT_LOCATOR_FIELD)
      .forEach(field -> {
        ValidatorUtil.revalidateComponent(field);
        field.revalidate();
        field.repaint();
      });
  }

  private boolean isRecorderRunningForCurrentScenario() {
    if (!recorderController.isRunning()) {
      return false;
    }
    Path currentScenarioPath = Path.of(fileEditor.getFile().getPath());
    return recorderController.getLaunchedScenarioPath()
      .map(currentScenarioPath::equals)
      .orElse(false);
  }
}
