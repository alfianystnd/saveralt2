package androidx.constraintlayout.core.widgets;

/* loaded from: classes.dex */
public class Rectangle {
    public int height;
    public int width;

    /* renamed from: x */
    public int f64x;

    /* renamed from: y */
    public int f65y;

    public void setBounds(int x, int y, int width, int height) {
        this.f64x = x;
        this.f65y = y;
        this.width = width;
        this.height = height;
    }

    void grow(int w, int h) {
        this.f64x -= w;
        this.f65y -= h;
        this.width += w * 2;
        this.height += h * 2;
    }

    boolean intersects(Rectangle bounds) {
        return this.f64x >= bounds.f64x && this.f64x < bounds.f64x + bounds.width && this.f65y >= bounds.f65y && this.f65y < bounds.f65y + bounds.height;
    }

    public boolean contains(int x, int y) {
        return x >= this.f64x && x < this.f64x + this.width && y >= this.f65y && y < this.f65y + this.height;
    }

    public int getCenterX() {
        return (this.f64x + this.width) / 2;
    }

    public int getCenterY() {
        return (this.f65y + this.height) / 2;
    }
}
