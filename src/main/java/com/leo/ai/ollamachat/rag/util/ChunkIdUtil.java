package com.leo.ai.ollamachat.rag.util;

public class ChunkIdUtil {

    public static String build(String sourceType, String sourceId, Integer chunkIndex) {
        return sourceType + ":" + sourceId + ":" + chunkIndex;
    }

    public static String fromDb(Long id) {
        return "DB:" + id + ":0";
    }

    public static String fromWeb(String url, int chunkIndex) {
        return "WEB:" + url + ":" + chunkIndex;
    }

    public static String fromPdf(String fileName, int chunkIndex) {
        return "PDF:" + fileName + ":" + chunkIndex;
    }

    public static String fromCache(String key) {
        return "CACHE:" + key;
    }
}
