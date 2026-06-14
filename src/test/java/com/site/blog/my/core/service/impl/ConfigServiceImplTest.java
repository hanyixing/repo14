package com.site.blog.my.core.service.impl;

import com.site.blog.my.core.dao.BlogConfigMapper;
import com.site.blog.my.core.entity.BlogConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ConfigServiceImpl Tests")
class ConfigServiceImplTest {

    @Mock
    private BlogConfigMapper configMapper;

    @InjectMocks
    private ConfigServiceImpl configService;

    // ==================== updateConfig ====================

    @Test
    @DisplayName("updateConfig - existing config updated successfully")
    void updateConfig_existingConfig() {
        BlogConfig config = new BlogConfig();
        config.setConfigName("websiteName");
        config.setConfigValue("Old Name");
        when(configMapper.selectByPrimaryKey("websiteName")).thenReturn(config);
        when(configMapper.updateByPrimaryKeySelective(any(BlogConfig.class))).thenReturn(1);

        int result = configService.updateConfig("websiteName", "New Name");

        assertEquals(1, result);
        assertEquals("New Name", config.getConfigValue());
        assertNotNull(config.getUpdateTime());
        verify(configMapper).updateByPrimaryKeySelective(config);
    }

    @Test
    @DisplayName("updateConfig - non-existing config returns 0")
    void updateConfig_nonExisting() {
        when(configMapper.selectByPrimaryKey("nonexistent")).thenReturn(null);

        int result = configService.updateConfig("nonexistent", "value");

        assertEquals(0, result);
        verify(configMapper, never()).updateByPrimaryKeySelective(any());
    }

    // ==================== getAllConfigs ====================

    @Test
    @DisplayName("getAllConfigs - returns all configs with values")
    void getAllConfigs_withValues() {
        List<BlogConfig> configs = new ArrayList<>();
        configs.add(createConfig("websiteName", "My Blog"));
        configs.add(createConfig("websiteDescription", "A great blog"));
        configs.add(createConfig("websiteLogo", "/img/logo.png"));
        configs.add(createConfig("websiteIcon", "/img/icon.png"));
        configs.add(createConfig("yourAvatar", "/img/avatar.png"));
        configs.add(createConfig("yourEmail", "test@test.com"));
        configs.add(createConfig("yourName", "Tester"));
        configs.add(createConfig("footerAbout", "About me"));
        configs.add(createConfig("footerICP", "ICP-123"));
        configs.add(createConfig("footerCopyRight", "(c) 2024"));
        configs.add(createConfig("footerPoweredBy", "Blog"));
        configs.add(createConfig("footerPoweredByURL", "https://blog.com"));
        when(configMapper.selectAll()).thenReturn(configs);

        Map<String, String> result = configService.getAllConfigs();

        assertNotNull(result);
        assertEquals("My Blog", result.get("websiteName"));
        assertEquals("A great blog", result.get("websiteDescription"));
        assertEquals("test@test.com", result.get("yourEmail"));
    }

    @Test
    @DisplayName("getAllConfigs - empty values fallback to defaults")
    void getAllConfigs_emptyValuesFallbackToDefaults() {
        List<BlogConfig> configs = new ArrayList<>();
        configs.add(createConfig("websiteName", ""));
        configs.add(createConfig("websiteDescription", ""));
        configs.add(createConfig("websiteLogo", ""));
        configs.add(createConfig("websiteIcon", ""));
        configs.add(createConfig("yourAvatar", ""));
        configs.add(createConfig("yourEmail", ""));
        configs.add(createConfig("yourName", ""));
        configs.add(createConfig("footerAbout", ""));
        configs.add(createConfig("footerICP", ""));
        configs.add(createConfig("footerCopyRight", ""));
        configs.add(createConfig("footerPoweredBy", ""));
        configs.add(createConfig("footerPoweredByURL", ""));
        when(configMapper.selectAll()).thenReturn(configs);

        Map<String, String> result = configService.getAllConfigs();

        assertEquals(ConfigServiceImpl.websiteName, result.get("websiteName"));
        assertEquals(ConfigServiceImpl.websiteDescription, result.get("websiteDescription"));
        assertEquals(ConfigServiceImpl.websiteLogo, result.get("websiteLogo"));
        assertEquals(ConfigServiceImpl.websiteIcon, result.get("websiteIcon"));
        assertEquals(ConfigServiceImpl.yourAvatar, result.get("yourAvatar"));
        assertEquals(ConfigServiceImpl.yourEmail, result.get("yourEmail"));
        assertEquals(ConfigServiceImpl.yourName, result.get("yourName"));
        assertEquals(ConfigServiceImpl.footerAbout, result.get("footerAbout"));
        assertEquals(ConfigServiceImpl.footerICP, result.get("footerICP"));
        assertEquals(ConfigServiceImpl.footerCopyRight, result.get("footerCopyRight"));
        assertEquals(ConfigServiceImpl.footerPoweredBy, result.get("footerPoweredBy"));
        assertEquals(ConfigServiceImpl.footerPoweredByURL, result.get("footerPoweredByURL"));
    }

    @Test
    @DisplayName("getAllConfigs - partial configs only defaults for empty")
    void getAllConfigs_partialConfigs() {
        List<BlogConfig> configs = new ArrayList<>();
        configs.add(createConfig("websiteName", "Custom Name"));
        configs.add(createConfig("websiteDescription", ""));
        when(configMapper.selectAll()).thenReturn(configs);

        Map<String, String> result = configService.getAllConfigs();

        assertEquals("Custom Name", result.get("websiteName"));
        assertEquals(ConfigServiceImpl.websiteDescription, result.get("websiteDescription"));
    }

    @Test
    @DisplayName("getAllConfigs - empty list returns empty map")
    void getAllConfigs_emptyList() {
        when(configMapper.selectAll()).thenReturn(Collections.emptyList());

        Map<String, String> result = configService.getAllConfigs();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== Constants verification ====================

    @Test
    @DisplayName("ConfigServiceImpl default constants are correctly defined")
    void defaultConstants() {
        assertEquals("personal blog", ConfigServiceImpl.websiteName);
        assertNotNull(ConfigServiceImpl.websiteDescription);
        assertEquals("/admin/dist/img/logo2.png", ConfigServiceImpl.websiteLogo);
        assertEquals("/admin/dist/img/favicon.png", ConfigServiceImpl.websiteIcon);
        assertEquals("/admin/dist/img/13.png", ConfigServiceImpl.yourAvatar);
        assertEquals("2449207463@qq.com", ConfigServiceImpl.yourEmail);
        assertEquals("\u5341\u4E09", ConfigServiceImpl.yourName);
    }

    private BlogConfig createConfig(String name, String value) {
        BlogConfig config = new BlogConfig();
        config.setConfigName(name);
        config.setConfigValue(value);
        return config;
    }
}
