package com.fezor.backend.utils;

import java.net.URI;
import java.net.URL;
import java.security.SecureRandom;
import java.util.Locale;

public class Utils {
    private static final String ALPHANUM = "0123456789abcdefghijklmnopqrstuvwxyz";
    private static final SecureRandom RND = new SecureRandom();

    public static String generateId(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUM.charAt(RND.nextInt(ALPHANUM.length())));
        }
        return sb.toString();
    }

    public static boolean containsIgnoreCase(String haystack, String needle) {
        if (haystack == null || needle == null) return false;
        return haystack.toLowerCase(Locale.ROOT).contains(needle.toLowerCase(Locale.ROOT));
    }

    public static String normalizeBase(String url) {
        try {
            URL u = new URL(url);
            String protocol = u.getProtocol();
            String host = u.getHost();
            int port = u.getPort();
            String path = u.getPath();
            if (path == null || path.isEmpty()) path = "/";
            if (!path.endsWith("/")) path = path + "/";
            URI uri = new URI(protocol, null, host, port, path, null, null);
            return uri.toString();
        } catch (Exception e) {
            // best-effort fallback
            if (!url.endsWith("/")) return url + "/";
            return url;
        }
    }

    public static String normalizeUrl(String url) {
        try {
            URL u = new URL(url);
            String protocol = u.getProtocol();
            String host = u.getHost();
            int port = u.getPort();
            String path = u.getPath();
            if (path == null || path.isEmpty()) path = "/";
            String query = u.getQuery();
            URI uri = new URI(protocol, null, host, port, path, query, null);
            return uri.toString();
        } catch (Exception e) {
            return url;
        }
    }

    public static boolean isUnderBase(String candidate, String base) {
        try {
            URI baseUri = new URI(base);
            URI candUri = new URI(candidate);
            // Compare scheme and host (and port)
            if (equalIgnoreNull(baseUri.getScheme(), candUri.getScheme())) return false;
            if (equalIgnoreNull(baseUri.getHost(), candUri.getHost())) return false;
            int basePort = baseUri.getPort() == -1 ? baseUri.toURL().getDefaultPort() : baseUri.getPort();
            int candPort = candUri.getPort() == -1 ? candUri.toURL().getDefaultPort() : candUri.getPort();
            if (basePort != candPort) return false;
            // path: candidate must start with base path
            String basePath = baseUri.getPath();
            if (basePath == null || basePath.isEmpty()) basePath = "/";
            String candPath = candUri.getPath();
            if (candPath == null) candPath = "/";
            return candPath.startsWith(basePath);
        } catch (Exception e) {
            return candidate.startsWith(base);
        }
    }

    private static boolean equalIgnoreNull(String a, String b) {
        if (a == null && b == null) return false;
        if (a == null || b == null) return true;
        return !a.equalsIgnoreCase(b);
    }
}
