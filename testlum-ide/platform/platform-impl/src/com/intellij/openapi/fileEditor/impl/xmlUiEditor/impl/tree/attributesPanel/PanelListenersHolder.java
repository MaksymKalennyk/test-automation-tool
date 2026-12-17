// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel;

import javax.swing.*;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PanelListenersHolder {

  private final Map<Document, List<DocumentListener>> documentListeners = new HashMap<>();
  private final Map<Component, List<MouseListener>> mouseListeners = new HashMap<>();
  private final Map<JComboBox, List<ActionListener>> actionListeners = new HashMap<>();
  private final Map<AbstractButton, List<ChangeListener>> buttonChangeListeners = new HashMap<>();
  private final Map<JSpinner, List<ChangeListener>> spinnerChangeListeners = new HashMap<>();

  private final List<Map>
    allListenerMaps = List.of(documentListeners, mouseListeners, actionListeners, buttonChangeListeners, spinnerChangeListeners);

  private final List<Runnable> runnableRemove = List.of(
    () -> documentListeners.forEach((document, listeners) -> listeners.forEach(document::removeDocumentListener)),
    () -> mouseListeners.forEach((component, listeners) -> listeners.forEach(component::removeMouseListener)),
    () -> actionListeners.forEach((component, listeners) -> listeners.forEach(component::removeActionListener)),
    () -> buttonChangeListeners.forEach((button, listeners) -> listeners.forEach(button::removeChangeListener)),
    () -> spinnerChangeListeners.forEach((spinner, listeners) -> listeners.forEach(spinner::removeChangeListener))
  );

  public void addDocumentListener(Document document, DocumentListener documentListener){
    documentListeners.putIfAbsent(document, new ArrayList<>());
    documentListeners.get(document).add(documentListener);
  }

  public void addMouseListener(Component component, MouseListener mouseListener){
    mouseListeners.putIfAbsent(component, new ArrayList<>());
    mouseListeners.get(component).add(mouseListener);
  }

  public void addActionListener(JComboBox component, ActionListener actionListener){
    actionListeners.putIfAbsent(component, new ArrayList<>());
    actionListeners.get(component).add(actionListener);
  }

  public void addChangeListener(AbstractButton button, ChangeListener changeListener){
    buttonChangeListeners.putIfAbsent(button, new ArrayList<>());
    buttonChangeListeners.get(button).add(changeListener);
  }

  public void addChangeListener(JSpinner spinner, ChangeListener changeListener){
    spinnerChangeListeners.putIfAbsent(spinner, new ArrayList<>());
    spinnerChangeListeners.get(spinner).add(changeListener);
  }

  public void deregisterAllListeners(){
    runnableRemove.forEach(Runnable::run);
    allListenerMaps.forEach(Map::clear);
  }

}
