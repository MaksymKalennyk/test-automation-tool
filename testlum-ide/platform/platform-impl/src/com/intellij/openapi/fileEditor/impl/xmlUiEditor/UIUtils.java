// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.application.TransactionGuard;
import com.intellij.openapi.util.SystemInfo;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.ui.DocumentAdapter;
import com.intellij.util.ui.UIUtil;
import org.apache.log4j.Logger;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import java.awt.*;
import java.awt.dnd.DragSource;
import java.awt.dnd.DragSourceAdapter;
import java.awt.dnd.DragSourceDragEvent;
import java.awt.dnd.DragSourceDropEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class UIUtils {

  public static final String TAG_RENDERER_COMPONENT = TestlumComponentNamesBundle.message("ui.renderer.component.key");
  public static final String TAG_RENDERER_COMPONENT_LOCATOR_FIELD =
    TestlumComponentNamesBundle.message("ui.renderer.component.field.locator");
  private static final Logger log = Logger.getLogger(UIUtils.class);

  // On Windows the OLE GiveFeedback() cycle briefly flashes the native cursor icon each time
  // the drop effect toggles (canImport true/false). A transparent cursor prevents that;
  // null on non-Windows so all fix paths below are safe no-ops on macOS/Linux.
  private static final Cursor BLANK_DRAG_CURSOR = buildBlankDragCursor();

  // Set to true for the lifetime of each drag so that getCursor() overrides in drop-target
  // components can return the blank cursor and suppress the WM_SETCURSOR cycling path too.
  private static volatile boolean windowsDndActive = false;

  private static Cursor buildBlankDragCursor() {
    if (!SystemInfo.isWindows) {
      return null;
    }
    Dimension best = Toolkit.getDefaultToolkit().getBestCursorSize(32, 32);
    int w = Math.max(best.width, 1);
    int h = Math.max(best.height, 1);
    return Toolkit.getDefaultToolkit().createCustomCursor(
      new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB), new Point(0, 0), "blank"
    );
  }

  /**
   * Returns the blank cursor while a Windows DnD flicker fix is active, {@code null} otherwise.
   * Intended for use in {@code getCursor()} overrides on drop-target components.
   */
  public static Cursor getWindowsDndBlankCursor() {
    return windowsDndActive ? BLANK_DRAG_CURSOR : null;
  }

  private UIUtils() { }

  public static BufferedImage createDragImage(JComponent component) {
    Dimension size = component.getPreferredSize();
    int width = component.getWidth();
    int height = component.getHeight();
    BufferedImage image =
      UIUtil.createImage(component, width == 0 ? size.width : width, height == 0 ? size.height : height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = image.createGraphics();

    //Set rendering hints for better quality (optional)
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

    // Draw the component onto the BufferedImage
    component.paint(g2);
    g2.dispose();
    return image;
  }

  /**
   * Registers a one-shot {@link DragSourceAdapter} on the default {@link DragSource} that keeps
   * the cursor transparent for the entire lifetime of the current drag, then self-removes.
   * <p>
   * Call this immediately before {@code TransferHandler.exportAsDrag()} or
   * {@code TransferHandler.exportAsDrag()} to suppress the Windows-only flicker that occurs
   * when the native OLE {@code GiveFeedback()} callback updates the cursor each time
   * {@code canImport()} changes its return value.
   * No-op on macOS and Linux.
   */
  public static void installBlankDragCursor() {
    if (BLANK_DRAG_CURSOR == null) {
      return;
    }
    windowsDndActive = true;
    DragSource dragSource = DragSource.getDefaultDragSource();
    DragSourceAdapter dragCursorAdapter = new DragSourceAdapter() {
      @Override
      public void dragEnter(DragSourceDragEvent event) {
        event.getDragSourceContext().setCursor(BLANK_DRAG_CURSOR);
      }

      @Override
      public void dragOver(DragSourceDragEvent event) {
        event.getDragSourceContext().setCursor(BLANK_DRAG_CURSOR);
      }

      @Override
      public void dropActionChanged(DragSourceDragEvent event) {
        event.getDragSourceContext().setCursor(BLANK_DRAG_CURSOR);
      }

      @Override
      public void dragMouseMoved(DragSourceDragEvent event) {
        event.getDragSourceContext().setCursor(BLANK_DRAG_CURSOR);
      }

      @Override
      public void dragDropEnd(DragSourceDropEvent event) {
        windowsDndActive = false;
        dragSource.removeDragSourceListener(this);
        dragSource.removeDragSourceMotionListener(this);
      }
    };
    dragSource.addDragSourceListener(dragCursorAdapter);
    dragSource.addDragSourceMotionListener(dragCursorAdapter);
  }

  public static void executeSafelyInEDTSynchronously(Runnable runnable) {
    if (!SwingUtilities.isEventDispatchThread()) {
      ApplicationManager.getApplication().invokeAndWait(() -> {
        try {
          TransactionGuard.getInstance().submitTransactionAndWait(runnable);
        } catch (Throwable t) {
          log.error("Task crashed in EDT direct block", t);
          throw t;
        }
      }, ModalityState.defaultModalityState());
    } else {
      try {
        runnable.run();
      } catch (Throwable t) {
        log.error("Task crashed in EDT direct block", t);
      }
    }
  }

  public static void executeSafelyInEDTAsynchronously(Runnable runnable) {
    if (!SwingUtilities.isEventDispatchThread()) {
      ApplicationManager.getApplication().invokeLater(() -> {
        try {
          TransactionGuard.getInstance().submitTransactionAndWait(runnable);
        } catch (Throwable t) {
          log.error("Task crashed in EDT direct block", t);
          throw t;
        }
      }, ModalityState.defaultModalityState());
    } else {
      try {
        runnable.run();
      } catch (Throwable t) {
        log.error("Task crashed in EDT direct block", t);
      }
    }
  }

  public static JComponent findComponentWithClientProperty(Component parentComponent, String key, Object value) {
    if (parentComponent instanceof JComponent jComponent) {
      Object propertyValue = jComponent.getClientProperty(key);
      if (propertyValue != null && propertyValue.equals(value)) {
        return jComponent;
      }
    }
    if (parentComponent instanceof Container parentContainer) {
      for (Component child : parentContainer.getComponents()) {
        JComponent foundComponent = findComponentWithClientProperty(child, key, value);
        if (foundComponent != null) {
          return foundComponent;
        }
      }
    }
    return null;
  }

  public static JComponent findParentWithClientProperty(Component child, String key, Object value) {
    Component current = child;
    while (current != null) {
      if (current instanceof JComponent jComponent) {
        Object propertyValue = jComponent.getClientProperty(key);
        if (propertyValue != null && propertyValue.equals(value)) {
          return jComponent;
        }
      }
      current = current.getParent();
    }
    return null;
  }

  public static JComponent findParentWithClientProperty(Component child, String key) {
    Component current = child;
    while (current != null) {
      if (current instanceof JComponent jComponent) {
        Object propertyValue = jComponent.getClientProperty(key);
        if (propertyValue != null) {
          return jComponent;
        }
      }
      current = current.getParent();
    }
    return null;
  }

  public static JComponent findComponentPropertyRecursively(Component parentComponent, String key) {
    if (parentComponent instanceof JComponent jComponent) {
      Object propertyValue = jComponent.getClientProperty(key);
      if (propertyValue != null) {
        return jComponent;
      }
    }
    if (parentComponent instanceof Container parentContainer) {
      for (Component child : parentContainer.getComponents()) {
        JComponent foundComponent = findComponentPropertyRecursively(child, key);
        if (foundComponent != null) {
          return foundComponent;
        }
      }
    }
    return null;
  }

  public static boolean checkComponentByType(Component parentComponent, Class<?> componentClass) {
    if (componentClass.isInstance(parentComponent)) {
      return true;
    }
    if (parentComponent instanceof Container container) {
      for (Component child : container.getComponents()) {
        if (checkComponentByType(child, componentClass)) {
          return true;
        }
      }
    }
    return false;
  }

  public static JComponent wrapComponentWithFixedHeight(JComponent component, int height) {
    JPanel wrapper = new JPanel(new BorderLayout());
    wrapper.add(component, BorderLayout.CENTER);
    wrapper.setPreferredSize(new Dimension(0, height));
    return wrapper;
  }

  public static void addChangeListenerOnTextField(JTextField field, Consumer<String> consumer) {
    field.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(@NotNull DocumentEvent e) {
        consumer.accept(field.getText());
      }
    });
  }

  public static List<JComponent> findComponentsWithProperty(Component parentComponent, String key, Object value) {
    List<JComponent> results = new ArrayList<>();
    if (parentComponent instanceof JComponent jComponent) {
      Object propertyValue = jComponent.getClientProperty(key);
      if (propertyValue != null && (propertyValue.equals(value) || value == null)) {
        results.add(jComponent);
      }
    }
    if (parentComponent instanceof Container parentContainer) {
      for (Component child : parentContainer.getComponents()) {
        results.addAll(findComponentsWithProperty(child, key, value));
      }
    }
    return results;
  }

  public static List<JComponent> findComponentsWithProperty(Component parentComponent, String key) {
    return findComponentsWithProperty(parentComponent, key, null);
  }

  public static void addRightNodeButton(JPanel comp, Icon icon) {
    addButtonToNode(icon, comp, -40);
  }

  public static void addRightSecondNodeButton(JPanel comp, Icon icon) {
    addButtonToNode(icon, comp, -80);
  }

  private static void addButtonToNode(Icon icon, JPanel comp, int x) {
    JButton button = new JButton(icon);
    button.setBorderPainted(false);
    button.setContentAreaFilled(false);
    button.setFocusPainted(false);
    button.setOpaque(false);
    button.setFocusable(false);

    SpringLayout layout = (SpringLayout)comp.getLayout();
    layout.putConstraint(SpringLayout.NORTH, button, 22, SpringLayout.NORTH, comp);
    layout.putConstraint(SpringLayout.EAST, button, x, SpringLayout.EAST, comp);
    comp.add(button);
  }

  public static Container findRootContainer(final Component component) {
    Container parent = component.getParent();
    while (parent != null && parent.getParent() != null) {
      parent = parent.getParent();
    }
    return parent;
  }
}
