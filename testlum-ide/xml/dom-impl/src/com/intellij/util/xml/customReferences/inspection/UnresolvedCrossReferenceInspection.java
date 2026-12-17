// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.inspection;

import com.intellij.codeInspection.LocalInspectionTool;
import com.intellij.codeInspection.ProblemHighlightType;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.openapi.project.DumbService;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.XmlElementVisitor;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlTag;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;
import com.intellij.util.xml.customReferences.index.locator.LocatorDeclarationIndexUtil;
import com.intellij.util.xml.customReferences.util.CrossReferenceXmlUtil;
import com.intellij.util.xml.customReferences.index.XmlDeclarationIndexUtil;
import org.jetbrains.annotations.NotNull;

// TODO: Write some description for this inspection
public class UnresolvedCrossReferenceInspection extends LocalInspectionTool {

  @Override
  public @NotNull String getDisplayName() {
    return "Unresolved XML Cross-Reference";
  }

  @Override
  public @NotNull String getGroupDisplayName() {
    return "XML Cross-References";
  }

  @Override
  public boolean isEnabledByDefault() {
    return true;
  }

  @Override
  public PsiElementVisitor buildVisitor(ProblemsHolder holder, boolean isOnTheFly) {
    return new CrossRefereneceXmlElementVisitor(holder);
  }

  static class CrossRefereneceXmlElementVisitor extends XmlElementVisitor {
    private final ProblemsHolder problemsHolder;

    CrossRefereneceXmlElementVisitor(ProblemsHolder problemsHolder) {
      this.problemsHolder = problemsHolder;
    }

    @Override
    public void visitXmlAttributeValue(@NotNull XmlAttributeValue value) {
      if (DumbService.isDumb(value.getProject())) {
        return;
      }
      String identifier = value.getValue();
      if (identifier.isBlank() || identifier.contains("{{") || isIgnoredAttribute(value)) {
        return;
      }
      XmlCrossReferenceType type = XmlDeclarationIndexUtil.detectUsageType(value);
      if (type == null) {
        return;
      }
      resolveDeclaration(value, type, identifier);
    }

    /**
     * Attempts to resolve the cross-reference declaration for the given attribute value and registers
     * an error if no matching declaration is found.
     * <p>
     * When the scenario tag has a known mapping to a specific config tag (via {@link CrossReferenceXmlUtil#getConfigXmlName}),
     * the search is narrowed to declarations under that config tag only. This covers most integration
     * scenario tags (e.g. {@code query} → {@code postgres}, {@code rest} → {@code http}).
     * <p>
     * For scenario tags without a specific mapping (e.g. {@code migrate}, which can reference any
     * integration type), the search falls back to scanning declarations across all known config tags.
     *
     * @param value      the attribute value element containing the integration alias being referenced
     * @param type       the cross-reference type used to scope the index search
     * @param identifier the alias string being resolved (e.g. {@code "DEFAULT"})
     */
    private void resolveDeclaration(final XmlAttributeValue value, final XmlCrossReferenceType type, final String identifier) {
      XmlAttributeValue declaration = null;
      if (value.getParent() instanceof XmlAttribute attr) {
        XmlTag tag = attr.getParent();
        if (tag != null) {
          String configXmlName = CrossReferenceXmlUtil.getConfigXmlName(tag.getLocalName());
          if (configXmlName != null) {
            declaration = XmlDeclarationIndexUtil.findDeclaration(value.getProject(), type, configXmlName, identifier);
          } else {
            declaration = XmlDeclarationIndexUtil.findDeclaration(value.getProject(), type, identifier);
          }
        }
      }
      if (declaration == null) {
        problemsHolder.registerProblem(value, type.getDisplayName() + " '" + identifier + "' not found", ProblemHighlightType.ERROR);
      }
    }

    private static boolean isIgnoredAttribute(final XmlAttributeValue value) {
      return value.getParent() instanceof XmlAttribute attr && LocatorDeclarationIndexUtil.LOCATOR_ACCEPTED_ATTRS.contains(attr.getLocalName());
    }
  }
}