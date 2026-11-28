package org.bytedeco.javacv;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.junit.Test;

import static org.bytedeco.flycapture.global.FlyCapture2.BGGR;
import static org.bytedeco.flycapture.global.FlyCapture2.GBRG;
import static org.bytedeco.flycapture.global.FlyCapture2.GRBG;
import static org.bytedeco.flycapture.global.FlyCapture2.NONE;
import static org.bytedeco.flycapture.global.FlyCapture2.RGGB;
import static org.bytedeco.javacv.FrameGrabber.SENSOR_PATTERN_BGGR;
import static org.bytedeco.javacv.FrameGrabber.SENSOR_PATTERN_GBRG;
import static org.bytedeco.javacv.FrameGrabber.SENSOR_PATTERN_GRBG;
import static org.bytedeco.javacv.FrameGrabber.SENSOR_PATTERN_RGGB;

import static org.bytedeco.opencv.global.opencv_core.IPL_DEPTH_8U;
import static org.bytedeco.opencv.global.opencv_core.IPL_DEPTH_16U;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import static org.mockito.Mockito.*;

public class FlyCapture2FrameGrabberTest {

    // Quick helper to get the reverse of a machine's byte order
    private static ByteOrder nonNativeOrder() {
        return ByteOrder.nativeOrder().equals(ByteOrder.BIG_ENDIAN)
                ? ByteOrder.LITTLE_ENDIAN
                : ByteOrder.BIG_ENDIAN;
    }

    // Create a mock of a FlyCapture2FrameGrabber that allows using the real canReturnRawBufferDirectly for testing
    private static FlyCapture2FrameGrabber createMockGrabber(FrameGrabber.ImageMode mode) {
        FlyCapture2FrameGrabber grabber = mock(FlyCapture2FrameGrabber.class);
        grabber.imageMode = mode;
        when(grabber.canReturnRawBufferDirectly(anyInt(), any(), anyInt(), anyBoolean())).thenCallRealMethod();
        return grabber;
    }

    // 8-bit values should always work fine regardless of endianness
    @Test
    public void testRawMode8BitReturnsDirectlyRegardlessOfEndianness() {
        FlyCapture2FrameGrabber grabber = createMockGrabber(FrameGrabber.ImageMode.RAW);
        assertTrue(grabber.canReturnRawBufferDirectly(IPL_DEPTH_8U, nonNativeOrder(), 1, false));
    }

    // 16-bit values in the wrong byte order should return false
    @Test
    public void testRawMode16BitNonNativeEndianCannotReturnDirectly() {
        FlyCapture2FrameGrabber grabber = createMockGrabber(FrameGrabber.ImageMode.RAW);
        assertFalse(grabber.canReturnRawBufferDirectly(IPL_DEPTH_16U, nonNativeOrder(), 1, false));
    }

    // 16-bit values in the right byte order should return true
    @Test
    public void testRawMode16BitNativeEndianReturnsDirectly() {
        FlyCapture2FrameGrabber grabber = createMockGrabber(FrameGrabber.ImageMode.RAW);
        assertTrue(grabber.canReturnRawBufferDirectly(IPL_DEPTH_16U, ByteOrder.nativeOrder(), 1, false));
    }

    // Color mode with 3 channels should return true
    @Test
    public void testColorMode3ChannelsReturnsDirectly() {
        FlyCapture2FrameGrabber grabber = createMockGrabber(FrameGrabber.ImageMode.COLOR);
        assertTrue(grabber.canReturnRawBufferDirectly(IPL_DEPTH_8U, ByteOrder.nativeOrder(), 3, false));
    }

    // Color mode with only 1 channel needs conversion so it should return false
    @Test
    public void testColorMode1ChannelCannotReturnDirectly() {
        FlyCapture2FrameGrabber grabber = createMockGrabber(FrameGrabber.ImageMode.COLOR);
        assertFalse(grabber.canReturnRawBufferDirectly(IPL_DEPTH_8U, ByteOrder.nativeOrder(), 1, false));
    }

    // Grayscale mode with 1 channel and no Bayer filter should return true
    @Test
    public void testGrayMode1ChannelNonBayerReturnsDirectly() {
        FlyCapture2FrameGrabber grabber = createMockGrabber(FrameGrabber.ImageMode.GRAY);
        assertTrue(grabber.canReturnRawBufferDirectly(IPL_DEPTH_8U, ByteOrder.nativeOrder(), 1, false));
    }

