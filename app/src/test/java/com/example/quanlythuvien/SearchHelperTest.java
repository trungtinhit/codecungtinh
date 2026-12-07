package com.example.quanlythuvien;

import com.example.quanlythuvien.Utils.SearchHelper;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SearchHelperTest {

    @Test
    public void normalize_removesVietnameseDiacriticsAndLowercases() {
        assertEquals("lap trinh android", SearchHelper.normalize("  Lập Trình Android  "));
        assertEquals("da tra", SearchHelper.normalize("Đã trả"));
        assertEquals("doan van", SearchHelper.normalize("Đoàn Văn"));
        assertEquals("", SearchHelper.normalize(null));
    }

    @Test
    public void matchesQuery_matchesAccentInsensitiveAcrossFields() {
        String query = SearchHelper.normalize("lập trình");
        assertTrue(SearchHelper.matchesQuery(query, "Lập trình Java", "#1", "CNTT"));
        assertTrue(SearchHelper.matchesQuery(SearchHelper.normalize("lap trinh"), "Lập trình Java"));
        assertTrue(SearchHelper.matchesQuery("", "Bất kỳ"));
        assertFalse(SearchHelper.matchesQuery(query, "Toán rời rạc", "#2", "Toán"));
    }
}
