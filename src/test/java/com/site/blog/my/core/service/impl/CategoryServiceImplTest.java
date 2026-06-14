package com.site.blog.my.core.service.impl;

import com.site.blog.my.core.dao.BlogCategoryMapper;
import com.site.blog.my.core.dao.BlogMapper;
import com.site.blog.my.core.entity.BlogCategory;
import com.site.blog.my.core.util.PageQueryUtil;
import com.site.blog.my.core.util.PageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CategoryServiceImpl Tests")
class CategoryServiceImplTest {

    @Mock
    private BlogCategoryMapper blogCategoryMapper;
    @Mock
    private BlogMapper blogMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private BlogCategory testCategory;

    @BeforeEach
    void setUp() {
        testCategory = new BlogCategory();
        testCategory.setCategoryId(1);
        testCategory.setCategoryName("Java");
        testCategory.setCategoryIcon("/icon/java.png");
        testCategory.setCategoryRank(5);
    }

    // ==================== getBlogCategoryPage ====================

    @Test
    @DisplayName("getBlogCategoryPage - returns paginated results")
    void getBlogCategoryPage_returnsResults() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("limit", 10);
        PageQueryUtil pageUtil = new PageQueryUtil(params);

        when(blogCategoryMapper.findCategoryList(any(PageQueryUtil.class))).thenReturn(Arrays.asList(testCategory));
        when(blogCategoryMapper.getTotalCategories(any(PageQueryUtil.class))).thenReturn(1);

        PageResult result = categoryService.getBlogCategoryPage(pageUtil);

        assertNotNull(result);
        assertEquals(1, result.getTotalCount());
        assertEquals(1, result.getList().size());
    }

    // ==================== getTotalCategories ====================

    @Test
    @DisplayName("getTotalCategories - returns count")
    void getTotalCategories_returnsCount() {
        when(blogCategoryMapper.getTotalCategories(null)).thenReturn(10);

        int total = categoryService.getTotalCategories();

        assertEquals(10, total);
    }

    // ==================== saveCategory ====================

    @Test
    @DisplayName("saveCategory - new category saved successfully")
    void saveCategory_newCategory() {
        when(blogCategoryMapper.selectByCategoryName("Python")).thenReturn(null);
        when(blogCategoryMapper.insertSelective(any(BlogCategory.class))).thenReturn(1);

        Boolean result = categoryService.saveCategory("Python", "/icon/python.png");

        assertTrue(result);
        verify(blogCategoryMapper).insertSelective(argThat(cat ->
                "Python".equals(cat.getCategoryName()) && "/icon/python.png".equals(cat.getCategoryIcon())
        ));
    }

    @Test
    @DisplayName("saveCategory - duplicate name returns false")
    void saveCategory_duplicateName() {
        when(blogCategoryMapper.selectByCategoryName("Java")).thenReturn(testCategory);

        Boolean result = categoryService.saveCategory("Java", "/icon/java2.png");

        assertFalse(result);
        verify(blogCategoryMapper, never()).insertSelective(any());
    }

    @Test
    @DisplayName("saveCategory - insert failure returns false")
    void saveCategory_insertFailure() {
        when(blogCategoryMapper.selectByCategoryName("Go")).thenReturn(null);
        when(blogCategoryMapper.insertSelective(any(BlogCategory.class))).thenReturn(0);

        Boolean result = categoryService.saveCategory("Go", "/icon/go.png");

        assertFalse(result);
    }

    // ==================== updateCategory ====================

    @Test
    @DisplayName("updateCategory - success updates category and syncs blogs")
    void updateCategory_success() {
        when(blogCategoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);
        when(blogMapper.updateBlogCategorys(eq("NewJava"), eq(1), any(Integer[].class))).thenReturn(5);
        when(blogCategoryMapper.updateByPrimaryKeySelective(any(BlogCategory.class))).thenReturn(1);

        Boolean result = categoryService.updateCategory(1, "NewJava", "/icon/newjava.png");

        assertTrue(result);
        assertEquals("NewJava", testCategory.getCategoryName());
        assertEquals("/icon/newjava.png", testCategory.getCategoryIcon());
        verify(blogMapper).updateBlogCategorys("NewJava", 1, new Integer[]{1});
    }

    @Test
    @DisplayName("updateCategory - not found returns false")
    void updateCategory_notFound() {
        when(blogCategoryMapper.selectByPrimaryKey(999)).thenReturn(null);

        Boolean result = categoryService.updateCategory(999, "NotExist", "/icon/no.png");

        assertFalse(result);
        verify(blogMapper, never()).updateBlogCategorys(anyString(), anyInt(), any(Integer[].class));
    }

    @Test
    @DisplayName("updateCategory - update failure returns false")
    void updateCategory_updateFailure() {
        when(blogCategoryMapper.selectByPrimaryKey(1)).thenReturn(testCategory);
        when(blogMapper.updateBlogCategorys(anyString(), anyInt(), any(Integer[].class))).thenReturn(0);
        when(blogCategoryMapper.updateByPrimaryKeySelective(any(BlogCategory.class))).thenReturn(0);

        Boolean result = categoryService.updateCategory(1, "Updated", "/icon/updated.png");

        assertFalse(result);
    }

    // ==================== deleteBatch ====================

    @Test
    @DisplayName("deleteBatch - success reassigns blogs to default and deletes")
    void deleteBatch_success() {
        Integer[] ids = {1, 2, 3};
        when(blogMapper.updateBlogCategorys("\u9ED8\u8BA4\u5206\u7C7B", 0, ids)).thenReturn(5);
        when(blogCategoryMapper.deleteBatch(ids)).thenReturn(3);

        Boolean result = categoryService.deleteBatch(ids);

        assertTrue(result);
        verify(blogMapper).updateBlogCategorys("\u9ED8\u8BA4\u5206\u7C7B", 0, ids);
        verify(blogCategoryMapper).deleteBatch(ids);
    }

    @Test
    @DisplayName("deleteBatch - empty ids returns false")
    void deleteBatch_emptyIds() {
        Integer[] ids = {};

        Boolean result = categoryService.deleteBatch(ids);

        assertFalse(result);
        verify(blogMapper, never()).updateBlogCategorys(anyString(), anyInt(), any(Integer[].class));
        verify(blogCategoryMapper, never()).deleteBatch(any(Integer[].class));
    }

    @Test
    @DisplayName("deleteBatch - delete failure returns false")
    void deleteBatch_deleteFailure() {
        Integer[] ids = {1};
        when(blogMapper.updateBlogCategorys("\u9ED8\u8BA4\u5206\u7C7B", 0, ids)).thenReturn(0);
        when(blogCategoryMapper.deleteBatch(ids)).thenReturn(0);

        Boolean result = categoryService.deleteBatch(ids);

        assertFalse(result);
    }

    // ==================== getAllCategories ====================

    @Test
    @DisplayName("getAllCategories - returns all categories")
    void getAllCategories_returnsAll() {
        List<BlogCategory> categories = Arrays.asList(testCategory);
        when(blogCategoryMapper.findCategoryList(null)).thenReturn(categories);

        List<BlogCategory> result = categoryService.getAllCategories();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Java", result.get(0).getCategoryName());
    }

    @Test
    @DisplayName("getAllCategories - empty list")
    void getAllCategories_empty() {
        when(blogCategoryMapper.findCategoryList(null)).thenReturn(Collections.emptyList());

        List<BlogCategory> result = categoryService.getAllCategories();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
