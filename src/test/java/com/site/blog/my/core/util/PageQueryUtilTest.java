package com.site.blog.my.core.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PageQueryUtil Tests")
class PageQueryUtilTest {

    @Test
    @DisplayName("constructor - calculates start offset correctly")
    void constructor_calculatesStartOffset() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 2);
        params.put("limit", 10);

        PageQueryUtil util = new PageQueryUtil(params);

        assertEquals(2, util.getPage());
        assertEquals(10, util.getLimit());
        assertEquals(10, util.get("start"));
    }

    @Test
    @DisplayName("constructor - page 1 start offset is 0")
    void constructor_page1StartIs0() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("limit", 5);

        PageQueryUtil util = new PageQueryUtil(params);

        assertEquals(0, util.get("start"));
    }

    @Test
    @DisplayName("constructor - preserves additional parameters")
    void constructor_preservesExtraParams() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("limit", 10);
        params.put("keyword", "test");
        params.put("blogStatus", 1);

        PageQueryUtil util = new PageQueryUtil(params);

        assertEquals("test", util.get("keyword"));
        assertEquals(1, util.get("blogStatus"));
    }

    @Test
    @DisplayName("setters - update page and limit")
    void setters_updatePageAndLimit() {
        Map<String, Object> params = new HashMap<>();
        params.put("page", 1);
        params.put("limit", 10);
        PageQueryUtil util = new PageQueryUtil(params);

        util.setPage(5);
        util.setLimit(20);

        assertEquals(5, util.getPage());
        assertEquals(20, util.getLimit());
    }
}
