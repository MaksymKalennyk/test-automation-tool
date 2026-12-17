// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.icons.AllIcons;
import com.intellij.ide.IdeView;
import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.actionSystem.impl.SimpleDataContext;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.impl.text.TextEditorProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.ExpectedOrBodyFileProcessor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ScenarioXmlFormatter;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.CodeField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.DropdownSection;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.MultipartHttpComponentCreator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.ParamHttpComponentCreator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig.TableConfiguration;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.ui.MessageDialogBuilder;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiManager;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.ui.components.JBRadioButton;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextField;
import com.intellij.ui.table.JBTable;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.function.Supplier;


public abstract class AbstractHttpRenderer extends DefaultTagRenderer {

  protected JPanel requestPanel;

  protected JBScrollPane mainScrollPane;

  protected JPanel responsePanel;

  protected JComponent bodySection;

  protected DropdownSection requestHeaders;

  protected DropdownSection responseHeaders;

  protected JPanel statusCodePanel;

  protected JComponent bodyContentPanel;

  protected JPanel bodyContentWrapperPanel;

  protected JComponent addButtonPanel;

  protected Node currentXmlNode;

  protected Node currentHttpMethod;

  protected JPanel endpointPanel;

  private JTextField endpointField;

  private SuggestionProvider queryFilesProvider;

  private SuggestionProvider aliasProvider;

  abstract String getHttpMethodsWithoutBody();

  abstract String getHttpMethodsPattern();

  abstract String[] getDropdownMethods();

  abstract String getAllBodyContentTypes();

  abstract Supplier<TableConfiguration> getTableConfigSupplier();

  @Override
  public Component createAttributesComponent(DefaultMutableTreeNode uiTreeNode) {
    this.uiTreeNode = uiTreeNode;
    JPanel panel = new JPanel();
    panel.setLayout(UIConstant.Layout.VERTICAL_LAYOUT);
    Element xmlNode = fileEditor.getXmlNodeByUiNode(uiTreeNode);
    currentXmlNode = xmlNode;
    createAttributeFields(panel, xmlNode);
    createSubTagFields(panel, xmlNode);
    Node httpMethod = XMLUtil.findNodeByName(getHttpMethodsPattern(), xmlNode, false);
    if (httpMethod != null) {
      requestPanel = createRequestPanel(httpMethod);
      this.currentHttpMethod = httpMethod;
      panel.add(requestPanel);
      Node response = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.response"), httpMethod, false);
      if (response != null) {
        responsePanel = createResponsePanel(response);
        panel.add(responsePanel);
      }
    }
    addAllOptionalAttributeFieldsToDropDownSection(panel);
    this.mainScrollPane = new JBScrollPane(panel);
    return this.mainScrollPane;
  }

  protected JPanel createRequestPanel(Node httpMethod) {
    JPanel panel = createRequestPanelComponent(httpMethod);
    List<Node> headers = XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.header"), httpMethod, false);
    Node body = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.body"), httpMethod, false);
    requestHeaders = new DropdownSection(TestlumComponentNamesBundle.message("headers.label"),
                                         new JBScrollPane(createDataTable(headers, httpMethod, fileEditor, getTableConfigSupplier())));
    panel.add(requestHeaders);
    if (body == null && !httpMethod.getNodeName().matches(getHttpMethodsWithoutBody())) {
      addButtonPanel = getAddBodyButton(httpMethod);
      panel.add(addButtonPanel);
    }
    else if (body != null) {
      bodyContentWrapperPanel = createBodyContentPanel(body);
      boolean dropSectionExpandState = bodySection != null && ((DropdownSection)bodySection).getExpandableHeader().isSelected();
      bodySection = new DropdownSection(TestlumComponentNamesBundle.message("body.label"), bodyContentWrapperPanel, dropSectionExpandState);
      panel.add(bodySection);
    }
    moveBodySectionToEnd(panel);
    return panel;
  }

  private JPanel createRequestPanelComponent(Node httpMethod) {
    JPanel panel = PanelFactory.createRoundedPanel(TestlumComponentNamesBundle.message("request.panel.label"));
    panel.setBorder(JBUI.Borders.empty());
    panel.setOpaque(true);
    panel.add(createEndpointPanel(httpMethod));
    return panel;
  }

