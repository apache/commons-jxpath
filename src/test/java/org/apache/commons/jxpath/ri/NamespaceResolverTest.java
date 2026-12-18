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

package org.apache.commons.jxpath.ri;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.apache.commons.jxpath.JXPathContext;
import org.apache.commons.jxpath.TestBean;
import org.junit.jupiter.api.Test;

/**
 * Tests {@link NamespaceResolver}.
 */
class NamespaceResolverTest {

    @Test
    void testCloneDoesNotShareRegistrations() {
        final NamespaceResolver resolver = new NamespaceResolver();
        resolver.registerNamespace("p", "urn:trusted");
        resolver.seal();
        assertThrows(IllegalStateException.class, () -> resolver.registerNamespace("p", "urn:other"));
        final NamespaceResolver copy = (NamespaceResolver) resolver.clone();
        copy.registerNamespace("p", "urn:other");
        assertEquals("urn:trusted", resolver.getNamespaceURI("p"));
        assertEquals("urn:other", copy.getNamespaceURI("p"));
    }

    @Test
    void testRegisterNamespaceDoesNotLeakIntoChildContext() {
        final JXPathContext parent = JXPathContext.newContext(new TestBean());
        parent.registerNamespace("p", "urn:trusted");
        // Creating a child context seals the parent resolver and shares it with the child.
        final JXPathContext child = JXPathContext.newContext(parent, new TestBean());
        assertEquals("urn:trusted", child.getNamespaceURI("p"));
        parent.registerNamespace("p", "urn:other");
        assertEquals("urn:trusted", child.getNamespaceURI("p"));
        assertEquals("urn:other", parent.getNamespaceURI("p"));
    }
}
