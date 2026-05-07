package id.icapps.savera.model;

import ch.qos.logback.core.CoreConstants;

/* loaded from: classes15.dex */
public class MusicStateSpec {
    public static final int STATE_PAUSED = 1;
    public static final int STATE_PLAYING = 0;
    public static final int STATE_SHUFFLE_ENABLED = 1;
    public static final int STATE_STOPPED = 2;
    public static final int STATE_UNKNOWN = -1;
    public int playRate;
    public int position;
    public byte repeat;
    public byte shuffle;
    public byte state;

    public MusicStateSpec() {
        this.state = (byte) -1;
        this.position = -1;
        this.playRate = -1;
        this.shuffle = (byte) -1;
        this.repeat = (byte) -1;
    }

    public MusicStateSpec(MusicStateSpec old) {
        this.state = (byte) -1;
        this.position = -1;
        this.playRate = -1;
        this.shuffle = (byte) -1;
        this.repeat = (byte) -1;
        this.state = old.state;
        this.position = old.position;
        this.playRate = old.playRate;
        this.shuffle = old.shuffle;
        this.repeat = old.repeat;
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof MusicStateSpec)) {
            return false;
        }
        MusicStateSpec stateSpec = (MusicStateSpec) obj;
        return this.state == stateSpec.state && Math.abs(this.position - stateSpec.position) <= 2 && this.playRate == stateSpec.playRate && this.shuffle == stateSpec.shuffle && this.repeat == stateSpec.repeat;
    }

    public int hashCode() {
        int result = this.state;
        return (((((result * 31) + this.playRate) * 31) + this.shuffle) * 31) + this.repeat;
    }

    public String toString() {
        return "MusicStateSpec{state=" + ((int) this.state) + ", position=" + this.position + ", playRate=" + this.playRate + ", shuffle=" + ((int) this.shuffle) + ", repeat=" + ((int) this.repeat) + CoreConstants.CURLY_RIGHT;
    }
}
