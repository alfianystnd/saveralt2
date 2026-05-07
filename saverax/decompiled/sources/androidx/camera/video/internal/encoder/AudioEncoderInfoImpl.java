package androidx.camera.video.internal.encoder;

import android.media.MediaCodecInfo;
import android.util.Range;
import p010j$.util.Objects;

/* loaded from: classes.dex */
public class AudioEncoderInfoImpl extends EncoderInfoImpl implements AudioEncoderInfo {
    private final MediaCodecInfo.AudioCapabilities mAudioCapabilities;

    public static AudioEncoderInfoImpl from(AudioEncoderConfig encoderConfig) throws InvalidConfigException {
        return new AudioEncoderInfoImpl(findCodecAndGetCodecInfo(encoderConfig), encoderConfig.getMimeType());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public AudioEncoderInfoImpl(MediaCodecInfo codecInfo, String mime) throws InvalidConfigException {
        super(codecInfo, mime);
        this.mAudioCapabilities = (MediaCodecInfo.AudioCapabilities) Objects.requireNonNull(this.mCodecCapabilities.getAudioCapabilities());
    }

    @Override // androidx.camera.video.internal.encoder.AudioEncoderInfo
    public Range<Integer> getBitrateRange() {
        return this.mAudioCapabilities.getBitrateRange();
    }
}
