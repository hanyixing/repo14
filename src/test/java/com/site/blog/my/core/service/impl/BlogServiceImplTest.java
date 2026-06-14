package com.site.blog.my.core.service.impl;

import com.site.blog.my.core.controller.vo.BlogDetailVO;
import com.site.blog.my.core.dao.BlogCategoryMapper;
import com.site.blog.my.core.dao.BlogCommentMapper;
import com.site.blog.my.core.dao.BlogMapper;
import com.site.blog.my.core.dao.BlogTagMapper;
import com.site.blog.my.core.dao.BlogTagRelationMapper;
import com.site.blog.my.core.entity.Blog;
import com.site.blog.my.core.entity.BlogCategory;
import com.site.blog.my.core.entity.BlogTag;
import com.site.blog.my.core.util.PageQueryUtil;
import com.site.blog.my.core.util.PageResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * BlogServiceImpl 单元测试：覆盖文章发布(saveBlog)、文章修改(updateBlog)、
 * 文章详情的 Markdown 解析与浏览量自增(getBlogDetail) 以及分页/删除等逻辑。
 */
@ExtendWith(MockitoExtension.class)
public class BlogServiceImplTest {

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

    private Blog buildBlog() {
        Blog blog = new Blog();
        blog.setBlogId(1L);
        blog.setBlogTitle("Hello");
        blog.setBlogSubUrl("hello");
        blog.setBlogContent("# Title");
        blog.setBlogCoverImage("/cover.png");
        blog.setBlogStatus((byte) 1);
        blog.setEnableComment((byte) 1);
        blog.setBlogCategoryId(2);
        blog.setBlogTags("java,spring");
        return blog;
    }

    // ---------- saveBlog ----------

    @Test
    public void saveBlog_withExistingCategoryAndNewTags_returnsSuccess() {
        Blog blog = buildBlog();
        BlogCategory category = new BlogCategory();
        category.setCategoryId(2);
        category.setCategoryName("技术");
        category.setCategoryRank(5);

        when(categoryMapper.selectByPrimaryKey(2)).thenReturn(category);
        when(blogMapper.insertSelective(any(Blog.class))).thenReturn(1);
        when(tagMapper.selectByTagName(anyString())).thenReturn(null);
        when(blogTagRelationMapper.batchInsert(anyList())).thenReturn(1);

        String result = blogService.saveBlog(blog);

        assertEquals("success", result);
        // 分类名称被回填，排序值 +1
        assertEquals("技术", blog.getBlogCategoryName());
        assertEquals(6, category.getCategoryRank());
        // 两个新标签被批量插入，分类排序值被更新
        verify(tagMapper).batchInsertBlogTag(anyList());
        verify(categoryMapper).updateByPrimaryKeySelective(category);
    }

    @Test
    public void saveBlog_whenCategoryNotFound_usesDefaultCategory() {
        Blog blog = buildBlog();
        blog.setBlogCategoryId(99);

        when(categoryMapper.selectByPrimaryKey(99)).thenReturn(null);
        when(blogMapper.insertSelective(any(Blog.class))).thenReturn(1);
        when(tagMapper.selectByTagName(anyString())).thenReturn(null);
        when(blogTagRelationMapper.batchInsert(anyList())).thenReturn(1);

        String result = blogService.saveBlog(blog);

        assertEquals("success", result);
        assertEquals(0, blog.getBlogCategoryId());
        assertEquals("默认分类", blog.getBlogCategoryName());
        // 分类为空时不应更新分类排序值
        verify(categoryMapper, never()).updateByPrimaryKeySelective(any());
    }

    @Test
    public void saveBlog_whenMoreThanSixTags_returnsLimitMessage() {
        Blog blog = buildBlog();
        blog.setBlogCategoryId(1);
        blog.setBlogTags("a,b,c,d,e,f,g"); // 7 个标签

        when(categoryMapper.selectByPrimaryKey(anyInt())).thenReturn(null);

        String result = blogService.saveBlog(blog);

        assertEquals("标签数量限制为6", result);
        // 超过标签上限时不应执行插入
        verify(blogMapper, never()).insertSelective(any());
    }

    @Test
    public void saveBlog_whenInsertFails_returnsFailure() {
        Blog blog = buildBlog();
        blog.setBlogCategoryId(1);

        when(categoryMapper.selectByPrimaryKey(anyInt())).thenReturn(null);
        when(blogMapper.insertSelective(any(Blog.class))).thenReturn(0);

        String result = blogService.saveBlog(blog);

        assertEquals("保存失败", result);
    }

    // ---------- updateBlog ----------

    @Test
    public void updateBlog_whenBlogNotExists_returnsNotExist() {
        Blog blog = buildBlog();
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(null);

        assertEquals("数据不存在", blogService.updateBlog(blog));
    }

