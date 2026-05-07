package androidx.camera.core.internal;

import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.util.Pair;
import android.util.Size;
import android.view.Surface;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraControl;
import androidx.camera.core.CameraEffect;
import androidx.camera.core.CameraInfo;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.Logger;
import androidx.camera.core.Preview;
import androidx.camera.core.SurfaceRequest;
import androidx.camera.core.UseCase;
import androidx.camera.core.ViewPort;
import androidx.camera.core.concurrent.CameraCoordinator;
import androidx.camera.core.impl.AttachedSurfaceInfo;
import androidx.camera.core.impl.CameraConfig;
import androidx.camera.core.impl.CameraConfigs;
import androidx.camera.core.impl.CameraControlInternal;
import androidx.camera.core.impl.CameraDeviceSurfaceManager;
import androidx.camera.core.impl.CameraInfoInternal;
import androidx.camera.core.impl.CameraInternal;
import androidx.camera.core.impl.Config;
import androidx.camera.core.impl.RestrictedCameraControl;
import androidx.camera.core.impl.RestrictedCameraInfo;
import androidx.camera.core.impl.SessionConfig;
import androidx.camera.core.impl.SessionProcessor;
import androidx.camera.core.impl.StreamSpec;
import androidx.camera.core.impl.SurfaceConfig;
import androidx.camera.core.impl.UseCaseConfig;
import androidx.camera.core.impl.UseCaseConfigFactory;
import androidx.camera.core.impl.utils.TransformUtils;
import androidx.camera.core.impl.utils.executor.CameraXExecutors;
import androidx.camera.core.processing.TargetUtils;
import androidx.camera.core.streamsharing.StreamSharing;
import androidx.core.util.Consumer;
import androidx.core.util.Preconditions;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import p010j$.util.Objects;

/* loaded from: classes.dex */
public final class CameraUseCaseAdapter implements Camera {
    private static final String TAG = "CameraUseCaseAdapter";
    private final CameraCoordinator mCameraCoordinator;
    private final CameraDeviceSurfaceManager mCameraDeviceSurfaceManager;
    private final CameraInternal mCameraInternal;
    private final LinkedHashSet<CameraInternal> mCameraInternals;
    private final CameraId mId;
    private UseCase mPlaceholderForExtensions;
    private final RestrictedCameraControl mRestrictedCameraControl;
    private final RestrictedCameraInfo mRestrictedCameraInfo;
    private StreamSharing mStreamSharing;
    private final UseCaseConfigFactory mUseCaseConfigFactory;
    private ViewPort mViewPort;
    private final List<UseCase> mAppUseCases = new ArrayList();
    private final List<UseCase> mCameraUseCases = new ArrayList();
    private List<CameraEffect> mEffects = Collections.emptyList();
    private CameraConfig mCameraConfig = CameraConfigs.emptyConfig();
    private final Object mLock = new Object();
    private boolean mAttached = true;
    private Config mInteropConfig = null;

    public CameraUseCaseAdapter(LinkedHashSet<CameraInternal> cameras, CameraCoordinator cameraCoordinator, CameraDeviceSurfaceManager cameraDeviceSurfaceManager, UseCaseConfigFactory useCaseConfigFactory) {
        this.mCameraInternal = cameras.iterator().next();
        this.mCameraInternals = new LinkedHashSet<>(cameras);
        this.mId = new CameraId(this.mCameraInternals);
        this.mCameraCoordinator = cameraCoordinator;
        this.mCameraDeviceSurfaceManager = cameraDeviceSurfaceManager;
        this.mUseCaseConfigFactory = useCaseConfigFactory;
        this.mRestrictedCameraControl = new RestrictedCameraControl(this.mCameraInternal.getCameraControlInternal());
        this.mRestrictedCameraInfo = new RestrictedCameraInfo(this.mCameraInternal.getCameraInfoInternal(), this.mRestrictedCameraControl);
    }

    public static CameraId generateCameraId(LinkedHashSet<CameraInternal> cameras) {
        return new CameraId(cameras);
    }