    // Grayscale mode with a Bayer filter still needs conversion so it should return false
    @Test
    public void testGrayMode1ChannelBayerCannotReturnDirectly() {
        FlyCapture2FrameGrabber grabber = createMockGrabber(FrameGrabber.ImageMode.GRAY);
        assertFalse(grabber.canReturnRawBufferDirectly(IPL_DEPTH_8U, ByteOrder.nativeOrder(), 1, true));
    }

    // Grayscale mode with 3 channels needs conversion so it should return false
    @Test
    public void testGrayMode3ChannelsCannotReturnDirectly() {
        FlyCapture2FrameGrabber grabber = createMockGrabber(FrameGrabber.ImageMode.GRAY);
        assertFalse(grabber.canReturnRawBufferDirectly(IPL_DEPTH_8U, ByteOrder.nativeOrder(), 3, false));
    }

    // Known Bayer formats should map to their matching sensor pattern constants
    @Test
    public void testResolveSensorPatternMapsKnownBayerFormats() {
        FlyCapture2FrameGrabber grabber = mock(FlyCapture2FrameGrabber.class);
        when(grabber.resolveSensorPattern(anyInt())).thenCallRealMethod();

        assertEquals(SENSOR_PATTERN_BGGR, grabber.resolveSensorPattern(BGGR));
        assertEquals(SENSOR_PATTERN_GBRG, grabber.resolveSensorPattern(GBRG));
        assertEquals(SENSOR_PATTERN_GRBG, grabber.resolveSensorPattern(GRBG));
        assertEquals(SENSOR_PATTERN_RGGB, grabber.resolveSensorPattern(RGGB));
    }

    // Unknown or NONE Bayer formats should fall back to -1L (its default)
    @Test
    public void testResolveSensorPatternReturnsDefaultUnknown() {
        FlyCapture2FrameGrabber grabber = mock(FlyCapture2FrameGrabber.class);
        when(grabber.resolveSensorPattern(anyInt())).thenCallRealMethod();

        assertEquals(-1L, grabber.resolveSensorPattern(NONE));
        assertEquals(-1L, grabber.resolveSensorPattern(999));
    }

    // 16-bit buffer in non-native byte order should have each pair of bytes swapped
    @Test
    public void testSwapEndiannessSwaps16BitNonNative() {
        FlyCapture2FrameGrabber grabber = mock(FlyCapture2FrameGrabber.class);
        doCallRealMethod().when(grabber).swapEndiannessIfNeeded(any(), any(), anyInt(), anyBoolean());

        byte[] data = new byte[] { 0x01, 0x02, 0x03, 0x04 };
        grabber.swapEndiannessIfNeeded(ByteBuffer.wrap(data), nonNativeOrder(), IPL_DEPTH_16U, false);
        assertArrayEquals(new byte[] { 0x02, 0x01, 0x04, 0x03 }, data);
    }

    // Buffers that are 8-bit, already swapped, or in native byte order should not be modified
    // Probably a janky way of doing this but it works
    @Test
    public void testSwapEndiannessSkipsWhenNotNeeded() {
        FlyCapture2FrameGrabber grabber = mock(FlyCapture2FrameGrabber.class);
        doCallRealMethod().when(grabber).swapEndiannessIfNeeded(any(), any(), anyInt(), anyBoolean());

        byte[] eightBit = new byte[] { 0x01, 0x02, 0x03, 0x04 };
        grabber.swapEndiannessIfNeeded(ByteBuffer.wrap(eightBit), nonNativeOrder(), IPL_DEPTH_8U, false);
        assertArrayEquals(new byte[] { 0x01, 0x02, 0x03, 0x04 }, eightBit);

        byte[] alreadySwapped = new byte[] { 0x01, 0x02, 0x03, 0x04 };
        grabber.swapEndiannessIfNeeded(ByteBuffer.wrap(alreadySwapped), nonNativeOrder(), IPL_DEPTH_16U, true);
        assertArrayEquals(new byte[] { 0x01, 0x02, 0x03, 0x04 }, alreadySwapped);

        byte[] nativeOrder = new byte[] { 0x01, 0x02, 0x03, 0x04 };
        grabber.swapEndiannessIfNeeded(ByteBuffer.wrap(nativeOrder), ByteOrder.nativeOrder(), IPL_DEPTH_16U, false);
        assertArrayEquals(new byte[] { 0x01, 0x02, 0x03, 0x04 }, nativeOrder);
    }
}
