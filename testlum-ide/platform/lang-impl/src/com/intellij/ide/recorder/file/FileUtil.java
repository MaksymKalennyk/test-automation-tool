// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.file;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.WriteAction;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.Writer;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class FileUtil {

  public static boolean deleteFile(final String filePathFromProjectBaseDir) {
    String projectBaseDir = FolderExtractor.getInstance().getProjectBaseDir();
    File fileToDelete = new File(projectBaseDir + filePathFromProjectBaseDir);
    if (fileToDelete.exists()) {
      return fileToDelete.delete() && fileToDelete.getParentFile().delete();
    }
    return true;
  }

  public static String getFileChecksum(final String filePathFromResourcesFolder) {
    String projectBaseDir = FolderExtractor.getInstance().getProjectBaseDir();
    try (FileInputStream fileInput = new FileInputStream(projectBaseDir + filePathFromResourcesFolder)) {
      MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");

      byte[] dataBytes = new byte[1024];

      int bytesRead;

      while ((bytesRead = fileInput.read(dataBytes)) != -1) {
        messageDigest.update(dataBytes, 0, bytesRead);
      }

      byte[] digestBytes = messageDigest.digest();

      BigInteger bigInt = new BigInteger(1, digestBytes);

      return bigInt.toString(16);
    }
    catch (NoSuchAlgorithmException | IOException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Writes a content from {@code writer} to {@code file} using Virtual File System (VFS) API
   * to prevent inconsistent state which happens if user modifies file via IDE editor and at
   * the same time this file is modified via any external process (e.g. via Testlum Recorder).
   * <p>
   * Write action for virtual file is synchronously performed inside Event Dispatch Thread (EDT)
   * in spite of that this method is invoked from common thread (which is running for ServerRunner).
   * Synchronous invocation is required because due to formatting several write actions is fired one
   * by one. Otherwise, firing them asynchronously could lead to unpredictable result of the file content.
   * <p>
   * For more details see <a href="https://plugins.jetbrains.com/docs/intellij/threading-model.html">Threading Model | Intellij SDK</a>
   *
   * @param file   File to which write action should be performed. The file must be existing.
   * @param writer Writer instance which contains content to be written to {@code file}
   * @throws IllegalArgumentException if provided {@code file} does not exist
   */
  public static void writeToFileUsingVFS(File file, Writer writer) {
    try {
      writer.flush();
    }
    catch (IOException e) {
      e.printStackTrace();
    }
    writeToFileUsingVFS(file, writer.toString());
  }

  /**
   * String-based overload of {@link #writeToFileUsingVFS(File, Writer)}. Prefer this
   * when the caller already has the final content as a String — it avoids wrapping
   * in a {@link java.io.StringWriter} just to satisfy the older signature.
   */
  public static void writeToFileUsingVFS(File file, String content) {
    LocalFileSystem fileSystem = LocalFileSystem.getInstance();
    VirtualFile virtualFile = fileSystem.refreshAndFindFileByIoFile(file);
    if (virtualFile == null) {
      throw new IllegalArgumentException("Can't find file: " + file.getAbsolutePath());
    }
    ApplicationManager.getApplication().invokeAndWait(() -> {
      WriteAction.run(() -> {
        try {
          virtualFile.setBinaryContent(content.getBytes(StandardCharsets.UTF_8));
        }
        catch (IOException e) {
          e.printStackTrace();
        }
      });
    });
  }
}
