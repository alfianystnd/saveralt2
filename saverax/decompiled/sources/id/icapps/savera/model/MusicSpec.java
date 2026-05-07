package id.icapps.savera.model;

import ch.qos.logback.core.CoreConstants;
import p010j$.util.Objects;

/* loaded from: classes15.dex */
public class MusicSpec {
    public static final int MUSIC_NEXT = 4;
    public static final int MUSIC_PAUSE = 2;
    public static final int MUSIC_PLAY = 1;
    public static final int MUSIC_PLAYPAUSE = 3;
    public static final int MUSIC_PREVIOUS = 5;
    public static final int MUSIC_UNDEFINED = 0;
    public static final int MUSIC_UNKNOWN = -1;
    public String album;
    public String artist;
    public int duration;
    public String track;
    public int trackCount;
    public int trackNr;

    public MusicSpec() {
        this.artist = null;
        this.album = null;
        this.track = null;
        this.duration = -1;
        this.trackCount = -1;
        this.trackNr = -1;
    }

    public MusicSpec(MusicSpec old) {
        this.artist = null;
        this.album = null;
        this.track = null;
        this.duration = -1;
        this.trackCount = -1;
        this.trackNr = -1;
        this.duration = old.duration;
        this.trackCount = old.trackCount;
        this.trackNr = old.trackNr;
        this.track = old.track;
        this.album = old.album;
        this.artist = old.artist;
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof MusicSpec)) {
            return false;
        }
        MusicSpec musicSpec = (MusicSpec) obj;
        return Objects.equals(this.artist, musicSpec.artist) && Objects.equals(this.album, musicSpec.album) && Objects.equals(this.track, musicSpec.track) && this.duration == musicSpec.duration && this.trackCount == musicSpec.trackCount && this.trackNr == musicSpec.trackNr;
    }

    public int hashCode() {
        int result = this.artist != null ? this.artist.hashCode() : 0;
        return (((((((((result * 31) + (this.album != null ? this.album.hashCode() : 0)) * 31) + (this.track != null ? this.track.hashCode() : 0)) * 31) + this.duration) * 31) + this.trackCount) * 31) + this.trackNr;
    }

    public String toString() {
        return "MusicSpec{artist='" + this.artist + CoreConstants.SINGLE_QUOTE_CHAR + ", album='" + this.album + CoreConstants.SINGLE_QUOTE_CHAR + ", track='" + this.track + CoreConstants.SINGLE_QUOTE_CHAR + ", duration=" + this.duration + ", trackCount=" + this.trackCount + ", trackNr=" + this.trackNr + CoreConstants.CURLY_RIGHT;
    }
}
