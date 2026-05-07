package androidx.camera.video;

import androidx.camera.video.AudioSpec;
import androidx.camera.video.AutoValue_MediaSpec;
import androidx.camera.video.VideoSpec;
import androidx.core.util.Consumer;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import p010j$.util.Objects;

/* loaded from: classes.dex */
public abstract class MediaSpec {
    private static final int AAC_DEFAULT_PROFILE = 2;
    private static final String AUDIO_ENCODER_MIME_MPEG4_DEFAULT = "audio/mp4a-latm";
    private static final String AUDIO_ENCODER_MIME_WEBM_DEFAULT = "audio/vorbis";
    public static final int OUTPUT_FORMAT_AUTO = -1;
    public static final int OUTPUT_FORMAT_MPEG_4 = 0;
    public static final int OUTPUT_FORMAT_WEBM = 1;
    private static final String VIDEO_ENCODER_MIME_MPEG4_DEFAULT = "video/avc";
    private static final String VIDEO_ENCODER_MIME_WEBM_DEFAULT = "video/x-vnd.on2.vp8";

    @Retention(RetentionPolicy.SOURCE)
    /* loaded from: classes.dex */
    public @interface OutputFormat {
    }

    public abstract AudioSpec getAudioSpec();

    public abstract int getOutputFormat();

    public abstract VideoSpec getVideoSpec();

    public abstract Builder toBuilder();

    public static String outputFormatToAudioMime(int outputFormat) {
        switch (outputFormat) {
            case 1:
                return AUDIO_ENCODER_MIME_WEBM_DEFAULT;
            default:
                return AUDIO_ENCODER_MIME_MPEG4_DEFAULT;
        }
    }

    public static int outputFormatToAudioProfile(int outputFormat) {
        String audioMime = outputFormatToAudioMime(outputFormat);
        if (Objects.equals(audioMime, AUDIO_ENCODER_MIME_MPEG4_DEFAULT)) {
            return 2;
        }
        return -1;
    }

    public static String outputFormatToVideoMime(int outputFormat) {
        switch (outputFormat) {
            case 1:
                return VIDEO_ENCODER_MIME_WEBM_DEFAULT;
            default:
                return VIDEO_ENCODER_MIME_MPEG4_DEFAULT;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static int outputFormatToMuxerFormat(int outputFormat) {
        switch (outputFormat) {
            case 1:
                return 1;
            default:
                return 0;
        }
    }

    public static Builder builder() {
        return new AutoValue_MediaSpec.Builder().setOutputFormat(-1).setAudioSpec(AudioSpec.builder().build()).setVideoSpec(VideoSpec.builder().build());
    }

    /* loaded from: classes.dex */
    public static abstract class Builder {
        public abstract MediaSpec build();

        abstract AudioSpec getAudioSpec();

        abstract VideoSpec getVideoSpec();

        public abstract Builder setAudioSpec(AudioSpec audioSpec);

        public abstract Builder setOutputFormat(int i);

        public abstract Builder setVideoSpec(VideoSpec videoSpec);

        public Builder configureAudio(Consumer<AudioSpec.Builder> configBlock) {
            AudioSpec.Builder audioSpecBuilder = getAudioSpec().toBuilder();
            configBlock.accept(audioSpecBuilder);
            setAudioSpec(audioSpecBuilder.build());
            return this;
        }

        public Builder configureVideo(Consumer<VideoSpec.Builder> configBlock) {
            VideoSpec.Builder videoSpecBuilder = getVideoSpec().toBuilder();
            configBlock.accept(videoSpecBuilder);
            setVideoSpec(videoSpecBuilder.build());
            return this;
        }
    }
}
