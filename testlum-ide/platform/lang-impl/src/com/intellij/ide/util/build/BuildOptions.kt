package com.intellij.ide.util.build

import com.intellij.ide.authentication.util.BuildOptionsDelegate
import com.intellij.ide.authentication.util.Environment
import com.intellij.openapi.application.ApplicationManager
import java.util.Properties

class BuildOptions : BuildOptionsDelegate {

  private val props: Properties = Properties().apply {
    BuildOptions::class.java.getResourceAsStream("/build_config.properties")?.use { load(it) }
  }

  companion object {
    private val standaloneInstance by lazy { BuildOptions() }
    @JvmStatic
    fun getInstance(): BuildOptionsDelegate {
      val application = ApplicationManager.getApplication()
      if (application != null) {
        return application.getService(BuildOptionsDelegate::class.java) ?: standaloneInstance
      }
      return standaloneInstance
    }
  }

  override val macSigningKeyId: String = props.getProperty("MAC_SIGNING_KEY_ID", "")
  override val profile: Environment = Environment.fromEnv(props.getProperty("ENVIRONMENT", "dev"))
  override val needToSign: Boolean = parseBoolean(props.getProperty("DO_NEED_TO_SIGN", "false"))
  override val enableTestingTools: Boolean = parseBoolean(props.getProperty("ENABLE_TESTING_TOOLS", "true"))
  override val testlumWebsiteBackendBaseUrl = parseTestlumBackendBaseUrl(profile)
  override val recorderProjectLocation: String = props.getProperty("RECORDER_PROJECT_LOCATION", "")
  override val testlumIDEProjectLocation: String = props.getProperty("TESTLUM_IDE_PROJECT_LOCATION", "")
  override val testlumWebsiteApiKeyHeaderValue: String = parseTestlumApiKey(profile)
  override val testlumWebsiteApiEncryptionKey: String = parseTestlumApiEncryptionKey(profile)
  override val testlumFrontendSecretKey: String = parseTestlumFrontendSecretKey(profile)
  override val testlumFrontendInitVector: String = parseTestlumFrontendInitVector(profile)
  override val testlumFrontendBaseUrl: String = parseTestlumFrontendBaseUrl(profile)
  override val s3UpdateBucket: String = parseS3UpdateBucket(profile)

  private fun parseBoolean(value: String?): Boolean =
    when (value?.lowercase()) {
      "true", "t", "yes", "y" -> true
      "false", "f", "no", "n" -> false
      else -> false
    }

  private fun parseTestlumBackendBaseUrl(value: Environment): String =
    when (value) {
      Environment.DEV -> "https://api-dev.testlum.com/api/v1"
      Environment.PROD -> "https://api.testlum.com/api/v1"
      Environment.LOCAL -> "http://localhost:8074/api/v1"
    }

  private fun parseTestlumApiKey(value: Environment): String =
    when (value) {
      Environment.DEV -> "TcWwhN2pholsCPHStkp6qBlKK8ZYi3ZmEAN"
      Environment.PROD -> "vq1SQc10VTcWwhN2pholsCPHStwVk1v9kp6qBlKK8ZYi3ZmEAN1V29mq8c3b0"
      Environment.LOCAL -> "testlum-api-key"
    }

  private fun parseTestlumApiEncryptionKey(value: Environment): String =
    when (value) {
      Environment.DEV -> "xT9fG6kL1zBqV2Np"
      Environment.PROD -> "xT9fG6kL1zBqV2Np"
      Environment.LOCAL -> "xT9fG6kL1zBqV2Np"
    }

  private fun parseTestlumFrontendSecretKey(profile: Environment): String =
    when (profile) {
      Environment.DEV -> "C49Ah9cMZQhrzZpu4NGJBA=="
      Environment.PROD -> "3xdXMSO87BAcGqPqeVoQ8g=="
      Environment.LOCAL -> "MBfjHpEH4dAWmW8jsGzYqA=="
    }

  private fun parseTestlumFrontendInitVector(profile: Environment): String =
    when (profile) {
      Environment.DEV -> "9Ym+CSVEfJMfPH6E7exEmw=="
      Environment.PROD -> "PNYGZhsAoSH5cXngRDg6mg==e"
      Environment.LOCAL -> "QbRZFBV23tkCBMG6oII4ZA=="
    }

  private fun parseTestlumFrontendBaseUrl(profile: Environment): String =
    when (profile) {
      Environment.DEV -> "https://dev.testlum.com"
      Environment.PROD -> "https://testlum.com"
      Environment.LOCAL -> "http://localhost:8080"
    }

  private fun parseS3UpdateBucket(profile: Environment): String =
    when (profile) {
      Environment.DEV -> "testlum-build"
      Environment.PROD -> "testlum-build-prod"
      Environment.LOCAL -> "testlum-build"
    }

}
