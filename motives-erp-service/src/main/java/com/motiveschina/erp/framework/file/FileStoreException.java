package com.motiveschina.erp.framework.file;

import java.io.IOException;

public class FileStoreException extends IOException {
    public FileStoreException() {
    }

    public FileStoreException(String message) {
        super(message);
    }

    public FileStoreException(String message, Throwable cause) {
        super(message, cause);
    }

    public FileStoreException(Throwable cause) {
        super(cause);
    }
}
