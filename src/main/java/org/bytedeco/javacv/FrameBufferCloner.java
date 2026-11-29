package org.bytedeco.javacv;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.nio.ShortBuffer;

import org.bytedeco.javacpp.BytePointer;
import org.bytedeco.javacpp.DoublePointer;
import org.bytedeco.javacpp.FloatPointer;
import org.bytedeco.javacpp.IntPointer;
import org.bytedeco.javacpp.LongPointer;
import org.bytedeco.javacpp.Pointer;
import org.bytedeco.javacpp.ShortPointer;

/**
 * Helper class extracted from {@link Frame} to clone arrays of NIO buffers
 * into native JavaCPP pointers. Could be further improved using generics,
 * but for now this is pretty close to 1:1 with the original code that was
 * in {@link Frame}
 */
final class FrameBufferCloner {

    private FrameBufferCloner() {
    }

    // Clones srcBuffers into clonedBuffers and returns the backing native Pointer
    static Pointer cloneBufferArray(Buffer[] srcBuffers, Buffer[] clonedBuffers) {
        Pointer opaque = null;

        if (srcBuffers != null && srcBuffers.length > 0) {
            int totalCapacity = 0;
            for (int i = 0; i < srcBuffers.length; i++) {
                srcBuffers[i].rewind();
                totalCapacity += srcBuffers[i].capacity();
            }

            opaque = cloneByType(srcBuffers, clonedBuffers, totalCapacity);

            for (int i = 0; i < srcBuffers.length; i++) {
                srcBuffers[i].rewind();
                clonedBuffers[i].rewind();
            }
        }

        if (opaque != null) {
            opaque.retainReference();
        }
        return opaque;
    }

    // Pick the matching clone helper based on the buffer type
    private static Pointer cloneByType(Buffer[] srcBuffers, Buffer[] clonedBuffers, int totalCapacity) {
        Buffer first = srcBuffers[0];

        if (first instanceof ByteBuffer) {
            return cloneByteBuffers(
                    srcBuffers,
                    clonedBuffers,
                    totalCapacity
            );
        }

        else if (first instanceof ShortBuffer) {
            return cloneShortBuffers(
                    srcBuffers,
                    clonedBuffers,
                    totalCapacity
            );
        }

        else if (first instanceof IntBuffer) {
            return cloneIntBuffers(
                    srcBuffers,
                    clonedBuffers,
                    totalCapacity
            );
        }

        else if (first instanceof LongBuffer) {
            return cloneLongBuffers(
                    srcBuffers,
                    clonedBuffers,
                    totalCapacity
            );
        }

        else if (first instanceof FloatBuffer) {
            return cloneFloatBuffers(
                    srcBuffers,
                    clonedBuffers,
                    totalCapacity
            );
        }

        else if (first instanceof DoubleBuffer) {
            return cloneDoubleBuffers(
                    srcBuffers,
                    clonedBuffers,
                    totalCapacity
            );
        }

        return null;
    }

    private static Pointer cloneByteBuffers(Buffer[] srcBuffers, Buffer[] clonedBuffers, int totalCapacity) {
        BytePointer pointer = new BytePointer(totalCapacity);
        for (int i = 0; i < srcBuffers.length; i++) {
            clonedBuffers[i] = pointer
                    .limit(pointer.position() + srcBuffers[i].limit())
                    .asBuffer().put((ByteBuffer) srcBuffers[i]);

            pointer.position(pointer.limit());
        }
        return pointer;
    }

    private static Pointer cloneShortBuffers(Buffer[] srcBuffers, Buffer[] clonedBuffers, int totalCapacity) {
        ShortPointer pointer = new ShortPointer(totalCapacity);
        for (int i = 0; i < srcBuffers.length; i++) {
            clonedBuffers[i] = pointer
                    .limit(pointer.position() + srcBuffers[i].limit())
                    .asBuffer().put((ShortBuffer) srcBuffers[i]);

            pointer.position(pointer.limit());
        }
        return pointer;
    }

    private static Pointer cloneIntBuffers(Buffer[] srcBuffers, Buffer[] clonedBuffers, int totalCapacity) {
        IntPointer pointer = new IntPointer(totalCapacity);
        for (int i = 0; i < srcBuffers.length; i++) {
            clonedBuffers[i] = pointer
                    .limit(pointer.position() + srcBuffers[i].limit())
                    .asBuffer().put((IntBuffer) srcBuffers[i]);

            pointer.position(pointer.limit());
        }
        return pointer;
    }

    private static Pointer cloneLongBuffers(Buffer[] srcBuffers, Buffer[] clonedBuffers, int totalCapacity) {
        LongPointer pointer = new LongPointer(totalCapacity);
        for (int i = 0; i < srcBuffers.length; i++) {
            clonedBuffers[i] = pointer
                    .limit(pointer.position() + srcBuffers[i].limit())
                    .asBuffer().put((LongBuffer) srcBuffers[i]);

            pointer.position(pointer.limit());
        }
        return pointer;
    }

    private static Pointer cloneFloatBuffers(Buffer[] srcBuffers, Buffer[] clonedBuffers, int totalCapacity) {
        FloatPointer pointer = new FloatPointer(totalCapacity);
        for (int i = 0; i < srcBuffers.length; i++) {
            clonedBuffers[i] = pointer
                    .limit(pointer.position() + srcBuffers[i].limit())
                    .asBuffer().put((FloatBuffer) srcBuffers[i]);

            pointer.position(pointer.limit());
        }
        return pointer;
    }

    private static Pointer cloneDoubleBuffers(Buffer[] srcBuffers, Buffer[] clonedBuffers, int totalCapacity) {
        DoublePointer pointer = new DoublePointer(totalCapacity);
        for (int i = 0; i < srcBuffers.length; i++) {
            clonedBuffers[i] = pointer
                    .limit(pointer.position() + srcBuffers[i].limit())
                    .asBuffer().put((DoubleBuffer) srcBuffers[i]);

            pointer.position(pointer.limit());
        }
        return pointer;
    }
}
