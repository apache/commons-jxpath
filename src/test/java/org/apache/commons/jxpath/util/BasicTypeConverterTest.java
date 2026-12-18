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

package org.apache.commons.jxpath.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.jxpath.JXPathTypeConversionException;
import org.apache.commons.jxpath.NodeSet;
import org.apache.commons.jxpath.Pointer;
import org.junit.jupiter.api.Test;

/**
 * Tests BasicTypeConverter
 */
class BasicTypeConverterTest {

    public void assertConversion(final Object from, final Class toType, final Object expected) {
        final boolean can = TypeUtils.canConvert(from, toType);
        assertTrue(can, "Can convert: " + from.getClass() + " to " + toType);
        Object result = TypeUtils.convert(from, toType);
        if (result.getClass().isArray()) {
            final ArrayList list = new ArrayList();
            for (int j = 0; j < Array.getLength(result); j++) {
                list.add(Array.get(result, j));
            }
            result = list;
        }
        assertEquals(expected, result, "Convert: " + from.getClass() + " to " + toType);
    }

    @Test
    void testArrayToArray() {
        assertConversion(new int[] { 1, 2 }, String[].class, Arrays.asList(new String[] { "1", "2" }));
    }

    @Test
    void testArrayToList() {
        assertConversion(new int[] { 1, 2 }, List.class, Arrays.asList(new Object[] { Integer.valueOf(1), Integer.valueOf(2) }));
    }

    @Test
    void testBeanUtilsConverter() {
        assertConversion("12", BigDecimal.class, new BigDecimal(12));
    }

    @Test
    void testInvalidConversion() {
        assertThrows(Exception.class, () -> TypeUtils.convert("'foo'", Date.class), "Type conversion exception");
    }

    @Test
    void testListToArray() {
        assertConversion(Arrays.asList(new Integer[] { Integer.valueOf(1), Integer.valueOf(2) }), String[].class, Arrays.asList(new String[] { "1", "2" }));
        assertConversion(Arrays.asList(new String[] { "1", "2" }), int[].class, Arrays.asList(new Integer[] { Integer.valueOf(1), Integer.valueOf(2) }));
    }

    // succeeds in current version
    @Test
    void testNodeSetToInteger() {
        assertConversion(new NodeSet() {

            @Override
            public List getNodes() {
                return null;
            }

            @Override
            public List getPointers() {
                return null;
            }

            @Override
            public List getValues() {
                return Collections.singletonList("9");
            }
        }, Integer.class, Integer.valueOf(9));
    }

    @Test
    void testNodeSetToString() {
        assertConversion(new NodeSet() {

            @Override
            public List getNodes() {
                return null;
            }

            @Override
            public List getPointers() {
                return null;
            }

            @Override
            public List getValues() {
                final List list = new ArrayList();
                list.add("hello");
                list.add("goodbye");
                return Collections.singletonList(list);
            }
        }, String.class, "hello");
    }

    @Test
    void testNumberOutOfRangeForIntegralType() {
        // in range, fractions truncate toward zero like a cast
        assertConversion(Double.valueOf(127.9), Byte.class, Byte.valueOf(Byte.MAX_VALUE));
        assertConversion(Double.valueOf(-32768.9), Short.class, Short.valueOf(Short.MIN_VALUE));
        assertConversion(Long.valueOf(Integer.MAX_VALUE), Integer.class, Integer.valueOf(Integer.MAX_VALUE));
        assertConversion(Double.valueOf(-0x1p63), Long.class, Long.valueOf(Long.MIN_VALUE));
        assertConversion(Double.valueOf(1e18), BigInteger.class, BigInteger.valueOf(1000000000000000000L));
        // out of range used to wrap or saturate silently
        assertThrows(JXPathTypeConversionException.class, () -> TypeUtils.convert(Integer.valueOf(300), Byte.class));
        assertThrows(JXPathTypeConversionException.class, () -> TypeUtils.convert(Double.valueOf(65537), Short.class));
        assertThrows(JXPathTypeConversionException.class, () -> TypeUtils.convert(Long.valueOf(4294967297L), Integer.class));
        assertThrows(JXPathTypeConversionException.class, () -> TypeUtils.convert(Double.valueOf(0x1p63), Long.class));
        assertThrows(JXPathTypeConversionException.class, () -> TypeUtils.convert(Double.valueOf(1e19), BigInteger.class));
        assertThrows(JXPathTypeConversionException.class, () -> TypeUtils.convert(Double.valueOf(1e10), AtomicInteger.class));
        assertThrows(JXPathTypeConversionException.class, () -> TypeUtils.convert(Double.valueOf(Double.NaN), Integer.class));
        assertThrows(JXPathTypeConversionException.class, () -> TypeUtils.convert(Double.valueOf(Double.POSITIVE_INFINITY), Long.class));
    }

    @Test
    void testPointerToString() {
        assertConversion(new Pointer() {

            private static final long serialVersionUID = 1L;

            @Override
            public String asPath() {
                return null;
            }

            @Override
            public Object clone() {
                return null;
            }

            @Override
            public int compareTo(final Object o) {
                return 0;
            }

            @Override
            public Object getNode() {
                return null;
            }

            @Override
            public Object getRootNode() {
                return null;
            }

            @Override
            public Object getValue() {
                return "value";
            }

            @Override
            public void setValue(final Object value) {
            }
        }, String.class, "value");
    }

    @Test
    void testPrimitiveToString() {
        assertConversion(Integer.valueOf(1), String.class, "1");
    }

    @Test
    void testSingletonArrayToString() {
        assertConversion(new String[] { "Earth" }, String.class, "Earth");
    }

    @Test
    void testSingletonCollectionToString() {
        assertConversion(Collections.singleton("Earth"), String.class, "Earth");
    }
}