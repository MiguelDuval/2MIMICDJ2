package com.miguenduval.mimicdj2.server
import org.junit.Test
import org.junit.Assert.*
class DavTest {
    @Test fun pathsAndNames() {
        val path = Dav.path("42","DJ & #1.mp3")
        assertEquals("/42-DJ%20%26%20%231.mp3",path)
        assertTrue(Dav.xml("A&B<").equals("A&amp;B&lt;"))
        assertFalse(Dav.path("2","a/b.mp3").drop(1).contains("/"))
    }
    @Test fun depthZero() {
        assertTrue(Dav.listing(emptyList(),true).contains("<D:collection/>"))
        assertFalse(Dav.listing(emptyList(),false).contains("<D:collection/>"))
    }
}
