/*
 * Copyright (C) 2026 Ajay Police Patil
 *
 * Licensed either under the Apache License, Version 2.0, or (at your option)
 * under the terms of the GNU General Public License as published by
 * the Free Software Foundation (subject to the "Classpath" exception),
 * either version 2, or any later version (collectively, the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *     http://www.gnu.org/licenses/
 *     http://www.gnu.org/software/classpath/license.html
 *
 * or as provided in the LICENSE.txt file that accompanied this code.
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.bytedeco.javacv;

import java.nio.ByteBuffer;
import org.bytedeco.javacpp.indexer.UByteIndexer;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Test cases for the pixel copies of {@link LibgdxFrameConverter}, on frames with padded rows.
 */
public class LibgdxFrameConverterTest {

    @Test public void testBgr2rgbaPaddedRows() {
        Frame frame = createFrame(3);
        ByteBuffer out = ByteBuffer.allocate(frame.imageWidth * frame.imageHeight * 4);

        LibgdxFrameConverter.bgr2rgba((ByteBuffer)frame.image[0], frame.imageWidth, frame.imageHeight, frame.imageStride, out);

        UByteIndexer idx = frame.createIndexer();
        for (int y = 0; y < frame.imageHeight; y++) {
            for (int x = 0; x < frame.imageWidth; x++) {
                int i = (y * frame.imageWidth + x) * 4;
                assertEquals(idx.get(y, x, 2), out.get(i    ) & 0xFF);
                assertEquals(idx.get(y, x, 1), out.get(i + 1) & 0xFF);
                assertEquals(idx.get(y, x, 0), out.get(i + 2) & 0xFF);
                assertEquals(0xFF, out.get(i + 3) & 0xFF);
            }
        }
        idx.release();
        frame.close();
    }

    @Test public void testCopyRowsPaddedRows() {
        Frame frame = createFrame(4);
        ByteBuffer out = ByteBuffer.allocate(frame.imageWidth * frame.imageHeight * 4);

        LibgdxFrameConverter.copyRows((ByteBuffer)frame.image[0], frame.imageWidth * 4, frame.imageHeight, frame.imageStride, out);

        assertFalse(out.hasRemaining());
        UByteIndexer idx = frame.createIndexer();
        for (int y = 0; y < frame.imageHeight; y++) {
            for (int x = 0; x < frame.imageWidth; x++) {
                for (int z = 0; z < 4; z++) {
                    assertEquals(idx.get(y, x, z), out.get((y * frame.imageWidth + x) * 4 + z) & 0xFF);
                }
            }
        }
        idx.release();
        frame.close();
    }

    private static Frame createFrame(int channels) {
        Frame frame = new Frame(5, 4, Frame.DEPTH_UBYTE, channels, 5 * channels + 7);
        UByteIndexer idx = frame.createIndexer();
        for (int y = 0; y < frame.imageHeight; y++) {
            for (int x = 0; x < frame.imageWidth; x++) {
                for (int z = 0; z < channels; z++) {
                    idx.put(y, x, z, 50 * y + 10 * x + z);
                }
            }
        }
        idx.release();
        return frame;
    }
}
