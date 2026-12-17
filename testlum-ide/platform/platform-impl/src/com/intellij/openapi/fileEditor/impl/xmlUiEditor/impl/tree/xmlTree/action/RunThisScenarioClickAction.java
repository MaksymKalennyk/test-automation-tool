package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.action;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.actions.ScenariosWithScopeRunning;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion.SelectedScenarioRunListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.util.messages.MessageBus;

import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.Optional;

/**
 * Handles the "Run This Scenario" interaction within the XML Preview Tree.
 * <p>This action triggers the execution of concrete testing scenario associated with the specific tree node.
 * It calculates a hit-box located on the right side of the node's display area.</p>
 *
 * @author Bohdan Shakhov
 */
public final class RunThisScenarioClickAction implements ScenarioTreeClickAction {

  /**
   * The logical width used to offset the button from the right edge of the node.
   */
  private static final int RUN_THIS_SCENARIO_BUTTON_SIZE = 100;

  @Override
  public boolean isHit(final MouseEvent event, final Rectangle bounds, final DefaultMutableTreeNode clickedNode) {
    return isClickInsideRunThisScenarioButtonArea(event.getX(), bounds);
  }

  /**
   * Executes the scenario associated with the node.
   * <p>This process involves determining the scenario scope, triggering the runner service,
   * notifying the {@link MessageBus}, and disposing of any temporary UI panels.</p>
   *
   * @param clickedNode the node to run.
   * @param fileEditor  the active editor context.
   * @param scenarioUITree the UI representation of scenario.xml file
   */
  @Override
  public void execute(final DefaultMutableTreeNode clickedNode, final XmlPreviewFileEditor fileEditor) {
    Project project = ActiveProjectHolder.getActiveProject();
    ScenariosWithScopeRunning runner = project.getService(ScenariosWithScopeRunning.class);
    String scenarioScope = runner.determineScenarioScope(fileEditor.getFile().getPath(), true);
    runner.runScenariosWithScopeAction(scenarioScope);
    pushRunTestEventToMessageBus();
  }

  @Override
  public void execute(final MouseEvent e, final DefaultMutableTreeNode clickedNode, final XmlPreviewFileEditor fileEditor) {
    if (e.getID() == MouseEvent.MOUSE_CLICKED && e.getClickCount() == 1) {
      this.execute(clickedNode, fileEditor);
    }
    e.consume();
  }

  @Override
  public Optional<String> getToolTipText() {
    return Optional.of(TestlumComponentNamesBundle.message("tooltip.run.scenario.show"));
  }

  /**
   * Internal logic for hit-box coordinate validation.
   */
  private static boolean isClickInsideRunThisScenarioButtonArea(final int clickX, final Rectangle bounds) {
    int nodeRightX = bounds.x + bounds.width;
    int x = nodeRightX - RUN_THIS_SCENARIO_BUTTON_SIZE;
    int clickedAreaX = clickX - x;
    boolean insideByX = clickedAreaX > 5 && clickedAreaX < 40;

    int nodeTopY = bounds.y;
    int clickedAreaY = nodeTopY + RUN_THIS_SCENARIO_BUTTON_SIZE;
    boolean insideByY = clickedAreaY > 100 && clickedAreaY < 120;

    return insideByX && insideByY;
  }

  /**
   * Notifies the IDE's message bus that a scenario has started.
   */
  private static void pushRunTestEventToMessageBus() {
    MessageBus messageBus = ActiveProjectHolder.getActiveProject().getMessageBus();
    SelectedScenarioRunListener publisher = messageBus.syncPublisher(SelectedScenarioRunListener.TOPIC);
    publisher.onScenarioStart();
  }
}
