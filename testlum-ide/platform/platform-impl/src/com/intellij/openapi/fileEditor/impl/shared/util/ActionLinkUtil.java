// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.util;

import com.intellij.icons.AllIcons;
import com.intellij.ui.components.ActionLink;

import javax.swing.*;
import java.awt.*;

public class ActionLinkUtil {

  public static ActionLink createPlusButtonActionLink(Action addLocatorAction) {
    ActionLink addLocatorLink = new ActionLink(addLocatorAction);
    addLocatorLink.setForeground(new Color(253, 131, 0));
    addLocatorLink.setIcon(AllIcons.Testlum.Icons.Plus_icon);
    return addLocatorLink;
  }

}