    public CameraId getCameraId() {
        return this.mId;
    }

    public boolean isEquivalent(CameraUseCaseAdapter cameraUseCaseAdapter) {
        return this.mId.equals(cameraUseCaseAdapter.getCameraId());
    }

    public void setViewPort(ViewPort viewPort) {
        synchronized (this.mLock) {
            this.mViewPort = viewPort;
        }
    }

    public void setEffects(List<CameraEffect> effects) {
        synchronized (this.mLock) {
            this.mEffects = effects;
        }
    }

    public void addUseCases(Collection<UseCase> appUseCasesToAdd) throws CameraException {
        synchronized (this.mLock) {
            Set<UseCase> appUseCases = new LinkedHashSet<>(this.mAppUseCases);
            appUseCases.addAll(appUseCasesToAdd);
            try {
                updateUseCases(appUseCases);
            } catch (IllegalArgumentException e) {
                throw new CameraException(e.getMessage());
            }
        }
    }

    public void removeUseCases(Collection<UseCase> useCasesToRemove) {
        synchronized (this.mLock) {
            Set<UseCase> appUseCases = new LinkedHashSet<>(this.mAppUseCases);
            appUseCases.removeAll(useCasesToRemove);
            updateUseCases(appUseCases);
        }
    }

    void updateUseCases(Collection<UseCase> appUseCases) {
        updateUseCases(appUseCases, false);
    }

    void updateUseCases(Collection<UseCase> appUseCases, boolean applyStreamSharing) {
        Map<UseCase, ConfigPair> configs;
        StreamSpec newStreamSpec;
        Config config;
        synchronized (this.mLock) {
            UseCase placeholderForExtensions = calculatePlaceholderForExtensions(appUseCases);
            StreamSharing streamSharing = createOrReuseStreamSharing(appUseCases, applyStreamSharing);
            Collection<UseCase> cameraUseCases = calculateCameraUseCases(appUseCases, placeholderForExtensions, streamSharing);
            List<UseCase> cameraUseCasesToAttach = new ArrayList<>(cameraUseCases);
            cameraUseCasesToAttach.removeAll(this.mCameraUseCases);
            List<UseCase> cameraUseCasesToKeep = new ArrayList<>(cameraUseCases);
            cameraUseCasesToKeep.retainAll(this.mCameraUseCases);
            List<UseCase> cameraUseCasesToDetach = new ArrayList<>(this.mCameraUseCases);
            cameraUseCasesToDetach.removeAll(cameraUseCases);
            Map<UseCase, ConfigPair> configs2 = getConfigs(cameraUseCasesToAttach, this.mCameraConfig.getUseCaseConfigFactory(), this.mUseCaseConfigFactory);
            try {
                configs = configs2;
            } catch (IllegalArgumentException e) {
                exception = e;
            }
            try {
                Map<UseCase, StreamSpec> suggestedStreamSpecMap = calculateSuggestedStreamSpecs(getCameraMode(), this.mCameraInternal.getCameraInfoInternal(), cameraUseCasesToAttach, cameraUseCasesToKeep, configs2);
                updateViewPort(suggestedStreamSpecMap, cameraUseCases);
                updateEffects(this.mEffects, cameraUseCases, appUseCases);
                Iterator<UseCase> it = cameraUseCasesToDetach.iterator();
                while (it.hasNext()) {
                    it.next().unbindFromCamera(this.mCameraInternal);
                }
                this.mCameraInternal.detachUseCases(cameraUseCasesToDetach);
                if (!cameraUseCasesToDetach.isEmpty()) {
                    for (UseCase useCase : cameraUseCasesToKeep) {
                        if (suggestedStreamSpecMap.containsKey(useCase) && (config = (newStreamSpec = suggestedStreamSpecMap.get(useCase)).getImplementationOptions()) != null && hasImplementationOptionChanged(newStreamSpec, useCase.getSessionConfig())) {
                            useCase.updateSuggestedStreamSpecImplementationOptions(config);
                        }
                    }
                }
                Iterator<UseCase> it2 = cameraUseCasesToAttach.iterator();
                while (it2.hasNext()) {
                    UseCase useCase2 = it2.next();
                    Map<UseCase, ConfigPair> configs3 = configs;
                    ConfigPair configPair = (ConfigPair) Objects.requireNonNull(configs3.get(useCase2));
                    useCase2.bindToCamera(this.mCameraInternal, configPair.mExtendedConfig, configPair.mCameraConfig);
                    useCase2.updateSuggestedStreamSpec((StreamSpec) Preconditions.checkNotNull(suggestedStreamSpecMap.get(useCase2)));
                    it2 = it2;
                    configs = configs3;
                }
                if (this.mAttached) {
                    this.mCameraInternal.attachUseCases(cameraUseCasesToAttach);
                }
                Iterator<UseCase> it3 = cameraUseCasesToAttach.iterator();
                while (it3.hasNext()) {
                    it3.next().notifyState();
                }
                this.mAppUseCases.clear();
                this.mAppUseCases.addAll(appUseCases);
                this.mCameraUseCases.clear();
                this.mCameraUseCases.addAll(cameraUseCases);
                this.mPlaceholderForExtensions = placeholderForExtensions;
                this.mStreamSharing = streamSharing;
            } catch (IllegalArgumentException e2) {
                exception = e2;
                if (applyStreamSharing || !hasNoExtension() || this.mCameraCoordinator.getCameraOperatingMode() == 2) {
                    throw exception;
                }
                updateUseCases(appUseCases, true);
            }
        }
    }

