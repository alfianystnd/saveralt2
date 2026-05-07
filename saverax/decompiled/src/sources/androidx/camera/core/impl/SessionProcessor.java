package androidx.camera.core.impl;

import android.hardware.camera2.CaptureResult;
import android.util.Pair;
import androidx.camera.core.CameraInfo;
import java.util.Map;
import java.util.Set;

/* loaded from: classes.dex */
public interface SessionProcessor {
    void abortCapture(int i);

    void deInitSession();

    Pair<Long, Long> getRealtimeCaptureLatency();

    Set<Integer> getSupportedCameraOperations();

    SessionConfig initSession(CameraInfo cameraInfo, OutputSurface outputSurface, OutputSurface outputSurface2, OutputSurface outputSurface3);

    void onCaptureSessionEnd();

    void onCaptureSessionStart(RequestProcessor requestProcessor);

    void setParameters(Config config);

    int startCapture(CaptureCallback captureCallback);

    int startRepeating(CaptureCallback captureCallback);

    int startTrigger(Config config, CaptureCallback captureCallback);

    void stopRepeating();

    /* renamed from: androidx.camera.core.impl.SessionProcessor$-CC, reason: invalid class name */
    /* loaded from: classes.dex */
    public final /* synthetic */ class CC {
        public static int $default$startTrigger(SessionProcessor _this, Config config, CaptureCallback callback) {
            return -1;
        }

        public static Pair $default$getRealtimeCaptureLatency(SessionProcessor _this) {
            return null;
        }
    }

    /* loaded from: classes.dex */
    public interface CaptureCallback {
        void onCaptureCompleted(long j, int i, Map<CaptureResult.Key, Object> map);

        void onCaptureFailed(int i);

        void onCaptureProcessStarted(int i);

        void onCaptureSequenceAborted(int i);

        void onCaptureSequenceCompleted(int i);

        void onCaptureStarted(int i, long j);

        /* renamed from: androidx.camera.core.impl.SessionProcessor$CaptureCallback$-CC, reason: invalid class name */
        /* loaded from: classes.dex */
        public final /* synthetic */ class CC {
            public static void $default$onCaptureStarted(CaptureCallback _this, int captureSequenceId, long timestamp) {
            }

            public static void $default$onCaptureProcessStarted(CaptureCallback _this, int captureSequenceId) {
            }

            public static void $default$onCaptureFailed(CaptureCallback _this, int captureSequenceId) {
            }

            public static void $default$onCaptureSequenceCompleted(CaptureCallback _this, int captureSequenceId) {
            }

            public static void $default$onCaptureSequenceAborted(CaptureCallback _this, int captureSequenceId) {
            }

            public static void $default$onCaptureCompleted(CaptureCallback _this, long timestamp, int captureSequenceId, Map map) {
            }
        }
    }
}
