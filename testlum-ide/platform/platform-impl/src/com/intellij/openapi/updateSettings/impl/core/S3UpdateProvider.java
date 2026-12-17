// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.updateSettings.impl.core;

import org.jetbrains.annotations.NotNull;
import software.amazon.awssdk.auth.credentials.*;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CommonPrefix;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;


import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static java.lang.Math.max;

public final class S3UpdateProvider implements UpdateProvider {
  private final String bucket;
  private final String keyPrefix;
  private final String changeLogName;
  private final String artifactPrefix;
  private final S3Client s3;
  private final S3Presigner presigner;
  private final Duration presignTtl = Duration.ofMinutes(45);
  private static final String AWS_ACCESS_KEY_ID = "AKIAQUV3CEHHGO3NPPUE";
  private static final String AWS_SECRET_ACCESS_KEY = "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";

  private static AwsCredentialsProvider auth() {
    return StaticCredentialsProvider.create(
      AwsBasicCredentials.create(AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY)
    );
  }

  public S3UpdateProvider(@NotNull String bucket,
                          @NotNull Region region,
                          @NotNull String changeLogName,
                          @NotNull String artifactPrefix,
                          @NotNull String keyPrefix) {
    this.bucket = bucket;
    this.keyPrefix = keyPrefix.isEmpty() || keyPrefix.endsWith("/") ? keyPrefix : keyPrefix + "/";
    this.changeLogName = changeLogName;
    this.artifactPrefix = artifactPrefix;

    AwsCredentialsProvider keys = auth();
    this.s3 = S3Client.builder().region(region).credentialsProvider(keys).build();
    this.presigner = S3Presigner.builder().region(region).credentialsProvider(keys).build();
  }

  @Override
  public @NotNull List<String> listVersions() {
    List<String> versions = new ArrayList<>();
    ListObjectsV2Response resp = s3.listObjectsV2(ListObjectsV2Request.builder()
                                                    .bucket(bucket)
                                                    .prefix(keyPrefix)
                                                    .delimiter("/")
                                                    .build());
    for (CommonPrefix cp : resp.commonPrefixes()) {
      String dir = cp.prefix();
      String v = dir.substring(keyPrefix.length()).replace("/", "").trim();
      if (!v.isEmpty() && Character.isDigit(v.charAt(0))) {
        versions.add(v);
      }
    }
    versions.sort(this::compareVersions);
    return versions;
  }

  @Override
  public @NotNull ReleaseInfo getRelease(@NotNull String version) {
    String arch = System.getProperty("os.arch", "").toLowerCase();
    boolean arm = arch.contains("aarch64") || arch.contains("arm64");
    String file = artifactPrefix + version + (arm ? "-aarch64.dmg" : ".dmg");

    String artifactKey = keyPrefix + version + "/" + file;
    String changelogKey = keyPrefix + version + "/" + changeLogName;

    URL artifactUrl = presign(artifactKey);
    URL changelogUrl = presign(changelogKey);

    return new ReleaseInfo(version, changelogUrl.toString(), artifactUrl.toString());
  }

  private URL presign(String key) {
    var get = GetObjectRequest.builder().bucket(bucket).key(key).build();
    var req = GetObjectPresignRequest.builder()
      .signatureDuration(presignTtl)
      .getObjectRequest(get)
      .build();
    return presigner.presignGetObject(req).url();
  }

  private int compareVersions(String a, String b) {
    String[] as = a.split("\\."), bs = b.split("\\.");
    int len = max(as.length, bs.length);
    for (int i = 0; i < len; i++) {
      int ai = i < as.length ? Integer.parseInt(as[i]) : 0;
      int bi = i < bs.length ? Integer.parseInt(bs[i]) : 0;
      if (ai != bi) return Integer.compare(ai, bi);
    }
    return 0;
  }
}

