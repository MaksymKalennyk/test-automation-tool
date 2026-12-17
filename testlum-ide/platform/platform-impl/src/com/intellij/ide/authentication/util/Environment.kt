// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.util

enum class Environment {

  DEV, PROD, LOCAL;

  companion object {
    fun fromEnv(value: String?): Environment =
      when (value?.lowercase()) {
        "dev" -> DEV
        "prod" -> PROD
        "local" -> LOCAL
        else -> DEV
      }
  }

}