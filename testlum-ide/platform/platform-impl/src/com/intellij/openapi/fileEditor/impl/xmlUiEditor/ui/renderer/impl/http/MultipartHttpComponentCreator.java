// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion.vfsListener.FolderWatchRegistry;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion.vfsListener.FolderChangeListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.ArrayUtil;
import com.intellij.util.containers.ContainerUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;


import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Collections;


public class MultipartHttpComponentCreator extends AbstractHttpComponentCreator {

  private static final String FILE_NAME_PLACEHOLDER = "Select a file...";
  private static final String ACTUAL_FILE_SUFFIX = "actual.json";
  private static final String EXPECTED_FILE_PREFIX = "expected";

  private ComboBox<String> multipartTypeComboBox;

  public MultipartHttpComponentCreator(Node node, XmlPreviewFileEditor fileEditor, Project project) {
    super(node, project, fileEditor);
  }

  @Override
  protected JPanel createControlPanel() {
    JPanel controlPanel = BasicComponentFactory.leftFlowPanel();
    JLabel typeLabel = BasicComponentFactory.label(TestlumComponentNamesBundle.message("multipart.label"));
    multipartTypeComboBox = BasicComponentFactory.comboBox(new String[]{
      TestlumComponentNamesBundle.message("parameter.label"),
      TestlumComponentNamesBundle.message("file.label")
    });
    controlPanel.add(typeLabel);
    controlPanel.add(multipartTypeComboBox);
    createAddButtonWithListener();
    controlPanel.add(addButton);
    return controlPanel;
  }

  @Override
  protected void initializeFormFields() {
    Node multipartNode = XMLUtil.getExistingNode(parentNode, TestlumNodeNamesBundle.message("node.multipart"));
    List<Element> multipartChildNodes = XMLUtil.getChildElements(multipartNode);
    for (Element childNode : multipartChildNodes) {
      RowData rowData = extractMultipartRowData(childNode);
      addNewFormRow(childNode, rowData, true);
    }
    updateUIComponents();
  }

  private RowData extractMultipartRowData(Element childNode) {
    boolean isFileType = TestlumNodeNamesBundle.message("node.file").equals(childNode.getNodeName());
    String name = getElementAttributeValue(childNode, TestlumAttributeNamesBundle.message("attribute.name"));
    String data;
    if (isFileType) {
      data = getElementAttributeValue(childNode, TestlumAttributeNamesBundle.message("attribute.fileName"));
    }
    else {
      data = getElementAttributeValue(childNode, TestlumAttributeNamesBundle.message("attribute.data"));
    }
    String contentType = getElementAttributeValue(childNode, TestlumAttributeNamesBundle.message("attribute.contentType"));
    RowData rowData = new RowData(isFileType);
    rowData.setName(name);
    rowData.setData(data);
    rowData.setContentType(contentType);
    return rowData;
  }

  @Override
  protected void addNewFormRow(Node childNode, RowData rowData, boolean fromXml) {
    rowPanelWrapper = PanelFactory.createHttpParamRowPanelWrapper();
    JPanel formRowPanel;
    boolean isFileType;
    if (rowData == null) {
      isFileType = Objects.equals(multipartTypeComboBox.getSelectedItem(), TestlumComponentNamesBundle.message("file.label"));
      rowData = new RowData(isFileType);
    }
    else {
      isFileType = rowData.isFileType();
    }
    formRowPanel = createFormRowPanel(childNode, isFileType, rowPanelWrapper, rowData, fromXml);
    rowPanelWrapper.add(formRowPanel, BorderLayout.CENTER);
    paramPanels.add(rowPanelWrapper);
    formPanel.add(rowPanelWrapper);

    fileEditor.writeDOMDocument();
    updateUIComponents();
    if (fileEditor != null) {
      ScenarioXmlValidator.getInstance().validate(fileEditor.getDOMDocument());
    }
  }

