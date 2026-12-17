// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.intellij.build

import com.intellij.ide.util.build.BuildOptions
import com.intellij.openapi.util.SystemInfoRt
import com.intellij.util.io.awaitExit
import io.opentelemetry.api.common.AttributeKey
import io.opentelemetry.api.common.Attributes
import io.opentelemetry.api.trace.Span
import kotlinx.collections.immutable.PersistentMap
import org.jetbrains.intellij.build.fus.FeatureUsageStatisticsProperties
import java.nio.file.Path

/**
 * Describes proprietary tools which are used to build the product. Pass the instance of this class to [org.jetbrains.intellij.build.impl.BuildContextImpl.createContext] method.
 */
class ProprietaryBuildTools(
  /**
   * This tool is required to sign files in distribution. If it is null the files won't be signed and OS may show
   * a warning when user tries to run them.
   */
  val signTool: SignTool,

  /**
   * This tool is used to scramble the main product JAR file if [ProductProperties.scrambleMainJar] is `true`
   */
  val scrambleTool: ScrambleTool?,

  /**
   * Describes address and credentials of Mac machine which is used to sign and build *.dmg installer for macOS. If `null` only *.sit
   * archive will be built.
   */
  val macHostProperties: MacHostProperties?,

  /**
   * Describes a server that can be used to download built artifacts to install plugins into IDE
   */
  val artifactsServer: ArtifactsServer?,

  /**
   * Properties required to bundle a default version of feature usage statistics white list into IDE
   */
  val featureUsageStatisticsProperties: List<FeatureUsageStatisticsProperties>?,

  /**
   * Generation of shared indexes and other tasks may require a valid license to run,
   * specify the license server URL to avoid hard-coding any license.
   */
  val licenseServerHost: String?
) {
  companion object {
    val DUMMY = ProprietaryBuildTools(
      signTool = object : SignTool {
        override val signNativeFileMode: SignNativeFileMode
          get() = if (SystemInfoRt.isMac) {
            SignNativeFileMode.ENABLED
          } else {
            SignNativeFileMode.DISABLED
          }

        override suspend fun signFiles(files: List<Path>, context: BuildContext?, options: PersistentMap<String, String>) {
          if (!SystemInfoRt.isMac) {
            return
          }
          for (file in files) {
            val processBuilder = ProcessBuilder(
              "codesign",
              "--verbose",
              "--timestamp",
              "--sign", BuildOptions.getInstance().macSigningKeyId,
              "--options", "runtime",
              "--force",
              "--deep",
              "--no-strict",
              file.toString()
            )

            val process = processBuilder.inheritIO().start()
            val exitCode = process.awaitExit()
            if (exitCode != 0) {
              throw IllegalStateException("Failed to sign file: ${file} (exit code $exitCode)")
            }
            else {
              Span.current().addEvent(
                "Signed file successfully", Attributes.of(
                  AttributeKey.stringKey("file"), file.toString()
                )
              )
            }
          }
        }

        override suspend fun getPresignedLibraryFile(path: String, libName: String, libVersion: String, context: BuildContext): Path? {
          return null
        }

        override suspend fun commandLineClient(context: BuildContext, os: OsFamily, arch: JvmArchitecture): Path? {
          return null
        }
      },
      scrambleTool = null,
      macHostProperties = null,
      artifactsServer = null,
      featureUsageStatisticsProperties = null,
      licenseServerHost = null
    )
  }
}
