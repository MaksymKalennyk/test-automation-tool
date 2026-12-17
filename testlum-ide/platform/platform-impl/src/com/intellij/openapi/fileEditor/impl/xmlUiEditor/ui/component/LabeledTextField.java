// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.function.Supplier;
import java.awt.event.MouseWheelEvent;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.*;

public class LabeledTextField extends JTextField implements CloneableField<LabeledTextField> {

  private static final int SCROLL_STEP = 20;
  protected final JLabel myLabel;
  private Supplier<String> validationTooltipSupplier;

  public LabeledTextField(String labelText) {
    myLabel = new JLabel(labelText);
    myLabel.setBounds(LABEL_X, LABEL_Y, myLabel.getPreferredSize().width + 5, LABEL_HEIGHT);
    if (UiUtil.checkSystemFont()) {
      myLabel.setFont(UIUtil.getLabelFont(UIUtil.FontSize.MINI));
      Dimension labelSize = myLabel.getPreferredSize();
      labelSize.width += 10;
      myLabel.setPreferredSize(labelSize);
    } else {
      myLabel.setFont(UIUtil.getLabelFont(UIUtil.FontSize.SMALL));
    }
    myLabel.setBackground(UIUtil.getPanelBackground());
    myLabel.setOpaque(true);
    myLabel.setLabelFor(this);
    myLabel.setForeground(UIUtil.getInactiveTextColor());
    add(myLabel);
    setPreferredSize(new Dimension(FIELD_WIDTH, FIELD_HEIGHT));
    setBackground(UIUtil.getPanelBackground());
    initHorizontalScroll();
    ToolTipManager.sharedInstance().registerComponent(this);
  }

  private void initHorizontalScroll() {
    addMouseWheelListener(event -> {
      if (!event.isShiftDown() || getText().isEmpty()) {
        forwardMouseWheelEvent(event);
        return;
      }
      BoundedRangeModel horizontalVisibility = getHorizontalVisibility();
      int currentOffset = horizontalVisibility.getValue();
      int maxOffset = horizontalVisibility.getMaximum() - horizontalVisibility.getExtent();
      if (maxOffset <= 0) {
        forwardMouseWheelEvent(event);
        return;
      }
      int delta = (int)Math.round(event.getPreciseWheelRotation() * SCROLL_STEP);
      if (delta == 0) {
        delta = event.getWheelRotation() > 0 ? SCROLL_STEP : -SCROLL_STEP;
      }
      int newOffset = normalizeScrollOffset(currentOffset + delta, maxOffset);
      if (newOffset != currentOffset) {
        horizontalVisibility.setValue(newOffset);
        setScrollOffset(newOffset);
        event.consume();
      } else {
        forwardMouseWheelEvent(event);
      }
    });
  }

  private void forwardMouseWheelEvent(MouseWheelEvent event) {
    JScrollPane scrollPane = UIUtil.getParentOfType(JScrollPane.class, this);
    if (scrollPane != null) {
      scrollPane.dispatchEvent(SwingUtilities.convertMouseEvent(this, event, scrollPane));
    }
  }

  private int normalizeScrollOffset(int offset, int maxOffset) {
    if (offset < 0) {
      return 0;
    }
    return Math.min(offset, maxOffset);
  }

  public String getLabelText() {
    return myLabel.getText();
  }

  public JLabel getLabelComponent() {
    return myLabel;
  }

  public void markLabelAsRequired() {
    String originalLabel = myLabel.getText();
    if (!originalLabel.endsWith("*")) {
      myLabel.setText(originalLabel + "*");
    }
  }

  @Override
  public String getToolTipText(final MouseEvent event) {
    String validationTooltip = validationTooltipSupplier != null
                               ? validationTooltipSupplier.get()
                               : null;
    String truncationTooltip = buildTruncationTooltip();
    if (validationTooltip != null && truncationTooltip != null) {
      return "<html>" + FileUtils.escapeHtml(validationTooltip) + "<br>"
                      + FileUtils.escapeHtml(truncationTooltip) + "</html>";
    }
    if (validationTooltip != null) {
      return validationTooltip;
    }
    return truncationTooltip;
  }

  private String buildTruncationTooltip() {
    String text = getText();
    if (text == null || text.isEmpty() || !isTextTruncated(text)) {
      return null;
    }
    return text;
  }

  private boolean isTextTruncated(String text) {
    FontMetrics metrics = getFontMetrics(getFont());
    int textWidth = metrics.stringWidth(text);
    Insets insets = getInsets();
    int availableWidth = getWidth() - insets.left - insets.right;
    return availableWidth > 0 && textWidth > availableWidth;
  }

  public void setValidationTooltipSupplier(final Supplier<String> supplier) {
    this.validationTooltipSupplier = supplier;
  }

  @Override
  public LabeledTextField cloneField() {
    return new LabeledTextField(getLabelText());
  }
}