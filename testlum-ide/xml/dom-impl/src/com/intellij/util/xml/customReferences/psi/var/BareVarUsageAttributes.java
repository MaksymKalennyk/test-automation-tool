// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.var;

import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;

import java.util.List;

/**
 * Attribute locations whose value is a var usage without {{ }} wrapping,
 * e.g. <var><path fromVar="someVar" .../></var>.
 */
public final class BareVarUsageAttributes {

  public record BareUsageLocation(String attributeName, String tagName, String parentTagName) {}

  public static final List<BareUsageLocation> LOCATIONS = List.of(
    new BareUsageLocation(
      TestlumAttributeNamesBundle.message("fromVar.attribute"),
      TestlumNodeNamesBundle.message("node.path"),
      TestlumNodeNamesBundle.message("node.var"))
  );

  private BareVarUsageAttributes() {}

  public static boolean isBareUsageAttribute(final XmlAttribute attribute) {
    XmlTag tag = attribute.getParent();
    if (tag == null) {
      return false;
    }
    XmlTag parentTag = tag.getParentTag();
    for (BareUsageLocation loc : LOCATIONS) {
      if (loc.attributeName().equals(attribute.getName()) && loc.tagName().equals(tag.getLocalName())
          && (parentTag != null && loc.parentTagName().equals(parentTag.getLocalName()))) {
        return true;
      }
    }
    return false;
  }
}