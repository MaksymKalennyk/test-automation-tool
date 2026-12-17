// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import org.w3c.dom.Node;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class NodeNumeratorAlternativeStepUtil {

  public static void setAlternativeStepForIncludeMetadata(int currentStepNumber, Node childNode, int includeTagStepNumber) {
    List<Integer> alternativeStepNumbers = IntStream
      .rangeClosed(includeTagStepNumber + 1, currentStepNumber)
      .boxed()
      .collect(Collectors.toList());
    NodeNumerator.NodeNumberMetadata nodeMetadata = new NodeNumerator.NodeNumberMetadata(
      includeTagStepNumber, currentStepNumber, alternativeStepNumbers);
    childNode.setUserData(NodeNumerator.METADATA_KEY, nodeMetadata, new NodeNumerator.ClonableUserDataHandler());
  }

  public static List<Integer> getAlternativeStepNumbers(Node node, int currentStepNumber, Node parentNode) {
    List<Integer> alternativeStepNumbers = new ArrayList<>();
    if (NodeNumerator.REPEATABLE_TAG_TYPES.contains(parentNode.getNodeName())) {
      //System.out.println("Is inside repeatable tag: " + node.getNodeName());
      String repeatValue = XMLUtil.getNodeAttributeValue(parentNode, "times");
      int repeatCyclesAmount = repeatValue.matches("\\d+") ? Integer.parseInt(repeatValue) : 1;
      int offset = XMLUtil.getChildElements(parentNode).size();
      int alternativeStepNumber = currentStepNumber;
      for (int i = 1; i < repeatCyclesAmount; i++) {
        alternativeStepNumber += offset;
        //System.out.println("Alternative step number for node " + node.getNodeName() + ": " + alternativeStepNumber);
        alternativeStepNumbers.add(alternativeStepNumber);
      }
    }
    return alternativeStepNumbers;
  }

  public static int getBiggestStepNumberBasedOnAlternativeStepNumbers(int currentStepNumber, List<Integer> alternativeStepNumbers) {
    return !alternativeStepNumbers.isEmpty()
           ? alternativeStepNumbers.get(alternativeStepNumbers.size() - 1)
           : currentStepNumber;
  }

}
