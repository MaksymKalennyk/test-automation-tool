package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.*;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.ValidationRule;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.WizardTextFieldValidator;
import com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents.StepRoundedPanel;
import com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents.ToggleButtonPanel;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.openapi.grid.util.ErrorBallonUtil;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.CUSTOM_ERROR_KEY;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorButtonUtil.repaintDeleteButton;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorButtonUtil.repaintRemoveButton;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldUtil.createFieldWithRunnableAction;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils.*;

public abstract class AbstractStepGenerator {

  public static final String ERROR_MESSAGE = WizardUiBundle.message("error.step.common");
  private final StepPanelBuilder stepPanelBuilder;
  protected boolean isStepCompleted = false;
  private boolean isPanelExpanded = false;
  private boolean showErrorIcon = false;
  protected RoundedPanel mainPanel;
  protected MultiExpandUnderneathPanel expandedConfigPanel;
  protected JPanel bottomButtonsPanel;
  protected JPanel addButtonPanel;
  protected List<JPanel> contentWrappers = new ArrayList<>();
  protected final Disposable DISPOSABLE = Disposer.newDisposable();
  protected final WizardTextFieldValidator VALIDATOR = new WizardTextFieldValidator(DISPOSABLE);
  protected java.util.List<Runnable> mainFieldsRunnableList = new ArrayList<>();
  protected final SubPanelBuilder subPanelBuilder;
  protected final ConfigCollector configCollector;

  protected final Supplier<Color> getCompletedBorderColor = () ->
          isStepCompleted ? new Color(100, 188, 91) : new Color(128, 138, 143);
  protected final Supplier<Color> getCompletedFontColor = () ->
          isStepCompleted ? new Color(110, 143, 106) : new Color(255, 255, 255);

  protected AbstractStepGenerator(ConfigCollector configCollector){
    stepPanelBuilder = new StepPanelBuilder();
    subPanelBuilder = new SubPanelBuilder(this);
    this.configCollector = configCollector;
  }

  public RoundedPanel getMainPanel() {
    return mainPanel;
  }

  public abstract String getPanelTitle();

  public JPanel createWizardStepPanel(JPanel myPanel) {
    JPanel panelsWrapper = new JPanel();
    panelsWrapper.setLayout(new BoxLayout(panelsWrapper, BoxLayout.Y_AXIS));
    this.mainPanel = new StepRoundedPanel(myPanel.getBackground(), getCompletedBorderColor);
    mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
    JPanel stepPanel = new StepGeneratorPanelFactory(this).createStepPanel(getPanelTitle());
    mainPanel.add(stepPanel);
    stepPanelBuilder.addMouseClickListenerToExpandPanel(stepPanel, panelsWrapper);
    panelsWrapper.add(mainPanel);
    return panelsWrapper;
  }

  protected abstract JPanel createWrapperPanel();

  public JPanel buildExpandedContent(FormData data) {
    mainFieldsRunnableList.clear();
    JPanel expandedPanelWrapper = new JPanel(new BorderLayout());
    expandedPanelWrapper.setOpaque(false);
    GridBagConstraints gbc = new GridBagConstraints();
    ExpandUnderneathPanel panel = createExpandPanel(gbc, true);
    addContentToExpandedPanel(gbc, panel, expandedPanelWrapper, data);
    expandedPanelWrapper.add(panel, BorderLayout.CENTER);
    return expandedPanelWrapper;
  }

