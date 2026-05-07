package androidx.camera.camera2.internal;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.CamcorderProfile;
import android.media.MediaRecorder;
import android.os.Build;
import android.util.Pair;
import android.util.Range;
import android.util.Rational;
import android.util.Size;
import androidx.camera.camera2.internal.compat.CameraAccessExceptionCompat;
import androidx.camera.camera2.internal.compat.CameraCharacteristicsCompat;
import androidx.camera.camera2.internal.compat.CameraManagerCompat;
import androidx.camera.camera2.internal.compat.StreamConfigurationMapCompat;
import androidx.camera.camera2.internal.compat.workaround.ExtraSupportedSurfaceCombinationsContainer;
import androidx.camera.camera2.internal.compat.workaround.ResolutionCorrector;
import androidx.camera.camera2.internal.compat.workaround.TargetAspectRatio;
import androidx.camera.core.CameraUnavailableException;
import androidx.camera.core.DynamicRange;
import androidx.camera.core.impl.AttachedSurfaceInfo;
import androidx.camera.core.impl.CameraMode;
import androidx.camera.core.impl.StreamSpec;
import androidx.camera.core.impl.SurfaceCombination;
import androidx.camera.core.impl.SurfaceConfig;
import androidx.camera.core.impl.SurfaceSizeDefinition;
import androidx.camera.core.impl.UseCaseConfig;
import androidx.camera.core.impl.utils.AspectRatioUtil;
import androidx.camera.core.impl.utils.CompareSizesByArea;
import androidx.camera.core.internal.utils.SizeUtil;
import androidx.core.util.Preconditions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/* loaded from: classes.dex */
final class SupportedSurfaceCombination {
    private static final String TAG = "SupportedSurfaceCombination";
    private final CamcorderProfileHelper mCamcorderProfileHelper;
    private final String mCameraId;
    private final CameraCharacteristicsCompat mCharacteristics;
    private final DisplayInfoManager mDisplayInfoManager;
    private final DynamicRangeResolver mDynamicRangeResolver;
    private final int mHardwareLevel;
    private boolean mIsBurstCaptureSupported;
    private boolean mIsConcurrentCameraModeSupported;
    private boolean mIsRawSupported;
    private boolean mIsStreamUseCaseSupported;
    private boolean mIsUltraHighResolutionSensorSupported;
    SurfaceSizeDefinition mSurfaceSizeDefinition;
    private final List<SurfaceCombination> mSurfaceCombinations = new ArrayList();
    private final List<SurfaceCombination> mUltraHighSurfaceCombinations = new ArrayList();
    private final List<SurfaceCombination> mConcurrentSurfaceCombinations = new ArrayList();
    private final Map<FeatureSettings, List<SurfaceCombination>> mFeatureSettingsToSupportedCombinationsMap = new HashMap();
    private final List<SurfaceCombination> mSurfaceCombinations10Bit = new ArrayList();
    private final List<SurfaceCombination> mSurfaceCombinationsStreamUseCase = new ArrayList();
    List<Integer> mSurfaceSizeDefinitionFormats = new ArrayList();
    private final TargetAspectRatio mTargetAspectRatio = new TargetAspectRatio();
    private final ResolutionCorrector mResolutionCorrector = new ResolutionCorrector();
    private final ExtraSupportedSurfaceCombinationsContainer mExtraSupportedSurfaceCombinationsContainer = new ExtraSupportedSurfaceCombinationsContainer();

