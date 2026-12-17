// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.renderer;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.LocatorsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.search.LocatorSearchService;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.renderer.builder.EntityPanelBuilder;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.restorer.PanelStateRestorer;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.entity.LocatorsFileType;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.LocatorsEntityPanel;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator.LocatorsUiButtonsCreator;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator.LocatorsUiPanelsCreator;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.*;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.popups.info.InfoPopupUtil;
import com.intellij.openapi.fileEditor.impl.shared.psi.PsiXmlUtil;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceRenamingService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTracker;
import com.intellij.openapi.fileEditor.impl.shared.references.locator.LocatorReferenceFindService;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigurationsListPanel;
import com.intellij.openapi.fileEditor.impl.shared.util.*;
import com.intellij.openapi.fileEditor.impl.shared.util.ActionLinkUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.locator.LocatorIdsHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.SearchTextField;
import com.intellij.ui.components.*;
import com.intellij.util.ui.Centerizer;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.*;
import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.creator.LocatorsUiPanelsCreator.createLocatorsMainPanel;
import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.*;
import static com.intellij.openapi.fileEditor.impl.shared.popups.info.InfoPopupUtil.CONFIG_FIELD_CHANGED_KEY;
import static com.intellij.openapi.fileEditor.impl.shared.util.UiUtil.createFixedSizeWrapper;

public class LocatorEntityPanelRenderer {

  private final LocatorSearchService locatorSearchService;
  private final LocatorsPreviewFileEditor fileEditor;
  private final LocatorsEntityPanel locatorsMainPanel;
  private ConfigurationsListPanel locatorsContainerPanel;
  private JBScrollPane scrollPane;
  protected final Disposable DISPOSABLE = Disposer.newDisposable();
  private final TextFieldValidator VALIDATOR = new TextFieldValidator(DISPOSABLE);
  private final String XML_NAMESPACE;
  private final LocatorsFileType locatorsFileType;

  private final ChangeLocatorDialogRenderer changeLocatorDialogRenderer;

  public LocatorEntityPanelRenderer(LocatorsEntityPanel locatorsMainPanel,
                                    LocatorsPreviewFileEditor fileEditor,
                                    LocatorsFileType locatorsFileType,
                                    LocatorSearchService locatorSearchService) {
    this.locatorsMainPanel = locatorsMainPanel;
    this.fileEditor = fileEditor;
    this.locatorSearchService = locatorSearchService;
    this.changeLocatorDialogRenderer = new ChangeLocatorDialogRenderer(this);
    this.XML_NAMESPACE = fileEditor.getDomDocument().getDocumentElement().getNamespaceURI();
    this.locatorsFileType = locatorsFileType;
    initUi();
  }

  public void initUi() {
    JBPanel<?> mainPanelWrapper = UiPanelUtil.createContentWrapper(15, Centerizer.TYPE.VERTICAL);
    locatorsContainerPanel = LocatorsUiPanelsCreator.initLocatorsContainerPanel();
    JBPanel<?> contentWrapper = UiPanelUtil.createContentWrapper();
    contentWrapper.add(locatorsContainerPanel, BorderLayout.NORTH);
    scrollPane = UiPanelUtil.createOpaqueScrollPane(contentWrapper);
    mainPanelWrapper.add(scrollPane, BorderLayout.CENTER);
    buildPanelForEachLocatorNode();
    scheduleRemoveButtonVisibilityUpdate();
    locatorsMainPanel.add(mainPanelWrapper, BorderLayout.CENTER);
    JBPanel<?> topAreaPanel = createNorthPanelOfMainPanel();
    mainPanelWrapper.add(topAreaPanel, BorderLayout.NORTH);
  }

  private void scheduleRemoveButtonVisibilityUpdate() {
    if (SwingUtilities.isEventDispatchThread()) {
      LocatorsUiButtonsUtils.updateRemoveButtonVisibility(locatorsContainerPanel);
    } else {
      SwingUtilities.invokeLater(() -> LocatorsUiButtonsUtils.updateRemoveButtonVisibility(locatorsContainerPanel));
    }
  }

