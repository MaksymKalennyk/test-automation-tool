package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.alias.AliasReferenceFindService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Attribute;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.LocatorStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.RelationalDB;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.integrations.IntegrationsXmlHelper;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.XmlValidatorUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.enums.DateChildType;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.enums.VarTagType;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.AbstractTagRenderer;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.util.VarFieldProcessor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.toolWindow.MiniCalendarPopup;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.ArrayUtil;
import com.intellij.util.containers.ContainerUtil;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.ItemEvent;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.Optional;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.LOCATOR_NODE_NAME;

public class VarRenderer extends AbstractTagRenderer {

  private static final String fromFileAttributeName = TestlumAttributeNamesBundle.message("fromFile.attribute");
  private static final String fromVarAttributeName = TestlumAttributeNamesBundle.message("fromVar.attribute");
  private static final String valueAttributeName = TestlumAttributeNamesBundle.message("value.attribute");
  private static final String LAST_VALID_FORMAT_KEY = "LastValidFormat";

  private final static List<String> DATE_UNITS = Arrays.asList(
    "minutes",
    "seconds",
    "hours",
    "days",
    "months",
    "years"
  );

  protected JPanel inputPanel;
  protected Project project;

  private final Map<String, Consumer<Node>> fieldRenderers = new HashMap<>();

  private JPanel generatePanelRef;
  private Dimension inputPanelFixedSize;
  private VarFieldProcessor varFieldProcessor;
  private boolean inputPanelSizeFixed = false;

  @Override
  public Tag<?> getTag() {
    return TagHolder.getTags().get("var");
  }