    private static boolean hasImplementationOptionChanged(StreamSpec streamSpec, SessionConfig sessionConfig) {
        Config newStreamSpecOptions = streamSpec.getImplementationOptions();
        Config sessionConfigOptions = sessionConfig.getImplementationOptions();
        if (newStreamSpecOptions.listOptions().size() != sessionConfig.getImplementationOptions().listOptions().size()) {
            return true;
        }
        for (Config.Option<?> newOption : newStreamSpecOptions.listOptions()) {
            if (!sessionConfigOptions.containsOption(newOption) || !Objects.equals(sessionConfigOptions.retrieveOption(newOption), newStreamSpecOptions.retrieveOption(newOption))) {
                return true;
            }
        }
        return false;
    }

    private int getCameraMode() {
        synchronized (this.mLock) {
            return this.mCameraCoordinator.getCameraOperatingMode() == 2 ? 1 : 0;
        }
    }

    private boolean hasNoExtension() {
        boolean z;
        synchronized (this.mLock) {
            z = this.mCameraConfig == CameraConfigs.emptyConfig();
        }
        return z;
    }

    private Set<UseCase> getStreamSharingChildren(Collection<UseCase> appUseCases, boolean forceSharingToPreviewAndVideo) {
        Set<UseCase> children = new HashSet<>();
        int sharingTargets = getSharingTargets(forceSharingToPreviewAndVideo);
        for (UseCase useCase : appUseCases) {
            Preconditions.checkArgument(!isStreamSharing(useCase), "Only support one level of sharing for now.");
            if (useCase.isEffectTargetsSupported(sharingTargets)) {
                children.add(useCase);
            }
        }
        return children;
    }

    private int getSharingTargets(boolean z) {
        int i;
        int i2;
        synchronized (this.mLock) {
            CameraEffect cameraEffect = null;
            Iterator<CameraEffect> it = this.mEffects.iterator();
            while (true) {
                i = 0;
                if (!it.hasNext()) {
                    break;
                }
                CameraEffect next = it.next();
                if (TargetUtils.getNumberOfTargets(next.getTargets()) > 1) {
                    Preconditions.checkState(cameraEffect == null, "Can only have one sharing effect.");
                    cameraEffect = next;
                }
            }
            if (cameraEffect != null) {
                i = cameraEffect.getTargets();
            }
            i2 = i;
            if (z) {
                i2 |= 3;
            }
        }
        return i2;
    }

