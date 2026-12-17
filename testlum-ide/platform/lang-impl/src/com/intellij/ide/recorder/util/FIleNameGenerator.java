// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.util;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class FIleNameGenerator {

    public static String generateFileName(String url) {
        String sanitizedUrl = url.replaceFirst("^(http[s]?://www\\.|http[s]?://|www\\.)", "");
        sanitizedUrl = sanitizedUrl.replaceAll("[^a-zA-Z0-9_]+", "_");
        if (sanitizedUrl.length() > 100) {
            return "/" + hashUrl(url) + sanitizedUrl.substring(0, 10) + ".xml";
        }
        return "/" + sanitizedUrl + ".xml";
    }

    private static String hashUrl(String url) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(url.getBytes());
            BigInteger number = new BigInteger(1, hashBytes);
            return number.toString(16);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return "error_hashing_url";
        }
    }

}
