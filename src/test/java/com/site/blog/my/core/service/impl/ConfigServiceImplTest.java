package com.site.blog.my.core.service.impl;

import com.site.blog.my.core.dao.BlogConfigMapper;
import com.site.blog.my.core.entity.BlogConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * ConfigServiceImpl 单元测试：覆盖系统配置的更新(存在/不存在)，
 * 以及读取所有配置时对空值回退默认值、保留已有值的逻辑。
 */
@ExtendWith(MockitoExtension.class)
public class ConfigServiceImplTest {

    @Mock
    private BlogConfigMapper configMapper;

    @InjectMocks
    private ConfigServiceImpl configService;

    // ---------- updateConfig ----------

    @Test
    public void updateConfig_whenConfigExists_updatesValueAndTimestamp() {
        BlogConfig config = new BlogConfig();
        config.setConfigName("websiteName");
        config.setConfigValue("old");
        when(configMapper.selectByPrimaryKey("websiteName")).thenReturn(config);
        when(configMapper.updateByPrimaryKeySelective(config)).thenReturn(1);

        int rows = configService.updateConfig("websiteName", "新站点名");

        assertEquals(1, rows);
        assertEquals("新站点名", config.getConfigValue());
        assertNotNull(config.getUpdateTime());
    }

    @Test
    public void updateConfig_whenConfigNotExists_returnsZero() {
        when(configMapper.selectByPrimaryKey("missing")).thenReturn(null);

        int rows = configService.updateConfig("missing", "value");

        assertEquals(0, rows);
        verify(configMapper, never()).updateByPrimaryKeySelective(any());
    }

    // ---------- getAllConfigs ----------

    @Test
    public void getAllConfigs_whenValueBlank_fallsBackToDefault() {
        BlogConfig websiteName = new BlogConfig();
        websiteName.setConfigName("websiteName");
        websiteName.setConfigValue(""); // 空值应回退默认

        BlogConfig footerICP = new BlogConfig();
        footerICP.setConfigName("footerICP");
        footerICP.setConfigValue("");

        when(configMapper.selectAll()).thenReturn(Arrays.asList(websiteName, footerICP));

        Map<String, String> result = configService.getAllConfigs();

        assertEquals(ConfigServiceImpl.websiteName, result.get("websiteName"));
        assertEquals(ConfigServiceImpl.footerICP, result.get("footerICP"));
    }

    @Test
    public void getAllConfigs_whenValuePresent_retainsValue() {
        BlogConfig websiteName = new BlogConfig();
        websiteName.setConfigName("websiteName");
        websiteName.setConfigValue("我的博客");

        BlogConfig yourName = new BlogConfig();
        yourName.setConfigName("yourName");
        yourName.setConfigValue("张三");

        when(configMapper.selectAll()).thenReturn(Arrays.asList(websiteName, yourName));

        Map<String, String> result = configService.getAllConfigs();

        assertEquals("我的博客", result.get("websiteName"));
        assertEquals("张三", result.get("yourName"));
    }
}
