package androidx.camera.camera2.internal.compat.quirk;

import android.hardware.camera2.CameraCharacteristics;
import android.util.Range;
import androidx.camera.camera2.internal.compat.CameraCharacteristicsCompat;
import androidx.camera.core.impl.Quirk;

/* loaded from: classes.dex */
public class AeFpsRangeLegacyQuirk implements Quirk {
    private final Range<Integer> mAeFpsRange;

    public AeFpsRangeLegacyQuirk(CameraCharacteristicsCompat cameraCharacteristicsCompat) {
        Range<Integer>[] availableFpsRanges = (Range[]) cameraCharacteristicsCompat.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES);
        this.mAeFpsRange = pickSuitableFpsRange(availableFpsRanges);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean load(CameraCharacteristicsCompat cameraCharacteristicsCompat) {
        Integer level = (Integer) cameraCharacteristicsCompat.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL);
        return level != null && level.intValue() == 2;
    }

    public Range<Integer> getRange() {
        return this.mAeFpsRange;
    }

    private Range<Integer> pickSuitableFpsRange(Range<Integer>[] availableFpsRanges) {
        if (availableFpsRanges == null || availableFpsRanges.length == 0) {
            return null;
        }
        Range<Integer> pickedRange = null;
        for (Range<Integer> range : availableFpsRanges) {
            Range<Integer> fpsRange = getCorrectedFpsRange(range);
            if (fpsRange.getUpper().intValue() == 30) {
                if (pickedRange == null) {
                    pickedRange = fpsRange;
                } else if (fpsRange.getLower().intValue() < pickedRange.getLower().intValue()) {
                    pickedRange = fpsRange;
                }
            }
        }
        return pickedRange;
    }

    private Range<Integer> getCorrectedFpsRange(Range<Integer> fpsRange) {
        int newUpper = fpsRange.getUpper().intValue();
        int newLower = fpsRange.getLower().intValue();
        if (fpsRange.getUpper().intValue() >= 1000) {
            newUpper = fpsRange.getUpper().intValue() / 1000;
        }
        if (fpsRange.getLower().intValue() >= 1000) {
            newLower = fpsRange.getLower().intValue() / 1000;
        }
        return new Range<>(Integer.valueOf(newLower), Integer.valueOf(newUpper));
    }
}
