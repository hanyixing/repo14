package com.site.blog.my.core.service.impl;

import com.site.blog.my.core.controller.vo.BlogDetailVO;
import com.site.blog.my.core.controller.vo.SimpleBlogListVO;
import com.site.blog.my.core.dao.*;
import com.site.blog.my.core.entity.Blog;
import com.site.blog.my.core.entity.BlogCategory;
import com.site.blog.my.core.entity.BlogTag;
import com.site.blog.my.core.entity.BlogTagRelation;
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
@DisplayName("BlogServiceImpl Tests")
class BlogServiceImplTest {

    @Mock
    private BlogMapper blogMapper;
    @Mock
    private BlogCategoryMapper categoryMapper;
    @Mock
    private BlogTagMapper tagMapper;
    @Mock
    private BlogTagRelationMapper blogTagRelationMapper;
    @Mock
    private BlogCommentMapper blogCommentMapper;

    @InjectMocks
    private BlogServiceImpl blogService;

    private Blog testBlog;
    private BlogCategory testCategory;
    private BlogTag testTag;

    @BeforeEach
    void setUp() {
        testBlog = new Blog();
        testBlog.setBlogId(1L);
        testBlog.setBlogTitle("Test Article");
        testBlog.setBlogSubUrl("test-article");
        testBlog.setBlogCoverImage("/img/cover.png");
        testBlog.setBlogCategoryId(1);
        testBlog.setBlogTags("java,spring");
        testBlog.setBlogStatus((byte) 1);
        testBlog.setBlogViews(100L);
        testBlog.setEnableComment((byte) 1);
        testBlog.setBlogContent("# Hello\nThis is a test article");

        testCategory = new BlogCategory();
        testCategory.setCategoryId(1);
        testCategory.setCategoryName("Java");
        testCategory.setCategoryIcon("/icon/java.png");
        testCategory.setCategoryRank(5);

        testTag = new BlogTag();
        testTag.setTagId(1);
        testTag.setTagName("java");
    }

    // ==================== saveBlog ====================

    @Test
    @DisplayName("saveBlog - success with existing category and new tags")
    void saveBlog_successWithExistingCategoryAndNewTags() {
        when(categoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);
        when(tagMapper.selectByTagName("java")).thenReturn(null);
        when(tagMapper.selectByTagName("spring")).thenReturn(null);
        when(blogMapper.insertSelective(any(Blog.class))).thenReturn(1);
        when(tagMapper.batchInsertBlogTag(anyList())).thenReturn(2);
        when(categoryMapper.updateByPrimaryKeySelective(any(BlogCategory.class))).thenReturn(1);
        when(blogTagRelationMapper.batchInsert(anyList())).thenReturn(2);

        String result = blogService.saveBlog(testBlog);

        assertEquals("success", result);
        assertEquals("Java", testBlog.getBlogCategoryName());
        verify(blogMapper).insertSelective(testBlog);
        verify(tagMapper).batchInsertBlogTag(anyList());
        verify(blogTagRelationMapper).batchInsert(anyList());
    }

    @Test
    @DisplayName("saveBlog - success with existing tags")
    void saveBlog_successWithExistingTags() {
        BlogTag springTag = new BlogTag();
        springTag.setTagId(2);
        springTag.setTagName("spring");

        when(categoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);
        when(tagMapper.selectByTagName("java")).thenReturn(testTag);
        when(tagMapper.selectByTagName("spring")).thenReturn(springTag);
        when(blogMapper.insertSelective(any(Blog.class))).thenReturn(1);
        when(categoryMapper.updateByPrimaryKeySelective(any(BlogCategory.class))).thenReturn(1);
        when(blogTagRelationMapper.batchInsert(anyList())).thenReturn(2);

        String result = blogService.saveBlog(testBlog);

        assertEquals("success", result);
        verify(tagMapper, never()).batchInsertBlogTag(anyList());
    }

    @Test
    @DisplayName("saveBlog - null category defaults to default category")
    void saveBlog_nullCategoryDefaultsToDefault() {
        testBlog.setBlogCategoryId(999);
        when(categoryMapper.selectByPrimaryKey(999)).thenReturn(null);
        when(tagMapper.selectByTagName("java")).thenReturn(testTag);
        when(tagMapper.selectByTagName("spring")).thenReturn(null);
        when(blogMapper.insertSelective(any(Blog.class))).thenReturn(1);
        when(blogTagRelationMapper.batchInsert(anyList())).thenReturn(2);

        String result = blogService.saveBlog(testBlog);

        assertEquals("success", result);
        assertEquals(0, (int) testBlog.getBlogCategoryId());
        assertEquals("\u9ED8\u8BA4\u5206\u7C7B", testBlog.getBlogCategoryName());
    }