  private void addFileNameValidation(ComboBox<String> fileNameComboBox) {
    new ComponentValidator(getValidatorDisposable())
      .withValidator(() -> {
        Object selectedItem = fileNameComboBox.getSelectedItem();

        if (selectedItem == null || selectedItem.toString().isBlank()) {
          return new ValidationInfo("File should be selected", fileNameComboBox);
        }

        String selectedFileName = selectedItem.toString();

        if (FILE_NAME_PLACEHOLDER.equals(selectedFileName)) {
          return new ValidationInfo("File should be selected", fileNameComboBox);
        }

        if (!getMultipartFilesFromCurrentFolder().contains(selectedFileName)) {
          return new ValidationInfo("Selected file does not exist in scenario folder", fileNameComboBox);
        }

        return null;
      })
      .installOn(fileNameComboBox);
  }

  private JPanel createFormRowPanel(Node childNode, boolean isFileType, JPanel parentWrapper, RowData rowData, boolean fromXml) {
    JPanel formRowPanel = PanelFactory.createHttpParamBodyRowPanel();
    JLabel typeIndicator =
      new JLabel(isFileType ? TestlumComponentNamesBundle.message("file.label") : TestlumComponentNamesBundle.message("param.label"));
    setLabelSize(isFileType, typeIndicator);
    formRowPanel.add(typeIndicator);

    Node multipartNode = XMLUtil.getExistingNode(parentNode, TestlumNodeNamesBundle.message("node.multipart"));
    Node currentNode = getOrCreateCurrentNode(childNode, isFileType, parentWrapper, fromXml, multipartNode);

    formRowPanel.add(createTextComponentWithListener(TestlumComponentNamesBundle.message("name.label"),
                                                     TestlumAttributeNamesBundle.message("attribute.name"),
                                                     currentNode));
    createAndAddToPanelDataComponent(isFileType, rowData, multipartNode, currentNode, formRowPanel);
    formRowPanel.add(createContentTypeTextComponentWithListener(isFileType, rowData.getContentType(), currentNode));
    createRemoveButtonWithListener(parentWrapper, currentNode);
    formRowPanel.add(removeButton);
    return formRowPanel;
  }

  private Node getOrCreateCurrentNode(Node childNode, boolean isFileType, JPanel parentWrapper, boolean fromXml, Node multipartNode) {
    Node currentNode;
    if (!fromXml) {
      String nodeName =
        isFileType ? TestlumNodeNamesBundle.message("node.file") : TestlumNodeNamesBundle.message("node.param");
      currentNode = XMLUtil.createChildAtIndex(multipartNode, nodeName, parentWrapper.getComponentCount());
      XMLUtil.insertToParent(currentNode, (Element)multipartNode, parentWrapper.getComponentCount());
    }
    else {
      currentNode = childNode;
    }
    return currentNode;
  }

  private void createAndAddToPanelDataComponent(boolean isFileType,
                                                RowData rowData,
                                                Node multipartNode,
                                                Node currentNode,
                                                JPanel formRowPanel) {
    JComponent dataComponent;
    if (isFileType) {
      List<String> fileNamesList = getMultipartFilesFromCurrentFolder();
      ComboBox<String> fileNameComboBox = getFileNameComboBox(rowData, fileNamesList);

      if (fileNameComboBox.getSelectedItem() != null) {
        saveFileNameToXML(fileNameComboBox.getSelectedItem().toString(), currentNode);
      }
      addFileNameValidation(fileNameComboBox);

      UIFieldUtil.addChangeListener(fileNameComboBox, multipartNode, fileName -> {
        saveFileNameToXML(fileName, currentNode);
      }, fileEditor.getAttributesPanel().getListenersHolder());
      addRefreshFilesNamesListener(fileNameComboBox, rowData);
      revalidateFileNameComboBox(fileNameComboBox);

      dataComponent = fileNameComboBox;
      addFileWatcherToRevalidateMultipart(fileNameComboBox);
    }
    else {
      dataComponent = createTextComponentWithListener(TestlumComponentNamesBundle.message("field.data"),
                                                      TestlumAttributeNamesBundle.message("attribute.data"),
                                                      currentNode);
    }
    formRowPanel.add(dataComponent);
  }

  private void addFileWatcherToRevalidateMultipart(final ComboBox<String> fileNameComboBox) {
    FolderWatchRegistry.getInstance(project).subscribe(
      fileEditor.getFile(), new FolderChangeListener() {
        @Override
        public void onFolderStructureChanged() {
          revalidateFileNameComboBox(fileNameComboBox);
        }
      },
      fileEditor
    );
  }

