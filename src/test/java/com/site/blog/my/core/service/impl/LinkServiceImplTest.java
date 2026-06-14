package com.site.blog.my.core.service.impl;

import com.site.blog.my.core.dao.BlogLinkMapper;
import com.site.blog.my.core.entity.BlogLink;
import com.site.blog.my.core.util.PageQueryUtil;
import com.site.blog.my.core.util.PageResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * LinkServiceImpl 单元测试：覆盖友情链接的新增、修改、删除、单条查询，
 * 以及友链页面按链接类型(linkType)分组的状态管理逻辑。
 */
@ExtendWith(MockitoExtension.class)
public class LinkServiceImplTest {

    @Mock
    private BlogLinkMapper blogLinkMapper;

    @InjectMocks
    private LinkServiceImpl linkService;

    private BlogLink buildLink(Integer id, byte type) {
        BlogLink link = new BlogLink();
        link.setLinkId(id);
        link.setLinkType(type);
        link.setLinkName("name" + id);
        link.setLinkUrl("http://example.com/" + id);
        return link;
    }

    // ---------- 增删改查 ----------

    @Test
    public void saveLink_whenInserted_returnsTrue() {
        BlogLink link = buildLink(1, (byte) 0);
        when(blogLinkMapper.insertSelective(link)).thenReturn(1);
        assertTrue(linkService.saveLink(link));
    }

    @Test
    public void saveLink_whenNotInserted_returnsFalse() {
        BlogLink link = buildLink(1, (byte) 0);
        when(blogLinkMapper.insertSelective(link)).thenReturn(0);
        assertFalse(linkService.saveLink(link));
    }

    @Test
    public void selectById_delegatesToMapper() {
        BlogLink link = buildLink(5, (byte) 1);
        when(blogLinkMapper.selectByPrimaryKey(5)).thenReturn(link);
        assertSame(link, linkService.selectById(5));
    }

    @Test
    public void updateLink_whenUpdated_returnsTrue() {
        BlogLink link = buildLink(1, (byte) 0);
        when(blogLinkMapper.updateByPrimaryKeySelective(link)).thenReturn(1);
        assertTrue(linkService.updateLink(link));
    }

    @Test
    public void updateLink_whenNotUpdated_returnsFalse() {
        BlogLink link = buildLink(1, (byte) 0);
        when(blogLinkMapper.updateByPrimaryKeySelective(link)).thenReturn(0);
        assertFalse(linkService.updateLink(link));
    }

    @Test
    public void deleteBatch_whenDeleted_returnsTrue() {
        Integer[] ids = {1, 2};
        when(blogLinkMapper.deleteBatch(ids)).thenReturn(2);
        assertTrue(linkService.deleteBatch(ids));
    }

    @Test
    public void deleteBatch_whenNothingDeleted_returnsFalse() {
        Integer[] ids = {1, 2};
        when(blogLinkMapper.deleteBatch(ids)).thenReturn(0);
        assertFalse(linkService.deleteBatch(ids));
    }

    @Test
    public void getTotalLinks_delegatesToMapper() {
        when(blogLinkMapper.getTotalLinks(null)).thenReturn(6);
        assertEquals(6, linkService.getTotalLinks());
    }

    @Test
    public void getBlogLinkPage_buildsPageResult() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("limit", 10);
        PageQueryUtil pageUtil = new PageQueryUtil(params);
        List<BlogLink> links = Arrays.asList(buildLink(1, (byte) 0));

        when(blogLinkMapper.findLinkList(pageUtil)).thenReturn(links);
        when(blogLinkMapper.getTotalLinks(pageUtil)).thenReturn(1);

        PageResult result = linkService.getBlogLinkPage(pageUtil);

        assertEquals(1, result.getTotalCount());
        assertEquals(links, result.getList());
    }

    // ---------- 友链分组 ----------

    @Test
    public void getLinksForLinkPage_groupsByLinkType() {
        List<BlogLink> links = Arrays.asList(
                buildLink(1, (byte) 0),
                buildLink(2, (byte) 0),
                buildLink(3, (byte) 1));
        when(blogLinkMapper.findLinkList(null)).thenReturn(links);

        Map<Byte, List<BlogLink>> result = linkService.getLinksForLinkPage();

        assertEquals(2, result.size());
        assertEquals(2, result.get((byte) 0).size());
        assertEquals(1, result.get((byte) 1).size());
    }

    @Test
    public void getLinksForLinkPage_whenNoLinks_returnsNull() {
        when(blogLinkMapper.findLinkList(null)).thenReturn(Collections.emptyList());
        assertNull(linkService.getLinksForLinkPage());
    }

    @Test
    public void getLinksForLinkPage_whenMapperReturnsNull_returnsNull() {
        when(blogLinkMapper.findLinkList(any())).thenReturn(null);
        assertNull(linkService.getLinksForLinkPage());
    }
}