    @Test
    @DisplayName("saveBlog - tag limit exceeded returns error")
    void saveBlog_tagLimitExceeded() {
        testBlog.setBlogTags("a,b,c,d,e,f,g");
        when(categoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);

        String result = blogService.saveBlog(testBlog);

        assertEquals("\u6807\u7B7E\u6570\u91CF\u9650\u5236\u4E3A6", result);
        verify(blogMapper, never()).insertSelective(any());
    }

    @Test
    @DisplayName("saveBlog - insert failure returns error")
    void saveBlog_insertFailure() {
        when(categoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);
        when(blogMapper.insertSelective(any(Blog.class))).thenReturn(0);

        String result = blogService.saveBlog(testBlog);

        assertEquals("\u4FDD\u5B58\u5931\u8D25", result);
    }

    @Test
    @DisplayName("saveBlog - category rank incremented on save")
    void saveBlog_categoryRankIncremented() {
        when(categoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);
        when(tagMapper.selectByTagName("java")).thenReturn(testTag);
        when(tagMapper.selectByTagName("spring")).thenReturn(null);
        when(blogMapper.insertSelective(any(Blog.class))).thenReturn(1);
        when(categoryMapper.updateByPrimaryKeySelective(any(BlogCategory.class))).thenReturn(1);
        when(blogTagRelationMapper.batchInsert(anyList())).thenReturn(2);

        blogService.saveBlog(testBlog);

        assertEquals(6, (int) testCategory.getCategoryRank());
        verify(categoryMapper).updateByPrimaryKeySelective(testCategory);
    }

    // ==================== updateBlog ====================

    @Test
    @DisplayName("updateBlog - success with existing category")
    void updateBlog_success() {
        Blog existingBlog = new Blog();
        existingBlog.setBlogId(1L);
        existingBlog.setBlogTitle("Old Title");

        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(existingBlog);
        when(categoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);
        when(tagMapper.selectByTagName("java")).thenReturn(testTag);
        when(tagMapper.selectByTagName("spring")).thenReturn(null);
        when(categoryMapper.updateByPrimaryKeySelective(any(BlogCategory.class))).thenReturn(1);
        when(blogTagRelationMapper.deleteByBlogId(1L)).thenReturn(2);
        when(blogTagRelationMapper.batchInsert(anyList())).thenReturn(2);
        when(blogMapper.updateByPrimaryKeySelective(any(Blog.class))).thenReturn(1);

        String result = blogService.updateBlog(testBlog);

        assertEquals("success", result);
        assertEquals("Test Article", existingBlog.getBlogTitle());
        verify(blogTagRelationMapper).deleteByBlogId(1L);
    }

    @Test
    @DisplayName("updateBlog - blog not found returns error")
    void updateBlog_blogNotFound() {
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(null);

        String result = blogService.updateBlog(testBlog);

        assertEquals("\u6570\u636E\u4E0D\u5B58\u5728", result);
    }

    @Test
    @DisplayName("updateBlog - tag limit exceeded returns error")
    void updateBlog_tagLimitExceeded() {
        testBlog.setBlogTags("a,b,c,d,e,f,g");
        Blog existingBlog = new Blog();
        existingBlog.setBlogId(1L);
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(existingBlog);
        when(categoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);

        String result = blogService.updateBlog(testBlog);

        assertEquals("\u6807\u7B7E\u6570\u91CF\u9650\u5236\u4E3A6", result);
    }

    @Test
    @DisplayName("updateBlog - null category defaults to default")
    void updateBlog_nullCategoryDefaults() {
        testBlog.setBlogCategoryId(999);
        Blog existingBlog = new Blog();
        existingBlog.setBlogId(1L);
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(existingBlog);
        when(categoryMapper.selectByPrimaryKey(999)).thenReturn(null);
        when(tagMapper.selectByTagName("java")).thenReturn(testTag);
        when(tagMapper.selectByTagName("spring")).thenReturn(null);
        when(blogTagRelationMapper.deleteByBlogId(1L)).thenReturn(0);
        when(blogTagRelationMapper.batchInsert(anyList())).thenReturn(2);
        when(blogMapper.updateByPrimaryKeySelective(any(Blog.class))).thenReturn(1);

        String result = blogService.updateBlog(testBlog);

        assertEquals("success", result);
        assertEquals(0, (int) existingBlog.getBlogCategoryId());
        assertEquals("\u9ED8\u8BA4\u5206\u7C7B", existingBlog.getBlogCategoryName());
    }

