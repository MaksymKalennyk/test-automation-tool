// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.relation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * This marker annotation is used to forbid adding of child nodes
 * to Xml Preview Tree's node via Drag-n-Drop action if an XML tag
 * represented by this Xml Preview Tree's node can have only one
 * child tag among different types of its child tags which is defined
 * by an appropriate XSD Schema
 * <p>
 * For example, tag {@code <image>} can have only one child tag
 * and its child tag could be either of type {@code <fullScreen>}
 * or {@code <picture>} or {@code <part>}.
 * <p>
 * Below is a fragment of a proper XSD Schema:
 * <pre> {@code
 * <x:complexType name="image">
 *    <x:complexContent>
 *        <x:extension base="tns:abstractUiCommand">
 *            <x:choice>
 *                <x:element name="fullScreen" type="tns:webFullScreen"/>
 *                <x:element name="picture" type="tns:picture"/>
 *                <x:element name="part" type="tns:part"/>
 *            </x:choice>
 *            <x:attribute name="file" type="tns:imageExtension" use="required"/>
 *            <x:attribute name="highlightDifference" type="x:boolean" default="false"/>
 *        </x:extension>
 *    </x:complexContent>
 * </x:complexType>
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Choice {
}