    /* JADX INFO: Access modifiers changed from: package-private */
    public SupportedSurfaceCombination(Context context, String cameraId, CameraManagerCompat cameraManagerCompat, CamcorderProfileHelper camcorderProfileHelper) throws CameraUnavailableException {
        this.mIsRawSupported = false;
        this.mIsBurstCaptureSupported = false;
        this.mIsConcurrentCameraModeSupported = false;
        this.mIsStreamUseCaseSupported = false;
        this.mIsUltraHighResolutionSensorSupported = false;
        this.mCameraId = (String) Preconditions.checkNotNull(cameraId);
        this.mCamcorderProfileHelper = (CamcorderProfileHelper) Preconditions.checkNotNull(camcorderProfileHelper);
        this.mDisplayInfoManager = DisplayInfoManager.getInstance(context);
        try {
            this.mCharacteristics = cameraManagerCompat.getCameraCharacteristicsCompat(this.mCameraId);
            Integer keyValue = (Integer) this.mCharacteristics.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL);
            this.mHardwareLevel = keyValue != null ? keyValue.intValue() : 2;
            int[] availableCapabilities = (int[]) this.mCharacteristics.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES);
            if (availableCapabilities != null) {
                for (int capability : availableCapabilities) {
                    if (capability == 3) {
                        this.mIsRawSupported = true;
                    } else if (capability == 6) {
                        this.mIsBurstCaptureSupported = true;
                    } else if (Build.VERSION.SDK_INT >= 31 && capability == 16) {
                        this.mIsUltraHighResolutionSensorSupported = true;
                    }
                }
            }
            this.mDynamicRangeResolver = new DynamicRangeResolver(this.mCharacteristics);
            generateSupportedCombinationList();
            if (this.mIsUltraHighResolutionSensorSupported) {
                generateUltraHighSupportedCombinationList();
            }
            this.mIsConcurrentCameraModeSupported = context.getPackageManager().hasSystemFeature("android.hardware.camera.concurrent");
            if (this.mIsConcurrentCameraModeSupported) {
                generateConcurrentSupportedCombinationList();
            }
            if (this.mDynamicRangeResolver.is10BitDynamicRangeSupported()) {
                generate10BitSupportedCombinationList();
            }
            this.mIsStreamUseCaseSupported = StreamUseCaseUtil.isStreamUseCaseSupported(this.mCharacteristics);
            if (this.mIsStreamUseCaseSupported) {
                generateStreamUseCaseSupportedCombinationList();
            }
            generateSurfaceSizeDefinition();
            checkCustomization();
        } catch (CameraAccessExceptionCompat e) {
            throw CameraUnavailableExceptionHelper.createFrom(e);
        }
    }

    String getCameraId() {
        return this.mCameraId;
    }

    boolean isRawSupported() {
        return this.mIsRawSupported;
    }

    boolean isBurstCaptureSupported() {
        return this.mIsBurstCaptureSupported;
    }

    boolean checkSupported(FeatureSettings featureSettings, List<SurfaceConfig> surfaceConfigList) {
        boolean isSupported = false;
        for (SurfaceCombination surfaceCombination : getSurfaceCombinationsByFeatureSettings(featureSettings)) {
            isSupported = surfaceCombination.getOrderedSupportedSurfaceConfigList(surfaceConfigList) != null;
            if (isSupported) {
                break;
            }
        }
        return isSupported;
    }

    List<SurfaceConfig> getOrderedSupportedStreamUseCaseSurfaceConfigList(FeatureSettings featureSettings, List<SurfaceConfig> surfaceConfigList) {
        if (!StreamUseCaseUtil.shouldUseStreamUseCase(featureSettings)) {
            return null;
        }
        for (SurfaceCombination surfaceCombination : this.mSurfaceCombinationsStreamUseCase) {
            List<SurfaceConfig> orderedSurfaceConfigList = surfaceCombination.getOrderedSupportedSurfaceConfigList(surfaceConfigList);
            if (orderedSurfaceConfigList != null) {
                return orderedSurfaceConfigList;
            }
        }
        return null;
    }

    private List<SurfaceCombination> getSurfaceCombinationsByFeatureSettings(FeatureSettings featureSettings) {
        if (this.mFeatureSettingsToSupportedCombinationsMap.containsKey(featureSettings)) {
            return this.mFeatureSettingsToSupportedCombinationsMap.get(featureSettings);
        }
        List<SurfaceCombination> supportedSurfaceCombinations = new ArrayList<>();
        if (featureSettings.getRequiredMaxBitDepth() == 8) {
            switch (featureSettings.getCameraMode()) {
                case 1:
                    supportedSurfaceCombinations = this.mConcurrentSurfaceCombinations;
                    break;
                case 2:
                    supportedSurfaceCombinations.addAll(this.mUltraHighSurfaceCombinations);
                    supportedSurfaceCombinations.addAll(this.mSurfaceCombinations);
                    break;
                default:
                    supportedSurfaceCombinations.addAll(this.mSurfaceCombinations);
                    break;
            }
        } else if (featureSettings.getRequiredMaxBitDepth() == 10 && featureSettings.getCameraMode() == 0) {
            supportedSurfaceCombinations.addAll(this.mSurfaceCombinations10Bit);
        }
        this.mFeatureSettingsToSupportedCombinationsMap.put(featureSettings, supportedSurfaceCombinations);
        return supportedSurfaceCombinations;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public SurfaceConfig transformSurfaceConfig(int cameraMode, int imageFormat, Size size) {
        return SurfaceConfig.transformSurfaceConfig(cameraMode, imageFormat, size, getUpdatedSurfaceSizeDefinitionByFormat(imageFormat));
    }

    static int getMaxFrameRate(CameraCharacteristicsCompat characteristics, int imageFormat, Size size) {
        try {
            int maxFramerate = (int) (1.0E9d / ((StreamConfigurationMap) characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)).getOutputMinFrameDuration(imageFormat, size));
            return maxFramerate;
        } catch (Exception e) {
            return 0;
        }
    }

    private static int getRangeLength(Range<Integer> range) {
        return (range.getUpper().intValue() - range.getLower().intValue()) + 1;
    }

    private static int getRangeDistance(Range<Integer> firstRange, Range<Integer> secondRange) {
        Preconditions.checkState((firstRange.contains((Range<Integer>) secondRange.getUpper()) || firstRange.contains((Range<Integer>) secondRange.getLower())) ? false : true, "Ranges must not intersect");
        if (firstRange.getLower().intValue() > secondRange.getUpper().intValue()) {
            return firstRange.getLower().intValue() - secondRange.getUpper().intValue();
        }
        return secondRange.getLower().intValue() - firstRange.getUpper().intValue();
    }

    private static Range<Integer> compareIntersectingRanges(Range<Integer> targetFps, Range<Integer> storedRange, Range<Integer> newRange) {
        double storedIntersectionsize = getRangeLength(storedRange.intersect(targetFps));
        double newIntersectionSize = getRangeLength(newRange.intersect(targetFps));
        double newRangeRatio = newIntersectionSize / getRangeLength(newRange);
        double storedRangeRatio = storedIntersectionsize / getRangeLength(storedRange);
        if (newIntersectionSize > storedIntersectionsize) {
            if (newRangeRatio >= 0.5d || newRangeRatio >= storedRangeRatio) {
                return newRange;
            }
        } else if (newIntersectionSize == storedIntersectionsize) {
            if (newRangeRatio > storedRangeRatio) {
                return newRange;
            }
            if (newRangeRatio == storedRangeRatio && newRange.getLower().intValue() > storedRange.getLower().intValue()) {
                return newRange;
            }
        } else if (storedRangeRatio < 0.5d && newRangeRatio > storedRangeRatio) {
            return newRange;
        }
        return storedRange;
    }

    private Range<Integer> getClosestSupportedDeviceFrameRate(Range<Integer> targetFrameRate, int maxFps) {
        if (targetFrameRate == null || targetFrameRate.equals(StreamSpec.FRAME_RATE_RANGE_UNSPECIFIED)) {
            return StreamSpec.FRAME_RATE_RANGE_UNSPECIFIED;
        }
        Range<Integer>[] availableFpsRanges = (Range[]) this.mCharacteristics.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES);
        if (availableFpsRanges == null) {
            return StreamSpec.FRAME_RATE_RANGE_UNSPECIFIED;
        }
        Range<Integer> targetFrameRate2 = new Range<>(Integer.valueOf(Math.min(targetFrameRate.getLower().intValue(), maxFps)), Integer.valueOf(Math.min(targetFrameRate.getUpper().intValue(), maxFps)));
        Range<Integer> bestRange = StreamSpec.FRAME_RATE_RANGE_UNSPECIFIED;
        int currentIntersectSize = 0;
        for (Range<Integer> potentialRange : availableFpsRanges) {
            if (maxFps >= potentialRange.getLower().intValue()) {
                if (bestRange.equals(StreamSpec.FRAME_RATE_RANGE_UNSPECIFIED)) {
                    bestRange = potentialRange;
                }
                if (potentialRange.equals(targetFrameRate2)) {
                    return potentialRange;
                }
                try {
                    Range<Integer> newIntersection = potentialRange.intersect(targetFrameRate2);
                    int newIntersectSize = getRangeLength(newIntersection);
                    if (currentIntersectSize == 0) {
                        bestRange = potentialRange;
                        currentIntersectSize = newIntersectSize;
                    } else if (newIntersectSize >= currentIntersectSize) {
                        bestRange = compareIntersectingRanges(targetFrameRate2, bestRange, potentialRange);
                        currentIntersectSize = getRangeLength(targetFrameRate2.intersect(bestRange));
                    }
                } catch (IllegalArgumentException e) {
                    if (currentIntersectSize == 0) {
                        if (getRangeDistance(potentialRange, targetFrameRate2) < getRangeDistance(bestRange, targetFrameRate2)) {
                            bestRange = potentialRange;
                        } else if (getRangeDistance(potentialRange, targetFrameRate2) == getRangeDistance(bestRange, targetFrameRate2)) {
                            if (potentialRange.getLower().intValue() > bestRange.getUpper().intValue()) {
                                bestRange = potentialRange;
                            } else if (getRangeLength(potentialRange) < getRangeLength(bestRange)) {
                                bestRange = potentialRange;
                            }
                        }
                    }
                }
            }
        }
        return bestRange;
    }

    private Range<Integer> getUpdatedTargetFramerate(Range<Integer> newTargetFramerate, Range<Integer> storedTargetFramerate) {
        if (storedTargetFramerate == null) {
            return newTargetFramerate;
        }
        if (newTargetFramerate == null) {
            return storedTargetFramerate;
        }
        try {
            Range<Integer> updatedTarget = storedTargetFramerate.intersect(newTargetFramerate);
            return updatedTarget;
        } catch (IllegalArgumentException e) {
            return storedTargetFramerate;
        }
    }

    private int getUpdatedMaximumFps(int currentMaxFps, int imageFormat, Size size) {
        return Math.min(currentMaxFps, getMaxFrameRate(this.mCharacteristics, imageFormat, size));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public Pair<Map<UseCaseConfig<?>, StreamSpec>, Map<AttachedSurfaceInfo, StreamSpec>> getSuggestedStreamSpecifications(int cameraMode, List<AttachedSurfaceInfo> attachedSurfaces, Map<UseCaseConfig<?>, List<Size>> newUseCaseConfigsSupportedSizeMap) {
        Map<UseCaseConfig<?>, StreamSpec> suggestedStreamSpecMap;
        Map<AttachedSurfaceInfo, StreamSpec> attachedSurfaceStreamSpecMap;
        Range<Integer> targetFpsRange;
        String str;
        int maxSupportedFps;
        List<Integer> useCasesPriorityOrder;
        Map<UseCaseConfig<?>, DynamicRange> resolvedDynamicRanges;
        Map<Integer, UseCaseConfig<?>> surfaceConfigIndexUseCaseConfigMap;
        String str2;
        FeatureSettings featureSettings;
        Map<Integer, AttachedSurfaceInfo> surfaceConfigIndexAttachedSurfaceInfoMap;
        String str3;
        String str4;
        int maxSupportedFps2;
        Map<Integer, UseCaseConfig<?>> surfaceConfigIndexUseCaseConfigMap2;
        Map<Integer, AttachedSurfaceInfo> surfaceConfigIndexAttachedSurfaceInfoMap2;
        List<Size> savedSizes;
        List<Size> savedSizesForStreamUseCase;
        Range<Integer> targetFpsRange2;
        Map<AttachedSurfaceInfo, StreamSpec> attachedSurfaceStreamSpecMap2;
        int savedConfigMaxFpsForStreamUseCase;
        String str5;
        refreshPreviewSize();
        List<UseCaseConfig<?>> newUseCaseConfigs = new ArrayList<>(newUseCaseConfigsSupportedSizeMap.keySet());
        List<Integer> useCasesPriorityOrder2 = getUseCasesPriorityOrder(newUseCaseConfigs);
        Map<UseCaseConfig<?>, DynamicRange> resolvedDynamicRanges2 = this.mDynamicRangeResolver.resolveAndValidateDynamicRanges(attachedSurfaces, newUseCaseConfigs, useCasesPriorityOrder2);
        FeatureSettings featureSettings2 = createFeatureSettings(cameraMode, resolvedDynamicRanges2);
        boolean isSurfaceCombinationSupported = isUseCasesCombinationSupported(featureSettings2, attachedSurfaces, newUseCaseConfigsSupportedSizeMap);
        String str6 = ".  May be attempting to bind too many use cases. Existing surfaces: ";
        String str7 = " New configs: ";
        String str8 = "No supported surface combination is found for camera device - Id : ";
        if (!isSurfaceCombinationSupported) {
            throw new IllegalArgumentException("No supported surface combination is found for camera device - Id : " + this.mCameraId + ".  May be attempting to bind too many use cases. Existing surfaces: " + attachedSurfaces + " New configs: " + newUseCaseConfigs);
        }
        Range<Integer> targetFpsRange3 = getTargetFpsRange(attachedSurfaces, newUseCaseConfigs, useCasesPriorityOrder2);
        Map<UseCaseConfig<?>, List<Size>> useCaseConfigToFilteredSupportedSizesMap = filterSupportedSizes(newUseCaseConfigsSupportedSizeMap, featureSettings2, targetFpsRange3);
        List<List<Size>> supportedOutputSizesList = new ArrayList<>();
        Iterator<Integer> it = useCasesPriorityOrder2.iterator();
        while (it.hasNext()) {
            Integer index = it.next();
            Iterator<Integer> it2 = it;
            UseCaseConfig<?> useCaseConfig = newUseCaseConfigs.get(index.intValue());
            List<Size> supportedOutputSizes = useCaseConfigToFilteredSupportedSizesMap.get(useCaseConfig);
            supportedOutputSizesList.add(applyResolutionSelectionOrderRelatedWorkarounds(supportedOutputSizes, useCaseConfig.getInputFormat()));
            it = it2;
            useCaseConfigToFilteredSupportedSizesMap = useCaseConfigToFilteredSupportedSizesMap;
        }
        List<List<Size>> allPossibleSizeArrangements = getAllPossibleSizeArrangements(supportedOutputSizesList);
        Map<AttachedSurfaceInfo, StreamSpec> attachedSurfaceStreamSpecMap3 = new HashMap<>();
        Map<UseCaseConfig<?>, StreamSpec> suggestedStreamSpecMap2 = new HashMap<>();
        Map<Integer, AttachedSurfaceInfo> surfaceConfigIndexAttachedSurfaceInfoMap3 = new HashMap<>();
        Map<Integer, UseCaseConfig<?>> surfaceConfigIndexUseCaseConfigMap3 = new HashMap<>();
        boolean containsZsl = StreamUseCaseUtil.containsZslUseCase(attachedSurfaces, newUseCaseConfigs);
        List<SurfaceConfig> orderedSurfaceConfigListForStreamUseCase = null;
        int maxSupportedFps3 = getMaxSupportedFpsFromAttachedSurfaces(attachedSurfaces);
        Map<Integer, AttachedSurfaceInfo> surfaceConfigIndexAttachedSurfaceInfoMap4 = surfaceConfigIndexAttachedSurfaceInfoMap3;
        if (!this.mIsStreamUseCaseSupported || containsZsl) {
            suggestedStreamSpecMap = suggestedStreamSpecMap2;
            attachedSurfaceStreamSpecMap = attachedSurfaceStreamSpecMap3;
            targetFpsRange = targetFpsRange3;
            str = " New configs: ";
            maxSupportedFps = maxSupportedFps3;
            useCasesPriorityOrder = useCasesPriorityOrder2;
            resolvedDynamicRanges = resolvedDynamicRanges2;
            surfaceConfigIndexUseCaseConfigMap = surfaceConfigIndexUseCaseConfigMap3;
            str2 = "No supported surface combination is found for camera device - Id : ";
            featureSettings = featureSettings2;
            surfaceConfigIndexAttachedSurfaceInfoMap = surfaceConfigIndexAttachedSurfaceInfoMap4;
        } else {
            Iterator<List<Size>> it3 = allPossibleSizeArrangements.iterator();
            while (true) {
                if (!it3.hasNext()) {
                    suggestedStreamSpecMap = suggestedStreamSpecMap2;
                    attachedSurfaceStreamSpecMap = attachedSurfaceStreamSpecMap3;
                    targetFpsRange = targetFpsRange3;
                    str = str7;
                    maxSupportedFps = maxSupportedFps3;
                    useCasesPriorityOrder = useCasesPriorityOrder2;
                    resolvedDynamicRanges = resolvedDynamicRanges2;
                    str2 = str8;
                    str5 = str6;
                    featureSettings = featureSettings2;
                    surfaceConfigIndexUseCaseConfigMap = surfaceConfigIndexUseCaseConfigMap3;
                    surfaceConfigIndexAttachedSurfaceInfoMap = surfaceConfigIndexAttachedSurfaceInfoMap4;
                    break;
                }
                Map<Integer, AttachedSurfaceInfo> surfaceConfigIndexAttachedSurfaceInfoMap5 = surfaceConfigIndexAttachedSurfaceInfoMap4;
                List<List<Size>> supportedOutputSizesList2 = supportedOutputSizesList;
                attachedSurfaceStreamSpecMap = attachedSurfaceStreamSpecMap3;
                suggestedStreamSpecMap = suggestedStreamSpecMap2;
                resolvedDynamicRanges = resolvedDynamicRanges2;
                str2 = str8;
                List<Integer> list = useCasesPriorityOrder2;
                targetFpsRange = targetFpsRange3;
                str = str7;
                int i = maxSupportedFps3;
                maxSupportedFps = maxSupportedFps3;
                str5 = str6;
                useCasesPriorityOrder = useCasesPriorityOrder2;
                featureSettings = featureSettings2;
                List<SurfaceConfig> surfaceConfigs = (List) getSurfaceConfigListAndFpsCeiling(cameraMode, attachedSurfaces, it3.next(), newUseCaseConfigs, list, i, surfaceConfigIndexAttachedSurfaceInfoMap5, surfaceConfigIndexUseCaseConfigMap3).first;
                List<SurfaceConfig> orderedSurfaceConfigListForStreamUseCase2 = getOrderedSupportedStreamUseCaseSurfaceConfigList(featureSettings, surfaceConfigs);
                if (orderedSurfaceConfigListForStreamUseCase2 == null) {
                    surfaceConfigIndexUseCaseConfigMap = surfaceConfigIndexUseCaseConfigMap3;
                    surfaceConfigIndexAttachedSurfaceInfoMap = surfaceConfigIndexAttachedSurfaceInfoMap5;
                } else {
                    surfaceConfigIndexUseCaseConfigMap = surfaceConfigIndexUseCaseConfigMap3;
                    surfaceConfigIndexAttachedSurfaceInfoMap = surfaceConfigIndexAttachedSurfaceInfoMap5;
                    if (!StreamUseCaseUtil.areCaptureTypesEligible(surfaceConfigIndexAttachedSurfaceInfoMap, surfaceConfigIndexUseCaseConfigMap, orderedSurfaceConfigListForStreamUseCase2)) {
                        orderedSurfaceConfigListForStreamUseCase2 = null;
                    }
                }
                if (orderedSurfaceConfigListForStreamUseCase2 != null) {
                    if (StreamUseCaseUtil.areStreamUseCasesAvailableForSurfaceConfigs(this.mCharacteristics, orderedSurfaceConfigListForStreamUseCase2)) {
                        orderedSurfaceConfigListForStreamUseCase = orderedSurfaceConfigListForStreamUseCase2;
                        break;
                    }
                    orderedSurfaceConfigListForStreamUseCase2 = null;
                }
                orderedSurfaceConfigListForStreamUseCase = orderedSurfaceConfigListForStreamUseCase2;
                surfaceConfigIndexAttachedSurfaceInfoMap.clear();
                surfaceConfigIndexUseCaseConfigMap.clear();
                surfaceConfigIndexUseCaseConfigMap3 = surfaceConfigIndexUseCaseConfigMap;
                str6 = str5;
                str8 = str2;
                str7 = str;
                supportedOutputSizesList = supportedOutputSizesList2;
                attachedSurfaceStreamSpecMap3 = attachedSurfaceStreamSpecMap;
                suggestedStreamSpecMap2 = suggestedStreamSpecMap;
                resolvedDynamicRanges2 = resolvedDynamicRanges;
                targetFpsRange3 = targetFpsRange;
                maxSupportedFps3 = maxSupportedFps;
                surfaceConfigIndexAttachedSurfaceInfoMap4 = surfaceConfigIndexAttachedSurfaceInfoMap;
                featureSettings2 = featureSettings;
                useCasesPriorityOrder2 = useCasesPriorityOrder;
            }
            if (orderedSurfaceConfigListForStreamUseCase == null && !isSurfaceCombinationSupported) {
                throw new IllegalArgumentException(str2 + this.mCameraId + str5 + attachedSurfaces + str + newUseCaseConfigs);
            }
        }
        List<SurfaceConfig> orderedSurfaceConfigListForStreamUseCase3 = orderedSurfaceConfigListForStreamUseCase;
        Iterator<List<Size>> it4 = allPossibleSizeArrangements.iterator();
        int savedConfigMaxFps = Integer.MAX_VALUE;
        int savedConfigMaxFpsForStreamUseCase2 = Integer.MAX_VALUE;
        int savedConfigMaxFps2 = 0;
        List<Size> savedSizesForStreamUseCase2 = null;
        List<Size> savedSizes2 = null;
        boolean supportedSizesFound = false;
        while (true) {
            boolean supportedSizesFound2 = it4.hasNext();
            if (!supportedSizesFound2) {
                str3 = str2;
                str4 = str;
                maxSupportedFps2 = maxSupportedFps;
                surfaceConfigIndexUseCaseConfigMap2 = surfaceConfigIndexUseCaseConfigMap;
                surfaceConfigIndexAttachedSurfaceInfoMap2 = surfaceConfigIndexAttachedSurfaceInfoMap;
                savedSizes = savedSizes2;
                savedSizesForStreamUseCase = savedSizesForStreamUseCase2;
                break;
            }
            List<Size> possibleSizeList = it4.next();
            int savedConfigMaxFpsForStreamUseCase3 = savedConfigMaxFpsForStreamUseCase2;
            int savedConfigMaxFps3 = savedConfigMaxFps;
            int savedConfigMaxFps4 = maxSupportedFps;
            str4 = str;
            surfaceConfigIndexUseCaseConfigMap2 = surfaceConfigIndexUseCaseConfigMap;
            str3 = str2;
            surfaceConfigIndexAttachedSurfaceInfoMap2 = surfaceConfigIndexAttachedSurfaceInfoMap;
            Pair<List<SurfaceConfig>, Integer> resultPair = getSurfaceConfigListAndFpsCeiling(cameraMode, attachedSurfaces, possibleSizeList, newUseCaseConfigs, useCasesPriorityOrder, savedConfigMaxFps4, null, null);
            List<SurfaceConfig> surfaceConfigList = (List) resultPair.first;
            int currentConfigFramerateCeiling = ((Integer) resultPair.second).intValue();
            boolean isConfigFrameRateAcceptable = true;
            if (targetFpsRange == null) {
                maxSupportedFps2 = maxSupportedFps;
            } else {
                maxSupportedFps2 = maxSupportedFps;
                if (maxSupportedFps2 > currentConfigFramerateCeiling && currentConfigFramerateCeiling < targetFpsRange.getLower().intValue()) {
                    isConfigFrameRateAcceptable = false;
                }
            }
            if (supportedSizesFound || !checkSupported(featureSettings, surfaceConfigList)) {
                savedConfigMaxFps = savedConfigMaxFps3;
            } else {
                savedConfigMaxFps = savedConfigMaxFps3;
                if (savedConfigMaxFps == Integer.MAX_VALUE) {
                    savedConfigMaxFps = currentConfigFramerateCeiling;
                    savedSizes2 = possibleSizeList;
                } else if (savedConfigMaxFps < currentConfigFramerateCeiling) {
                    savedConfigMaxFps = currentConfigFramerateCeiling;
                    savedSizes2 = possibleSizeList;
                }
                if (isConfigFrameRateAcceptable) {
                    savedConfigMaxFps = currentConfigFramerateCeiling;
                    savedSizes2 = possibleSizeList;
                    supportedSizesFound = true;
                    if (savedConfigMaxFps2 != 0) {
                        savedSizes = savedSizes2;
                        savedSizesForStreamUseCase = savedSizesForStreamUseCase2;
                        savedConfigMaxFpsForStreamUseCase2 = savedConfigMaxFpsForStreamUseCase3;
                        break;
                    }
                }
            }
            if (orderedSurfaceConfigListForStreamUseCase3 == null || savedConfigMaxFps2 != 0) {
                savedConfigMaxFpsForStreamUseCase = savedConfigMaxFpsForStreamUseCase3;
            } else if (getOrderedSupportedStreamUseCaseSurfaceConfigList(featureSettings, surfaceConfigList) == null) {
                savedConfigMaxFpsForStreamUseCase = savedConfigMaxFpsForStreamUseCase3;
            } else {
                if (savedConfigMaxFpsForStreamUseCase3 == Integer.MAX_VALUE) {
                    savedConfigMaxFpsForStreamUseCase2 = currentConfigFramerateCeiling;
                    savedSizesForStreamUseCase2 = possibleSizeList;
                } else if (savedConfigMaxFpsForStreamUseCase3 >= currentConfigFramerateCeiling) {
                    savedConfigMaxFpsForStreamUseCase2 = savedConfigMaxFpsForStreamUseCase3;
                } else {
                    savedConfigMaxFpsForStreamUseCase2 = currentConfigFramerateCeiling;
                    savedSizesForStreamUseCase2 = possibleSizeList;
                }
                if (isConfigFrameRateAcceptable) {
                    savedConfigMaxFpsForStreamUseCase2 = currentConfigFramerateCeiling;
                    savedSizesForStreamUseCase2 = possibleSizeList;
                    savedConfigMaxFps2 = 1;
                    if (supportedSizesFound) {
                        savedSizes = savedSizes2;
                        savedSizesForStreamUseCase = savedSizesForStreamUseCase2;
                        break;
                    }
                } else {
                    continue;
                }
                maxSupportedFps = maxSupportedFps2;
                surfaceConfigIndexAttachedSurfaceInfoMap = surfaceConfigIndexAttachedSurfaceInfoMap2;
                surfaceConfigIndexUseCaseConfigMap = surfaceConfigIndexUseCaseConfigMap2;
                str2 = str3;
                str = str4;
            }
            savedConfigMaxFpsForStreamUseCase2 = savedConfigMaxFpsForStreamUseCase;
            maxSupportedFps = maxSupportedFps2;
            surfaceConfigIndexAttachedSurfaceInfoMap = surfaceConfigIndexAttachedSurfaceInfoMap2;
            surfaceConfigIndexUseCaseConfigMap = surfaceConfigIndexUseCaseConfigMap2;
            str2 = str3;
            str = str4;
        }
        if (savedSizes == null) {
            throw new IllegalArgumentException(str3 + this.mCameraId + " and Hardware level: " + this.mHardwareLevel + ". May be the specified resolution is too large and not supported. Existing surfaces: " + attachedSurfaces + str4 + newUseCaseConfigs);
        }
        Range<Integer> targetFramerateForDevice = null;
        if (targetFpsRange == null) {
            targetFpsRange2 = targetFpsRange;
        } else {
            targetFpsRange2 = targetFpsRange;
            targetFramerateForDevice = getClosestSupportedDeviceFrameRate(targetFpsRange2, savedConfigMaxFps);
        }
        for (UseCaseConfig<?> useCaseConfig2 : newUseCaseConfigs) {
            Range<Integer> targetFpsRange4 = targetFpsRange2;
            int maxSupportedFps4 = maxSupportedFps2;
            Size resolutionForUseCase = savedSizes.get(useCasesPriorityOrder.indexOf(Integer.valueOf(newUseCaseConfigs.indexOf(useCaseConfig2))));
            StreamSpec.Builder streamSpecBuilder = StreamSpec.builder(resolutionForUseCase).setDynamicRange((DynamicRange) Preconditions.checkNotNull(resolvedDynamicRanges.get(useCaseConfig2))).setImplementationOptions(StreamUseCaseUtil.getStreamSpecImplementationOptions(useCaseConfig2));
            if (targetFramerateForDevice != null) {
                streamSpecBuilder.setExpectedFrameRateRange(targetFramerateForDevice);
            }
            suggestedStreamSpecMap.put(useCaseConfig2, streamSpecBuilder.build());
            targetFramerateForDevice = targetFramerateForDevice;
            targetFpsRange2 = targetFpsRange4;
            maxSupportedFps2 = maxSupportedFps4;
        }
        Map<UseCaseConfig<?>, StreamSpec> suggestedStreamSpecMap3 = suggestedStreamSpecMap;
        if (orderedSurfaceConfigListForStreamUseCase3 == null || savedConfigMaxFps != savedConfigMaxFpsForStreamUseCase2) {
            attachedSurfaceStreamSpecMap2 = attachedSurfaceStreamSpecMap;
        } else if (savedSizes.size() != savedSizesForStreamUseCase.size()) {
            attachedSurfaceStreamSpecMap2 = attachedSurfaceStreamSpecMap;
        } else {
            boolean hasDifferenceSavedSizes = false;
            int i2 = 0;
            while (true) {
                if (i2 >= savedSizes.size()) {
                    break;
                }
                if (savedSizes.get(i2).equals(savedSizesForStreamUseCase.get(i2))) {
                    i2++;
                } else {
                    hasDifferenceSavedSizes = true;
                    break;
                }
            }
            if (hasDifferenceSavedSizes) {
                attachedSurfaceStreamSpecMap2 = attachedSurfaceStreamSpecMap;
            } else {
                attachedSurfaceStreamSpecMap2 = attachedSurfaceStreamSpecMap;
                boolean hasStreamUseCaseOverride = StreamUseCaseUtil.populateStreamUseCaseStreamSpecOptionWithInteropOverride(this.mCharacteristics, attachedSurfaces, suggestedStreamSpecMap3, attachedSurfaceStreamSpecMap2);
                if (!hasStreamUseCaseOverride) {
                    StreamUseCaseUtil.populateStreamUseCaseStreamSpecOptionWithSupportedSurfaceConfigs(suggestedStreamSpecMap3, attachedSurfaceStreamSpecMap2, surfaceConfigIndexAttachedSurfaceInfoMap2, surfaceConfigIndexUseCaseConfigMap2, orderedSurfaceConfigListForStreamUseCase3);
                }
            }
        }
        return new Pair<>(suggestedStreamSpecMap3, attachedSurfaceStreamSpecMap2);
    }

    private FeatureSettings createFeatureSettings(int cameraMode, Map<UseCaseConfig<?>, DynamicRange> resolvedDynamicRanges) {
        int requiredMaxBitDepth = getRequiredMaxBitDepth(resolvedDynamicRanges);
        if (cameraMode != 0 && requiredMaxBitDepth == 10) {
            throw new IllegalArgumentException(String.format("Camera device id is %s. 10 bit dynamic range is not currently supported in %s camera mode.", this.mCameraId, CameraMode.toLabelString(cameraMode)));
        }
        return FeatureSettings.m56of(cameraMode, requiredMaxBitDepth);
    }

    private boolean isUseCasesCombinationSupported(FeatureSettings featureSettings, List<AttachedSurfaceInfo> attachedSurfaces, Map<UseCaseConfig<?>, List<Size>> newUseCaseConfigsSupportedSizeMap) {
        List<SurfaceConfig> surfaceConfigs = new ArrayList<>();
        for (AttachedSurfaceInfo attachedSurface : attachedSurfaces) {
            surfaceConfigs.add(attachedSurface.getSurfaceConfig());
        }
        CompareSizesByArea compareSizesByArea = new CompareSizesByArea();
        for (UseCaseConfig<?> useCaseConfig : newUseCaseConfigsSupportedSizeMap.keySet()) {
            List<Size> supportedSizes = newUseCaseConfigsSupportedSizeMap.get(useCaseConfig);
            Preconditions.checkArgument((supportedSizes == null || supportedSizes.isEmpty()) ? false : true, "No available output size is found for " + useCaseConfig + ".");
            Size minSize = (Size) Collections.min(supportedSizes, compareSizesByArea);
            int imageFormat = useCaseConfig.getInputFormat();
            surfaceConfigs.add(SurfaceConfig.transformSurfaceConfig(featureSettings.getCameraMode(), imageFormat, minSize, getUpdatedSurfaceSizeDefinitionByFormat(imageFormat)));
        }
        return checkSupported(featureSettings, surfaceConfigs);
    }

    private Range<Integer> getTargetFpsRange(List<AttachedSurfaceInfo> attachedSurfaces, List<UseCaseConfig<?>> newUseCaseConfigs, List<Integer> useCasesPriorityOrder) {
        Range<Integer> targetFramerateForConfig = null;
        for (AttachedSurfaceInfo attachedSurfaceInfo : attachedSurfaces) {
            targetFramerateForConfig = getUpdatedTargetFramerate(attachedSurfaceInfo.getTargetFrameRate(), targetFramerateForConfig);
        }
        for (Integer index : useCasesPriorityOrder) {
            targetFramerateForConfig = getUpdatedTargetFramerate(newUseCaseConfigs.get(index.intValue()).getTargetFrameRate(null), targetFramerateForConfig);
        }
        return targetFramerateForConfig;
    }

    private int getMaxSupportedFpsFromAttachedSurfaces(List<AttachedSurfaceInfo> attachedSurfaces) {
        int existingSurfaceFrameRateCeiling = Integer.MAX_VALUE;
        for (AttachedSurfaceInfo attachedSurfaceInfo : attachedSurfaces) {
            existingSurfaceFrameRateCeiling = getUpdatedMaximumFps(existingSurfaceFrameRateCeiling, attachedSurfaceInfo.getImageFormat(), attachedSurfaceInfo.getSize());
        }
        return existingSurfaceFrameRateCeiling;
    }

    private Map<UseCaseConfig<?>, List<Size>> filterSupportedSizes(Map<UseCaseConfig<?>, List<Size>> newUseCaseConfigsSupportedSizeMap, FeatureSettings featureSettings, Range<Integer> targetFpsRange) {
        Map<UseCaseConfig<?>, List<Size>> filteredUseCaseConfigToSupportedSizesMap = new HashMap<>();
        for (UseCaseConfig<?> useCaseConfig : newUseCaseConfigsSupportedSizeMap.keySet()) {
            List<Size> reducedSizeList = new ArrayList<>();
            Map<SurfaceConfig.ConfigSize, Set<Integer>> configSizeUniqueMaxFpsMap = new HashMap<>();
            for (Size size : newUseCaseConfigsSupportedSizeMap.get(useCaseConfig)) {
                int imageFormat = useCaseConfig.getInputFormat();
                SurfaceConfig.ConfigSize configSize = SurfaceConfig.transformSurfaceConfig(featureSettings.getCameraMode(), imageFormat, size, getUpdatedSurfaceSizeDefinitionByFormat(imageFormat)).getConfigSize();
                int maxFrameRate = Integer.MAX_VALUE;
                if (targetFpsRange != null) {
                    maxFrameRate = getMaxFrameRate(this.mCharacteristics, imageFormat, size);
                }
                Set<Integer> uniqueMaxFrameRates = configSizeUniqueMaxFpsMap.get(configSize);
                if (uniqueMaxFrameRates == null) {
                    uniqueMaxFrameRates = new HashSet<>();
                    configSizeUniqueMaxFpsMap.put(configSize, uniqueMaxFrameRates);
                }
                if (!uniqueMaxFrameRates.contains(Integer.valueOf(maxFrameRate))) {
                    reducedSizeList.add(size);
                    uniqueMaxFrameRates.add(Integer.valueOf(maxFrameRate));
                }
            }
            filteredUseCaseConfigToSupportedSizesMap.put(useCaseConfig, reducedSizeList);
        }
        return filteredUseCaseConfigToSupportedSizesMap;
    }

    private Pair<List<SurfaceConfig>, Integer> getSurfaceConfigListAndFpsCeiling(int cameraMode, List<AttachedSurfaceInfo> attachedSurfaces, List<Size> possibleSizeList, List<UseCaseConfig<?>> newUseCaseConfigs, List<Integer> useCasesPriorityOrder, int currentConfigFramerateCeiling, Map<Integer, AttachedSurfaceInfo> surfaceConfigIndexAttachedSurfaceInfoMap, Map<Integer, UseCaseConfig<?>> surfaceConfigIndexUseCaseConfigMap) {
        List<SurfaceConfig> surfaceConfigList = new ArrayList<>();
        for (AttachedSurfaceInfo attachedSurfaceInfo : attachedSurfaces) {
            surfaceConfigList.add(attachedSurfaceInfo.getSurfaceConfig());
            if (surfaceConfigIndexAttachedSurfaceInfoMap != null) {
                surfaceConfigIndexAttachedSurfaceInfoMap.put(Integer.valueOf(surfaceConfigList.size() - 1), attachedSurfaceInfo);
            }
        }
        for (int i = 0; i < possibleSizeList.size(); i++) {
            Size size = possibleSizeList.get(i);
            UseCaseConfig<?> newUseCase = newUseCaseConfigs.get(useCasesPriorityOrder.get(i).intValue());
            int imageFormat = newUseCase.getInputFormat();
            SurfaceConfig surfaceConfig = SurfaceConfig.transformSurfaceConfig(cameraMode, imageFormat, size, getUpdatedSurfaceSizeDefinitionByFormat(imageFormat));
            surfaceConfigList.add(surfaceConfig);
            if (surfaceConfigIndexUseCaseConfigMap != null) {
                surfaceConfigIndexUseCaseConfigMap.put(Integer.valueOf(surfaceConfigList.size() - 1), newUseCase);
            }
            currentConfigFramerateCeiling = getUpdatedMaximumFps(currentConfigFramerateCeiling, newUseCase.getInputFormat(), size);
        }
        return new Pair<>(surfaceConfigList, Integer.valueOf(currentConfigFramerateCeiling));
    }

    List<Size> applyResolutionSelectionOrderRelatedWorkarounds(List<Size> sizeList, int imageFormat) {
        List<Size> aspectRatioMatchedSizeList;
        int targetAspectRatio = this.mTargetAspectRatio.get(this.mCameraId, this.mCharacteristics);
        Rational ratio = null;
        switch (targetAspectRatio) {
            case 0:
                ratio = AspectRatioUtil.ASPECT_RATIO_4_3;
                break;
            case 1:
                ratio = AspectRatioUtil.ASPECT_RATIO_16_9;
                break;
            case 2:
                Size maxJpegSize = getUpdatedSurfaceSizeDefinitionByFormat(256).getMaximumSize(256);
                ratio = new Rational(maxJpegSize.getWidth(), maxJpegSize.getHeight());
                break;
            case 3:
                ratio = null;
                break;
        }
        if (ratio == null) {
            aspectRatioMatchedSizeList = sizeList;
        } else {
            ArrayList arrayList = new ArrayList();
            List<Size> resultList = new ArrayList<>();
            for (Size size : sizeList) {
                if (AspectRatioUtil.hasMatchingAspectRatio(size, ratio)) {
                    arrayList.add(size);
                } else {
                    resultList.add(size);
                }
            }
            resultList.addAll(0, arrayList);
            aspectRatioMatchedSizeList = resultList;
        }
        return this.mResolutionCorrector.insertOrPrioritize(SurfaceConfig.getConfigType(imageFormat), aspectRatioMatchedSizeList);
    }

    private static int getRequiredMaxBitDepth(Map<UseCaseConfig<?>, DynamicRange> resolvedDynamicRanges) {
        for (DynamicRange dynamicRange : resolvedDynamicRanges.values()) {
            if (dynamicRange.getBitDepth() == 10) {
                return 10;
            }
        }
        return 8;
    }

    private List<Integer> getUseCasesPriorityOrder(List<UseCaseConfig<?>> newUseCaseConfigs) {
        List<Integer> priorityOrder = new ArrayList<>();
        List<Integer> priorityValueList = new ArrayList<>();
        Iterator<UseCaseConfig<?>> it = newUseCaseConfigs.iterator();
        while (it.hasNext()) {
            int priority = it.next().getSurfaceOccupancyPriority(0);
            if (!priorityValueList.contains(Integer.valueOf(priority))) {
                priorityValueList.add(Integer.valueOf(priority));
            }
        }
        Collections.sort(priorityValueList);
        Collections.reverse(priorityValueList);
        Iterator<Integer> it2 = priorityValueList.iterator();
        while (it2.hasNext()) {
            int priorityValue = it2.next().intValue();
            for (UseCaseConfig<?> config : newUseCaseConfigs) {
                if (priorityValue == config.getSurfaceOccupancyPriority(0)) {
                    priorityOrder.add(Integer.valueOf(newUseCaseConfigs.indexOf(config)));
                }
            }
        }
        return priorityOrder;
    }

    private List<List<Size>> getAllPossibleSizeArrangements(List<List<Size>> supportedOutputSizesList) {
        int totalArrangementsCount = 1;
        for (List<Size> supportedOutputSizes : supportedOutputSizesList) {
            totalArrangementsCount *= supportedOutputSizes.size();
        }
        if (totalArrangementsCount == 0) {
            throw new IllegalArgumentException("Failed to find supported resolutions.");
        }
        List<List<Size>> allPossibleSizeArrangements = new ArrayList<>();
        for (int i = 0; i < totalArrangementsCount; i++) {
            List<Size> sizeList = new ArrayList<>();
            allPossibleSizeArrangements.add(sizeList);
        }
        int currentRunCount = totalArrangementsCount;
        int nextRunCount = currentRunCount / supportedOutputSizesList.get(0).size();
        for (int currentIndex = 0; currentIndex < supportedOutputSizesList.size(); currentIndex++) {
            List<Size> supportedOutputSizes2 = supportedOutputSizesList.get(currentIndex);
            for (int i2 = 0; i2 < totalArrangementsCount; i2++) {
                List<Size> surfaceConfigList = allPossibleSizeArrangements.get(i2);
                surfaceConfigList.add(supportedOutputSizes2.get((i2 % currentRunCount) / nextRunCount));
            }
            int i3 = supportedOutputSizesList.size();
            if (currentIndex < i3 - 1) {
                currentRunCount = nextRunCount;
                nextRunCount = currentRunCount / supportedOutputSizesList.get(currentIndex + 1).size();
            }
        }
        return allPossibleSizeArrangements;
    }

    private Size getMaxOutputSizeByFormat(StreamConfigurationMap map, int imageFormat, boolean highResolutionIncluded) {
        Size[] outputSizes;
        Size[] highResolutionOutputSizes;
        if (imageFormat == 34) {
            outputSizes = map.getOutputSizes(SurfaceTexture.class);
        } else {
            outputSizes = map.getOutputSizes(imageFormat);
        }
        if (outputSizes == null || outputSizes.length == 0) {
            return null;
        }
        CompareSizesByArea compareSizesByArea = new CompareSizesByArea();
        Size maxSize = (Size) Collections.max(Arrays.asList(outputSizes), compareSizesByArea);
        Size maxHighResolutionSize = SizeUtil.RESOLUTION_ZERO;
        if (Build.VERSION.SDK_INT >= 23 && highResolutionIncluded && (highResolutionOutputSizes = Api23Impl.getHighResolutionOutputSizes(map, imageFormat)) != null && highResolutionOutputSizes.length > 0) {
            maxHighResolutionSize = (Size) Collections.max(Arrays.asList(highResolutionOutputSizes), compareSizesByArea);
        }
        return (Size) Collections.max(Arrays.asList(maxSize, maxHighResolutionSize), compareSizesByArea);
    }

    private void generateSupportedCombinationList() {
        this.mSurfaceCombinations.addAll(GuaranteedConfigurationsUtil.generateSupportedCombinationList(this.mHardwareLevel, this.mIsRawSupported, this.mIsBurstCaptureSupported));
        this.mSurfaceCombinations.addAll(this.mExtraSupportedSurfaceCombinationsContainer.get(this.mCameraId, this.mHardwareLevel));
    }

    private void generateUltraHighSupportedCombinationList() {
        this.mUltraHighSurfaceCombinations.addAll(GuaranteedConfigurationsUtil.getUltraHighResolutionSupportedCombinationList());
    }

    private void generateConcurrentSupportedCombinationList() {
        this.mConcurrentSurfaceCombinations.addAll(GuaranteedConfigurationsUtil.getConcurrentSupportedCombinationList());
    }

    private void generate10BitSupportedCombinationList() {
        this.mSurfaceCombinations10Bit.addAll(GuaranteedConfigurationsUtil.get10BitSupportedCombinationList());
    }

    private void generateStreamUseCaseSupportedCombinationList() {
        if (Build.VERSION.SDK_INT >= 33) {
            this.mSurfaceCombinationsStreamUseCase.addAll(GuaranteedConfigurationsUtil.getStreamUseCaseSupportedCombinationList());
        }
    }

    private void checkCustomization() {
    }

    private void generateSurfaceSizeDefinition() {
        Size previewSize = this.mDisplayInfoManager.getPreviewSize();
        Size recordSize = getRecordSize();
        this.mSurfaceSizeDefinition = SurfaceSizeDefinition.create(SizeUtil.RESOLUTION_VGA, new HashMap(), previewSize, new HashMap(), recordSize, new HashMap(), new HashMap());
    }

    SurfaceSizeDefinition getUpdatedSurfaceSizeDefinitionByFormat(int format) {
        if (!this.mSurfaceSizeDefinitionFormats.contains(Integer.valueOf(format))) {
            updateS720pOrS1440pSizeByFormat(this.mSurfaceSizeDefinition.getS720pSizeMap(), SizeUtil.RESOLUTION_720P, format);
            updateS720pOrS1440pSizeByFormat(this.mSurfaceSizeDefinition.getS1440pSizeMap(), SizeUtil.RESOLUTION_1440P, format);
            updateMaximumSizeByFormat(this.mSurfaceSizeDefinition.getMaximumSizeMap(), format);
            updateUltraMaximumSizeByFormat(this.mSurfaceSizeDefinition.getUltraMaximumSizeMap(), format);
            this.mSurfaceSizeDefinitionFormats.add(Integer.valueOf(format));
        }
        return this.mSurfaceSizeDefinition;
    }

    private void updateS720pOrS1440pSizeByFormat(Map<Integer, Size> sizeMap, Size targetSize, int format) {
        if (!this.mIsConcurrentCameraModeSupported) {
            return;
        }
        StreamConfigurationMap originalMap = this.mCharacteristics.getStreamConfigurationMapCompat().toStreamConfigurationMap();
        Size maxOutputSize = getMaxOutputSizeByFormat(originalMap, format, false);
        sizeMap.put(Integer.valueOf(format), maxOutputSize == null ? targetSize : (Size) Collections.min(Arrays.asList(targetSize, maxOutputSize), new CompareSizesByArea()));
    }

    private void updateMaximumSizeByFormat(Map<Integer, Size> sizeMap, int format) {
        StreamConfigurationMap originalMap = this.mCharacteristics.getStreamConfigurationMapCompat().toStreamConfigurationMap();
        Size maxOutputSize = getMaxOutputSizeByFormat(originalMap, format, true);
        if (maxOutputSize != null) {
            sizeMap.put(Integer.valueOf(format), maxOutputSize);
        }
    }

    private void updateUltraMaximumSizeByFormat(Map<Integer, Size> sizeMap, int format) {
        StreamConfigurationMap maximumResolutionMap;
        if (Build.VERSION.SDK_INT < 31 || !this.mIsUltraHighResolutionSensorSupported || (maximumResolutionMap = (StreamConfigurationMap) this.mCharacteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP_MAXIMUM_RESOLUTION)) == null) {
            return;
        }
        sizeMap.put(Integer.valueOf(format), getMaxOutputSizeByFormat(maximumResolutionMap, format, true));
    }

    private void refreshPreviewSize() {
        this.mDisplayInfoManager.refresh();
        if (this.mSurfaceSizeDefinition == null) {
            generateSurfaceSizeDefinition();
        } else {
            Size previewSize = this.mDisplayInfoManager.getPreviewSize();
            this.mSurfaceSizeDefinition = SurfaceSizeDefinition.create(this.mSurfaceSizeDefinition.getAnalysisSize(), this.mSurfaceSizeDefinition.getS720pSizeMap(), previewSize, this.mSurfaceSizeDefinition.getS1440pSizeMap(), this.mSurfaceSizeDefinition.getRecordSize(), this.mSurfaceSizeDefinition.getMaximumSizeMap(), this.mSurfaceSizeDefinition.getUltraMaximumSizeMap());
        }
    }

    private Size getRecordSize() {
        try {
            int cameraId = Integer.parseInt(this.mCameraId);
            CamcorderProfile profile = null;
            if (this.mCamcorderProfileHelper.hasProfile(cameraId, 1)) {
                profile = this.mCamcorderProfileHelper.get(cameraId, 1);
            }
            if (profile != null) {
                return new Size(profile.videoFrameWidth, profile.videoFrameHeight);
            }
            return getRecordSizeByHasProfile(cameraId);
        } catch (NumberFormatException e) {
            return getRecordSizeFromStreamConfigurationMap();
        }
    }

    private Size getRecordSizeFromStreamConfigurationMap() {
        StreamConfigurationMapCompat mapCompat = this.mCharacteristics.getStreamConfigurationMapCompat();
        Size[] videoSizeArr = mapCompat.toStreamConfigurationMap().getOutputSizes(MediaRecorder.class);
        if (videoSizeArr == null) {
            return SizeUtil.RESOLUTION_480P;
        }
        Arrays.sort(videoSizeArr, new CompareSizesByArea(true));
        for (Size size : videoSizeArr) {
            if (size.getWidth() <= SizeUtil.RESOLUTION_1080P.getWidth() && size.getHeight() <= SizeUtil.RESOLUTION_1080P.getHeight()) {
                return size;
            }
        }
        return SizeUtil.RESOLUTION_480P;
    }

    private Size getRecordSizeByHasProfile(int cameraId) {
        Size recordSize = SizeUtil.RESOLUTION_480P;
        CamcorderProfile profile = null;
        if (this.mCamcorderProfileHelper.hasProfile(cameraId, 10)) {
            profile = this.mCamcorderProfileHelper.get(cameraId, 10);
        } else if (this.mCamcorderProfileHelper.hasProfile(cameraId, 8)) {
            profile = this.mCamcorderProfileHelper.get(cameraId, 8);
        } else if (this.mCamcorderProfileHelper.hasProfile(cameraId, 12)) {
            profile = this.mCamcorderProfileHelper.get(cameraId, 12);
        } else if (this.mCamcorderProfileHelper.hasProfile(cameraId, 6)) {
            profile = this.mCamcorderProfileHelper.get(cameraId, 6);
        } else if (this.mCamcorderProfileHelper.hasProfile(cameraId, 5)) {
            profile = this.mCamcorderProfileHelper.get(cameraId, 5);
        } else if (this.mCamcorderProfileHelper.hasProfile(cameraId, 4)) {
            profile = this.mCamcorderProfileHelper.get(cameraId, 4);
        }
        if (profile != null) {
            Size recordSize2 = new Size(profile.videoFrameWidth, profile.videoFrameHeight);
            return recordSize2;
        }
        return recordSize;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public static class Api23Impl {
        private Api23Impl() {
        }

        static Size[] getHighResolutionOutputSizes(StreamConfigurationMap streamConfigurationMap, int format) {
            return streamConfigurationMap.getHighResolutionOutputSizes(format);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public static abstract class FeatureSettings {
        /* JADX INFO: Access modifiers changed from: package-private */
        public abstract int getCameraMode();

        /* JADX INFO: Access modifiers changed from: package-private */
        public abstract int getRequiredMaxBitDepth();

        /* renamed from: of */
        static FeatureSettings m56of(int cameraMode, int requiredMaxBitDepth) {
            return new AutoValue_SupportedSurfaceCombination_FeatureSettings(cameraMode, requiredMaxBitDepth);
        }
    }
}
