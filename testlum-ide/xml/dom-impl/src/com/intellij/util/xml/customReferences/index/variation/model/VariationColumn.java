// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index.variation.model;

import com.intellij.openapi.vfs.VirtualFile;

public record VariationColumn(VirtualFile csvFile, String name, int headerOffset, int length) {

}