    private StreamSharing createOrReuseStreamSharing(Collection<UseCase> appUseCases, boolean forceSharingToPreviewAndVideo) {
        synchronized (this.mLock) {
            Set<UseCase> newChildren = getStreamSharingChildren(appUseCases, forceSharingToPreviewAndVideo);
            if (newChildren.size() < 2) {
                return null;
            }
            if (this.mStreamSharing != null && this.mStreamSharing.getChildren().equals(newChildren)) {
                return (StreamSharing) Objects.requireNonNull(this.mStreamSharing);
            }
            if (!isStreamSharingChildrenCombinationValid(newChildren)) {
                return null;
            }
            return new StreamSharing(this.mCameraInternal, newChildren, this.mUseCaseConfigFactory);
        }
    }

    static boolean isStreamSharingChildrenCombinationValid(Collection<UseCase> children) {
        int[] validChildrenTypes = {1, 2, 4};
        Set<Integer> childrenTypes = new HashSet<>();
        for (UseCase child : children) {
            for (int type : validChildrenTypes) {
                if (child.isEffectTargetsSupported(type)) {
                    if (childrenTypes.contains(Integer.valueOf(type))) {
                        return false;
                    }
                    childrenTypes.add(Integer.valueOf(type));
                }
            }
        }
        return true;
    }

    static Collection<UseCase> calculateCameraUseCases(Collection<UseCase> appUseCases, UseCase placeholderForExtensions, StreamSharing streamSharing) {
        List<UseCase> useCases = new ArrayList<>(appUseCases);
        if (placeholderForExtensions != null) {
            useCases.add(placeholderForExtensions);
        }
        if (streamSharing != null) {
            useCases.add(streamSharing);
            useCases.removeAll(streamSharing.getChildren());
        }
        return useCases;
    }

    public List<UseCase> getUseCases() {
        ArrayList arrayList;
        synchronized (this.mLock) {
            arrayList = new ArrayList(this.mAppUseCases);
        }
        return arrayList;
    }

    Collection<UseCase> getCameraUseCases() {
        ArrayList arrayList;
        synchronized (this.mLock) {
            arrayList = new ArrayList(this.mCameraUseCases);
        }
        return arrayList;
    }

    public void attachUseCases() {
        synchronized (this.mLock) {
            if (!this.mAttached) {
                this.mCameraInternal.attachUseCases(this.mCameraUseCases);
                restoreInteropConfig();
                for (UseCase useCase : this.mCameraUseCases) {
                    useCase.notifyState();
                }
                this.mAttached = true;
            }
        }
    }

    public void setActiveResumingMode(boolean enabled) {
        this.mCameraInternal.setActiveResumingMode(enabled);
    }

    public void detachUseCases() {
        synchronized (this.mLock) {
            if (this.mAttached) {
                this.mCameraInternal.detachUseCases(new ArrayList(this.mCameraUseCases));
                cacheInteropConfig();
                this.mAttached = false;
            }
        }
    }

    private void restoreInteropConfig() {
        synchronized (this.mLock) {
            if (this.mInteropConfig != null) {
                this.mCameraInternal.getCameraControlInternal().addInteropConfig(this.mInteropConfig);
            }
        }
    }

    private void cacheInteropConfig() {
        synchronized (this.mLock) {
            CameraControlInternal cameraControlInternal = this.mCameraInternal.getCameraControlInternal();
            this.mInteropConfig = cameraControlInternal.getInteropConfig();
            cameraControlInternal.clearInteropConfig();
        }
    }

