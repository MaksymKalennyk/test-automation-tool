// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util.var;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.xml.customReferences.psi.var.VarDeclaringTags;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Resolves which <var name> declarations are visible from a given usage, included
 * <include> tag. This is a PSI-like login of the {@code VariableParser}
 * <p>
 * Some rules:
 * - Document order visibility. In the scenario-file,
 *  a <var> declaration or an <include> is visible only if it appears
 *  before the usage.
 * - Once we have an include into another file, all of its declarations
 *  and all of its includes are considered.
 */
public final class VarScopeResolver {

  private static final String NAME_ATTR = TestlumAttributeNamesBundle.message("attribute.name");
  private static final String INCLUDE_TAG = TestlumNodeNamesBundle.message("node.include");
  private static final String SCENARIO_ATTR = TestlumAttributeNamesBundle.message("attribute.scenario");

  private VarScopeResolver() {}

  /**
   * Resolves a var identifier to its declaration element, visible from the given usage offset.
   *
   * @param project     the project
   * @param identifier  the var name
   * @param activeFile  the XML scenario file containing the usage
   * @param usageOffset text offset of the usage; declarations/includes
   *                    after this offset are not visible.
   * @return the matching <var> name attribute value, or null
   */
  public static XmlAttributeValue resolve(final Project project, final String identifier,
                                          final XmlFile activeFile, final int usageOffset) {
    if (project == null || identifier == null || identifier.isBlank() || activeFile == null) {
      return null;
    }
    Set<String> visited = new HashSet<>();
    return resolveInScenario(project, identifier, activeFile, usageOffset, visited);
  }

  /**
   * Collects all var identifiers visible from the usage.
   */
  public static List<String> collectVisible(final Project project, final XmlFile activeFile, final int usageOffset) {
    if (project == null || activeFile == null) {
      return List.of();
    }
    List<String> out = new ArrayList<>();
    Set<String> visited = new HashSet<>();
    collectInScenario(project, activeFile, usageOffset, visited, out);
    return out;
  }

  private static XmlAttributeValue resolveInScenario(final Project project, final String identifier,
                                                     final XmlFile file, final int usageOffset,
                                                     final Set<String> visited) {
    VirtualFile vf = file.getVirtualFile();
    if (vf != null && !visited.add(vf.getPath())) {
      return null;
    }
    XmlTag root = file.getRootTag();
    if (root == null) {
      return null;
    }
    // 1) Declarations in this file
    for (XmlTag varTag : getVarDeclarations(root)) {
      if (usageOffset >= 0 && !isBefore(varTag, usageOffset)) {
        continue;
      }
      XmlAttribute nameAttr = varTag.getAttribute(NAME_ATTR);
      if (nameAttr != null && identifier.equals(nameAttr.getValue())) {
        return nameAttr.getValueElement();
      }
    }
    // 2) Follow includes
    for (XmlTag includeTag : findTagsByName(root, INCLUDE_TAG)) {
      if (usageOffset >= 0 && !isBefore(includeTag, usageOffset)) {
        continue;
      }
      XmlFile includedFile = resolveIncludedFile(project, includeTag);
      if (includedFile != null) {
        XmlAttributeValue found = resolveInScenario(project, identifier, includedFile, -1, visited);
        if (found != null) {
          return found;
        }
      }
    }
    return null;
  }

  private static List<XmlTag> getVarDeclarations(final XmlTag root) {
    List<XmlTag> result = new ArrayList<>();
    VarDeclaringTags.TAG_NAMES.forEach(tagName -> result.addAll(findTagsByName(root, tagName)));
    return result;
  }

  private static void collectInScenario(final Project project, final XmlFile file, final int usageOffset,
                                        final Set<String> visited, final List<String> out) {
    VirtualFile vf = file.getVirtualFile();
    if (vf != null && !visited.add(vf.getPath())) {
      return;
    }
    XmlTag root = file.getRootTag();
    if (root == null) {
      return;
    }
    for (XmlTag varTag : getVarDeclarations(root)) {
      if (usageOffset >= 0 && !isBefore(varTag, usageOffset)) {
        continue;
      }
      XmlAttribute nameAttr = varTag.getAttribute(NAME_ATTR);
      String name = nameAttr != null ? nameAttr.getValue() : null;
      if (name != null && !name.isEmpty()) {
        out.add(name);
      }
    }
    for (XmlTag includeTag : findTagsByName(root, INCLUDE_TAG)) {
      if (usageOffset >= 0 && !isBefore(includeTag, usageOffset)) {
        continue;
      }
      XmlFile includedFile = resolveIncludedFile(project, includeTag);
      if (includedFile != null) {
        collectInScenario(project, includedFile, -1, visited, out);
      }
    }
  }

  /**
   * Maps <include scenario="X"/> to its {@link XmlFile}
   */
  public static XmlFile resolveIncludedFile(final Project project, final XmlTag includeTag) {
    String scenarioPath = includeTag.getAttributeValue(SCENARIO_ATTR);
    if (scenarioPath == null || scenarioPath.isBlank()) {
      return null;
    }
    String fullyQualifiedScenarioPath = FileUtils.getFullyQualifiedScenarioPath(scenarioPath);
    VirtualFile included = VirtualFileManager.getInstance().findFileByNioPath(Path.of(fullyQualifiedScenarioPath));
    if (included == null || included.isDirectory()) {
      return null;
    }
    PsiFile psiFile = PsiManager.getInstance(project).findFile(included);
    return psiFile instanceof XmlFile xmlFile ? xmlFile : null;
  }

  private static boolean isBefore(final XmlTag tag, final int usageOffset) {
    return tag.getTextRange().getStartOffset() < usageOffset;
  }

  public static List<XmlTag> findTagsByName(final XmlTag root, final String localName) {
    List<XmlTag> result = new ArrayList<>();
    collectTags(root, localName, result);
    return result;
  }

  private static void collectTags(final XmlTag tag, final String localName, final List<XmlTag> out) {
    for (XmlTag child : tag.getSubTags()) {
      if (localName.equals(child.getLocalName())) {
        out.add(child);
      }
      collectTags(child, localName, out);
    }
  }
}