  protected JPanel createResponsePanel(Node response) {
    JPanel panel = PanelFactory.createRoundedPanel(TestlumComponentNamesBundle.message("response.panel.label"));
    List<Node> headers = XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.header"), response, false);
    statusCodePanel = createStatusCodePanel(response);
    panel.add(statusCodePanel);
    panel.add(createExpectedResponsePanel(response));
    responseHeaders = new DropdownSection(TestlumComponentNamesBundle.message("headers.label"),
                                         new JBScrollPane(createDataTable(headers, response, fileEditor, getTableConfigSupplier())));
    panel.add(responseHeaders);
    return panel;
  }

  protected abstract JBTable createDataTable(List<Node> dataItems,
                                             Node parentNode,
                                             XmlPreviewFileEditor fileEditor,
                                             Supplier<? extends TableConfiguration> tableContext);

  protected JPanel createEndpointPanel(Node httpMethod) {
    this.endpointPanel = new JPanel(new BorderLayout());
    endpointPanel.setOpaque(false);
    ComboBox<String> methodOptions = createMethodDropdown(httpMethod);
    this.endpointField = createEndpointField(httpMethod);
    endpointPanel.add(methodOptions, BorderLayout.WEST);
    endpointPanel.add(endpointField, BorderLayout.CENTER);
    return endpointPanel;
  }

  private JTextField createEndpointField(Node currentHttpMethod) {
    String endpoint = XMLUtil.getNodeAttributeValue(currentHttpMethod, TestlumNodeNamesBundle.message("node.endpoint"));
    JTextField endpointField = new JTextField(endpoint);
    endpointField.setOpaque(false);
    endpointField.setPreferredSize(new Dimension(200, UIConstant.ATTRIBUTE_FIELD_HEIGHT));
    endpointField.setMargin(JBUI.insetsLeft(10));
    UIFieldUtil.addChangeListener(endpointField, currentHttpMethod, injectedValue -> {
      XMLUtil.setAttribute(currentHttpMethod, TestlumAttributeNamesBundle.message("attribute.endpoint"), injectedValue);
    }, fileEditor.getAttributesPanel().getListenersHolder());
    UIFieldUtil.addFieldValidation(endpointField, TestlumAttributeNamesBundle.message("attribute.endpoint"),
                                   TagHolder.tryFindTagByXmlNode(currentHttpMethod));
    return endpointField;
  }

  protected ComboBox<String> createMethodDropdown(Node httpMethod) {
    Node httpMethodParent = httpMethod.getParentNode();
    ComboBox<String> methodDropdown = BasicComponentFactory.sizedComboBox(getDropdownMethods(), 120);
    String method = httpMethod.getNodeName().toUpperCase(Locale.getDefault());
    methodDropdown.setSelectedItem(method);
    methodDropdown.addActionListener(new MethodDropdownListener(method, httpMethodParent, fileEditor, false));
    return methodDropdown;
  }

