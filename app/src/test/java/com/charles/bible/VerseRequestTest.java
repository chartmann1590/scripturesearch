package com.charles.bible;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class VerseRequestTest {

    @Test
    public void blankReferenceReturnsNull() {
        assertNull(VerseRequest.buildUrl(null));
        assertNull(VerseRequest.buildUrl("   "));
    }

    @Test
    public void spacesBecomePlusAndColonIsKept() {
        assertEquals("https://bible-api.com/John+3:16", VerseRequest.buildUrl("  John   3:16 "));
    }

    @Test
    public void rangesAndNumberedBooksWork() {
        assertEquals("https://bible-api.com/1+John+1:1-4", VerseRequest.buildUrl("1 John 1:1-4"));
    }

    @Test
    public void unsafeCharactersAreEncoded() {
        assertEquals("https://bible-api.com/John+3:16%3F%2F", VerseRequest.buildUrl("John 3:16?/"));
    }
}