  private void buildPanelForEachLocatorNode() {
    Node locatorsNode = XMLUtil.getExistingNode(fileEditor.getDomDocument().getDocumentElement(), "locators");
    XMLUtil.getChildElements(locatorsNode).forEach(locatorNode -> createLocatorPanel(locatorsContainerPanel, locatorNode));
    PanelStateRestorer.expandConfigPanels(locatorsContainerPanel, fileEditor.getRestoredPanelStateHolder());
    revalidateAllLocatorFields();
  }

  public JBPanel<?> createNorthPanelOfMainPanel() {
    JBPanel<?> topAreaPanel = UiPanelUtil.createYAxisOpaquePanel();
    SearchTextField searchField = locatorSearchService.initSearchField(locatorsContainerPanel);
    topAreaPanel.add(searchField);
    topAreaPanel.add(Box.createVerticalStrut(5));
    JBPanel<?> controlsPanel = UiPanelUtil.createRowPanel(15);
    ActionLink addLocatorLink = createAddLocatorLink();
    controlsPanel.add(addLocatorLink);
    controlsPanel.add(Box.createHorizontalGlue());
    topAreaPanel.add(controlsPanel);
    return topAreaPanel;
  }

  private ActionLink createAddLocatorLink() {
    Action addLocatorAction = new AbstractAction("Add locator") {
      @Override
      public void actionPerformed(ActionEvent e) {
        Element locatorNode = LocatorsXmlUtil.createLocatorNode(fileEditor.getDomDocument());
        createLocatorPanel(locatorsContainerPanel, locatorNode);
        SwingUtilities.invokeLater(() -> {
          LocatorsUiButtonsUtils.updateRemoveButtonVisibility(locatorsContainerPanel);
          UiUtil.updatePanel(locatorsMainPanel);
        });
      }
    };
    return ActionLinkUtil.createPlusButtonActionLink(addLocatorAction);
  }

  private void createLocatorPanel(ConfigurationsListPanel locatorsContainerPanel, Node locatorNode) {
    ConfigRoundedPanel locatorPanel = LocatorsUiPanelsCreator.createConfiguredLocatorPanel(locatorNode);
    locatorPanel.putClientProperty("locatorNode", locatorNode);  // Store for later lookup
    LocatorsUiUtils.setMouseReorderListener(locatorsContainerPanel, locatorPanel, LocatorsXmlUtil.getSwapNodesConsumer(locatorNode));
    JBPanel<?> headerPanel = UiPanelUtil.createContentWrapper(10, Centerizer.TYPE.HORIZONTAL);
    headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    JBPanel<?> locatorsMainPanel = createLocatorCompositePanel(locatorsContainerPanel, locatorNode, locatorPanel, headerPanel);
    locatorPanel.add(headerPanel);
    createLocatorTypesPanel(locatorNode, locatorsMainPanel);
    locatorPanel.add(locatorsMainPanel);
    locatorsContainerPanel.add(locatorPanel);
  }

  private JBPanel<?> createLocatorCompositePanel(JBPanel<?> container,
                                                 Node locatorNode,
                                                 ConfigRoundedPanel locatorPanel,
                                                 JBPanel<?> headerPanel) {
    JTextComponent locatorIdField = addLocatorField(headerPanel, locatorNode);
    locatorPanel.putClientProperty("locatorIdField", locatorIdField);
    JBPanel<?> locatorsMainPanel = createLocatorsMainPanel();
    ActionLink currentToggleLink = LocatorsUiButtonsUtils.createToggleLocatorPanelLink(locatorsMainPanel, fileEditor.getRestoredPanelStateHolder());
    JBLabel currentRemoveLink = createRemoveLocatorPanelLink(container, locatorNode, locatorPanel);

    JLabel showLocatorsIcon = EntityPanelBuilder.createShowLocatorsIcon(
      () -> createAllLocatorUsagesPanel(locatorNode, locatorIdField),
      () -> processLocatorNameChanging(locatorIdField, locatorNode, true));

    JBPanel<?> locatorControlsPanel = EntityPanelBuilder
      .composeLocatorControlsPanel(showLocatorsIcon, currentToggleLink, currentRemoveLink);
    headerPanel.add(locatorControlsPanel, BorderLayout.EAST);
    return locatorsMainPanel;
  }