  private void setLabelSize(boolean isFileType, JLabel typeIndicator) {
    if (isFileType) {
      typeIndicator.setPreferredSize(FILE_LABEL_SIZE);
      typeIndicator.setMaximumSize(FILE_LABEL_SIZE);
      typeIndicator.setMinimumSize(FILE_LABEL_MIN_SIZE);
    }
    else {
      typeIndicator.setPreferredSize(PARAM_LABEL_SIZE);
      typeIndicator.setMaximumSize(PARAM_LABEL_SIZE);
    }
  }

  private static ComboBox<String> getFileNameComboBox(RowData rowData, List<String> fileNames) {
    ComboBox<String> fileNameComboBox = new ComboBox<>(fileNames.isEmpty()
                                                       ? new String[]{ FILE_NAME_PLACEHOLDER }
                                                       : ArrayUtil.toStringArray(fileNames));

    fileNameComboBox.setEditable(false);
    fileNameComboBox.setPreferredSize(new Dimension(160, UIConstant.FIELD_HEIGHT));
    fileNameComboBox.setMaximumSize(TEXT_FIELD_MAX_SIZE);

    if (rowData.getData() != null && !rowData.getData().isEmpty()) {
      fileNameComboBox.addItem(rowData.getData());
      fileNameComboBox.setSelectedItem(rowData.getData());
    }
    return fileNameComboBox;
  }

  private void addRefreshFilesNamesListener(JComboBox<String> comboBox, RowData rowData) {
    comboBox.addPopupMenuListener(new PopupMenuListener() {
      @Override
      public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
        refreshFileNameCombobox(comboBox);
      }

      @Override
      public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {}

      @Override
      public void popupMenuCanceled(PopupMenuEvent e) {
        if (rowData.getData() != null && !rowData.getData().isEmpty()) {
          comboBox.addItem(rowData.getData());
          comboBox.setSelectedItem(rowData.getData());
        }
      }
    });
  }

  public static void saveFileNameToXML(String fileName, Node node) {
    if (!fileName.equals(FILE_NAME_PLACEHOLDER)) {
      XMLUtil.setAttribute(node, TestlumAttributeNamesBundle.message("attribute.fileName"), fileName);
    }
  }

  private List<String> getMultipartFilesFromCurrentFolder() {
    VirtualFileManager.getInstance().syncRefresh();
    if (fileEditor == null) {
      return Collections.emptyList();
    }

    VirtualFile scenarioFile = fileEditor.getFile();
    if (scenarioFile == null) {
      return Collections.emptyList();
    }

    VirtualFile parent = scenarioFile.getParent();
    if (parent == null) {
      return Collections.emptyList();
    }
    File folder = VfsUtilCore.virtualToIoFile(parent);
    String scenarioFileName = scenarioFile.getName();

    return ContainerUtil.map(
      FileUtils.listFiles(folder, new ArrayList<>(), true, (file, name) -> isMultipartCandidate(name, scenarioFileName)),
                             f -> f.getName());
  }

  private void refreshFileNameCombobox(JComboBox<String> comboBox) {
    String previousSelection = (String) comboBox.getSelectedItem();
    List<String> fileNamesList = getMultipartFilesFromCurrentFolder();
    String[] items;
    if (fileNamesList.isEmpty()) {
      items = new String[]{ FILE_NAME_PLACEHOLDER };
    } else {
      items = ArrayUtil.toStringArray(fileNamesList);
    }
    comboBox.setModel(new DefaultComboBoxModel<>(items));

    if (previousSelection != null) {
      comboBox.setSelectedItem(previousSelection);
    }
  }

  private static boolean isMultipartCandidate(String name, String scenarioFileName) {
    return !name.equals(scenarioFileName)
           && !name.contains(ACTUAL_FILE_SUFFIX)
           && !name.contains(EXPECTED_FILE_PREFIX);
  }

  private Disposable getValidatorDisposable() {
    return fileEditor != null ? fileEditor : ActiveProjectHolder.getActiveProject();
  }

  private void revalidateFileNameComboBox(JComboBox<String> comboBox) {
    ComponentValidator.getInstance(comboBox).ifPresent(ComponentValidator::revalidate);
  }
}