  protected abstract void addContentToExpandedPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, JPanel expandedPanelWrapper, FormData formData);

  protected JPanel createAddButtonPanel() {
    JPanel addButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    addButtonPanel.setBorder(BorderFactory.createEmptyBorder(8, -15, 0, 0));
    JButton addButton = CustomWizardButtonsFactory.createAddButton(e -> {
      JPanel newWrapper = createWrapperPanel();
      expandedConfigPanel.add(newWrapper, expandedConfigPanel.getComponentCount());
      updateButtonsForWrappers();
      updateComponent(expandedConfigPanel);
    }, getAddButtonLabel(), getAddButtonTip());
    addButtonPanel.add(addButton);
    return addButtonPanel;
  }

  protected void addRemoveButton(JPanel expandedPanelWrapper, ExpandUnderneathPanel panel, FormData data, JPanel buttonsPanel) {
    if (contentWrappers.size() > 1) {
      JButton removeButton = CustomWizardButtonsFactory.createRemoveButton(mainPanel.getBackground(), getRemoveButtonLabel(), getRemoveButtonTip());
      removeButton.addActionListener(subPanelBuilder.getRemoveButtonListener(expandedPanelWrapper::getParent, panel,
                                                                             () -> getRemoveConfigAction().accept(data)));
      buttonsPanel.add(removeButton);
      panel.setRemoveButton(removeButton);
    }
  }

  protected void clearPanelWithRunnableList(JPanel panel, java.util.List<Runnable> runnables) {
    VALIDATOR.removeValidatorsFromPanelsFields(panel);
    panel.removeAll();
    runnables.clear();
  }

  protected abstract void attachSaveButtonListener(JPanel expandedPanelWrapper, FormData formData, JButton saveButton);

  public void updateButtonsForWrappers() {
    boolean anyExpanded = false;
    for (JPanel wrapper : contentWrappers) {
      if (wrapper.getComponentCount() == 0) {
        continue;
      }
      Component content = wrapper.getComponent(0);
      if (checkComponentByType(content, ExpandUnderneathPanel.class)) {
        anyExpanded = true;
      }
      boolean onlyOneLeft = contentWrappers.size() <= 1 || isStepCompleted;
      repaintDeleteButton(content, onlyOneLeft);
      repaintRemoveButton(content, onlyOneLeft);
      updateComponent(content);
    }
    Container panelsWrapper = bottomButtonsPanel.getParent();
    if (panelsWrapper != null) {
      panelsWrapper.remove(bottomButtonsPanel);
      panelsWrapper.add(bottomButtonsPanel, BorderLayout.SOUTH);
    }
    bottomButtonsPanel.setVisible(!anyExpanded);
  }

  public abstract void addTypeSpecificFields(GridBagConstraints gbc, FormData data, JPanel specificFieldsPanel, JPanel mainPanel);

  protected void createButtonPanel(JPanel expandedPanelWrapper, ExpandUnderneathPanel panel, FormData formData, GridBagConstraints gbc) {
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
    buttonPanel.setOpaque(false);
    JButton saveButton = CustomWizardButtonsFactory.createSaveButton(getSaveButtonLabel(), getSaveButtonTip());
    buttonPanel.add(saveButton);
    addRemoveButton(expandedPanelWrapper, panel, formData, buttonPanel);
    attachSaveButtonListener(expandedPanelWrapper, formData, saveButton);
    panel.add(buttonPanel, gbc);
    panel.setButtonsPanel(buttonPanel);
  }

  /**
   * Section related to fields and step validation
   */
  protected void validateField(LabeledTextField textField, ValidationRule... rules) {
    textField.putClientProperty("validationRules", java.util.List.of(rules));
    VALIDATOR.addValidation(textField);
    if (ContainerUtil.exists(rules, rule -> rule == ValidationRule.NOT_EMPTY)) {
      textField.markLabelAsRequired();
    }
  }

  public boolean checkForInvalidConfiguration() {
    boolean isStepInvalid = VALIDATOR.isStepInvalid();
    showErrorIcon = isStepInvalid;
    updatePanelErrorState(isStepInvalid, ERROR_MESSAGE);
    return isStepInvalid;
  }

  public boolean checkForInvalidStep() {
    boolean isStepInvalid = VALIDATOR.isStepInvalid();
    String errorMessage = ERROR_MESSAGE;
    for (JPanel wrapper : contentWrappers) {
      Object error = wrapper.getClientProperty(CUSTOM_ERROR_KEY);
      if (error instanceof String message) {
        isStepInvalid = true;
        errorMessage = message;
      }
    }
    showErrorIcon = isStepInvalid;
    updatePanelErrorState(isStepInvalid, errorMessage);
    return isStepInvalid;
  }

  public void validateStep() {
    Component scrollPaneComponent = getAncestorOfClass(mainPanel, JBScrollPane.class);
    java.util.List<Balloon> errorBalloons = ContainerUtil.map(VALIDATOR.getInvalidFields(), field ->
          ErrorBallonUtil.createCenterErrorBalloon(field, WizardUiBundle.message("error.config.common"),
                                                   3000, Balloon.Position.above));
    if (scrollPaneComponent instanceof JBScrollPane scrollPane) {
      scrollPane.getViewport().addChangeListener(e -> {
        errorBalloons.forEach(ErrorBallonUtil::hideBalloon);
      });
    }
  }

  public void updatePanelErrorState(boolean isStepInvalid, String message) {
    showErrorIcon = isStepInvalid;
    if (isStepInvalid) {
      JComponent labelComponent = findComponentWithClientProperty(mainPanel, "WizardPanel_mainPanelComponent", "label");
      if (labelComponent instanceof JLabel iconLabel) {
        Component scrollPaneComponent = getAncestorOfClass(mainPanel, JBScrollPane.class);
        Balloon balloon = ErrorBallonUtil.createCenterErrorBalloon(iconLabel, message, 3000, Balloon.Position.above);
        if (scrollPaneComponent instanceof JBScrollPane scrollPane) {
          scrollPane.getViewport().addChangeListener(e -> ErrorBallonUtil.hideBalloon(balloon));
        }
        updateComponent(iconLabel);
      }
    }
  }

  /**
   * Some additional methods used by step generators
   */
  public LabeledTextField createFieldWithValidation(String label, String text, Consumer<String> setDataAction, java.util.List<Runnable> runnables, GridBagConstraints gbc, JPanel panel, ValidationRule... rules) {
    LabeledTextField field = createFieldWithRunnableAction(label, text, setDataAction, runnables, gbc, panel);
    validateField(field, rules);
    return field;
  }

  public void changeStepCompleted() {
    isStepCompleted = !isStepCompleted;
    if (isStepCompleted) {
      bottomButtonsPanel.remove(addButtonPanel);
    } else {
      bottomButtonsPanel.add(addButtonPanel);
    }
    updateButtonsForWrappers();
    updateComponent(bottomButtonsPanel);
    updateComponent(mainPanel);
  }

  protected String generateUniqueAlias(String baseName, List<String> existingAliases) {
    if (!existingAliases.contains(baseName)) {
      return baseName;
    }

    int index = 1;
    while (existingAliases.contains(baseName + "_" + index)) {
      index++;
    }
    return baseName + "_" + index;
  }

  public void updateComponent(Component component) {
    component.revalidate();
    component.repaint();
  }

  public boolean isStepCompleted(){
    return isStepCompleted;
  }

  public boolean isPanelExpanded() {
    return isPanelExpanded;
  }

  public boolean isShowErrorIcon() {
    return showErrorIcon;
  }

  protected String getAddButtonLabel() {
    return WizardUiBundle.message("buttons.add.label");
  }

  protected String getAddButtonTip() {
    return WizardUiBundle.message("buttons.add.tip");
  }

  protected String getSaveButtonLabel() {
    return WizardUiBundle.message("buttons.save.label");
  }

  protected String getSaveButtonTip() {
    return WizardUiBundle.message("buttons.save.tip");
  }

  protected String getRemoveButtonLabel() {
    return WizardUiBundle.message("buttons.remove.label");
  }

  protected String getRemoveButtonTip() {
    return WizardUiBundle.message("buttons.remove.tip");
  }

  private class StepPanelBuilder {

    protected void createExpandedConfigPanel(JPanel mainPanel) {
      expandedConfigPanel = new MultiExpandUnderneathPanel();
      expandedConfigPanel.setLayout(new SpringLayout());
      SpringLayout springLayout = (SpringLayout) expandedConfigPanel.getLayout();
      expandedConfigPanel.setOpaque(true);
      expandedConfigPanel.setLayout(new BoxLayout(expandedConfigPanel, BoxLayout.Y_AXIS));

      bottomButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
      bottomButtonsPanel.putClientProperty("panelType", "bottom");
      ToggleButtonPanel doneButtonPanel = new ToggleButtonPanel(
        () -> changeStepCompleted(),
        () -> checkForInvalidStep());
      bottomButtonsPanel.add(doneButtonPanel);

      addButtonPanel = createAddButtonPanel();
      bottomButtonsPanel.add(addButtonPanel);

      JPanel contentWrapper = createWrapperPanel();
      expandedConfigPanel.add(contentWrapper);
      mainPanel.add(bottomButtonsPanel, BorderLayout.SOUTH);
      springLayout.putConstraint(SpringLayout.NORTH, expandedConfigPanel, 0, SpringLayout.NORTH, contentWrapper);
      updateButtonsForWrappers();
    }

    private void addMouseClickListenerToExpandPanel(JPanel apiComponent, JPanel panelsWrapper) {
      apiComponent.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
          if (!isPanelExpanded && mainPanel.getComponentCount() == 1) {
            if (expandedConfigPanel == null) {
              createExpandedConfigPanel(panelsWrapper);
              extractAddButton();
            }
            expandedConfigPanel.setOpaque(false);

            mainPanel.add(expandedConfigPanel);
            if (bottomButtonsPanel != null) {
              panelsWrapper.add(bottomButtonsPanel);
            }
            panelsWrapper.revalidate();

            Timer timer = new Timer(20, new ActionListener() {
              float alpha = 0f;

              @Override
              public void actionPerformed(ActionEvent evt) {
                alpha += 0.05f;
                expandedConfigPanel.setAlpha(alpha);
                if (alpha >= 1f) {
                  ((Timer) evt.getSource()).stop();
                  expandedConfigPanel.setAlpha(1f);
                }
              }
            });
            timer.start();
          } else {
            if (expandedConfigPanel != null) {
              Timer timer = new Timer(10, new ActionListener() {
                float alpha = 1f;

                @Override
                public void actionPerformed(ActionEvent evt) {
                  alpha -= 0.05f;
                  expandedConfigPanel.setAlpha(alpha);
                  if (alpha <= 0f) {
                    ((Timer)evt.getSource()).stop();
                    mainPanel.remove(expandedConfigPanel);
                    panelsWrapper.remove(bottomButtonsPanel);
                    updateComponent(panelsWrapper);
                  }
                }
              });
              timer.start();
            }
          }
          isPanelExpanded = !isPanelExpanded;
        }

        private void extractAddButton() {
          Arrays.stream(panelsWrapper.getComponents())
            .filter(JPanel.class::isInstance)
            .map(JPanel.class::cast)
            .filter(jpanel -> {
              Object type = jpanel.getClientProperty("panelType");
              if (type instanceof String) {
                return type.equals("bottom");
              }
              return false;
            })
            .findFirst().ifPresent(component -> bottomButtonsPanel = component);
        }
      });
    }
  }

  public List<JPanel> getContentWrappers() {
    return contentWrappers;
  }

  public WizardTextFieldValidator getValidator() {
    return VALIDATOR;
  }

  public MultiExpandUnderneathPanel getExpandedConfigPanel() {
    return expandedConfigPanel;
  }

  public abstract Consumer<FormData> getRemoveConfigAction();

  public void onPreviousAction(){
    isPanelExpanded = false;
    showErrorIcon = false;
  }

  public abstract void onDeselectAction();
}