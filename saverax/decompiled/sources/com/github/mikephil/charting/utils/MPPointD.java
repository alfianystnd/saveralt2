package com.github.mikephil.charting.utils;

import com.github.mikephil.charting.utils.ObjectPool;
import java.util.List;

/* loaded from: classes.dex */
public class MPPointD extends ObjectPool.Poolable {
    private static ObjectPool<MPPointD> pool = ObjectPool.create(64, new MPPointD(0.0d, 0.0d));

    /* renamed from: x */
    public double f213x;

    /* renamed from: y */
    public double f214y;

    static {
        pool.setReplenishPercentage(0.5f);
    }

    public static MPPointD getInstance(double x, double y) {
        MPPointD result = pool.get();
        result.f213x = x;
        result.f214y = y;
        return result;
    }

    public static void recycleInstance(MPPointD instance) {
        pool.recycle((ObjectPool<MPPointD>) instance);
    }

    public static void recycleInstances(List<MPPointD> instances) {
        pool.recycle(instances);
    }

    @Override // com.github.mikephil.charting.utils.ObjectPool.Poolable
    protected ObjectPool.Poolable instantiate() {
        return new MPPointD(0.0d, 0.0d);
    }

    private MPPointD(double x, double y) {
        this.f213x = x;
        this.f214y = y;
    }

    public String toString() {
        return "MPPointD, x: " + this.f213x + ", y: " + this.f214y;
    }
}