    @Test
    public void updateBlog_whenMoreThanSixTags_returnsLimitMessage() {
        Blog blog = buildBlog();
        blog.setBlogTags("a,b,c,d,e,f,g");

        Blog existing = new Blog();
        existing.setBlogId(1L);
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(existing);
        when(categoryMapper.selectByPrimaryKey(2)).thenReturn(null);

        assertEquals("标签数量限制为6", blogService.updateBlog(blog));
        verify(blogMapper, never()).updateByPrimaryKeySelective(any());
    }

    @Test
    public void updateBlog_withExistingTag_returnsSuccessAndRefreshesRelations() {
        Blog blog = buildBlog();
        blog.setBlogTags("java");

        Blog existing = new Blog();
        existing.setBlogId(1L);
        BlogCategory category = new BlogCategory();
        category.setCategoryId(2);
        category.setCategoryName("技术");
        category.setCategoryRank(1);
        BlogTag tag = new BlogTag();
        tag.setTagId(10);
        tag.setTagName("java");

        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(existing);
        when(categoryMapper.selectByPrimaryKey(2)).thenReturn(category);
        when(tagMapper.selectByTagName("java")).thenReturn(tag);
        when(blogMapper.updateByPrimaryKeySelective(existing)).thenReturn(1);

        String result = blogService.updateBlog(blog);

        assertEquals("success", result);
        // 旧的标签关系被删除，新的关系被重新写入
        verify(blogTagRelationMapper).deleteByBlogId(1L);
        verify(blogTagRelationMapper).batchInsert(anyList());
        verify(categoryMapper).updateByPrimaryKeySelective(category);
    }

    // ---------- getBlogDetail (Markdown 解析 + 浏览量) ----------

    @Test
    public void getBlogDetail_whenPublished_convertsMarkdownAndIncrementsViews() {
        Blog blog = buildBlog();
        blog.setBlogStatus((byte) 1);
        blog.setBlogViews(10L);
        blog.setBlogContent("# Hello");

        BlogCategory category = new BlogCategory();
        category.setCategoryId(2);
        category.setCategoryIcon("/admin/dist/img/category/01.png");

        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(blog);
        when(categoryMapper.selectByPrimaryKey(2)).thenReturn(category);
        when(blogCommentMapper.getTotalBlogComments(anyMap())).thenReturn(3);

        BlogDetailVO vo = blogService.getBlogDetail(1L);

        assertNotNull(vo);
        // Markdown 被转换为 HTML
        assertTrue(vo.getBlogContent().contains("<h1>"));
        // 标签被拆分为列表
        assertEquals(Arrays.asList("java", "spring"), vo.getBlogTags());
        // 评论数被填充
        assertEquals(Integer.valueOf(3), vo.getCommentCount());
        // 分类图标被填充
        assertEquals("/admin/dist/img/category/01.png", vo.getBlogCategoryIcon());
        // 浏览量 +1 并被持久化
        assertEquals(11L, blog.getBlogViews().longValue());
        verify(blogMapper).updateByPrimaryKey(blog);
    }

    @Test
    public void getBlogDetail_whenUnpublished_returnsNull() {
        Blog blog = buildBlog();
        blog.setBlogStatus((byte) 0);
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(blog);

        assertNull(blogService.getBlogDetail(1L));
        verify(blogMapper, never()).updateByPrimaryKey(any());
    }

    @Test
    public void getBlogDetail_whenNotFound_returnsNull() {
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(null);
        assertNull(blogService.getBlogDetail(1L));
    }

    // ---------- 其它委托方法 ----------

    @Test
    public void deleteBatch_whenRowsAffected_returnsTrue() {
        Integer[] ids = {1, 2};
        when(blogMapper.deleteBatch(ids)).thenReturn(2);
        assertTrue(blogService.deleteBatch(ids));
    }

    @Test
    public void deleteBatch_whenNoRowsAffected_returnsFalse() {
        Integer[] ids = {1, 2};
        when(blogMapper.deleteBatch(ids)).thenReturn(0);
        assertEquals(Boolean.FALSE, blogService.deleteBatch(ids));
    }

    @Test
    public void getTotalBlogs_delegatesToMapper() {
        when(blogMapper.getTotalBlogs(null)).thenReturn(7);
        assertEquals(7, blogService.getTotalBlogs());
    }

    @Test
    public void getBlogById_delegatesToMapper() {
        Blog blog = buildBlog();
        when(blogMapper.selectByPrimaryKey(1L)).thenReturn(blog);
        assertSame(blog, blogService.getBlogById(1L));
    }

    @Test
    public void getBlogsPage_buildsPageResult() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("limit", 10);
        PageQueryUtil pageUtil = new PageQueryUtil(params);
        List<Blog> blogList = Arrays.asList(buildBlog());

        when(blogMapper.findBlogList(pageUtil)).thenReturn(blogList);
        when(blogMapper.getTotalBlogs(pageUtil)).thenReturn(1);

        PageResult result = blogService.getBlogsPage(pageUtil);

        assertEquals(1, result.getTotalCount());
        assertEquals(10, result.getPageSize());
        assertEquals(blogList, result.getList());
    }
}
