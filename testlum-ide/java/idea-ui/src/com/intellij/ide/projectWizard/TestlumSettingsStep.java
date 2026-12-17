// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.*;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl.*;
import com.intellij.ide.util.projectWizard.*;
import com.intellij.ide.wizard.AbstractWizard;
import com.intellij.ide.wizard.component.TypeConfigCollector;
import com.intellij.java.ui.icons.JavaUIIcons;
import com.intellij.openapi.ui.VerticalFlowLayout;
import com.intellij.openapi.util.NlsContexts;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

import java.util.*;

import static com.intellij.ide.projectWizard.ProjectSettingsStep.addField;

public class TestlumSettingsStep extends ModuleWizardStep implements SettingsStep {

  private JBScrollPane myJBScrollPane;
  private JPanel myPanel;

  private final Map<TypeConfigCollector, AbstractStepGenerator> generators = new LinkedHashMap<>();


  private boolean enableBrowserStackLoginPanel = false;
  private final WizardContext myWizardContext;
  private final AbstractWizard myWizard;
  private final ConfigCollector wizardConfigCollector;

  public TestlumSettingsStep(WizardContext wizardContext, AbstractWizard wizard, ConfigCollector configCollector) {
    myWizardContext = wizardContext;
    myJBScrollPane = new JBScrollPane();
    myWizard = wizard;
    this.wizardConfigCollector = configCollector;
    initGeneratorsMap();
  }

  private void initGeneratorsMap() {
    generators.put(TypeConfigCollector.WEB, new WebStepGenerator(wizardConfigCollector));
    generators.put(TypeConfigCollector.API, new ApiStepGenerator(wizardConfigCollector));
    generators.put(TypeConfigCollector.DATABASE, new DatabaseStepGenerator(wizardConfigCollector));
    generators.put(TypeConfigCollector.AI, new AiStepGenerator(wizardConfigCollector));
    generators.put(TypeConfigCollector.MOBILE, new MobileBrowserStepGenerator(wizardConfigCollector));
    generators.put(TypeConfigCollector.NATIVE, new NativeDeviceStepGenerator(wizardConfigCollector));
    generators.put(TypeConfigCollector.MESSAGING, new MessagingStepGenerator(wizardConfigCollector));
    generators.put(TypeConfigCollector.QUEUE, new QueueStepGenerator(wizardConfigCollector));
    generators.put(TypeConfigCollector.AWS, new AwsStepGenerator(wizardConfigCollector));
    generators.put(TypeConfigCollector.SEARCHING, new SearchingStepGenerator(wizardConfigCollector));
  }

  @Override
  public void updateStep() {
    enableBrowserStackLoginPanel = false;
    myPanel = new JPanel(new VerticalFlowLayout(25, 25));
    myJBScrollPane.getViewport().setView(myPanel);

    List<TypeConfigCollector> enabledCollectors = Arrays.stream(TypeConfigCollector.values()).filter(TypeConfigCollector::isSelected).toList();
    if(enabledCollectors.isEmpty()) {
      myWizard.proceedToNextStep();
    }

    Icon progressBarIcon = JavaUIIcons.SettingsStep;
    myPanel.add(new JBLabel(progressBarIcon));

    enabledCollectors.forEach(config -> {
        JPanel panel = generators.get(config).createWizardStepPanel(myPanel);
      myPanel.add(panel);
        if ((config == TypeConfigCollector.MOBILE || config == TypeConfigCollector.NATIVE) && !enableBrowserStackLoginPanel) {
          enableBrowserStackLoginPanel = true;
        }
      });
    checkEnablingBrowserStackLoginPanel();
    myPanel.revalidate();
    myPanel.repaint();

    myJBScrollPane.revalidate();
    myJBScrollPane.repaint();
  }

  private void checkEnablingBrowserStackLoginPanel() {
    if (enableBrowserStackLoginPanel) {
      BrowserStackLoginStepGenerator browserStackLoginStepGenerator = new BrowserStackLoginStepGenerator(wizardConfigCollector);
      JPanel browserStackLoginPanel = browserStackLoginStepGenerator.createWizardStepPanel(myPanel);
      myPanel.add(browserStackLoginPanel);
    } else {
      wizardConfigCollector.setBrowserStackLoginData(null);
    }
  }

  @Override
  public JComponent getComponent() {
    return myJBScrollPane;
  }

  @Override
  public void onStepLeaving() {
    TypeConfigCollector[] typeConfigs = TypeConfigCollector.values();
    for (TypeConfigCollector config : typeConfigs) {
      AbstractStepGenerator generator = generators.get(config);
      if (config.isSelected()) {
        generator.onPreviousAction();
      } else {
        try {
          generator.onDeselectAction();
          generators.put(config, generator.getClass()
            .getDeclaredConstructor(ConfigCollector.class).newInstance(wizardConfigCollector));
        } catch (Exception e){
          System.err.printf("Error resetting generator %s: %s%n", generator.getClass().getSimpleName(), e.getMessage());
        }
      }
    }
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
    List<AbstractStepGenerator> invalidGenerators = new ArrayList<>();

    List<TypeConfigCollector> enabledCollectors = Arrays.stream(TypeConfigCollector.values()).filter(TypeConfigCollector::isSelected).toList();
    for (TypeConfigCollector config : enabledCollectors) {
      AbstractStepGenerator generator = generators.get(config);
      generator.validateStep();
      if (generator.checkForInvalidStep() || !generator.isStepCompleted()) {
        generator.updatePanelErrorState(true, "Please complete the step");
        invalidGenerators.add(generator);
      }
    }
    return invalidGenerators.isEmpty();
  }

  @Override
  public String getName() {
    return "Testlum Settings";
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