  private JBLabel createRemoveLocatorPanelLink(JBPanel<?> container, Node locatorNode, ConfigRoundedPanel locatorPanel) {
    JBLabel currentRemoveLink = LocatorsUiButtonsUtils.createRemoveButton(REMOVE_LOCATOR_DIALOG_LABEL);
    currentRemoveLink.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        boolean isComponentLocatorFile = locatorsFileType == LocatorsFileType.COMPONENT;
        changeLocatorDialogRenderer
          .showRemoveLocatorDialog(container, locatorPanel, locatorNode, isComponentLocatorFile);
      }
    });
    return currentRemoveLink;
  }

  private void processLocatorNameChanging(final JTextComponent locatorIdField, final Node locatorNode, final boolean savePreviousLocator) {
    Node locatorIdAttribute = XMLUtil.getNodeAttribute(locatorNode, LOCATOR_ID_ATTRIBUTE);
    if (locatorIdAttribute == null) {
      return;
    }
    String oldLocatorName = (String) locatorIdField.getClientProperty(COMMITTED_LOCATOR_ID_CLIENT_KEY);
    String newLocatorName = locatorIdField.getText();
    VirtualFile file = fileEditor.getFile();
    LinkTracker tracker = LinkTracker.getInstance(fileEditor.getProject());
    String prefix = LocatorsFileUtil.getLocatorPrefix(file);
    if (newLocatorName.isEmpty() && savePreviousLocator) {
      saveEmptyLocatorLink(locatorIdField, locatorNode, prefix, locatorIdAttribute);
      return;
    }
    String oldLocatorIdWithPrefix = (!oldLocatorName.isEmpty() && savePreviousLocator)
           ? prefix + "." + oldLocatorName : tracker.findLinkFor(file, locatorNode);
    if (oldLocatorIdWithPrefix == null || oldLocatorIdWithPrefix.isEmpty() || newLocatorName.equals(oldLocatorName)) {
      if (!newLocatorName.equals(oldLocatorName)) {
        locatorIdAttribute.setTextContent(newLocatorName);
      }
      tracker.removeLinkForNode(file, locatorNode);
      return;
    }
    if (VALIDATOR.isFieldValid(locatorIdField) && validateLocatorId(newLocatorName, locatorIdAttribute)) {
      updateLocatorsHolderData(fileEditor.getFile(), oldLocatorName, newLocatorName);
      renameLocatorAndUsages(locatorNode, newLocatorName, oldLocatorIdWithPrefix);
      ValidatorUtil.resetInfoBorder(locatorIdField);
    }
  }

  public void revalidateAllLocatorFields() {
    SwingUtilities.invokeLater(() -> {
      LocatorsUiUtils.findLocatorFieldsOfPanel(locatorsContainerPanel)
        .forEach(field -> {
          ValidatorUtil.revalidateComponent(field);
      });
    });
  }

  /**
   * Performs the actual locator rename. The whole process of validation look like this:
   * 1. Flushes the unsaved data of {@link org.w3c.dom.Document} to the file.
   * 2. Set PSI update flag to true to make {@link LocatorsPreviewFileEditor.ReparseContentDocumentListener}
   * update UI.
   * 3. Tries to fetch "locatorId" attribute from the config {@link Node}.
   * 4. Renames all the usages that where found with this declaration.
   * 5. If the attribute is not found (so there is not declaration),
   * it means that the alias value is empty or has been cleared. In this case,
   * it tryies to resolve the previously saved alias for this node using {@link LinkTracker}.
   * 6. If the saved value is present, it finds all the usages (PSI-elements)
   * and renames them.
   *
   */
  private void renameLocatorAndUsages(final Node locatorNode, final String newLocatorName, final String oldCompoundLocatorId) {
    fileEditor.flushDocumentSilently();
    fileEditor.getScheduler().setPsiUpdate(true);
    LinkTracker tracker = LinkTracker.getInstance(fileEditor.getProject());
    CrossReferenceRenamingService service = CrossReferenceRenamingService.getInstance(fileEditor.getProject());
    boolean renamed = service.rename(CrossReferenceType.LOCATOR, locatorNode, fileEditor.getFile(), oldCompoundLocatorId, newLocatorName, false);
    if (!renamed) {
      service.renameIdentifierInScenarios(CrossReferenceType.LOCATOR, oldCompoundLocatorId, newLocatorName);
    }
    PsiXmlUtil.changeAttributeValue(locatorNode, newLocatorName, TestlumAttributeNamesBundle.message("locatorId.attribute"), fileEditor.getFile());
    tracker.removeLinkForNode(fileEditor.getFile(), locatorNode);
    fileEditor.getScheduler().setPsiUpdate(false);
  }



  private void saveEmptyLocatorLink(final JTextComponent locatorIdField, final Node locatorNode,
                                    final String prefix, final Node locatorIdAttribute) {
    LinkTracker tracker = LinkTracker.getInstance(fileEditor.getProject());
    String oldLocatorName = locatorIdAttribute.getTextContent();
    if (!oldLocatorName.isEmpty()) {
      tracker.createLink(fileEditor.getFile(), locatorNode, prefix + "." + oldLocatorName);
    }
    locatorIdAttribute.setTextContent("");
  }

  private boolean validateLocatorId(final String text, final Node locatorIdAttribute) {
    if (StringUtil.isEmptyOrSpaces(text)) {
      return false;
    }
    if (!ValidationRule.LOCATOR.getValidationFunction().apply(text)) {
      return false;
    }
    if (text.equals(locatorIdAttribute.getTextContent())) {
      return true;
    }
    return !LocatorsXmlUtil.locatorIdExistsInDocument(text, locatorIdAttribute, fileEditor.getDomDocument());
  }

  /**
   * This method get suggestion from {@link LocatorIdsHolder}, removes old locator, and adds new if its not present in collection
   * After that we clear and update suggestion for locators
   *
   */
  private void updateLocatorsHolderData(VirtualFile file, String oldLocatorName, String newLocatorName) {
    String pagePrefix = LocatorsFileUtil.getLocatorPrefix(file);
    String fullOldLocator = pagePrefix + "." + oldLocatorName;
    String fullNewLocator = pagePrefix + "." + newLocatorName;
    LocatorIdsHolder locatorsHolder = LocatorIdsHolder.getInstance();
    List<String> locators = new ArrayList<>(locatorsHolder.getLocatorSuggestions());
    locators.remove(fullOldLocator);
    if (!locators.contains(fullNewLocator)) {
      locators.add(fullNewLocator);
    }
    locatorsHolder.updateLocatorSuggestions(locators);
  }

  private JPanel createAllLocatorUsagesPanel(Node locatorNode, JTextComponent locatorIdField) {
    LocatorReferenceFindService service = LocatorReferenceFindService.getInstance(ActiveProjectHolder.getActiveProject());
    String selectedLocatorId = LocatorsXmlUtil.getLocatorIdFromNodeOrLinkTracker((Element)locatorNode, fileEditor.getFile());
    List<CrossReferenceService.UsageInfo> usages = service
      .findUsages(CrossReferenceType.LOCATOR, locatorNode, getFile(), selectedLocatorId, "scenarios");
    Set<String> scenarioList = usages.stream()
      .map(CrossReferenceService.UsageInfo::displayPath)
      .collect(Collectors.toSet());
    String displayingLocatorId = getDisplayingLocatorId(locatorIdField, selectedLocatorId);
    return EntityPanelBuilder.createAllLocatorUsagesPanel(displayingLocatorId, scenarioList);
  }

  private String getDisplayingLocatorId(final JTextComponent locatorIdField, final String selectedLocatorId) {
    return locatorIdField != null
           ? LocatorsFileUtil.getFullyQualifiedLocatorId(locatorIdField.getText(), fileEditor.getFile())
           : selectedLocatorId;
  }

  private String getMessageForChangeBalloon(Node locatorNode) {
    LocatorReferenceFindService service = LocatorReferenceFindService.getInstance(ActiveProjectHolder.getActiveProject());
    String selectedLocatorId = LocatorsXmlUtil.getLocatorIdFromNodeOrLinkTracker((Element)locatorNode, fileEditor.getFile());
    int usedScenariosSize = service.countUsages(CrossReferenceType.LOCATOR, locatorNode, fileEditor.getFile(), selectedLocatorId);
    if  (usedScenariosSize == 0) {
      return "No usage found for selected locator";
    } else {
      return String.format("This locator is used on %s scenarios",  usedScenariosSize);
    }
  }

  private void createLocatorTypesPanel(Node locatorNode, JBPanel<?> locatorsMainPanel) {
    Map<JBPanel<?>, JLabel> blockDynamicRowsMap = new LinkedHashMap<>();
    List<Node> nodes = XMLUtil.getElementNodes(locatorNode);
    if (nodes.isEmpty()) {
      Element defaultTypeNode = fileEditor.getDomDocument().createElementNS(XML_NAMESPACE, LOCATOR_XPATH_TYPE);
      locatorNode.appendChild(defaultTypeNode);
      nodes.add(defaultTypeNode);
    }
    nodes.forEach(createDetailsRowForNode(locatorsMainPanel, blockDynamicRowsMap));
  }

  private Consumer<Node> createDetailsRowForNode(JBPanel<?> locatorsMainPanel, Map<JBPanel<?>, JLabel> blockDynamicRowsMap) {
    return node -> {
      int insertionIndex = locatorsMainPanel.getComponentCount();
      LocatorsUiButtonsCreator.ClickContextHolder clickContextHolder = new LocatorsUiButtonsCreator.ClickContextHolder(
        1, locatorsMainPanel, node, blockDynamicRowsMap
      );
      createDetailRow(clickContextHolder, insertionIndex);
    };
  }

  private JTextComponent addLocatorField(JBPanel<?> headerPanel, Node node) {
    Node locatorIdAttribute = XMLUtil.getNodeAttribute(node, LOCATOR_ID_ATTRIBUTE);
    if (locatorIdAttribute != null) {
      JTextComponent field = new ConfigFieldBuilder()
        .createField(TestlumConfigurationUiLabelsBundle.message("locators.locators.id"), locatorIdAttribute.getTextContent())
        .build();
      EntityPanelBuilder.attachCustomValidationForLocatorId(field, locatorsContainerPanel, VALIDATOR);
      headerPanel.add(createFixedSizeWrapper(field, 50, CONFIG_SUBPANEL_COLOR), BorderLayout.CENTER);
      addLocatorFieldChangeListeners(node, field);
      return field;
    }
    return null;
  }

  private void addLocatorFieldChangeListeners(Node node, JTextComponent field) {
    Node locatorIdAttribute = XMLUtil.getNodeAttribute(node, LOCATOR_ID_ATTRIBUTE);
    Predicate<String> validationPredicate = text -> VALIDATOR.isFieldValid(field);
    InfoPopupUtil.setOnFieldChangeInfoPopupListener(field, () -> getMessageForChangeBalloon(node), validationPredicate);
    field.putClientProperty(COMMITTED_LOCATOR_ID_CLIENT_KEY, locatorIdAttribute.getTextContent());
    addRevalidateLocatorFieldsListener(field);
    addRenameLocatorListener(node, field);
  }

  private void addRevalidateLocatorFieldsListener(final JTextComponent field) {
    field.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(@NotNull DocumentEvent e) {
        revalidateAllLocatorFields();
      }
    });
  }

  private void addRenameLocatorListener(final Node node, final JTextComponent field) {
    field.addFocusListener(new FocusAdapter() {
      @Override
      public void focusLost(FocusEvent e) {
        processLocatorNameChanging(field, node, true);
        field.putClientProperty(COMMITTED_LOCATOR_ID_CLIENT_KEY, field.getText());
        field.putClientProperty(CONFIG_FIELD_CHANGED_KEY, null);
      }
    });
  }

  /**
   * Process all pending locator field changes. Called by editor before writing DOM.
   * DOM is flushed by XmlPreviewStartBuildListener during execution commands and set by ListenerRegistry.setup
   */
  public void processLocatorFieldsPendingChanges() {
    for (Component component : locatorsContainerPanel.getComponents()) {
      if (component instanceof ConfigRoundedPanel locatorPanel) {
        JTextComponent field = (JTextComponent) locatorPanel.getClientProperty("locatorIdField");
        Node locatorNode = (Node) locatorPanel.getClientProperty("locatorNode");
        if (field != null && locatorNode != null && VALIDATOR.isFieldValid(field)) {
          processLocatorNameChanging(field, locatorNode, true);
          field.putClientProperty(CONFIG_FIELD_CHANGED_KEY, null);
        }
      }
    }
  }

  private void createDetailRow(LocatorsUiButtonsCreator.ClickContextHolder clickContextHolder, int index) {
    JPanel parentPanel = clickContextHolder.getParentPanel();
    Node locatorTypeNode = clickContextHolder.getLocatorTypeNode();
    index = EntityPanelBuilder.addStrutForNewRow(parentPanel, index);
    JBPanel<?> fieldWrapper = EntityPanelBuilder.createExtendableLocatorTypeField(locatorTypeNode, VALIDATOR, fileEditor);
    JLabel minusButton = LocatorsUiButtonsUtils.createMinusButton();
    JLabel plusButton = LocatorsUiButtonsUtils.createPlusButton("Add new locator");
    JBPanel<?> buttonsPanel = EntityPanelBuilder.buildLocatorDetailsPanelWithButtons(minusButton, plusButton);
    JBPanel<?> fieldRow = createLocatorDetailsRowPanel(clickContextHolder, fieldWrapper, buttonsPanel,
                                                       row -> EntityPanelBuilder.createLocatorTypeDropdown(locatorTypeNode, row));
    clickContextHolder.getDynamicRowsMap().put(fieldRow, minusButton);
    clickContextHolder.setFieldRow(fieldRow);
    attachLocatorDetailsButtonsListeners(plusButton, minusButton, clickContextHolder);
    parentPanel.add(fieldRow, index);
    UiUtil.updatePanel(parentPanel);
    LocatorsUiButtonsUtils.updateMinusButtonVisibility(clickContextHolder.getDynamicRowsMap());
  }

  public JBPanel<?> createLocatorDetailsRowPanel(LocatorsUiButtonsCreator.ClickContextHolder clickContextHolder,
                                                 JBPanel<?> fieldWrapper,
                                                 JBPanel<?> buttonsPanel,
                                                 Function<JBPanel<?>, JComboBox<String>> createTypeDropdownFunction) {
    JBPanel<?> fieldRow = UiPanelUtil.createRowPanel();
    JComboBox<String> typeDropdown = createTypeDropdownFunction.apply(fieldRow);
    fieldRow.add(Box.createHorizontalStrut(5));
    fieldRow.add(fieldWrapper);
    fieldRow.add(Box.createHorizontalStrut(10));
    fieldRow.add(buttonsPanel);
    EntityPanelBuilder.attachTypeDropdownListener(typeDropdown, clickContextHolder, this::createDetailRow, fileEditor);
    return fieldRow;
  }

  private void attachLocatorDetailsButtonsListeners(JLabel plusButton, JLabel minusButton,
                                                    LocatorsUiButtonsCreator.ClickContextHolder clickContextHolder) {
    attachPlusButtonListener(plusButton, clickContextHolder);
    LocatorsUiButtonsUtils.attachMinusButtonListener(minusButton, clickContextHolder);
  }

  private void attachPlusButtonListener(JLabel plusButton,
                                        LocatorsUiButtonsCreator.ClickContextHolder contextHolder) {
    plusButton.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        JPanel parentPanel = contextHolder.getParentPanel();
        int currentIndex = LocatorsUiButtonsCreator.getCurrentFieldIndex(parentPanel, contextHolder);
        if (currentIndex != -1) {
          Element defaultTypeNode = LocatorsXmlUtil.createDefaultLocatorTypeNode(
            contextHolder.getLocatorTypeNode().getParentNode(), fileEditor.getDomDocument());
          LocatorsUiButtonsCreator.ClickContextHolder newContextHolder = new LocatorsUiButtonsCreator.ClickContextHolder(
            contextHolder.getStaticComponentsCount(),
            parentPanel, defaultTypeNode, contextHolder.getDynamicRowsMap());
          createDetailRow(newContextHolder, currentIndex + 1);
          UiUtil.updatePanel(parentPanel);
          LocatorsUiButtonsUtils.updateMinusButtonVisibility(contextHolder.getDynamicRowsMap());
        }
      }
    });
  }

  public void resetPanelHighlighting(JBPanel<?> locatorPanel) {
    if (locatorPanel == locatorSearchService.getHighlightedPanel()) {
      locatorSearchService.resetPanelHighlight();
    }
  }

  public VirtualFile getFile() {
    return fileEditor.getFile();
  }

  public void updateMainPanel() {
    if (SwingUtilities.isEventDispatchThread()) {
      UiUtil.updatePanel(locatorsMainPanel);
    } else {
      SwingUtilities.invokeLater(() -> UiUtil.updatePanel(locatorsMainPanel));
    }
  }

  public Project getProject() {
    return fileEditor.getProject();
  }

  public LocatorsPreviewFileEditor getFileEditor() {
    return fileEditor;
  }
}