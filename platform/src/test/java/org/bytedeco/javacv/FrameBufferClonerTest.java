package org.bytedeco.javacv;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.nio.ShortBuffer;
import org.bytedeco.javacpp.Pointer;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class FrameBufferClonerTest {

    // Null or empty buffer arrays should return null without throwing
    @Test
    public void testNullAndEmptyBufferArraysReturnNull() {
        assertNull(FrameBufferCloner.cloneBufferArray(null, new Buffer[0]));
        assertNull(FrameBufferCloner.cloneBufferArray(new Buffer[0], new Buffer[0]));
    }

    // Editing the source should not affect the clone
    @Test
    public void testSourceEditingDoesNotEffectClone() {
        ByteBuffer buffer_original = ByteBuffer.wrap(new byte[] { 1, 2, 3 });
        Buffer[] src = new Buffer[] { buffer_original };
        Buffer[] dst = new Buffer[1];

        Pointer opaque = FrameBufferCloner.cloneBufferArray(src, dst);
        assertNotNull(opaque);

        buffer_original.put(0, (byte) 99);
        ByteBuffer buffer_clone = (ByteBuffer) dst[0];
        assertEquals(1, buffer_clone.get(0));
        assertEquals(2, buffer_clone.get(1));
        assertEquals(3, buffer_clone.get(2));
        opaque.releaseReference();
    }

    // ShortBuffer arrays should clone all values accurately
    @Test
    public void testCloneShortBuffers() {
        Buffer[] src = new Buffer[] { ShortBuffer.wrap(new short[] { 1, 2, 3 }) };
        Buffer[] dst = new Buffer[1];

        Pointer opaque = FrameBufferCloner.cloneBufferArray(src, dst);
        assertNotNull(opaque);
        ShortBuffer cloned = (ShortBuffer) dst[0];
        assertEquals(1, cloned.get(0));
        assertEquals(2, cloned.get(1));
        assertEquals(3, cloned.get(2));
        opaque.releaseReference();
    }

    // IntBuffer arrays should clone all values accurately
    @Test
    public void testCloneIntBuffers() {
        Buffer[] src = new Buffer[] { IntBuffer.wrap(new int[] { 1, 2, 3 }) };
        Buffer[] dst = new Buffer[1];

        Pointer opaque = FrameBufferCloner.cloneBufferArray(src, dst);
        assertNotNull(opaque);
        IntBuffer cloned = (IntBuffer) dst[0];
        assertEquals(1, cloned.get(0));
        assertEquals(2, cloned.get(1));
        assertEquals(3, cloned.get(2));
        opaque.releaseReference();
    }

    // LongBuffer arrays should clone all values accurately
    @Test
    public void testCloneLongBuffers() {
        Buffer[] src = new Buffer[] { LongBuffer.wrap(new long[] { 1L, 2L, 3L }) };
        Buffer[] dst = new Buffer[1];

        Pointer opaque = FrameBufferCloner.cloneBufferArray(src, dst);
        assertNotNull(opaque);
        LongBuffer cloned = (LongBuffer) dst[0];
        assertEquals(1L, cloned.get(0));
        assertEquals(2L, cloned.get(1));
        assertEquals(3L, cloned.get(2));
        opaque.releaseReference();
    }

    // FloatBuffer arrays should clone all values accurately
    @Test
    public void testCloneFloatBuffers() {
        Buffer[] src = new Buffer[] { FloatBuffer.wrap(new float[] { 1.1f, -2.22f, 3.333f }) };
        Buffer[] dst = new Buffer[1];

        Pointer opaque = FrameBufferCloner.cloneBufferArray(src, dst);
        assertNotNull(opaque);
        FloatBuffer cloned = (FloatBuffer) dst[0];
        assertEquals(1.1f, cloned.get(0), 1e-6f);
        assertEquals(-2.22f, cloned.get(1), 1e-6f);
        assertEquals(3.333f, cloned.get(2), 1e-6f);
        opaque.releaseReference();
    }

    // DoubleBuffer arrays should clone all values accurately
    @Test
    public void testCloneDoubleBuffers() {
        Buffer[] src = new Buffer[] { DoubleBuffer.wrap(new double[] { 1.1, -2.22, 3.333 }) };
        Buffer[] dst = new Buffer[1];

        Pointer opaque = FrameBufferCloner.cloneBufferArray(src, dst);
        assertNotNull(opaque);
        DoubleBuffer cloned = (DoubleBuffer) dst[0];
        assertEquals(1.1, cloned.get(0), 1e-9);
        assertEquals(-2.22, cloned.get(1), 1e-9);
        assertEquals(3.333, cloned.get(2), 1e-9);
        opaque.releaseReference();
    }
}
