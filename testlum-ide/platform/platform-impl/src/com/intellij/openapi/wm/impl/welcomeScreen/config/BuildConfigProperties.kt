package com.intellij.openapi.wm.impl.welcomeScreen.config

import java.util.Properties

object BuildConfigProperties {

  private val props: Properties = Properties().apply {
    BuildConfigProperties::class.java.getResourceAsStream("/build_config.properties")?.use { load(it) }
  }

  val macSigningKeyId: String = props.getProperty("MAC_SIGNING_KEY_ID", "")
  val profile: Environment = Environment.fromEnv(props.getProperty("ENVIRONMENT", "dev"))
  val needToSign: Boolean = parseBoolean(props.getProperty("DO_NEED_TO_SIGN", "false"))
  val enableTestingTools: Boolean = parseBoolean(props.getProperty("ENABLE_TESTING_TOOLS", "true"))
  val testlumWebsiteBackendBaseUrl = parseTestlumBackendBaseUrl(profile)
  val recorderProjectLocation: String = props.getProperty("RECORDER_PROJECT_LOCATION", "")
  val testlumIDEProjectLocation: String = props.getProperty("TESTLUM_IDE_PROJECT_LOCATION", "")
  val testlumWebsiteApiKeyHeaderValue: String = parseTestlumApiKey(profile)
  val testlumWebsiteApiEncryptionKey: String = parseTestlumApiEncryptionKey(profile)
  val testlumFrontendSecretKey: String = parseTestlumFrontendSecretKey(profile)
  val testlumFrontendInitVector: String = parseTestlumFrontendInitVector(profile)
  val testlumFrontendBaseUrl: String = parseTestlumFrontendBaseUrl(profile)
  val s3UpdateBucket: String = parseS3UpdateBucket(profile)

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
      Environment.PROD -> "PNYGZhsAoSH5cXngRDg6mg=="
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