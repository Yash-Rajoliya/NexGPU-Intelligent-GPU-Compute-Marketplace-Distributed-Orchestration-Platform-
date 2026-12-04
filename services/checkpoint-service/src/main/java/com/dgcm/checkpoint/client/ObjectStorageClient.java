package com.dgcm.checkpoint.client;

public interface ObjectStorageClient {

    void put(String objectKey, byte[] content, String checksumSha256);

    byte[] get(String objectKey);

    void delete(String objectKey);
}