package org.bytedeco.javacv;

/**
 * {@code av_lockmgr_register()} has done nothing since FFmpeg 4.0, and FFmpeg 9.0
 * no longer declares it, so {@link #init()} does nothing either.
 */
@Deprecated
public class FFmpegLockCallback {
    public static synchronized void init() { }
}
