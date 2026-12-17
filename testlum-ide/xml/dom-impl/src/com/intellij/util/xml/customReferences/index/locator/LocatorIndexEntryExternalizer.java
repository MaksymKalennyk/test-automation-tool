// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index.locator;

import com.intellij.util.io.DataExternalizer;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class LocatorIndexEntryExternalizer implements DataExternalizer<LocatorIndexEntry> {

  public static final LocatorIndexEntryExternalizer INSTANCE = new LocatorIndexEntryExternalizer();

  private LocatorIndexEntryExternalizer() {}

  @Override
  public void save(final DataOutput out, final LocatorIndexEntry value) throws IOException {
    out.writeUTF(value.getType().name());
    out.writeUTF(value.getLocatorId() != null ? value.getLocatorId() : "");
    out.writeUTF(value.getFileName());
    out.writeUTF(value.getComponentName() != null ? value.getComponentName() : "");
    out.writeUTF(value.getDirType());
  }

  @Override
  public LocatorIndexEntry read(final DataInput in) throws IOException {
    LocatorIndexEntry.Type type = LocatorIndexEntry.Type.valueOf(in.readUTF());
    String locatorId = in.readUTF();
    String fileName = in.readUTF();
    String componentName = in.readUTF();
    String dirType = in.readUTF();
    return new LocatorIndexEntry(
      type, locatorId.isEmpty() ? null : locatorId,
      fileName, componentName.isEmpty() ? null : componentName, dirType);
  }
}
