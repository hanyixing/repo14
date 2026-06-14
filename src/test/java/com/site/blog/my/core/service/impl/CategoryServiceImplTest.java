package com.site.blog.my.core.service.impl;

import com.site.blog.my.core.dao.BlogCategoryMapper;
import com.site.blog.my.core.dao.BlogMapper;
import com.site.blog.my.core.entity.BlogCategory;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * CategoryServiceImpl 单元测试：覆盖分类的新增(去重)、修改(同步文章分类)、
 * 批量删除(归入默认分类) 以及查询逻辑。
 */
@ExtendWith(MockitoExtension.class)
public class CategoryServiceImplTest {

    @Mock
    private BlogCategoryMapper blogCategoryMapper;
    @Mock
    private BlogMapper blogMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    // ---------- saveCategory ----------

    @Test
    public void saveCategory_whenNameNotExists_insertsAndReturnsTrue() {
        when(blogCategoryMapper.selectByCategoryName("Java")).thenReturn(null);
        when(blogCategoryMapper.insertSelective(any(BlogCategory.class))).thenReturn(1);

        Boolean result = categoryService.saveCategory("Java", "/icon.png");

        assertTrue(result);
        verify(blogCategoryMapper).insertSelective(any(BlogCategory.class));
    }

    @Test
    public void saveCategory_whenNameAlreadyExists_returnsFalse() {
        BlogCategory existing = new BlogCategory();
        existing.setCategoryId(1);
        existing.setCategoryName("Java");
        when(blogCategoryMapper.selectByCategoryName("Java")).thenReturn(existing);

        Boolean result = categoryService.saveCategory("Java", "/icon.png");

        assertFalse(result);
        // 同名分类已存在时不应插入
        verify(blogCategoryMapper, never()).insertSelective(any());
    }

    // ---------- updateCategory ----------

    @Test
    public void updateCategory_whenExists_updatesCategoryAndRelatedBlogs() {
        BlogCategory category = new BlogCategory();
        category.setCategoryId(1);
        category.setCategoryName("旧名");
        when(blogCategoryMapper.selectByPrimaryKey(1)).thenReturn(category);
        when(blogCategoryMapper.updateByPrimaryKeySelective(category)).thenReturn(1);

        Boolean result = categoryService.updateCategory(1, "新名", "/new.png");

        assertTrue(result);
        // 字段被更新
        assertEquals("新名", category.getCategoryName());
        assertEquals("/new.png", category.getCategoryIcon());
        // 同步更新 tb_blog 中的分类名称
        verify(blogMapper).updateBlogCategorys("新名", 1, new Integer[]{1});
    }

    @Test
    public void updateCategory_whenNotExists_returnsFalse() {
        when(blogCategoryMapper.selectByPrimaryKey(1)).thenReturn(null);

        Boolean result = categoryService.updateCategory(1, "新名", "/new.png");

        assertFalse(result);
        verify(blogMapper, never()).updateBlogCategorys(anyString(), anyInt(), any());
        verify(blogCategoryMapper, never()).updateByPrimaryKeySelective(any());
    }

    // ---------- deleteBatch ----------

    @Test
    public void deleteBatch_whenEmptyIds_returnsFalse() {
        Boolean result = categoryService.deleteBatch(new Integer[]{});

        assertFalse(result);
        // 空数组时不应触碰任何 mapper
        verifyNoInteractions(blogMapper);
        verifyNoInteractions(blogCategoryMapper);
    }

    @Test
    public void deleteBatch_whenDeleted_returnsTrueAndResetsBlogsToDefault() {
        Integer[] ids = {1, 2};
        when(blogCategoryMapper.deleteBatch(ids)).thenReturn(2);

        Boolean result = categoryService.deleteBatch(ids);

        assertTrue(result);
        // 删除前先把相关文章归入默认分类
        verify(blogMapper).updateBlogCategorys(eq("默认分类"), eq(0), eq(ids));
    }

    @Test
    public void deleteBatch_whenNothingDeleted_returnsFalse() {
        Integer[] ids = {1, 2};
        when(blogCategoryMapper.deleteBatch(ids)).thenReturn(0);

        assertFalse(categoryService.deleteBatch(ids));
    }

    // ---------- 查询方法 ----------

    @Test
    public void getAllCategories_delegatesToMapper() {
        List<BlogCategory> categories = Arrays.asList(new BlogCategory());
        when(blogCategoryMapper.findCategoryList(null)).thenReturn(categories);

        assertSame(categories, categoryService.getAllCategories());
    }

    @Test
    public void getTotalCategories_delegatesToMapper() {
        when(blogCategoryMapper.getTotalCategories(null)).thenReturn(4);
        assertEquals(4, categoryService.getTotalCategories());
    }

    @Test
    public void getBlogCategoryPage_buildsPageResult() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("limit", 10);
        PageQueryUtil pageUtil = new PageQueryUtil(params);
        List<BlogCategory> categories = Arrays.asList(new BlogCategory());

        when(blogCategoryMapper.findCategoryList(pageUtil)).thenReturn(categories);
        when(blogCategoryMapper.getTotalCategories(pageUtil)).thenReturn(1);

        PageResult result = categoryService.getBlogCategoryPage(pageUtil);

        assertEquals(1, result.getTotalCount());
        assertEquals(categories, result.getList());
    }
}
