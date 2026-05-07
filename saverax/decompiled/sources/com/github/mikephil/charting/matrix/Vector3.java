package com.github.mikephil.charting.matrix;

/* loaded from: classes.dex */
public final class Vector3 {

    /* renamed from: x */
    public float f205x;

    /* renamed from: y */
    public float f206y;

    /* renamed from: z */
    public float f207z;
    public static final Vector3 ZERO = new Vector3(0.0f, 0.0f, 0.0f);
    public static final Vector3 UNIT_X = new Vector3(1.0f, 0.0f, 0.0f);
    public static final Vector3 UNIT_Y = new Vector3(0.0f, 1.0f, 0.0f);
    public static final Vector3 UNIT_Z = new Vector3(0.0f, 0.0f, 1.0f);

    public Vector3() {
    }

    public Vector3(float[] array) {
        set(array[0], array[1], array[2]);
    }

    public Vector3(float xValue, float yValue, float zValue) {
        set(xValue, yValue, zValue);
    }

    public Vector3(Vector3 other) {
        set(other);
    }

    public final void add(Vector3 other) {
        this.f205x += other.f205x;
        this.f206y += other.f206y;
        this.f207z += other.f207z;
    }

    public final void add(float otherX, float otherY, float otherZ) {
        this.f205x += otherX;
        this.f206y += otherY;
        this.f207z += otherZ;
    }

    public final void subtract(Vector3 other) {
        this.f205x -= other.f205x;
        this.f206y -= other.f206y;
        this.f207z -= other.f207z;
    }

    public final void subtractMultiple(Vector3 other, float multiplicator) {
        this.f205x -= other.f205x * multiplicator;
        this.f206y -= other.f206y * multiplicator;
        this.f207z -= other.f207z * multiplicator;
    }

    public final void multiply(float magnitude) {
        this.f205x *= magnitude;
        this.f206y *= magnitude;
        this.f207z *= magnitude;
    }

    public final void multiply(Vector3 other) {
        this.f205x *= other.f205x;
        this.f206y *= other.f206y;
        this.f207z *= other.f207z;
    }

    public final void divide(float magnitude) {
        if (magnitude != 0.0f) {
            this.f205x /= magnitude;
            this.f206y /= magnitude;
            this.f207z /= magnitude;
        }
    }

    public final void set(Vector3 other) {
        this.f205x = other.f205x;
        this.f206y = other.f206y;
        this.f207z = other.f207z;
    }

    public final void set(float xValue, float yValue, float zValue) {
        this.f205x = xValue;
        this.f206y = yValue;
        this.f207z = zValue;
    }

    public final float dot(Vector3 other) {
        return (this.f205x * other.f205x) + (this.f206y * other.f206y) + (this.f207z * other.f207z);
    }

    public final Vector3 cross(Vector3 other) {
        return new Vector3((this.f206y * other.f207z) - (this.f207z * other.f206y), (this.f207z * other.f205x) - (this.f205x * other.f207z), (this.f205x * other.f206y) - (this.f206y * other.f205x));
    }

    public final float length() {
        return (float) Math.sqrt(length2());
    }

    public final float length2() {
        return (this.f205x * this.f205x) + (this.f206y * this.f206y) + (this.f207z * this.f207z);
    }

    public final float distance2(Vector3 other) {
        float dx = this.f205x - other.f205x;
        float dy = this.f206y - other.f206y;
        float dz = this.f207z - other.f207z;
        return (dx * dx) + (dy * dy) + (dz * dz);
    }

    public final float normalize() {
        float magnitude = length();
        if (magnitude != 0.0f) {
            this.f205x /= magnitude;
            this.f206y /= magnitude;
            this.f207z /= magnitude;
        }
        return magnitude;
    }

    public final void zero() {
        set(0.0f, 0.0f, 0.0f);
    }

    public final boolean pointsInSameDirection(Vector3 other) {
        return dot(other) > 0.0f;
    }
}
