package id.icapps.savera.impl;

import id.icapps.savera.model.SummaryOfDay;

/* loaded from: classes6.dex */
public class GBSummaryOfDay implements SummaryOfDay {
    private int dayEndFallAsleepTime;
    private int dayStartWakeupTime;
    private byte provider;
    private int steps;

    @Override // id.icapps.savera.model.SummaryOfDay
    public byte getProvider() {
        return this.provider;
    }

    @Override // id.icapps.savera.model.SummaryOfDay
    public int getSteps() {
        return this.steps;
    }

    @Override // id.icapps.savera.model.SummaryOfDay
    public int getDayStartWakeupTime() {
        return this.dayStartWakeupTime;
    }

    @Override // id.icapps.savera.model.SummaryOfDay
    public int getDayEndFallAsleepTime() {
        return this.dayEndFallAsleepTime;
    }
}
