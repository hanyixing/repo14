package com.site.blog.my.core.service.impl;

import com.site.blog.my.core.dao.BlogLinkMapper;
import com.site.blog.my.core.entity.BlogLink;
import com.site.blog.my.core.util.PageQueryUtil;
import com.site.blog.my.core.util.PageResult;
import org.junit.jupiter.api.BeforeEach;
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
@DisplayName("LinkServiceImpl Tests")
class LinkServiceImplTest {

    @Mock
    private BlogLinkMapper blogLinkMapper;

    @InjectMocks
    private LinkServiceImpl linkService;

    private BlogLink testLink;

    @BeforeEach
    void setUp() {
        testLink = new BlogLink();
        testLink.setLinkId(1);
        testLink.setLinkType((byte) 0);
        testLink.setLinkName("Test Blog");
        testLink.setLinkUrl("https://test.com");
        testLink.setLinkDescription("A test blog link");
        testLink.setLinkRank(1);
        testLink.setIsDeleted((byte) 0);
    }

    // ==================== getBlogLinkPage ====================

    @Test
    @DisplayName("getBlogLinkPage - returns paginated results")
    void getBlogLinkPage_returnsResults() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("limit", 10);
        PageQueryUtil pageUtil = new PageQueryUtil(params);

        when(blogLinkMapper.findLinkList(any(PageQueryUtil.class))).thenReturn(Arrays.asList(testLink));
        when(blogLinkMapper.getTotalLinks(any(PageQueryUtil.class))).thenReturn(1);

        PageResult result = linkService.getBlogLinkPage(pageUtil);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
        assertEquals(1, result.getList().size());
    }

    @Test
    @DisplayName("getBlogLinkPage - empty results")
    void getBlogLinkPage_empty() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("limit", 10);
        PageQueryUtil pageUtil = new PageQueryUtil(params);

        when(blogLinkMapper.findLinkList(any(PageQueryUtil.class))).thenReturn(Collections.emptyList());
        when(blogLinkMapper.getTotalLinks(any(PageQueryUtil.class))).thenReturn(0);

        PageResult result = linkService.getBlogLinkPage(pageUtil);

        assertNotNull(result);
        assertEquals(0, result.getTotalCount());
    }

    // ==================== getTotalLinks ====================

    @Test
    @DisplayName("getTotalLinks - returns count")
    void getTotalLinks_returnsCount() {
        when(blogLinkMapper.getTotalLinks(null)).thenReturn(15);

        int total = linkService.getTotalLinks();

        assertEquals(15, total);
    }

    // ==================== saveLink ====================

    @Test
    @DisplayName("saveLink - success")
    void saveLink_success() {
        when(blogLinkMapper.insertSelective(any(BlogLink.class))).thenReturn(1);

        Boolean result = linkService.saveLink(testLink);

        assertTrue(result);
        verify(blogLinkMapper).insertSelective(testLink);
    }

    @Test
    @DisplayName("saveLink - failure returns false")
    void saveLink_failure() {
        when(blogLinkMapper.insertSelective(any(BlogLink.class))).thenReturn(0);

        Boolean result = linkService.saveLink(testLink);

        assertFalse(result);
    }

    // ==================== selectById ====================

    @Test
    @DisplayName("selectById - found returns link")
    void selectById_found() {
        when(blogLinkMapper.selectByPrimaryKey(1)).thenReturn(testLink);

        BlogLink result = linkService.selectById(1);

        assertNotNull(result);
        assertEquals("Test Blog", result.getLinkName());
        assertEquals("https://test.com", result.getLinkUrl());
    }

    @Test
    @DisplayName("selectById - not found returns null")
    void selectById_notFound() {
        when(blogLinkMapper.selectByPrimaryKey(999)).thenReturn(null);

        BlogLink result = linkService.selectById(999);

        assertNull(result);
    }

    // ==================== updateLink ====================

    @Test
    @DisplayName("updateLink - success")
    void updateLink_success() {
        testLink.setLinkName("Updated Blog");
        when(blogLinkMapper.updateByPrimaryKeySelective(any(BlogLink.class))).thenReturn(1);

        Boolean result = linkService.updateLink(testLink);

        assertTrue(result);
        verify(blogLinkMapper).updateByPrimaryKeySelective(testLink);
    }

    @Test
    @DisplayName("updateLink - failure returns false")
    void updateLink_failure() {
        when(blogLinkMapper.updateByPrimaryKeySelective(any(BlogLink.class))).thenReturn(0);

        Boolean result = linkService.updateLink(testLink);

        assertFalse(result);
    }

    // ==================== deleteBatch ====================

    @Test
    @DisplayName("deleteBatch - success")
    void deleteBatch_success() {
        Integer[] ids = {1, 2, 3};
        when(blogLinkMapper.deleteBatch(ids)).thenReturn(3);

        Boolean result = linkService.deleteBatch(ids);

        assertTrue(result);
        verify(blogLinkMapper).deleteBatch(ids);
    }

    @Test
    @DisplayName("deleteBatch - failure returns false")
    void deleteBatch_failure() {
        Integer[] ids = {1};
        when(blogLinkMapper.deleteBatch(ids)).thenReturn(0);

        Boolean result = linkService.deleteBatch(ids);

        assertFalse(result);
    }

    // ==================== getLinksForLinkPage ====================

    @Test
    @DisplayName("getLinksForLinkPage - groups links by type")
    void getLinksForLinkPage_groupsByType() {
        BlogLink link1 = new BlogLink();
        link1.setLinkId(1);
        link1.setLinkType((byte) 0);
        link1.setLinkName("Link A");

        BlogLink link2 = new BlogLink();
        link2.setLinkId(2);
        link2.setLinkType((byte) 1);
        link2.setLinkName("Link B");

        BlogLink link3 = new BlogLink();
        link3.setLinkId(3);
        link3.setLinkType((byte) 0);
        link3.setLinkName("Link C");

        when(blogLinkMapper.findLinkList(null)).thenReturn(Arrays.asList(link1, link2, link3));

        Map<Byte, List<BlogLink>> result = linkService.getLinksForLinkPage();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(2, result.get((byte) 0).size());
        assertEquals(1, result.get((byte) 1).size());
    }

    @Test
    @DisplayName("getLinksForLinkPage - empty list returns null")
    void getLinksForLinkPage_empty() {
        when(blogLinkMapper.findLinkList(null)).thenReturn(Collections.emptyList());

        Map<Byte, List<BlogLink>> result = linkService.getLinksForLinkPage();

        assertNull(result);
    }

    @Test
    @DisplayName("getLinksForLinkPage - null list returns null")
    void getLinksForLinkPage_null() {
        when(blogLinkMapper.findLinkList(null)).thenReturn(null);

        Map<Byte, List<BlogLink>> result = linkService.getLinksForLinkPage();

        assertNull(result);
    }

    @Test
    @DisplayName("getLinksForLinkPage - single type grouping")
    void getLinksForLinkPage_singleType() {
        BlogLink link1 = new BlogLink();
        link1.setLinkType((byte) 2);
        link1.setLinkName("Site A");

        BlogLink link2 = new BlogLink();
        link2.setLinkType((byte) 2);
        link2.setLinkName("Site B");

        when(blogLinkMapper.findLinkList(null)).thenReturn(Arrays.asList(link1, link2));

        Map<Byte, List<BlogLink>> result = linkService.getLinksForLinkPage();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(2, result.get((byte) 2).size());
    }
}
