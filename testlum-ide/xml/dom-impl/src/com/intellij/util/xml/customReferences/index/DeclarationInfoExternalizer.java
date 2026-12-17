// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index;

import com.intellij.util.io.DataExternalizer;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class DeclarationInfoExternalizer implements DataExternalizer<DeclarationInfo> {

  public static final DeclarationInfoExternalizer INSTANCE = new DeclarationInfoExternalizer();

  private DeclarationInfoExternalizer() {}

  @Override
  public void save(DataOutput out, DeclarationInfo value) throws IOException {
    out.writeUTF(value.getTypeId());
    out.writeUTF(value.getIdentifier());
    out.writeUTF(value.getTagName());
    out.writeUTF(value.getAttributeName());
  }

  @Override
  public DeclarationInfo read(DataInput in) throws IOException {
    return new DeclarationInfo(in.readUTF(), in.readUTF(), in.readUTF(), in.readUTF()
    );
  }
}
