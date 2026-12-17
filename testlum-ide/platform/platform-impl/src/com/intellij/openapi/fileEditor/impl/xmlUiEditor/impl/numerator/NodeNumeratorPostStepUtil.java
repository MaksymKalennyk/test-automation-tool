// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.numeration.PostStepShift;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.strategy.PostStepShiftStrategy;
import org.w3c.dom.Node;

public final class NodeNumeratorPostStepUtil {

  public static boolean hasPostStepShift(Class<?> tagClass) {
    return tagClass.isAnnotationPresent(PostStepShift.class);
  }

  public static int applyPostStepShift(Class<?> tagClass, Node node) {
    Class<? extends PostStepShiftStrategy> strategyClass = tagClass.getAnnotation(PostStepShift.class).strategy();
    try {
      PostStepShiftStrategy strategy = strategyClass.getDeclaredConstructor().newInstance();
      int incrementBy = strategy.getPostStepShift(node);
      //System.out.printf("Tag %s has been post incremented by %d%n", node.getNodeName(), incrementBy);
      return incrementBy;
    } catch (Exception e){
      //System.err.printf("Cannot post shift tag %s - error in strategy class %s%n",
      //                  node.getNodeName(), strategyClass.getName());
      e.printStackTrace();
    }
    return 0;
  }

}
