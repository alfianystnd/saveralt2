package id.icapps.savera.service.devices.miband;

import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes9.dex */
public abstract class RealtimeSamplesSupport {
    private final long delay;
    protected int heartrateBpm;
    private int lastSteps;
    private final long period;
    private Timer realtimeStorageTimer;
    protected int steps;

    protected abstract void doCurrentSample();

    public RealtimeSamplesSupport(long delay, long period) {
        this.delay = delay;
        this.period = period;
    }

    public synchronized void start() {
        if (isRunning()) {
            return;
        }
        this.realtimeStorageTimer = new Timer("Mi Band Realtime Storage Timer");
        this.realtimeStorageTimer.scheduleAtFixedRate(new TimerTask() { // from class: id.icapps.savera.service.devices.miband.RealtimeSamplesSupport.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                RealtimeSamplesSupport.this.triggerCurrentSample();
            }
        }, this.delay, this.period);
    }

    public synchronized void stop() {
        if (this.realtimeStorageTimer != null) {
            this.realtimeStorageTimer.cancel();
            this.realtimeStorageTimer.purge();
            this.realtimeStorageTimer = null;
        }
    }

    public synchronized boolean isRunning() {
        return this.realtimeStorageTimer != null;
    }

    public synchronized void setSteps(int stepsPerMinute) {
        if (stepsPerMinute == -1 || stepsPerMinute >= 0) {
            this.steps = stepsPerMinute;
        } else {
            this.steps = -1;
        }
    }

    public synchronized int getSteps() {
        if (this.steps == -1) {
            return -1;
        }
        if (this.lastSteps == 0) {
            return -1;
        }
        int delta = this.steps - this.lastSteps;
        if (delta < 0) {
            return 0;
        }
        return delta;
    }

    public void setHeartrateBpm(int hrBpm) {
        this.heartrateBpm = hrBpm;
    }

    public int getHeartrateBpm() {
        return this.heartrateBpm;
    }

    public void triggerCurrentSample() {
        doCurrentSample();
        resetCurrentValues();
    }

    protected synchronized void resetCurrentValues() {
        if (this.steps >= this.lastSteps) {
            this.lastSteps = this.steps;
        }
        this.steps = -1;
        this.heartrateBpm = -1;
    }
}