    @Test
    @DisplayName("updateBlog - update failure returns error")
    void updateBlog_updateFailure() {
        Blog existingBlog = new Blog();
        existingBlog.setBlogId(1L);
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(existingBlog);
        when(categoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);
        when(tagMapper.selectByTagName("java")).thenReturn(testTag);
        when(tagMapper.selectByTagName("spring")).thenReturn(null);
        when(categoryMapper.updateByPrimaryKeySelective(any())).thenReturn(1);
        when(blogTagRelationMapper.deleteByBlogId(1L)).thenReturn(0);
        when(blogTagRelationMapper.batchInsert(anyList())).thenReturn(2);
        when(blogMapper.updateByPrimaryKeySelective(any(Blog.class))).thenReturn(0);

        String result = blogService.updateBlog(testBlog);

        assertEquals("\u4FEE\u6539\u5931\u8D25", result);
    }

    // ==================== getBlogsPage ====================

    @Test
    @DisplayName("getBlogsPage - returns paginated results")
    void getBlogsPage_returnsResults() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("limit", 10);
        PageQueryUtil pageUtil = new PageQueryUtil(params);

        List<Blog> blogList = Arrays.asList(testBlog);
        when(blogMapper.findBlogList(any(PageQueryUtil.class))).thenReturn(blogList);
        when(blogMapper.getTotalBlogs(any(PageQueryUtil.class))).thenReturn(1);