  protected JPanel createBodyContentPanel(Node body) {
    JPanel bodyContentWrapperPanel = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 4));
    resetComponent(bodyContentPanel);
    bodyContentPanel = null;

    JBRadioButton fileOption = new JBRadioButton(TestlumComponentNamesBundle.message("file.label"));
    fileOption.setOpaque(false);
    JBRadioButton rawOption = new JBRadioButton(TestlumComponentNamesBundle.message("raw.label"));
    rawOption.setOpaque(false);
    JBRadioButton multipartOption = new JBRadioButton(TestlumComponentNamesBundle.message("multipart.label"));
    multipartOption.setOpaque(false);
    JBRadioButton paramOption = new JBRadioButton(TestlumComponentNamesBundle.message("param.label"));
    paramOption.setOpaque(false);

    ButtonGroup buttonGroup = new ButtonGroup();
    buttonGroup.add(fileOption);
    buttonGroup.add(rawOption);
    buttonGroup.add(multipartOption);
    buttonGroup.add(paramOption);

    Node bodyContentTypeNode = XMLUtil.findNodeByName(getAllBodyContentTypes(), body, false);
    BodyContentType contentType = BodyContentType.getTypeFromNode(bodyContentTypeNode);

    if (contentType == BodyContentType.FROM) {
      fileOption.setSelected(true);
      bodyContentPanel = getFileInputField(body);
    }
    else if (contentType == BodyContentType.RAW) {
      rawOption.setSelected(true);
      bodyContentPanel = getRawEditor(body).getComponent();
    }
    else if (contentType == BodyContentType.MULTIPART) {
      multipartOption.setSelected(true);
      bodyContentPanel = getMultipartEditor(body);
    }
    else if (contentType == BodyContentType.PARAM) {
      paramOption.setSelected(true);
      bodyContentPanel = getParamEditor(body);
    }

    ItemListener optionListener = new ConfirmableBodyTypeItemActionListener(body, currentXmlNode, contentType, BodyContentType.RAW, fileEditor.getProject());
    fileOption.addItemListener(optionListener);
    rawOption.addItemListener(optionListener);
    multipartOption.addItemListener(optionListener);
    paramOption.addItemListener(optionListener);

    JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
    optionsPanel.setOpaque(false);
    optionsPanel.add(fileOption);
    optionsPanel.add(rawOption);
    optionsPanel.add(multipartOption);
    optionsPanel.add(paramOption);

    bodyContentWrapperPanel.add(optionsPanel);
    if (bodyContentPanel != null) {
      bodyContentWrapperPanel.add(bodyContentPanel);
      bodyContentWrapperPanel.revalidate();
      bodyContentWrapperPanel.repaint();

      bodyContentPanel.addComponentListener(new ComponentAdapter() {
        @Override
        public void componentResized(ComponentEvent e) {
          e.getComponent().revalidate();
          e.getComponent().repaint();
        }
      });
    }
    return bodyContentWrapperPanel;
  }

  protected JPanel getAddBodyButton(Node httpMethod) {
    JPanel buttonWrapper = new JPanel(new BorderLayout());
    JButton addBodyButton = new JButton("Add body", AllIcons.Testlum.Icons.Plus_icon);
    addBodyButton.setPreferredSize(new Dimension(100, 30));
    addBodyButton.setOpaque(false);
    addBodyButton.setContentAreaFilled(false);
    addBodyButton.setBorderPainted(false);
    addBodyButton.addActionListener(e -> {
      createBodyContentPanelOnAction(httpMethod, buttonWrapper);
    });
    buttonWrapper.setOpaque(false);
    buttonWrapper.add(addBodyButton, BorderLayout.WEST);
    return buttonWrapper;
  }

  private void createBodyContentPanelOnAction(Node httpMethod, JPanel buttonWrapper) {
    Node newBody = XMLUtil.getExistingNode(httpMethod, TestlumNodeNamesBundle.message("node.body"));
    bodyContentWrapperPanel = createBodyContentPanel(newBody);
    bodySection = new DropdownSection(TestlumComponentNamesBundle.message("body.label"), bodyContentWrapperPanel);
    ((DropdownSection)bodySection).updateContent(true);
    requestPanel.add(bodySection);
    requestPanel.remove(buttonWrapper);
    scheduleUIRefresh(requestPanel);
    ScenarioXmlValidator.getInstance().validate(this.fileEditor.getDOMDocument());
  }

  private JPanel createExpectedResponsePanel(Node response) {
    JPanel expectedResponsePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
    expectedResponsePanel.setOpaque(false);

    JLabel label = new JLabel(TestlumComponentNamesBundle.message("expected.file.label"));
    label.setOpaque(false);

    JTextField fileInput = new JBTextField();
    fileInput.setText(XMLUtil.getNodeAttributeValue(response, TestlumNodeNamesBundle.message("node.file")));
    fileInput.setFocusable(false);
    fileInput.setEditable(false);

    expectedResponsePanel.add(label);
    expectedResponsePanel.add(fileInput);
    return expectedResponsePanel;
  }

  private JPanel createStatusCodePanel(Node response) {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    panel.setOpaque(false);
    JLabel statusCodeLabel = new JLabel(TestlumComponentNamesBundle.message("status.code.label"));
    statusCodeLabel.setOpaque(false);
    JTextField statusCodeField = new CodeField(3);
    String codeValue = XMLUtil.getNodeAttributeValue(response, TestlumNodeNamesBundle.message("node.code"));
    statusCodeField.setText(StringUtil.isEmpty(codeValue) ? TestlumComponentNamesBundle.message("default.status.code") : codeValue);
    statusCodeField.setPreferredSize(new Dimension(60, UIConstant.ATTRIBUTE_FIELD_HEIGHT));
    statusCodeField.setOpaque(false);
    UIFieldUtil.addChangeListener(statusCodeField, response, text -> {
      if (TestlumComponentNamesBundle.message("default.status.code").equals(text)) {
        ((Element)response).removeAttribute(TestlumNodeNamesBundle.message("node.code"));
      }
      else {
        ((Element)response).setAttribute(TestlumNodeNamesBundle.message("node.code"), text);
      }
    }, fileEditor.getAttributesPanel().getListenersHolder());

    UIFieldUtil.addFieldValidation(statusCodeField, TestlumNodeNamesBundle.message("node.code"), TagHolder.tryFindTagByXmlNode(response));
    panel.add(statusCodeLabel);
    panel.add(statusCodeField);
    return panel;
  }

  protected void moveBodySectionToEnd(JPanel panel) {
    if (bodySection != null && bodySection.getParent() == panel) {
      panel.remove(bodySection);
      panel.add(bodySection);
    }
  }

  private @NotNull JTextField getFileInputField(Node body) {

    JBTextField fileInput = new JBTextField();

    Node from = XMLUtil.getExistingNode(body, TestlumNodeNamesBundle.message("node.from"));
    String selectedFile = XMLUtil.getNodeAttributeValue(from, TestlumNodeNamesBundle.message("node.file"));
    fileInput.setText(selectedFile);
    fileInput.setFocusable(false);
    fileInput.setEditable(false);
    UIFieldUtil.addFieldValidation(fileInput, TestlumNodeNamesBundle.message("node.file"), TagHolder.tryFindTagByContext(from));

    //todo finish implementation
    //ExtendableTextComponent.Extension createNewFileExtension = ExtendableTextComponent.Extension.create(
    //  AllIcons.General.Add, AllIcons.General.Add,
    //  "Create new file", () -> new ShowCreateNewFileDialogAction(fileEditor.getProject()));

    //fileInput.setEditable(true);
    //fileInput.setEditor(new BasicComboBoxEditor() {
    //  @Override
    //  protected JTextField createEditorComponent() {
    //    ExtendableTextField ecbEditor = new ExtendableTextField();
    //    ecbEditor.addExtension(createNewFileExtension);
    //    ecbEditor.setBorder(null);
    //    return ecbEditor;
    //  }
    //});
    return fileInput;
  }

  private @NotNull FileEditor getRawEditor(Node body) {
    Node http = XMLUtil.findParent(body, TestlumNodeNamesBundle.message("node.http"));
    int httpTagIndex = http != null ? XMLUtil.findNodeIndex(http.getParentNode(), http) : -1;
    VirtualFile virtualFile = FileUtils.createVirtualFileForRawInput(fileEditor.getFile(), FileUtils.FileType.JSON.getFileType(), httpTagIndex);
    FileEditor editor = TextEditorProvider.getInstance().createEditor(fileEditor.getProject(), virtualFile);

    Node raw = XMLUtil.getExistingNode(body, TestlumNodeNamesBundle.message("node.raw"));
    if (StringUtil.isNotEmpty(raw.getTextContent())) {
      UIFieldUtil.setText(virtualFile, ScenarioXmlFormatter.getCleanRawText(raw.getTextContent()), fileEditor.getProject());
    }

    UIFieldUtil.addChangeListener(virtualFile, editor, uiTreeNode, body, text -> {
      Node rawNode = XMLUtil.getExistingNode(body, TestlumNodeNamesBundle.message("node.raw"));
      rawNode.setTextContent(text);
    });

    return editor;
  }

  private JComponent getMultipartEditor(Node body) {
    return new MultipartHttpComponentCreator(body, fileEditor, fileEditor.getProject()).getPanel();
  }

  private JComponent getParamEditor(Node body) {
    return new ParamHttpComponentCreator(body, fileEditor, fileEditor.getProject()).getPanel();
  }

  private static class RestorableComboBoxItemListener implements ItemListener {

    private final int forbiddenIndex;
    private Object lastAllowedValue;

    RestorableComboBoxItemListener(int forbiddenIndex) {
      this.forbiddenIndex = forbiddenIndex;
    }

    @Override
    public void itemStateChanged(ItemEvent e) {
      ComboBox<String> comboBox = (ComboBox<String>)e.getSource();
      if (e.getStateChange() == ItemEvent.DESELECTED
          && !comboBox.getItemAt(forbiddenIndex).equals(e.getItem())) {
        lastAllowedValue = e.getItem();
      }
      else if (e.getStateChange() == ItemEvent.SELECTED
               && comboBox.getItemAt(forbiddenIndex).equals(e.getItem())) {
        comboBox.setSelectedItem(lastAllowedValue);
      }
    }
  }

  protected class MethodDropdownListener implements ActionListener {

    private final XmlPreviewFileEditor fileEditor;
    private final Project project;
    private final Node httpMethodParent;
    private final Document doc;
    private String lastSelectedState;

    MethodDropdownListener(String initialDropdownState, Node httpMethodParent, XmlPreviewFileEditor fileEditor, boolean withQueryParam) {
      this.lastSelectedState = initialDropdownState;
      this.httpMethodParent = httpMethodParent;
      this.fileEditor = fileEditor;
      this.project = fileEditor.getProject();
      this.doc = fileEditor.getDOMDocument();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
      Node currentHttpMethod = XMLUtil.findNodeByName(getHttpMethodsPattern(), httpMethodParent, false);
      System.out.println("Current http method: " + currentHttpMethod);
      ComboBox<String> methodDropdown = (ComboBox<String>)e.getSource();
      String methodName = ((String)methodDropdown.getSelectedItem()).toLowerCase(Locale.ENGLISH);
      boolean isChangeAgreed = true;

      if (!lastSelectedState.matches(getHttpMethodsWithoutBody())
          && methodName.matches(getHttpMethodsWithoutBody())) {
        isChangeAgreed = MessageDialogBuilder
          .yesNo(TestlumComponentNamesBundle.message("warning.label"), TestlumComponentNamesBundle.message("method.type.change.warning"))
          .asWarning()
          .ask(project);
      }

      if (currentHttpMethod != null && isChangeAgreed) {
        Element newHttpMethod = doc.createElement(methodName);
        newHttpMethod.setAttribute(TestlumNodeNamesBundle.message("node.endpoint"),
                                   XMLUtil.getNodeAttributeValue(currentHttpMethod, TestlumNodeNamesBundle.message("node.endpoint")));
        XMLUtil.copyNodeChildren(currentHttpMethod, newHttpMethod, true);
        lastSelectedState = methodName;
        //TODO perhaps add a wrapper for DOMDocument and add logic to fire event when structure changed
        // (nodes are added/removed, their attributes changed etc) and create event listener which updates
        // virtual file when such events are fired
        httpMethodParent.replaceChild(newHttpMethod, currentHttpMethod);

        replaceEndpointField(newHttpMethod);
        replaceRequestHeaders(newHttpMethod);
        replaceResponseHeaders(newHttpMethod);
        replaceStatusCodePanel(newHttpMethod);
        replaceBodySection(newHttpMethod);

        Node body = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.body"), newHttpMethod, false);
        cleanupAddButtonPanel();
        if (methodName.matches(getHttpMethodsWithoutBody())) {
          if (body != null) {
            XMLUtil.removeNodeFromParent(body);
          }
          resetComponent(addButtonPanel);
          resetComponent(bodySection);
          bodySection = null;
          scheduleUIRefresh(requestPanel);
        }
        else if (!methodName.matches(getHttpMethodsWithoutBody()) && body == null && addButtonPanel == null) {
          addButtonPanel = getAddBodyButton(newHttpMethod);
          requestPanel.add(addButtonPanel);
          scheduleUIRefresh(requestPanel);
        }
        ScenarioXmlValidator.getInstance().validate(this.fileEditor.getDOMDocument());
      }
      else if (currentHttpMethod != null) {
        methodDropdown.setSelectedItem(lastSelectedState.toUpperCase(Locale.ROOT));
      }
    }

    private void cleanupAddButtonPanel() {
      if (addButtonPanel != null) {
        resetComponent(addButtonPanel);
        addButtonPanel = null;
      }
    }

    private void replaceEndpointField(Element newHttpMethod) {
      JTextField newEndpointField = createEndpointField(newHttpMethod);
      endpointPanel.remove(endpointField);
      endpointPanel.add(newEndpointField, BorderLayout.CENTER);
      endpointPanel.revalidate();
      endpointPanel.repaint();
      endpointField = newEndpointField;
      AbstractHttpRenderer.this.currentHttpMethod = newHttpMethod;
    }

    private void replaceRequestHeaders(Element newHttpMethod) {
      List<Node> headers = XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.header"), newHttpMethod, false);
      JBScrollPane headersScrollPane = new JBScrollPane(
        createDataTable(headers, newHttpMethod, fileEditor, getTableConfigSupplier())
      );

      DropdownSection newRequestHeaders = new DropdownSection(
        TestlumComponentNamesBundle.message("headers.label"),
        headersScrollPane
      );

      requestPanel.remove(requestHeaders);
      requestPanel.add(newRequestHeaders);
      requestPanel.revalidate();
      requestPanel.repaint();
      requestHeaders = newRequestHeaders;
      AbstractHttpRenderer.this.currentHttpMethod = newHttpMethod;
    }

    private void replaceResponseHeaders(Element newHttpMethod) {
      Node response = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.response"), newHttpMethod, false);
      if (response == null) return;

      List<Node> headers = XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.header"), response, false);
      JBScrollPane headersScrollPane = new JBScrollPane(
        createDataTable(headers, response, fileEditor, getTableConfigSupplier())
      );

      DropdownSection newResponseHeaders = new DropdownSection(
        TestlumComponentNamesBundle.message("headers.label"),
        headersScrollPane
      );

      responsePanel.remove(responseHeaders);
      responsePanel.add(newResponseHeaders);
      responsePanel.revalidate();
      responsePanel.repaint();
      responseHeaders = newResponseHeaders;
      AbstractHttpRenderer.this.currentHttpMethod = newHttpMethod;
    }

    private void replaceStatusCodePanel(Element newHttpMethod) {
      Node response = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.response"), newHttpMethod, false);
      if (response == null) return;

      JPanel newStatusCodePanel = createStatusCodePanel(response);

      responsePanel.remove(statusCodePanel);
      responsePanel.add(newStatusCodePanel, 1);
      responsePanel.revalidate();
      responsePanel.repaint();
      statusCodePanel = newStatusCodePanel;
      AbstractHttpRenderer.this.currentHttpMethod = newHttpMethod;
    }

    private void replaceBodySection(Element newHttpMethod) {
      Node body = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.body"), newHttpMethod, false);

      cleanupAddButtonPanel();

      if (newHttpMethod.getNodeName().matches(getHttpMethodsWithoutBody())) {
        if (body != null) {
          XMLUtil.removeNodeFromParent(body);
        }
        resetComponent(bodySection);
        bodySection = null;
        scheduleUIRefresh(requestPanel);
        return;
      }

      if (body == null) {
        resetComponent(bodySection);
        bodySection = null;
        if (addButtonPanel == null) {
          addButtonPanel = getAddBodyButton(newHttpMethod);
          requestPanel.add(addButtonPanel);
        }
        scheduleUIRefresh(requestPanel);
        return;
      }

      resetComponent(bodySection);
      bodyContentWrapperPanel = createBodyContentPanel(body);
      DropdownSection newBodySection =
        new DropdownSection(TestlumComponentNamesBundle.message("body.label"), bodyContentWrapperPanel);
      requestPanel.add(newBodySection);
      bodySection = newBodySection;

      moveBodySectionToEnd(requestPanel);
      scheduleUIRefresh(requestPanel);
    }

  }

  private class FileOptionActionListener implements Runnable {

    private final Node httpNode;

    FileOptionActionListener(Node httpNode) {
      this.httpNode = httpNode;
    }

    @Override
    public void run() {
      Node body = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.body"), httpNode, true);
        if(body != null) {
        Node bodyContentNode = XMLUtil.findNodeByName(getAllBodyContentTypes(), body, false);
        resetComponent(bodyContentPanel);
        bodyContentPanel = null;
        bodyContentPanel = getFileInputField(body);
        bodyContentWrapperPanel.add(bodyContentPanel);

        ExpectedOrBodyFileProcessor.processEnablingFiles(body, fileEditor, (JBTextField)bodyContentPanel);
        if (AbstractHttpRenderer.BodyContentType.getTypeFromNode(bodyContentNode) != AbstractHttpRenderer.BodyContentType.FROM) {
          if (bodyContentNode != null) {
            XMLUtil.removeNodeFromParent(bodyContentNode);
          }
        }
      }
    }
  }

  private void resetComponent(JComponent panel) {
    if (panel != null && panel.getParent() != null) {
      panel.getParent().remove(panel);
    }
  }

  private class RawOptionActionListener implements Runnable {

    private final Node body;

    RawOptionActionListener(Node body) {
      this.body = body;
    }

    @Override
    public void run() {
      Node bodyContentNode = XMLUtil.findNodeByName(getAllBodyContentTypes(), body, false);
      resetComponent(bodyContentPanel);
      bodyContentPanel = null;

      bodyContentPanel = getRawEditor(body).getComponent();
      bodyContentPanel.setPreferredSize(new Dimension(200, 200));
      bodyContentWrapperPanel.add(bodyContentPanel);

      if (AbstractHttpRenderer.BodyContentType.getTypeFromNode(bodyContentNode) != AbstractHttpRenderer.BodyContentType.RAW) {
        if (bodyContentNode != null) {
          XMLUtil.removeNodeFromParent(bodyContentNode);
        }
        Element rawNode = (Element)XMLUtil.getExistingNode(body, TestlumNodeNamesBundle.message("node.raw"));
        body.appendChild(rawNode);
      }
    }
  }

  private class MultipartOptionActionListener implements Runnable {

    private final Node body;

    MultipartOptionActionListener(Node body) {
      this.body = body;
    }

    @Override
    public void run() {
      Node bodyContentNode = XMLUtil.findNodeByName(getAllBodyContentTypes(), body, false);
      resetComponent(bodyContentPanel);
      bodyContentPanel = null;

      bodyContentPanel = getMultipartEditor(body);
      bodyContentPanel.setPreferredSize(new Dimension(200, 200));
      bodyContentWrapperPanel.add(bodyContentPanel);

      if (BodyContentType.getTypeFromNode(bodyContentNode) != BodyContentType.MULTIPART) {
        if (bodyContentNode != null) {
          XMLUtil.removeNodeFromParent(bodyContentNode);
        }
        Element multipartNode = (Element)XMLUtil.getExistingNode(body, TestlumNodeNamesBundle.message("node.multipart"));
        body.appendChild(multipartNode);
      }
    }
  }

  private class ParamOptionActionListener implements Runnable {

    private final Node body;

    ParamOptionActionListener(Node body) {
      this.body = body;
    }

    @Override
    public void run() {
      Node bodyContentNode = XMLUtil.findNodeByName(getAllBodyContentTypes(), body, false);
      if (BodyContentType.getTypeFromNode(bodyContentNode) != BodyContentType.PARAM) {
        if (bodyContentNode != null) {
          XMLUtil.removeNodeFromParent(bodyContentNode);
        }
        Element paramNode = (Element)XMLUtil.getExistingNode(body, TestlumNodeNamesBundle.message("node.param"));
        body.appendChild(paramNode);
      }

      resetComponent(bodyContentPanel);
      bodyContentPanel = getParamEditor(body);
      bodyContentPanel.setPreferredSize(new Dimension(200, 200));
      bodyContentWrapperPanel.add(bodyContentPanel);
    }
  }

  private class ConfirmableBodyTypeItemActionListener implements ItemListener {
    private final BodyContentType confirmableState;
    private final Project project;
    private final Map<BodyContentType, Runnable> listeners = new EnumMap<>(BodyContentType.class);

    private BodyContentType lastSelectedState;
    private JBRadioButton lastSelectedOptionButton;

    ConfirmableBodyTypeItemActionListener(Node body, Node parentXmlNode, BodyContentType lastSelectedState, BodyContentType confirmableState, Project project) {
      this.lastSelectedState = lastSelectedState;
      this.confirmableState = confirmableState;
      this.project = project;

      listeners.put(BodyContentType.RAW, new RawOptionActionListener(body));
      listeners.put(BodyContentType.FROM, new FileOptionActionListener(parentXmlNode));
      listeners.put(BodyContentType.MULTIPART, new MultipartOptionActionListener(body));
      listeners.put(BodyContentType.PARAM, new ParamOptionActionListener(body));
    }

    @Override
    public void itemStateChanged(ItemEvent e) {
      JBRadioButton item = (JBRadioButton)e.getItem();
      BodyContentType state = BodyContentType.getTypeFromFieldName(item.getText());
      if (e.getStateChange() == ItemEvent.DESELECTED) {
        lastSelectedState = state;
        lastSelectedOptionButton = item;
      }
      else if (e.getStateChange() == ItemEvent.SELECTED) {
        if (lastSelectedState == confirmableState) {
          boolean isChangeAgreed = MessageDialogBuilder
            .yesNo(TestlumComponentNamesBundle.message("warning.label"), TestlumComponentNamesBundle.message("body.type.change.warning"))
            .ask(project);
          if (isChangeAgreed) {
            listeners.get(state).run();
            scheduleUIRefresh(bodyContentWrapperPanel);
            ScenarioXmlValidator.getInstance().validate(fileEditor.getDOMDocument());
          }
          else {
            lastSelectedOptionButton.setSelected(true);
            scheduleUIRefresh(bodyContentWrapperPanel);
          }
        }
        else {
          listeners.get(state).run();
          scheduleUIRefresh(bodyContentWrapperPanel);
          ScenarioXmlValidator.getInstance().validate(fileEditor.getDOMDocument());
        }
      }
    }
  }

  private class ShowCreateNewFileDialogAction implements Runnable {
    private DataContext dataContext;

    ShowCreateNewFileDialogAction(Project project) {
      // Convert VirtualFile to PsiDirectory
      // todo find current directory with scenario XML
      PsiDirectory psiDirectory = PsiManager.getInstance(project).findDirectory(project.getBaseDir());

      //todo remove after proper implementation
      if (psiDirectory == null) {
        Messages.showErrorDialog("Could not find PsiDirectory!", "Error");
        return;
      }

      IdeView ideView = new IdeView() {
        @Override
        public PsiDirectory @NotNull [] getDirectories() {
          return new PsiDirectory[]{psiDirectory};
        }

        @Override
        public @Nullable PsiDirectory getOrChooseDirectory() {
          return psiDirectory;
        }
      };

      dataContext = SimpleDataContext.builder()
        .add(CommonDataKeys.PROJECT, project)
        .add(LangDataKeys.IDE_VIEW, ideView)
        .build();
    }

    @Override
    public void run() {
      AnAction createFileAction = ActionManager.getInstance().getAction("NewFile");
      if (createFileAction != null) {
        createFileAction.actionPerformed(AnActionEvent.createFromDataContext("CreateFile", null, dataContext));
      }
    }
  }

  private enum BodyContentType {
    RAW("Raw"),
    MULTIPART("Multipart"),
    PARAM("Param"),
    FROM("File"),
    NONE("");

    private String fieldName;

    BodyContentType(String fieldName) {
      this.fieldName = fieldName;
    }

    static BodyContentType getTypeFromNode(Node node) {
      if (node != null) {
        for (BodyContentType value : values()) {
          if (value.name().toLowerCase(Locale.ROOT).equals(node.getNodeName())) {
            return value;
          }
        }
      }
      return NONE;
    }

    static BodyContentType getTypeFromFieldName(String fieldName) {
      if (fieldName != null) {
        for (BodyContentType value : values()) {
          if (value.fieldName.equals(fieldName)) {
            return value;
          }
        }
      }
      return NONE;
    }
  }
}
