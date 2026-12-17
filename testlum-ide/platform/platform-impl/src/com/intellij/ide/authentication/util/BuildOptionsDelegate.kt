// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.util

interface BuildOptionsDelegate {

  val testlumFrontendBaseUrl: String
  val macSigningKeyId: String
  val profile: Environment
  val needToSign: Boolean
  val enableTestingTools: Boolean
  val testlumWebsiteBackendBaseUrl: String
  val recorderProjectLocation: String
  val testlumIDEProjectLocation: String
  val testlumWebsiteApiKeyHeaderValue: String
  val testlumWebsiteApiEncryptionKey: String
  val testlumFrontendSecretKey: String
  val testlumFrontendInitVector: String
  val s3UpdateBucket: String
}