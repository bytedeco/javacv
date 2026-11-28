package org.bytedeco.javacv;

import java.nio.ByteOrder;
import org.junit.Test;

import static org.bytedeco.opencv.global.opencv_core.IPL_DEPTH_8U;
import static org.bytedeco.opencv.global.opencv_core.IPL_DEPTH_16U;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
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
}
