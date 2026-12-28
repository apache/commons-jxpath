/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.jxpath.ri.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import org.apache.commons.jxpath.JXPathContext;
import org.apache.commons.jxpath.Pointer;
import org.apache.commons.jxpath.xml.DOMParser;
import org.junit.jupiter.api.Test;

/**
 * Pointer.asPath() must emit literals that still name the same node when the path is evaluated again.
 */
class AsPathLiteralEscapeTest {

    @Test
    void testStringRootWithQuoteRoundTrip() {
        final String bean = "x' or '1'='1";
        final JXPathContext context = JXPathContext.newContext(bean);
        final Pointer pointer = context.getPointer("/");
        assertEquals("'x&apos; or &apos;1&apos;=&apos;1'", pointer.asPath());
        assertEquals(bean, context.getValue(pointer.asPath()));
        assertEquals(bean, context.getPointer(pointer.asPath()).getValue());
    }

    @Test
    void testStringRootWithoutQuoteUnchanged() {
        final JXPathContext context = JXPathContext.newContext("hello");
        final Pointer pointer = context.getPointer("/");
        assertEquals("'hello'", pointer.asPath());
        assertEquals("hello", context.getValue(pointer.asPath()));
    }

    @Test
    void testComputedStringPointerEscapesQuote() {
        final JXPathContext context = JXPathContext.newContext(new Object());
        final Pointer pointer = context.getPointer("concat('a', \"'\", 'b')");
        assertEquals("'a&apos;b'", pointer.asPath());
        assertEquals("a'b", context.getValue(pointer.asPath()));
    }

    @Test
    void testMissingIdLiteralIsQuotedAndRoundTrips() throws Exception {
        final String xml = "<r><e>one</e><other>two</other></r>";
        final Object document = new DOMParser().parseXML(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        final JXPathContext context = JXPathContext.newContext(document);
        context.setLenient(true);
        context.getVariables().declareVariable("userId", "missing) or /r/other or id(z");
        final Pointer pointer = context.getPointer("id($userId)");
        assertEquals("id('missing) or /r/other or id(z')", pointer.asPath());
        assertNull(context.getValue("id($userId)"));
        assertNull(context.getValue(pointer.asPath()));
        assertNull(context.getPointer(pointer.asPath()).getNode());
    }

    @Test
    void testMissingNumericIdPathIsQuoted() throws Exception {
        final String xml = "<r><e>one</e></r>";
        final Object document = new DOMParser().parseXML(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
        final JXPathContext context = JXPathContext.newContext(document);
        context.setLenient(true);
        assertEquals("id('105')", context.getPointer("id(105)").asPath());
    }
}