    private Map<UseCase, StreamSpec> calculateSuggestedStreamSpecs(int cameraMode, CameraInfoInternal cameraInfoInternal, Collection<UseCase> newUseCases, Collection<UseCase> currentUseCases, Map<UseCase, ConfigPair> configPairMap) {
        Rect sensorRect;
        List<AttachedSurfaceInfo> existingSurfaces = new ArrayList<>();
        String cameraId = cameraInfoInternal.getCameraId();
        Map<UseCase, StreamSpec> suggestedStreamSpecs = new HashMap<>();
        Map<AttachedSurfaceInfo, UseCase> surfaceInfoUseCaseMap = new HashMap<>();
        Iterator<UseCase> it = currentUseCases.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            UseCase useCase = it.next();
            SurfaceConfig surfaceConfig = this.mCameraDeviceSurfaceManager.transformSurfaceConfig(cameraMode, cameraId, useCase.getImageFormat(), useCase.getAttachedSurfaceResolution());
            AttachedSurfaceInfo attachedSurfaceInfo = AttachedSurfaceInfo.create(surfaceConfig, useCase.getImageFormat(), useCase.getAttachedSurfaceResolution(), ((StreamSpec) Preconditions.checkNotNull(useCase.getAttachedStreamSpec())).getDynamicRange(), getCaptureTypes(useCase), useCase.getAttachedStreamSpec().getImplementationOptions(), useCase.getCurrentConfig().getTargetFrameRate(null));
            existingSurfaces.add(attachedSurfaceInfo);
            surfaceInfoUseCaseMap.put(attachedSurfaceInfo, useCase);
            suggestedStreamSpecs.put(useCase, useCase.getAttachedStreamSpec());
        }
        if (!newUseCases.isEmpty()) {
            Map<UseCaseConfig<?>, UseCase> configToUseCaseMap = new HashMap<>();
            Map<UseCaseConfig<?>, List<Size>> configToSupportedSizesMap = new HashMap<>();
            try {
                sensorRect = this.mCameraInternal.getCameraControlInternal().getSensorRect();
            } catch (NullPointerException e) {
                sensorRect = null;
            }
            SupportedOutputSizesSorter supportedOutputSizesSorter = new SupportedOutputSizesSorter(cameraInfoInternal, sensorRect != null ? TransformUtils.rectToSize(sensorRect) : null);
            for (UseCase useCase2 : newUseCases) {
                ConfigPair configPair = configPairMap.get(useCase2);
                Rect sensorRect2 = sensorRect;
                UseCaseConfig<?> combinedUseCaseConfig = useCase2.mergeConfigs(cameraInfoInternal, configPair.mExtendedConfig, configPair.mCameraConfig);
                configToUseCaseMap.put(combinedUseCaseConfig, useCase2);
                configToSupportedSizesMap.put(combinedUseCaseConfig, supportedOutputSizesSorter.getSortedSupportedOutputSizes(combinedUseCaseConfig));
                sensorRect = sensorRect2;
            }
            Pair<Map<UseCaseConfig<?>, StreamSpec>, Map<AttachedSurfaceInfo, StreamSpec>> streamSpecMaps = this.mCameraDeviceSurfaceManager.getSuggestedStreamSpecs(cameraMode, cameraId, existingSurfaces, configToSupportedSizesMap);
            for (Map.Entry<UseCaseConfig<?>, UseCase> entry : configToUseCaseMap.entrySet()) {
                suggestedStreamSpecs.put(entry.getValue(), (StreamSpec) ((Map) streamSpecMaps.first).get(entry.getKey()));
            }
            for (Map.Entry<AttachedSurfaceInfo, StreamSpec> entry2 : ((Map) streamSpecMaps.second).entrySet()) {
                if (surfaceInfoUseCaseMap.containsKey(entry2.getKey())) {
                    suggestedStreamSpecs.put(surfaceInfoUseCaseMap.get(entry2.getKey()), entry2.getValue());
                }
            }
        }
        return suggestedStreamSpecs;
    }

    static void updateEffects(List<CameraEffect> effects, Collection<UseCase> cameraUseCases, Collection<UseCase> appUseCases) {
        List<CameraEffect> unusedEffects = setEffectsOnUseCases(effects, cameraUseCases);
        List<UseCase> appOnlyUseCases = new ArrayList<>(appUseCases);
        appOnlyUseCases.removeAll(cameraUseCases);
        List<CameraEffect> unusedEffects2 = setEffectsOnUseCases(unusedEffects, appOnlyUseCases);
        if (unusedEffects2.size() > 0) {
            Logger.m117w(TAG, "Unused effects: " + unusedEffects2);
        }
    }

    private static List<UseCaseConfigFactory.CaptureType> getCaptureTypes(UseCase useCase) {
        List<UseCaseConfigFactory.CaptureType> result = new ArrayList<>();
        if (isStreamSharing(useCase)) {
            for (UseCase child : ((StreamSharing) useCase).getChildren()) {
                result.add(child.getCurrentConfig().getCaptureType());
            }
        } else {
            result.add(useCase.getCurrentConfig().getCaptureType());
        }
        return result;
    }

    private static List<CameraEffect> setEffectsOnUseCases(List<CameraEffect> effects, Collection<UseCase> useCases) {
        List<CameraEffect> unusedEffects = new ArrayList<>(effects);
        for (UseCase useCase : useCases) {
            useCase.setEffect(null);
            for (CameraEffect effect : effects) {
                if (useCase.isEffectTargetsSupported(effect.getTargets())) {
                    Preconditions.checkState(useCase.getEffect() == null, useCase + " already has effect" + useCase.getEffect());
                    useCase.setEffect(effect);
                    unusedEffects.remove(effect);
                }
            }
        }
        return unusedEffects;
    }

    private void updateViewPort(Map<UseCase, StreamSpec> suggestedStreamSpecMap, Collection<UseCase> useCases) {
        boolean isFrontCamera;
        synchronized (this.mLock) {
            if (this.mViewPort != null) {
                Integer lensFacing = Integer.valueOf(this.mCameraInternal.getCameraInfoInternal().getLensFacing());
                if (lensFacing == null) {
                    Logger.m117w(TAG, "The lens facing is null, probably an external.");
                    isFrontCamera = true;
                } else {
                    isFrontCamera = lensFacing.intValue() == 0;
                }
                Map<UseCase, Rect> cropRectMap = ViewPorts.calculateViewPortRects(this.mCameraInternal.getCameraControlInternal().getSensorRect(), isFrontCamera, this.mViewPort.getAspectRatio(), this.mCameraInternal.getCameraInfoInternal().getSensorRotationDegrees(this.mViewPort.getRotation()), this.mViewPort.getScaleType(), this.mViewPort.getLayoutDirection(), suggestedStreamSpecMap);
                for (UseCase useCase : useCases) {
                    useCase.setViewPortCropRect((Rect) Preconditions.checkNotNull(cropRectMap.get(useCase)));
                    useCase.setSensorToBufferTransformMatrix(calculateSensorToBufferTransformMatrix(this.mCameraInternal.getCameraControlInternal().getSensorRect(), ((StreamSpec) Preconditions.checkNotNull(suggestedStreamSpecMap.get(useCase))).getResolution()));
                }
            }
        }
    }

    private static Matrix calculateSensorToBufferTransformMatrix(Rect fullSensorRect, Size useCaseSize) {
        Preconditions.checkArgument(fullSensorRect.width() > 0 && fullSensorRect.height() > 0, "Cannot compute viewport crop rects zero sized sensor rect.");
        RectF fullSensorRectF = new RectF(fullSensorRect);
        Matrix sensorToUseCaseTransformation = new Matrix();
        RectF srcRect = new RectF(0.0f, 0.0f, useCaseSize.getWidth(), useCaseSize.getHeight());
        sensorToUseCaseTransformation.setRectToRect(srcRect, fullSensorRectF, Matrix.ScaleToFit.CENTER);
        sensorToUseCaseTransformation.invert(sensorToUseCaseTransformation);
        return sensorToUseCaseTransformation;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static class ConfigPair {
        UseCaseConfig<?> mCameraConfig;
        UseCaseConfig<?> mExtendedConfig;

        ConfigPair(UseCaseConfig<?> extendedConfig, UseCaseConfig<?> cameraConfig) {
            this.mExtendedConfig = extendedConfig;
            this.mCameraConfig = cameraConfig;
        }
    }

    private Map<UseCase, ConfigPair> getConfigs(Collection<UseCase> useCases, UseCaseConfigFactory extendedFactory, UseCaseConfigFactory cameraFactory) {
        Map<UseCase, ConfigPair> configs = new HashMap<>();
        for (UseCase useCase : useCases) {
            configs.put(useCase, new ConfigPair(useCase.getDefaultConfig(false, extendedFactory), useCase.getDefaultConfig(true, cameraFactory)));
        }
        return configs;
    }

    /* loaded from: classes.dex */
    public static final class CameraId {
        private final List<String> mIds = new ArrayList();

        CameraId(LinkedHashSet<CameraInternal> cameraInternals) {
            Iterator<CameraInternal> it = cameraInternals.iterator();
            while (it.hasNext()) {
                CameraInternal cameraInternal = it.next();
                this.mIds.add(cameraInternal.getCameraInfoInternal().getCameraId());
            }
        }

        public boolean equals(Object cameraId) {
            if (cameraId instanceof CameraId) {
                return this.mIds.equals(((CameraId) cameraId).mIds);
            }
            return false;
        }

        public int hashCode() {
            return this.mIds.hashCode() * 53;
        }
    }

    /* loaded from: classes.dex */
    public static final class CameraException extends Exception {
        public CameraException() {
        }

        public CameraException(String message) {
            super(message);
        }

        public CameraException(Throwable cause) {
            super(cause);
        }
    }

    @Override // androidx.camera.core.Camera
    public CameraControl getCameraControl() {
        return this.mRestrictedCameraControl;
    }

    @Override // androidx.camera.core.Camera
    public CameraInfo getCameraInfo() {
        return this.mRestrictedCameraInfo;
    }

    @Override // androidx.camera.core.Camera
    public LinkedHashSet<CameraInternal> getCameraInternals() {
        return this.mCameraInternals;
    }

    @Override // androidx.camera.core.Camera
    public CameraConfig getExtendedConfig() {
        CameraConfig cameraConfig;
        synchronized (this.mLock) {
            cameraConfig = this.mCameraConfig;
        }
        return cameraConfig;
    }

    @Override // androidx.camera.core.Camera
    public void setExtendedConfig(CameraConfig cameraConfig) {
        synchronized (this.mLock) {
            if (cameraConfig == null) {
                cameraConfig = CameraConfigs.emptyConfig();
            }
            if (!this.mAppUseCases.isEmpty() && !this.mCameraConfig.getCompatibilityId().equals(cameraConfig.getCompatibilityId())) {
                throw new IllegalStateException("Need to unbind all use cases before binding with extension enabled");
            }
            this.mCameraConfig = cameraConfig;
            SessionProcessor sessionProcessor = this.mCameraConfig.getSessionProcessor(null);
            if (sessionProcessor != null) {
                Set<Integer> supportedOps = sessionProcessor.getSupportedCameraOperations();
                this.mRestrictedCameraControl.enableRestrictedOperations(true, supportedOps);
            } else {
                this.mRestrictedCameraControl.enableRestrictedOperations(false, null);
            }
            this.mCameraInternal.setExtendedConfig(this.mCameraConfig);
        }
    }

    @Override // androidx.camera.core.Camera
    public boolean isUseCasesCombinationSupported(UseCase... useCases) {
        synchronized (this.mLock) {
            try {
                try {
                    Map<UseCase, ConfigPair> configs = getConfigs(Arrays.asList(useCases), this.mCameraConfig.getUseCaseConfigFactory(), this.mUseCaseConfigFactory);
                    calculateSuggestedStreamSpecs(getCameraMode(), this.mCameraInternal.getCameraInfoInternal(), Arrays.asList(useCases), Collections.emptyList(), configs);
                } catch (IllegalArgumentException e) {
                    return false;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        return true;
    }

    UseCase calculatePlaceholderForExtensions(Collection<UseCase> appUseCases) {
        UseCase placeholder;
        synchronized (this.mLock) {
            placeholder = null;
            if (isCoexistingPreviewImageCaptureRequired()) {
                if (isExtraPreviewRequired(appUseCases)) {
                    placeholder = isPreview(this.mPlaceholderForExtensions) ? this.mPlaceholderForExtensions : createExtraPreview();
                } else if (isExtraImageCaptureRequired(appUseCases)) {
                    placeholder = isImageCapture(this.mPlaceholderForExtensions) ? this.mPlaceholderForExtensions : createExtraImageCapture();
                }
            }
        }
        return placeholder;
    }

    private boolean isCoexistingPreviewImageCaptureRequired() {
        boolean z;
        synchronized (this.mLock) {
            z = true;
            if (this.mCameraConfig.getUseCaseCombinationRequiredRule() != 1) {
                z = false;
            }
        }
        return z;
    }

    private boolean isExtraPreviewRequired(Collection<UseCase> useCases) {
        boolean hasPreview = false;
        boolean hasImageCapture = false;
        for (UseCase useCase : useCases) {
            if (isPreview(useCase)) {
                hasPreview = true;
            } else if (isImageCapture(useCase)) {
                hasImageCapture = true;
            }
        }
        return hasImageCapture && !hasPreview;
    }

    private boolean isExtraImageCaptureRequired(Collection<UseCase> useCases) {
        boolean hasPreview = false;
        boolean hasImageCapture = false;
        for (UseCase useCase : useCases) {
            if (isPreview(useCase)) {
                hasPreview = true;
            } else if (isImageCapture(useCase)) {
                hasImageCapture = true;
            }
        }
        return hasPreview && !hasImageCapture;
    }

    private static boolean isStreamSharing(UseCase useCase) {
        return useCase instanceof StreamSharing;
    }

    private static boolean isPreview(UseCase useCase) {
        return useCase instanceof Preview;
    }

    private static boolean isImageCapture(UseCase useCase) {
        return useCase instanceof ImageCapture;
    }

    private Preview createExtraPreview() {
        Preview preview = new Preview.Builder().setTargetName("Preview-Extra").build();
        preview.setSurfaceProvider(new Preview.SurfaceProvider() { // from class: androidx.camera.core.internal.CameraUseCaseAdapter$$ExternalSyntheticLambda1
            @Override // androidx.camera.core.Preview.SurfaceProvider
            public final void onSurfaceRequested(SurfaceRequest surfaceRequest) {
                CameraUseCaseAdapter.lambda$createExtraPreview$1(surfaceRequest);
            }
        });
        return preview;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$createExtraPreview$1(SurfaceRequest surfaceRequest) {
        final SurfaceTexture surfaceTexture = new SurfaceTexture(0);
        surfaceTexture.setDefaultBufferSize(surfaceRequest.getResolution().getWidth(), surfaceRequest.getResolution().getHeight());
        surfaceTexture.detachFromGLContext();
        final Surface surface = new Surface(surfaceTexture);
        surfaceRequest.provideSurface(surface, CameraXExecutors.directExecutor(), new Consumer() { // from class: androidx.camera.core.internal.CameraUseCaseAdapter$$ExternalSyntheticLambda0
            @Override // androidx.core.util.Consumer
            public final void accept(Object obj) {
                CameraUseCaseAdapter.lambda$createExtraPreview$0(surface, surfaceTexture, (SurfaceRequest.Result) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$createExtraPreview$0(Surface surface, SurfaceTexture surfaceTexture, SurfaceRequest.Result surfaceResponse) {
        surface.release();
        surfaceTexture.release();
    }

    private ImageCapture createExtraImageCapture() {
        return new ImageCapture.Builder().setTargetName("ImageCapture-Extra").build();
    }
}