        PageResult result = blogService.getBlogsPage(pageUtil);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
        assertEquals(1, result.getList().size());
    }

    // ==================== deleteBatch ====================

    @Test
    @DisplayName("deleteBatch - success")
    void deleteBatch_success() {
        Integer[] ids = {1, 2, 3};
        when(blogMapper.deleteBatch(ids)).thenReturn(3);

        Boolean result = blogService.deleteBatch(ids);

        assertTrue(result);
        verify(blogMapper).deleteBatch(ids);
    }

    @Test
    @DisplayName("deleteBatch - failure returns false")
    void deleteBatch_failure() {
        Integer[] ids = {1};
        when(blogMapper.deleteBatch(ids)).thenReturn(0);

        Boolean result = blogService.deleteBatch(ids);

        assertFalse(result);
    }

    // ==================== getTotalBlogs ====================

    @Test
    @DisplayName("getTotalBlogs - returns count")
    void getTotalBlogs_returnsCount() {
        when(blogMapper.getTotalBlogs(null)).thenReturn(42);

        int total = blogService.getTotalBlogs();

        assertEquals(42, total);
    }

    // ==================== getBlogById ====================

    @Test
    @DisplayName("getBlogById - returns blog")
    void getBlogById_returnsBlog() {
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(testBlog);

        Blog result = blogService.getBlogById(1L);

        assertNotNull(result);
        assertEquals("Test Article", result.getBlogTitle());
    }

    @Test
    @DisplayName("getBlogById - not found returns null")
    void getBlogById_notFound() {
        when(blogMapper.selectByPrimaryKey(99L)).thenReturn(null);

        Blog result = blogService.getBlogById(99L);

        assertNull(result);
    }

    // ==================== getBlogsForIndexPage ====================

    @Test
    @DisplayName("getBlogsForIndexPage - returns published blogs")
    void getBlogsForIndexPage_returnsPublished() {
        when(blogMapper.findBlogList(any(PageQueryUtil.class))).thenReturn(Arrays.asList(testBlog));
        when(blogMapper.getTotalBlogs(any(PageQueryUtil.class))).thenReturn(1);
        when(categoryMapper.selectByCategoryIds(anyList())).thenReturn(Arrays.asList(testCategory));

        PageResult result = blogService.getBlogsForIndexPage(1);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
    }

    // ==================== getBlogListForIndexPage ====================

    @Test
    @DisplayName("getBlogListForIndexPage - most clicked")
    void getBlogListForIndexPage_mostClicked() {
        when(blogMapper.findBlogListByType(0, 9)).thenReturn(Arrays.asList(testBlog));

        List<SimpleBlogListVO> result = blogService.getBlogListForIndexPage(0);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Article", result.get(0).getBlogTitle());
    }

    @Test
    @DisplayName("getBlogListForIndexPage - empty list")
    void getBlogListForIndexPage_empty() {
        when(blogMapper.findBlogListByType(1, 9)).thenReturn(Collections.emptyList());

        List<SimpleBlogListVO> result = blogService.getBlogListForIndexPage(1);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== getBlogDetail ====================

    @Test
    @DisplayName("getBlogDetail - published blog returns detail with HTML content")
    void getBlogDetail_published() {
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(testBlog);
        when(blogMapper.updateByPrimaryKey(any(Blog.class))).thenReturn(1);
        when(categoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);
        when(blogCommentMapper.getTotalBlogComments(anyMap())).thenReturn(5);

        BlogDetailVO result = blogService.getBlogDetail(1L);

        assertNotNull(result);
        assertEquals("Test Article", result.getBlogTitle());
        assertNotNull(result.getBlogContent());
        assertTrue(result.getBlogContent().contains("<h1>"));
        assertEquals(5, (int) result.getCommentCount());
        verify(blogMapper).updateByPrimaryKey(any(Blog.class));
    }

    @Test
    @DisplayName("getBlogDetail - draft blog returns null")
    void getBlogDetail_draft() {
        testBlog.setBlogStatus((byte) 0);
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(testBlog);

        BlogDetailVO result = blogService.getBlogDetail(1L);

        assertNull(result);
        verify(blogMapper, never()).updateByPrimaryKey(any());
    }

    @Test
    @DisplayName("getBlogDetail - not found returns null")
    void getBlogDetail_notFound() {
        when(blogMapper.selectByPrimaryKey(99L)).thenReturn(null);

        BlogDetailVO result = blogService.getBlogDetail(99L);

        assertNull(result);
    }

    @Test
    @DisplayName("getBlogDetail - null category defaults to default category")
    void getBlogDetail_nullCategoryDefaults() {
        testBlog.setBlogCategoryId(999);
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(testBlog);
        when(blogMapper.updateByPrimaryKey(any(Blog.class))).thenReturn(1);
        when(categoryMapper.selectByPrimaryKey(999)).thenReturn(null);
        when(blogCommentMapper.getTotalBlogComments(anyMap())).thenReturn(0);

        BlogDetailVO result = blogService.getBlogDetail(1L);

        assertNotNull(result);
        assertNull(result.getBlogCategoryName());
        assertEquals("/admin/dist/img/category/00.png", result.getBlogCategoryIcon());
    }

    @Test
    @DisplayName("getBlogDetail - view count incremented")
    void getBlogDetail_viewCountIncremented() {
        long originalViews = testBlog.getBlogViews();
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(testBlog);
        when(blogMapper.updateByPrimaryKey(any(Blog.class))).thenReturn(1);
        when(categoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);
        when(blogCommentMapper.getTotalBlogComments(anyMap())).thenReturn(0);

        blogService.getBlogDetail(1L);

        assertEquals(originalViews + 1, testBlog.getBlogViews());
    }

    // ==================== getBlogDetailBySubUrl ====================

    @Test
    @DisplayName("getBlogDetailBySubUrl - found returns detail")
    void getBlogDetailBySubUrl_found() {
        when(blogMapper.selectBySubUrl("test-article")).thenReturn(testBlog);
        when(blogMapper.updateByPrimaryKey(any(Blog.class))).thenReturn(1);
        when(categoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);
        when(blogCommentMapper.getTotalBlogComments(anyMap())).thenReturn(3);

        BlogDetailVO result = blogService.getBlogDetailBySubUrl("test-article");

        assertNotNull(result);
        assertEquals("Test Article", result.getBlogTitle());
        assertEquals(3, (int) result.getCommentCount());
    }

    @Test
    @DisplayName("getBlogDetailBySubUrl - not found returns null")
    void getBlogDetailBySubUrl_notFound() {
        when(blogMapper.selectBySubUrl("nonexistent")).thenReturn(null);

        BlogDetailVO result = blogService.getBlogDetailBySubUrl("nonexistent");

        assertNull(result);
    }

    // ==================== getBlogsPageBySearch ====================

    @Test
    @DisplayName("getBlogsPageBySearch - valid keyword returns results")
    void getBlogsPageBySearch_valid() {
        when(blogMapper.findBlogList(any(PageQueryUtil.class))).thenReturn(Arrays.asList(testBlog));
        when(blogMapper.getTotalBlogs(any(PageQueryUtil.class))).thenReturn(1);
        when(categoryMapper.selectByCategoryIds(anyList())).thenReturn(Arrays.asList(testCategory));

        PageResult result = blogService.getBlogsPageBySearch("java", 1);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
    }

    @Test
    @DisplayName("getBlogsPageBySearch - page 0 returns null")
    void getBlogsPageBySearch_invalidPage() {
        PageResult result = blogService.getBlogsPageBySearch("java", 0);

        assertNull(result);
    }

    @Test
    @DisplayName("getBlogsPageBySearch - empty keyword returns null")
    void getBlogsPageBySearch_emptyKeyword() {
        PageResult result = blogService.getBlogsPageBySearch("", 1);

        assertNull(result);
    }

    // ==================== getBlogDetail tags handling ====================

    @Test
    @DisplayName("getBlogDetail - tags are split and set correctly")
    void getBlogDetail_tagsSplit() {
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(testBlog);
        when(blogMapper.updateByPrimaryKey(any(Blog.class))).thenReturn(1);
        when(categoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);
        when(blogCommentMapper.getTotalBlogComments(anyMap())).thenReturn(0);

        BlogDetailVO result = blogService.getBlogDetail(1L);

        assertNotNull(result.getBlogTags());
        assertEquals(2, result.getBlogTags().size());
        assertTrue(result.getBlogTags().contains("java"));
        assertTrue(result.getBlogTags().contains("spring"));
    }
}
