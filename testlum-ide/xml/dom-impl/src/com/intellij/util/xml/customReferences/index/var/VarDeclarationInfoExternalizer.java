// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index.var;

import com.intellij.util.io.DataExternalizer;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public final class VarDeclarationInfoExternalizer implements DataExternalizer<VarDeclarationInfo> {

  public static final VarDeclarationInfoExternalizer INSTANCE = new VarDeclarationInfoExternalizer();

  private VarDeclarationInfoExternalizer() {}

  @Override
  public void save(DataOutput out, VarDeclarationInfo value) throws IOException {
    out.writeUTF(value.getIdentifier());
  }

  @Override
  public VarDeclarationInfo read(DataInput in) throws IOException {
    return new VarDeclarationInfo(in.readUTF());
  }
}
