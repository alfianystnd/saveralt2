package androidx.constraintlayout.core.motion.utils;

/* loaded from: classes.dex */
public class Schlick extends Easing {
    private static final boolean DEBUG = false;
    double eps;

    /* renamed from: mS */
    double f53mS;

    /* renamed from: mT */
    double f54mT;

    /* JADX INFO: Access modifiers changed from: package-private */
    public Schlick(String configString) {
        this.str = configString;
        int start = configString.indexOf(40);
        int off1 = configString.indexOf(44, start);
        this.f53mS = Double.parseDouble(configString.substring(start + 1, off1).trim());
        int off2 = configString.indexOf(44, off1 + 1);
        this.f54mT = Double.parseDouble(configString.substring(off1 + 1, off2).trim());
    }

    private double func(double x) {
        if (x < this.f54mT) {
            return (this.f54mT * x) / ((this.f53mS * (this.f54mT - x)) + x);
        }
        return ((1.0d - this.f54mT) * (x - 1.0d)) / ((1.0d - x) - (this.f53mS * (this.f54mT - x)));
    }

    private double dfunc(double x) {
        if (x < this.f54mT) {
            return ((this.f53mS * this.f54mT) * this.f54mT) / (((this.f53mS * (this.f54mT - x)) + x) * ((this.f53mS * (this.f54mT - x)) + x));
        }
        return ((this.f53mS * (this.f54mT - 1.0d)) * (this.f54mT - 1.0d)) / (((((-this.f53mS) * (this.f54mT - x)) - x) + 1.0d) * ((((-this.f53mS) * (this.f54mT - x)) - x) + 1.0d));
    }

    @Override // androidx.constraintlayout.core.motion.utils.Easing
    public double getDiff(double x) {
        return dfunc(x);
    }

    @Override // androidx.constraintlayout.core.motion.utils.Easing
    public double get(double x) {
        return func(x);
    }
}