  @Override
  public void init(XmlPreviewFileEditor editor) {
    super.init(editor);
    this.inputPanel = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 20));
    this.varFieldProcessor = new VarFieldProcessor(fileEditor);
  }

  @Override
  protected Component createFieldFromAttribute(final JPanel panel, final Attribute<?> attr, final Node node,
                                               final Tag<?> tag) {
    String name = attr.getName();
    String labelName = formatFieldName(name, attr.isRequired());
    if (TestlumAttributeNamesBundle.message("attribute.variable.name").equals(name)) {
      return varFieldProcessor.createVariableNameField(node, labelName, name, getTag());
    } else {
      return super.createFieldFromAttribute(panel, attr, node, tag);
    }
  }

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    this.project = fileEditor.getProject();

    List<Tag<?>> subTags = getTag().getSubTagClasses();
    if (subTags == null || subTags.isEmpty()) return;

    List<String> subTagNames = subTags.stream()
      .sorted(Comparator.comparing(Tag::getXmlTagName))
      .map(Tag::getXmlTagName)
      .toList();

    LabeledComboBox varOptionComboBox = PanelFactory
      .createComboBox(TestlumComponentNamesBundle.message("combobox.label"), subTagNames, xmlTreeNode);
    panel.add(varOptionComboBox);
    panel.add(inputPanel);

    Node selectedNode = XMLUtil.getExistingNode(xmlTreeNode, varOptionComboBox.getSelectedItem().toString());
    renderSubTag(selectedNode, fileEditor);

    UIFieldUtil.addChangeListener(varOptionComboBox, xmlTreeNode, newValue -> {
      XMLUtil.removeAllChildren(xmlTreeNode);
      Node newNode = XMLUtil.getExistingNode(xmlTreeNode, newValue);
      renderSubTag(newNode, fileEditor);
      scheduleUIRefresh(inputPanel);
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }

  protected void renderElement(Node node, XmlPreviewFileEditor fileEditor) {
    List<String> elementTags = ContainerUtil.map(
      TagHolder.getTags().get("fromElement").getSubTagClasses(),
      Tag::getXmlTagName
    );

    LabeledComboBox elementComboBox = PanelFactory.createComboBox(
      TestlumComponentNamesBundle.message("combobox.label"), elementTags, node);
    inputPanel.add(elementComboBox);

    JPanel elementPanel = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 20));
    inputPanel.add(elementPanel);

    String selected = (String)elementComboBox.getSelectedItem();
    Node childNode = XMLUtil.getExistingNode(node, selected);
    updateElementFields(elementPanel, childNode, selected, fileEditor);

    UIFieldUtil.addChangeListener(elementComboBox, node, newValue -> {
      XMLUtil.removeAllChildren(node);
      Node newChild = XMLUtil.getExistingNode(node, newValue);
      updateElementFields(elementPanel, newChild, newValue, fileEditor);
      scheduleUIRefresh(elementPanel);
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }

  protected void renderSubTag(Node newNode, XmlPreviewFileEditor fileEditor) {
    inputPanel.removeAll();
    fieldRenderers.put(TestlumNodeNamesBundle.message("node.generate"), (node) -> renderGenerate(newNode, fileEditor));
    fieldRenderers.put(TestlumNodeNamesBundle.message("node.path"), (node) -> renderPath(newNode, fileEditor));
    fieldRenderers.put(TestlumNodeNamesBundle.message("node.element"), (node) -> renderElement(newNode, fileEditor));
    fieldRenderers.put(TestlumNodeNamesBundle.message("node.dom"), (node) -> renderDom(newNode, fileEditor));
    fieldRenderers.put(TestlumNodeNamesBundle.message("node.date"), (node) -> renderDate(newNode, fileEditor));
    fieldRenderers.getOrDefault(newNode.getNodeName(), (node) -> renderGeneric(newNode, fileEditor)).accept(newNode);
    scheduleUIRefresh(inputPanel);
  }

  private void renderGenerate(Node node, XmlPreviewFileEditor fileEditor) {
    addLabeledTextField(inputPanel, node,
                        TestlumNodeNamesBundle.message("node.length"),
                        TestlumComponentNamesBundle.message("length.label"),
                        fileEditor);

    List<String> generateOptions = ContainerUtil.map(
      TagHolder.getTags().get("fromRandomGenerate").getSubTagClasses(),
      Tag::getXmlTagName
    );

    LabeledComboBox childComboBox = PanelFactory
      .createComboBox(TestlumComponentNamesBundle.message("combobox.label"), generateOptions, node);
    inputPanel.add(childComboBox);

    generatePanelRef = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 20));
    inputPanel.add(generatePanelRef);

    String selected = (String)childComboBox.getSelectedItem();
    renderGenerateChild(selected, node, generatePanelRef, fileEditor);
    fixInputPanelSizeOnce();

    UIFieldUtil.addChangeListener(childComboBox, node, newValue -> {
      XMLUtil.removeAllChildren(node);
      XMLUtil.getExistingNode(node, newValue);
      renderGenerateChild(newValue, node, generatePanelRef, fileEditor);
      scheduleUIRefresh(generatePanelRef);
      scheduleUIRefresh(inputPanel);
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }

  private void renderPath(Node node, XmlPreviewFileEditor fileEditor) {
    addLabeledTextField(inputPanel, node,
                        valueAttributeName,
                        TestlumComponentNamesBundle.message("value.label"),
                        fileEditor);

    List<String> pathOptions = ContainerUtil.map(
      TagHolder.getTags().get("fromPath").getAttributes(),
      Attribute::getName);

    LabeledComboBox childComboBox = new LabeledComboBox(TestlumComponentNamesBundle.message("combobox.label"));
    childComboBox.setModel(new DefaultComboBoxModel<>(ArrayUtil.toStringArray(pathOptions)));
    String fileOrVarPathType = XMLUtil.getNodeAttribute(node, fromFileAttributeName) == null ?
               fromVarAttributeName : fromFileAttributeName;
    String selectedItem = node.getAttributes().getLength() < 2 ? valueAttributeName : fileOrVarPathType;
    childComboBox.setSelectedItem(selectedItem);
    inputPanel.add(childComboBox);

    JPanel pathPanel = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 20));
    inputPanel.add(pathPanel);

    renderPathAttribute(selectedItem, node, pathPanel, fileEditor);

    UIFieldUtil.addChangeListener(childComboBox, node, newValue -> {
      NamedNodeMap attributes = node.getAttributes();
      for (int i = 0; i < attributes.getLength(); i++) {
        if (!attributes.item(i).getNodeName().equals(valueAttributeName)) {
          XMLUtil.removeAttribute(node, attributes.item(i).getNodeName());
        }
      }
      renderPathAttribute(newValue, node, pathPanel, fileEditor);
      scheduleUIRefresh(inputPanel);
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }

  private void renderPathAttribute(String attribute, Node node, JPanel panel, XmlPreviewFileEditor fileEditor) {
    panel.removeAll();
    if (!XMLUtil.hasNodeAttribute(node, attribute)) {
      XMLUtil.setAttribute(node, attribute, "");
    }
    Node attributeNode = XMLUtil.getNodeAttribute(node, attribute);

    if (fromFileAttributeName.equalsIgnoreCase(attributeNode.getNodeName())) {
      addAutoCompleteLabeledTextField(panel, node, fromFileAttributeName,
                                      TestlumComponentNamesBundle.message("file.label"), fileEditor, SuggestionProvider.Keys.PATH_QUERYABLE_FILES);
    }
    else if (fromVarAttributeName.equalsIgnoreCase(attributeNode.getNodeName())) {
      addAutoCompleteLabeledTextField(panel, node, fromVarAttributeName,
                                      TestlumComponentNamesBundle.message("var.label"), fileEditor, SuggestionProvider.Keys.PATH_VAR);
    }
    scheduleUIRefresh(panel);
  }

  private void renderGenerateChild(String childTag, Node parentNode, JPanel panel, XmlPreviewFileEditor fileEditor) {
    panel.removeAll();
    Node childNode = XMLUtil.getExistingNode(parentNode, childTag);
    if (!TestlumNodeNamesBundle.message("node.randomRegexp").equals(childNode.getNodeName())) {
      return;
    }

    addLabeledTextField(panel, childNode,
                        TestlumNodeNamesBundle.message("node.pattern"),
                        TestlumComponentNamesBundle.message("pattern.label"), fileEditor);
    scheduleUIRefresh(panel);
  }

  private void renderGeneric(Node node, XmlPreviewFileEditor fileEditor) {
    addLabeledTextFields(node, node.getNodeName(), fileEditor);
  }

  private void renderDom(Node domNode, XmlPreviewFileEditor fileEditor) {
    addAutoCompleteLabeledTextField(inputPanel, domNode, TestlumNodeNamesBundle.message("node.locator"),
                                    TestlumComponentNamesBundle.message("locator.label"), fileEditor, SuggestionProvider.Keys.LOCATOR);
    addLocatorStrategyComboBox(inputPanel, domNode, TestlumNodeNamesBundle.message("node.locatorStrategy"), fileEditor);
  }

  protected void addLabeledTextFields(Node element, String selectedTag, XmlPreviewFileEditor fileEditor) {
    if (TestlumNodeNamesBundle.message("node.sql").equals(selectedTag)) {
      addSqlFields(element, fileEditor);
    }
    else {
      addSingleValueField(element, fileEditor);
    }
  }

  private void addSqlFields(Node element, XmlPreviewFileEditor fileEditor) {
    LabeledTextField aliasField = addLabeledTextField(inputPanel, element, TestlumNodeNamesBundle.message("node.alias"),
                                                 TestlumComponentNamesBundle.message("alias.label"), fileEditor);
    LabeledComboBox dbTypeComboBox = addDbTypeComboBox(inputPanel, element, fileEditor);
    String databaseType = dbTypeComboBox.getItem().toLowerCase(Locale.ROOT);
    Optional<String> aliasName = IntegrationsXmlHelper.getAliasValueFromIntegration(databaseType, project);
    aliasField.setText(aliasName.orElse("DEFAULT"));
    updateAliasFieldValidation(aliasField, databaseType, fileEditor);

    dbTypeComboBox.addItemListener(e -> {
      if (e.getStateChange() == ItemEvent.SELECTED) {
        String selectedDbType = (String) e.getItem();
        Optional<String> aliasValueFromIntegration = IntegrationsXmlHelper.getAliasValueFromIntegration(selectedDbType.toLowerCase(Locale.ROOT), project);
        aliasField.setText(aliasValueFromIntegration.orElse("DEFAULT"));
        updateAliasFieldValidation(aliasField, selectedDbType, fileEditor);
      }
    });

    addLabeledTextField(inputPanel, element, TestlumNodeNamesBundle.message("node.query"),
                        TestlumComponentNamesBundle.message("query.label"), fileEditor);
  }

  private static void updateAliasFieldValidation(LabeledTextField aliasField, String databaseType, XmlPreviewFileEditor fileEditor) {
    Predicate<String> validationPredicate = text -> {
      AliasReferenceFindService crossReferenceService = AliasReferenceFindService.getInstance(ActiveProjectHolder.getActiveProject());
      String normalizedDbTypeTag = databaseType.toLowerCase(Locale.ROOT);
      return crossReferenceService.getAllIdentifiersForScenarioTag(
        CrossReferenceType.INTEGRATION, normalizedDbTypeTag).contains(text);
    };
    UIFieldUtil.replaceValidationAttachedAsProperty(aliasField, validationPredicate, "Alias is not present as integration", fileEditor);
  }

  private void renderDate(Node node, XmlPreviewFileEditor fileEditor) {
    ensureDefaultFormat(node);
    ensureDefaultTimezone(node);
    LabeledTextField formatField = addLabeledTextField(inputPanel, node, TestlumAttributeNamesBundle.message("attribute.format"), "Format", fileEditor, false);
    addLabeledTextField(inputPanel, node, TestlumAttributeNamesBundle.message("attribute.timezone"), "Timezone", fileEditor, false);
    String initialPattern = XMLUtil.getNodeAttributeValue(node, TestlumAttributeNamesBundle.message("attribute.format"));
    String validPattern;
    if (isValidDatePattern(initialPattern)) {
      validPattern = initialPattern;
    } else {
      validPattern = "yyyy-MM-dd HH:mm:ss";
    }

    formatField.putClientProperty(LAST_VALID_FORMAT_KEY, validPattern);

    LabeledComboBox childComboBox = createDateTypeSelector(node);
    JPanel dateChildPanel = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 20));

    formatField.addFocusListener(new FocusAdapter() {
      @Override
      public void focusLost(FocusEvent focusEvent) {
        handleFormatChange(formatField, node, childComboBox, dateChildPanel, fileEditor);
      }
    });
    inputPanel.add(childComboBox);
    inputPanel.add(dateChildPanel);

    String initialSelection = resolveInitialSelection(childComboBox, node);
    renderDateChild(initialSelection, node, dateChildPanel, fileEditor);

    UIFieldUtil.addChangeListener(childComboBox, node, newValue -> {
      XMLUtil.removeAllChildren(node);
      XMLUtil.getExistingNode(node, newValue);
      renderDateChild(newValue, node, dateChildPanel, fileEditor);
      scheduleUIRefresh(dateChildPanel);
      scheduleUIRefresh(inputPanel);
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }

  private void handleFormatChange(JTextField formatField, Node dateNode,
                                  JComboBox<?> childSelector, JPanel dateChildPanel,
                                  XmlPreviewFileEditor fileEditor) {
    String newPattern = formatField.getText();
    if (!isValidDatePattern(newPattern)) {
      return;
    }

    String oldPattern = (String) formatField.getClientProperty(LAST_VALID_FORMAT_KEY);
    if (oldPattern == null) {
      oldPattern = "yyyy-MM-dd HH:mm:ss";
    }

    if (newPattern.equals(oldPattern)) {
      return;
    }

    formatField.putClientProperty(LAST_VALID_FORMAT_KEY, newPattern);
    boolean isConverted = tryConvertConstantValue(dateNode, oldPattern, newPattern);

    if (isConverted) {
      String currentSelection = (String) childSelector.getSelectedItem();
      renderDateChild(currentSelection, dateNode, dateChildPanel, fileEditor);
      scheduleUIRefresh(dateChildPanel);
    }
  }

  private boolean tryConvertConstantValue(Node dateNode, String oldPattern, String newPattern) {
    Optional<Node> optionalChildNode = XMLUtil.getFirstChildElement(dateNode);

    if (optionalChildNode.isEmpty()) {
      return false;
    }

    Node childNode = optionalChildNode.get();
    if (DateChildType.from(childNode.getNodeName()) != DateChildType.CONSTANT) {
      return false;
    }

    String valueAttributeName = TestlumAttributeNamesBundle.message("value.attribute");
    String currentValue = XMLUtil.getNodeAttributeValue(childNode, valueAttributeName);

    if (StringUtils.isBlank(currentValue)) {
      return false;
    }

    try {
      LocalDateTime localDateTime = parseToLocalDateTime(currentValue, oldPattern);
      String reformattedValue = localDateTime.format(DateTimeFormatter.ofPattern(newPattern));

      if (!reformattedValue.equals(currentValue)) {
        XMLUtil.setAttribute(childNode, valueAttributeName, reformattedValue);
        return true;
      }
    } catch (Exception ignored) { }
    return false;
  }

  private static void ensureDefaultFormat(Node node) {
    String formatAttr = TestlumAttributeNamesBundle.message("attribute.format");
    if (XMLUtil.getNodeAttributeValue(node, formatAttr).isEmpty()) {
      XMLUtil.setAttribute(node, formatAttr, "yyyy-MM-dd HH:mm:ss");
    }
  }

  private static void ensureDefaultTimezone(Node node) {
    String timezoneAttr = TestlumAttributeNamesBundle.message("attribute.timezone");

    if (XMLUtil.getNodeAttributeValue(node, timezoneAttr).isEmpty()) {
      try {
        ZoneId zoneId = ZoneId.systemDefault();
        ZoneOffset offset = zoneId.getRules().getOffset(Instant.now());
        int hours = offset.getTotalSeconds() / 3600;
        String sign = hours >= 0 ? "+" : "";
        String defaultTimezone = "UTC" + sign + hours;

        XMLUtil.setAttribute(node, timezoneAttr, defaultTimezone);
      } catch (Exception e) {
        XMLUtil.setAttribute(node, timezoneAttr, "");
      }
    }
  }

  private static LabeledComboBox createDateTypeSelector(Node node) {
    List<String> dateOptions = ContainerUtil.map(
      TagHolder.getTags().get(TestlumNodeNamesBundle.message("node.fromDate")).getSubTagClasses(),
      Tag::getXmlTagName
    );
    return PanelFactory.createComboBox(TestlumComponentNamesBundle.message("combobox.label"), dateOptions, node);
  }

  private static String resolveInitialSelection(LabeledComboBox comboBox, Node node) {
    String selected = (String) comboBox.getSelectedItem();
    Optional<Node> existingChild = XMLUtil.getFirstChildElement(node);
    if (existingChild.isPresent()) {
      selected = existingChild.get().getNodeName();
      comboBox.setSelectedItem(selected);
    }
    return selected;
  }

  private void renderDateChild(String childTag, Node parentNode, JPanel panel, XmlPreviewFileEditor fileEditor) {
    panel.removeAll();
    if (childTag == null) {
      return;
    }

    Node childNode = XMLUtil.getExistingNode(parentNode, childTag);

    DateChildType type = DateChildType.from(childTag);

    if (type == null) {
      addLabeledTextFields(childNode, childTag, fileEditor);
    } else {
      switch (type) {
        case CONSTANT ->
          renderConstantWithDatePicker(panel, childNode, parentNode, fileEditor);
        case NOW -> { }
        case BEFORE_NOW, AFTER_NOW ->
          renderDateShift(childNode, panel, fileEditor);
      }
    }
    scheduleUIRefresh(panel);
  }

  private static boolean isValidDatePattern(String pattern) {
    if (StringUtils.isBlank(pattern)) {
      return false;
    }
    try {
      DateTimeFormatter.ofPattern(pattern);
      return true;
    } catch (IllegalArgumentException exception) {
      return false;
    }
  }

  private static LocalDateTime parseToLocalDateTime(String text, String pattern) {
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter dateTimeFormatter = new DateTimeFormatterBuilder()
      .appendPattern(pattern)
      .parseDefaulting(ChronoField.YEAR, now.getYear())
      .parseDefaulting(ChronoField.MONTH_OF_YEAR, now.getMonthValue())
      .parseDefaulting(ChronoField.DAY_OF_MONTH, now.getDayOfMonth())
      .parseDefaulting(ChronoField.HOUR_OF_DAY, 0)
      .parseDefaulting(ChronoField.MINUTE_OF_HOUR, 0)
      .parseDefaulting(ChronoField.SECOND_OF_MINUTE, 0)
      .toFormatter();
    return LocalDateTime.parse(text, dateTimeFormatter);
  }

  private void renderConstantWithDatePicker(JPanel panel, Node constantNode, Node parentDateNode, XmlPreviewFileEditor fileEditor) {
    String valueAttr = TestlumAttributeNamesBundle.message("value.attribute");
    String currentValue = XMLUtil.getNodeAttributeValue(constantNode, valueAttr);
    if (StringUtils.isBlank(currentValue)) {
      String formatPattern = XMLUtil.getNodeAttributeValue(parentDateNode, TestlumAttributeNamesBundle.message("attribute.format"));
      if (StringUtils.isBlank(formatPattern)) {
        formatPattern = "yyyy-MM-dd HH:mm:ss";
      }
      try {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern(formatPattern));
        XMLUtil.setAttribute(constantNode, valueAttr, now);
      } catch (Exception ignored) {
      }
    }
    JPanel wrapperPanel = new JPanel(new BorderLayout(5, 0));
    wrapperPanel.setOpaque(false);
    LabeledTextField labeledTextField = addLabeledTextField(
      wrapperPanel,
      constantNode,
      TestlumAttributeNamesBundle.message("value.attribute"),
      TestlumComponentNamesBundle.message("value.label"),
      fileEditor
    );

    UIFieldUtil.addFieldValidation(
      labeledTextField,
      TestlumAttributeNamesBundle.message("value.attribute"),
      TagHolder.getTags().get("fromDateConstant")
    );

    SwingUtilities.invokeLater(() -> {
      ComponentValidator.getInstance(labeledTextField).ifPresent(ComponentValidator::revalidate);
    });
    JButton datePickerButton = new JButton("📅");
    datePickerButton.setToolTipText("Open Calendar");
    datePickerButton.setPreferredSize(new Dimension(40, 25));

    datePickerButton.addActionListener(e ->
                                         handleDatePicker(panel, labeledTextField, constantNode, parentDateNode)
    );

    wrapperPanel.add(datePickerButton, BorderLayout.EAST);
    panel.add(wrapperPanel);
  }

  private void handleDatePicker(JComponent parentComponent, JTextField targetField, Node constantNode, Node parentDateNode) {
    String formatPattern = XMLUtil.getNodeAttributeValue(parentDateNode, TestlumAttributeNamesBundle.message("attribute.format"));
    if (StringUtils.isBlank(formatPattern)) {
      formatPattern = "yyyy-MM-dd HH:mm:ss";
    }

    LocalDate defaultDate = LocalDate.now();
    if (!targetField.getText().isEmpty()) {
      try {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formatPattern);
        LocalDateTime ldt = LocalDateTime.parse(targetField.getText(), formatter);
        defaultDate = ldt.toLocalDate();
      } catch (Exception ignored) {  }
    }

    MiniCalendarPopup calendarPopup = new MiniCalendarPopup(SwingUtilities.getWindowAncestor(parentComponent), defaultDate);
    calendarPopup.setVisible(true);

    if (calendarPopup.isApproved()) {
      applySelectedDate(calendarPopup.getSelectedDate(), formatPattern, targetField, constantNode, parentComponent);
    }
  }

  private void applySelectedDate(LocalDate selectedDate, String pattern, JTextField targetField, Node node, JComponent context) {
    try {
      LocalDateTime ldt = selectedDate.atStartOfDay();
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
      String resultString = ldt.format(formatter);

      targetField.setText(resultString);
      XMLUtil.setAttribute(node, TestlumAttributeNamesBundle.message("value.attribute"), resultString);
    } catch (Exception ex) {
      JOptionPane.showMessageDialog(context,
                                    "Error formatting date with pattern '" + pattern + "': " + ex.getMessage(),
                                    "Formatting Error",
                                    JOptionPane.ERROR_MESSAGE);
    }
  }

  private void renderDateShift(Node node, JPanel panel, XmlPreviewFileEditor fileEditor) {
    addLabeledTextField(panel, node,
                        TestlumAttributeNamesBundle.message("value.attribute"),
                        "Value",
                        fileEditor);

    LabeledComboBox unitComboBox = PanelFactory.createComboBoxForAttributeNode(
      "Unit",
      DATE_UNITS,
      node,
      TestlumAttributeNamesBundle.message("attribute.unit"),
      fileEditor
    );
    panel.add(unitComboBox);
  }

  private void addSingleValueField(Node element, XmlPreviewFileEditor fileEditor) {
    boolean isFile = element.getNodeName().equals(TestlumNodeNamesBundle.message("node.file"));
    String attribute = isFile
                       ? TestlumNodeNamesBundle.message("node.file.name")
                       : TestlumNodeNamesBundle.message("node.value");
    String label = isFile
                   ? TestlumComponentNamesBundle.message("file.name.label")
                   : TestlumComponentNamesBundle.message("value.label");

    addLabeledTextField(inputPanel, element, attribute, label, fileEditor);
  }

  protected void updateElementFields(JPanel panel, Node childNode, String selectedTag, XmlPreviewFileEditor fileEditor) {
    panel.removeAll();

    if (TestlumNodeNamesBundle.message("node.attribute").equals(selectedTag)) {
      addLabeledTextField(panel, childNode, TestlumNodeNamesBundle.message("node.name"),
                          TestlumComponentNamesBundle.message("name.label"), fileEditor);
    }

    addAutoCompleteLabeledTextField(panel, childNode,
                                    TestlumNodeNamesBundle.message("node.locator"),
                                    TestlumComponentNamesBundle.message("locator.label"),
                                    fileEditor,
                                    SuggestionProvider.Keys.LOCATOR);
    addLocatorStrategyComboBox(panel, childNode, TestlumNodeNamesBundle.message("node.locatorStrategy"), fileEditor);
    ScenarioXmlValidator.getInstance().validate(fileEditor.getDOMDocument());
    ensurePanelUpdateOnEdt(panel);
  }

  protected LabeledComboBox addDbTypeComboBox(JPanel panel, Node element, XmlPreviewFileEditor fileEditor) {
    List<String> dbTypes = ContainerUtil.map(RelationalDB.values(), RelationalDB::value);
    LabeledComboBox comboBox = PanelFactory.createComboBoxForAttributeNode(
      TestlumComponentNamesBundle.message("db.type.label"), dbTypes, element,
      TestlumNodeNamesBundle.message("node.dbType"), fileEditor);
    panel.add(comboBox);
    return comboBox;
  }

  protected LabeledTextField addLabeledTextField(JPanel panel, Node element, String attributeName, String labelText, XmlPreviewFileEditor fileEditor) {
    return addLabeledTextField(panel, element, attributeName, labelText, fileEditor, true);
  }

  protected LabeledTextField addLabeledTextField(JPanel panel, Node element, String attributeName, String labelText, XmlPreviewFileEditor fileEditor, boolean required) {
    LabeledTextField textField;
    if (TestlumNodeNamesBundle.message("node.query").equals(attributeName)) {
      Node queryNode = XMLUtil.getExistingNode(element, TestlumNodeNamesBundle.message("node.query"));
      textField = PanelFactory.createAutocompleteLabeledTextField(labelText, queryNode, fileEditor);
      textField.markLabelAsRequired();
      UIFieldUtil.addFieldValidation(textField, queryNode.getNodeName(), TagHolder.getTags().get("fromSQL"));
      panel.add(textField);
    }
    else {
      textField = PanelFactory.createAutocompleteLabeledTextFieldWithAttribute(labelText, element, attributeName, fileEditor, required);
      Tag<?> tag = getVarTagByNodeName(element.getNodeName());
      if (tag != null) {
        UIFieldUtil.addFieldValidation(textField, attributeName, tag);
      }
      panel.add(textField);
    }
    return textField;
  }

  protected void addAutoCompleteLabeledTextField(JPanel panel, Node element, String attributeName, String labelText,
                                                 XmlPreviewFileEditor fileEditor, String providerKey) {
    SuggestionProvider provider = AggregatedSuggestionProvider
      .createProvidersAggregation(fileEditor.getProject(), SuggestionProviderHolder.getProviderKey(providerKey),
                                  AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER)
      .initProviders(fileEditor);
    AutocompleteLabeledTextField textField = new AutocompleteLabeledTextField(labelText, provider);
    textField.setName(labelText);
    textField.setText(XMLUtil.getNodeAttributeValue(element, attributeName));
    textField.markLabelAsRequired();

    UIFieldUtil.addChangeListener(textField, element, newValue -> {
      XMLUtil.setAttribute(element, attributeName, newValue);
    }, fileEditor.getAttributesPanel().getListenersHolder());
    UIFieldUtil.addInjectedValuesValidation(provider, textField);

    Tag<?> tag = getVarTagByNodeName(element.getNodeName());
    if (tag != null) {
      if (TestlumAttributeNamesBundle.message("fromFile.attribute").equals(attributeName)) {
        addPathVarFileValidation(textField, fileEditor);
      } else if (TestlumAttributeNamesBundle.message("fromVar.attribute").equals(attributeName)) {
        addPathVarVariableValidation(textField, fileEditor);
      } else if (TestlumNodeNamesBundle.message("node.locator").equals(attributeName)) {
        UIFieldUtil.addFieldValidation(textField, LOCATOR_NODE_NAME, tag);
      }
    }

    panel.add(textField);
  }

  private void addPathVarFileValidation(final JTextField textField, final XmlPreviewFileEditor fileEditor) {
    Predicate<String> validationTest = XmlValidatorUtil.getPathVarFileValidationTest(fileEditor);
    UIFieldUtil.addAdditionalValidation(textField, validationTest, "Provide valid file", fileEditor);
  }

  private void addPathVarVariableValidation(final JTextField textField,
                                            final XmlPreviewFileEditor fileEditor) {
    Predicate<String> validationTest = XmlValidatorUtil.getPathVarVariableValidationTest(fileEditor);
    UIFieldUtil.addAdditionalValidation(textField, validationTest, "Provide valid variable", fileEditor);
  }

  protected void addLocatorStrategyComboBox(JPanel panel, Node element, String attributeName, XmlPreviewFileEditor fileEditor) {
    List<String> locatorStrategyOptions = Arrays.stream(LocatorStrategy.values())
      .map(LocatorStrategy::value)
      .toList();
    String locatorStrategyLabel = TestlumComponentNamesBundle.message("locator.strategy.label");
    String locatorStrategyNodeName = TestlumNodeNamesBundle.message("node.locatorStrategy");
    LabeledComboBox comboBox = PanelFactory.createComboBoxForAttributeNode(
      locatorStrategyLabel, locatorStrategyOptions, element, attributeName, fileEditor);
    processLocatorStrategyAttribute(locatorStrategyLabel, XMLUtil.getNodeAttribute(element, locatorStrategyNodeName), element,
                                    getVarTagByNodeName(element.getNodeName()), panel, comboBox);
    panel.add(comboBox);
  }

  private static Tag<?> getVarTagByNodeName(String name) {
    VarTagType varType = VarTagType.from(name);
    return varType != null ? TagHolder.getTags().get(varType.getKey()) : null;
  }

  private void fixInputPanelSizeOnce() {
    if (inputPanelSizeFixed || inputPanel == null) {
      return;
    }
    SwingUtilities.invokeLater(() -> {
      Dimension dimension = inputPanel.getPreferredSize();
      if (dimension != null) {
        inputPanelFixedSize = new Dimension(dimension);
        inputPanel.setPreferredSize(inputPanelFixedSize);
        inputPanel.setMaximumSize(inputPanelFixedSize);
        inputPanel.revalidate();
        inputPanel.repaint();
      }
      inputPanelSizeFixed = true;
    });
  }
}
