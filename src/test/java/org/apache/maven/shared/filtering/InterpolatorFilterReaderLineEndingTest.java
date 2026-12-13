/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.maven.shared.filtering;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

import org.codehaus.plexus.interpolation.Interpolator;
import org.codehaus.plexus.interpolation.RecursionInterceptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class InterpolatorFilterReaderLineEndingTest extends AbstractInterpolatorFilterReaderLineEndingTest {

    @Mock
    private Interpolator mockInterpolator;

    @Override
    protected Reader getAaaAaaReader(Reader in, Interpolator interpolator) {
        return new InterpolatorFilterReaderLineEnding(in, interpolator, "aaa", "aaa", true);
    }

    @Override
    protected Reader getAbcAbcReader(Reader in, Interpolator interpolator) {
        return new InterpolatorFilterReaderLineEnding(in, interpolator, "abc", "abc", true);
    }

    @Override
    protected Reader getDollarBracesReader(Reader in, Interpolator interpolator, String escapeString) {
        InterpolatorFilterReaderLineEnding reader =
                new InterpolatorFilterReaderLineEnding(in, interpolator, "${", "}", true);
        reader.setEscapeString(escapeString);
        return reader;
    }

    @Override
    protected Reader getAtReader(Reader in, Interpolator interpolator, String escapeString) {
        InterpolatorFilterReaderLineEnding reader =
                new InterpolatorFilterReaderLineEnding(in, interpolator, "@", "@", true);
        reader.setEscapeString(escapeString);
        return reader;
    }

    @Test
    public void setEscapeStringNullShouldDisableEscaping() throws Exception {
        InterpolatorFilterReaderLineEnding reader =
                new InterpolatorFilterReaderLineEnding(new StringReader("\\${a}"), null, "${", "}", true);
        reader.setEscapeString("\\");
        assertEquals("\\", reader.getEscapeString());

        // Now disable escaping by setting to null
        reader.setEscapeString(null);
        assertNull(reader.getEscapeString());
    }

    @Test
    public void setEscapeStringEmptyShouldDisableEscaping() throws Exception {
        InterpolatorFilterReaderLineEnding reader =
                new InterpolatorFilterReaderLineEnding(new StringReader("\\${a}"), null, "${", "}", true);
        reader.setEscapeString("\\");
        assertEquals("\\", reader.getEscapeString());

        // Now disable escaping by setting to empty string
        reader.setEscapeString("");
        assertNull(reader.getEscapeString());
    }

    @Test
    public void failOnMissingFilterValueThrowsWhenEnabled() throws Exception {
        // mockInterpolator returns null → token is unresolved
        when(mockInterpolator.interpolate(eq("${missing}"), eq(""), isA(RecursionInterceptor.class)))
                .thenReturn(null);

        InterpolatorFilterReaderLineEnding reader = new InterpolatorFilterReaderLineEnding(
                new StringReader("value=${missing}"), mockInterpolator, "${", "}", true);
        reader.setFailOnMissingFilterValue(true);

        assertThrows(IOException.class, () -> IOUtils.toString(reader));
    }

    @Test
    public void failOnMissingFilterValuePassesThroughWhenDisabled() throws Exception {
        // mockInterpolator returns null → token is unresolved
        when(mockInterpolator.interpolate(eq("${missing}"), eq(""), isA(RecursionInterceptor.class)))
                .thenReturn(null);

        InterpolatorFilterReaderLineEnding reader = new InterpolatorFilterReaderLineEnding(
                new StringReader("value=${missing}"), mockInterpolator, "${", "}", true);
        reader.setFailOnMissingFilterValue(false);

        assertEquals("value=${missing}", IOUtils.toString(reader));
    }
}
