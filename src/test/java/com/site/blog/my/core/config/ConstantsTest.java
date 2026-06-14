package com.site.blog.my.core.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Constants Tests")
class ConstantsTest {

    @Test
    @DisplayName("FILE_UPLOAD_DIC constant is correctly defined")
    void fileUploadDic_isCorrect() {
        assertEquals("/opt/deploy/upload/", Constants.FILE_UPLOAD_DIC);
    }

    @Test
    @DisplayName("FILE_UPLOAD_DIC is not null or empty")
    void fileUploadDic_notNullOrEmpty() {
        assertNotNull(Constants.FILE_UPLOAD_DIC);
        assertFalse(Constants.FILE_UPLOAD_DIC.isEmpty());
    }

    @Test
    @DisplayName("FILE_UPLOAD_DIC ends with slash")
    void fileUploadDic_endsWithSlash() {
        assertTrue(Constants.FILE_UPLOAD_DIC.endsWith("/"));
    }
}
