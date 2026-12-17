// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.toolWindow;

import javax.swing.*;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

public class MiniCalendarPopup extends JDialog {
  private LocalDate selectedDate;
  private LocalDate currentDateCursor;
  private boolean approved = false;

  private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
  private final JPanel daysPanel = new JPanel(new GridLayout(0, 7, 0, 0));

  public MiniCalendarPopup(Window owner, LocalDate initialDate) {
    super(owner, "Select Date", Dialog.ModalityType.APPLICATION_MODAL);
    this.selectedDate = initialDate != null ? initialDate : LocalDate.now();
    this.currentDateCursor = this.selectedDate;

    initUI();
    pack();
    setLocationRelativeTo(owner);
    setResizable(false);
  }

  private void initUI() {
    setLayout(new BorderLayout(0, 5));
    add(createHeaderPanel(), BorderLayout.NORTH);
    add(initDaysPanel(), BorderLayout.CENTER);
    updateCalendar();
  }

  private JPanel initDaysPanel() {
    daysPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    return daysPanel;
  }

  private JPanel createHeaderPanel() {
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 5));

    JButton prevBtn = createNavigationButton("‹", -1);
    JButton nextBtn = createNavigationButton("›", 1);

    monthLabel.setFont(monthLabel.getFont().deriveFont(Font.PLAIN, monthLabel.getFont().getSize() + 2f));

    headerPanel.add(prevBtn, BorderLayout.WEST);
    headerPanel.add(monthLabel, BorderLayout.CENTER);
    headerPanel.add(nextBtn, BorderLayout.EAST);

    return headerPanel;
  }

  private JButton createNavigationButton(String text, int monthOffset) {
    JButton btn = new JButton(text);
    btn.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
    btn.setFocusPainted(false);
    btn.setContentAreaFilled(false);
    btn.setBorderPainted(false);
    btn.addActionListener(e -> {
      currentDateCursor = currentDateCursor.plusMonths(monthOffset);
      updateCalendar();
    });
    return btn;
  }

  private void updateCalendar() {
    daysPanel.removeAll();
    YearMonth yearMonth = YearMonth.from(currentDateCursor);

    updateMonthLabel(yearMonth);
    addDayHeaders();
    addEmptySlots(yearMonth);
    addCalendarDays(yearMonth);

    daysPanel.revalidate();
    daysPanel.repaint();
    pack();
  }

  private void updateMonthLabel(YearMonth yearMonth) {
    monthLabel.setText(yearMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + yearMonth.getYear());
  }

  private void addDayHeaders() {
    Color headerColor = UIManager.getColor("Label.disabledForeground");
    if (headerColor == null) headerColor = Color.GRAY;

    DayOfWeek[] daysOfWeek = {
      DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
      DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
    };

    for (DayOfWeek day : daysOfWeek) {
      String displayName = day.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).substring(0, 1);
      JLabel lbl = new JLabel(displayName);
      lbl.setHorizontalAlignment(SwingConstants.CENTER);
      lbl.setForeground(headerColor);
      lbl.setBorder(BorderFactory.createEmptyBorder(2, 2, 4, 2));
      daysPanel.add(lbl);
    }
  }

  private void addEmptySlots(YearMonth yearMonth) {
    LocalDate firstDayOfMonth = yearMonth.atDay(1);
    int dayOfWeekValue = firstDayOfMonth.getDayOfWeek().getValue();
    int startOffset = dayOfWeekValue % 7;

    for (int i = 0; i < startOffset; i++) {
      daysPanel.add(new JLabel(""));
    }
  }

  private void addCalendarDays(YearMonth yearMonth) {
    Color selectionBg = UIManager.getColor("List.selectionBackground");
    Color selectionFg = UIManager.getColor("List.selectionForeground");
    Color standardBg = UIManager.getColor("Panel.background");

    if (selectionBg == null) {
      selectionBg = Color.BLUE;
    }
    if (selectionFg == null) {
      selectionFg = Color.WHITE;
    }

    int daysInMonth = yearMonth.lengthOfMonth();
    for (int day = 1; day <= daysInMonth; day++) {
      LocalDate date = yearMonth.atDay(day);
      JButton dayBtn = createDayButton(date, selectionBg, selectionFg, standardBg);
      daysPanel.add(dayBtn);
    }
  }

  private JButton createDayButton(LocalDate date, Color selectionBg, Color selectionFg, Color standardBg) {
    JButton dayBtn = new JButton(String.valueOf(date.getDayOfMonth()));
    dayBtn.setFocusPainted(false);
    dayBtn.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
    dayBtn.setOpaque(true);

    if (date.equals(selectedDate)) {
      dayBtn.setBackground(selectionBg);
      dayBtn.setForeground(selectionFg);
      dayBtn.setFont(dayBtn.getFont().deriveFont(Font.BOLD));
    } else {
      dayBtn.setBackground(standardBg);
      if (date.equals(LocalDate.now())) {
        dayBtn.setFont(dayBtn.getFont().deriveFont(Font.BOLD));
      }
    }

    dayBtn.addActionListener(e -> {
      selectedDate = date;
      approved = true;
      dispose();
    });
    return dayBtn;
  }

  public boolean isApproved() {
    return approved;
  }

  public LocalDate getSelectedDate() {
    return selectedDate;
  }
}
