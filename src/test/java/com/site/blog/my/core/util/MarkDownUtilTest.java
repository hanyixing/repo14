package com.site.blog.my.core.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MarkDownUtil Tests")
class MarkDownUtilTest {

    @Test
    @DisplayName("mdToHtml - converts heading to HTML")
    void mdToHtml_heading() {
        String result = MarkDownUtil.mdToHtml("# Hello World");

        assertNotNull(result);
        assertTrue(result.contains("<h1>"));
        assertTrue(result.contains("Hello World"));
    }

    @Test
    @DisplayName("mdToHtml - converts bold text")
    void mdToHtml_boldText() {
        String result = MarkDownUtil.mdToHtml("**bold**");

        assertTrue(result.contains("<strong>"));
        assertTrue(result.contains("bold"));
    }

    @Test
    @DisplayName("mdToHtml - converts paragraph")
    void mdToHtml_paragraph() {
        String result = MarkDownUtil.mdToHtml("This is a paragraph.");

        assertTrue(result.contains("<p>"));
        assertTrue(result.contains("This is a paragraph."));
    }

    @Test
    @DisplayName("mdToHtml - converts links")
    void mdToHtml_link() {
        String result = MarkDownUtil.mdToHtml("[Google](https://google.com)");

        assertTrue(result.contains("<a"));
        assertTrue(result.contains("href=\"https://google.com\""));
        assertTrue(result.contains("Google"));
    }

    @Test
    @DisplayName("mdToHtml - empty string returns empty")
    void mdToHtml_emptyString() {
        String result = MarkDownUtil.mdToHtml("");

        assertEquals("", result);
    }

    @Test
    @DisplayName("mdToHtml - null returns empty")
    void mdToHtml_null() {
        String result = MarkDownUtil.mdToHtml(null);

        assertEquals("", result);
    }

    @Test
    @DisplayName("mdToHtml - converts code block")
    void mdToHtml_codeBlock() {
        String result = MarkDownUtil.mdToHtml("```\nSystem.out.println(\"hello\");\n```");

        assertTrue(result.contains("<code>"));
    }

    @Test
    @DisplayName("mdToHtml - converts unordered list")
    void mdToHtml_unorderedList() {
        String result = MarkDownUtil.mdToHtml("- item1\n- item2\n- item3");

        assertTrue(result.contains("<ul>"));
        assertTrue(result.contains("<li>"));
    }
}
