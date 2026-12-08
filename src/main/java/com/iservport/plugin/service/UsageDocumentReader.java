package com.iservport.plugin.service;

/** Storage integration seam. Read by the already authorized ordinary Storage ID, outside a transaction.
 * Implementations retain the original immutable bytes/version; callers verify SHA-256 on every read.
 * Missing reader disables imports, without disabling unrelated application startup. */
public interface UsageDocumentReader {
    byte[] read(String storageId);
}
