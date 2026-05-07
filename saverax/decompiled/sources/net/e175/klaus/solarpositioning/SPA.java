package net.e175.klaus.solarpositioning;

import java.util.HashMap;
import java.util.Map;
import net.e175.klaus.solarpositioning.SunriseTransitSet;
import p010j$.time.ZonedDateTime;
import p010j$.time.temporal.ChronoUnit;
import p010j$.time.temporal.TemporalUnit;

/* loaded from: classes19.dex */
public final class SPA {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final int MS_PER_DAY = 86400000;
    private static final double SUNRISE_SUNSET = -0.83337d;
    private static final double[][][] TERMS_L = {new double[][]{new double[]{1.75347046E8d, 0.0d, 0.0d}, new double[]{3341656.0d, 4.6692568d, 6283.07585d}, new double[]{34894.0d, 4.6261d, 12566.1517d}, new double[]{3497.0d, 2.7441d, 5753.3849d}, new double[]{3418.0d, 2.8289d, 3.5231d}, new double[]{3136.0d, 3.6277d, 77713.7715d}, new double[]{2676.0d, 4.4181d, 7860.4194d}, new double[]{2343.0d, 6.1352d, 3930.2097d}, new double[]{1324.0d, 0.7425d, 11506.7698d}, new double[]{1273.0d, 2.0371d, 529.691d}, new double[]{1199.0d, 1.1096d, 1577.3435d}, new double[]{990.0d, 5.233d, 5884.927d}, new double[]{902.0d, 2.045d, 26.298d}, new double[]{857.0d, 3.508d, 398.149d}, new double[]{780.0d, 1.179d, 5223.694d}, new double[]{753.0d, 2.533d, 5507.553d}, new double[]{505.0d, 4.583d, 18849.228d}, new double[]{492.0d, 4.205d, 775.523d}, new double[]{357.0d, 2.92d, 0.067d}, new double[]{317.0d, 5.849d, 11790.629d}, new double[]{284.0d, 1.899d, 796.298d}, new double[]{271.0d, 0.315d, 10977.079d}, new double[]{243.0d, 0.345d, 5486.778d}, new double[]{206.0d, 4.806d, 2544.314d}, new double[]{205.0d, 1.869d, 5573.143d}, new double[]{202.0d, 2.458d, 6069.777d}, new double[]{156.0d, 0.833d, 213.299d}, new double[]{132.0d, 3.411d, 2942.463d}, new double[]{126.0d, 1.083d, 20.775d}, new double[]{115.0d, 0.645d, 0.98d}, new double[]{103.0d, 0.636d, 4694.003d}, new double[]{102.0d, 0.976d, 15720.839d}, new double[]{102.0d, 4.267d, 7.114d}, new double[]{99.0d, 6.21d, 2146.17d}, new double[]{98.0d, 0.68d, 155.42d}, new double[]{86.0d, 5.98d, 161000.69d}, new double[]{85.0d, 1.3d, 6275.96d}, new double[]{85.0d, 3.67d, 71430.7d}, new double[]{80.0d, 1.81d, 17260.15d}, new double[]{79.0d, 3.04d, 12036.46d}, new double[]{75.0d, 1.76d, 5088.63d}, new double[]{74.0d, 3.5d, 3154.69d}, new double[]{74.0d, 4.68d, 801.82d}, new double[]{70.0d, 0.83d, 9437.76d}, new double[]{62.0d, 3.98d, 8827.39d}, new double[]{61.0d, 1.82d, 7084.9d}, new double[]{57.0d, 2.78d, 6286.6d}, new double[]{56.0d, 4.39d, 14143.5d}, new double[]{56.0d, 3.47d, 6279.55d}, new double[]{52.0d, 0.19d, 12139.55d}, new double[]{52.0d, 1.33d, 1748.02d}, new double[]{51.0d, 0.28d, 5856.48d}, new double[]{49.0d, 0.49d, 1194.45d}, new double[]{41.0d, 5.37d, 8429.24d}, new double[]{41.0d, 2.4d, 19651.05d}, new double[]{39.0d, 6.17d, 10447.39d}, new double[]{37.0d, 6.04d, 10213.29d}, new double[]{37.0d, 2.57d, 1059.38d}, new double[]{36.0d, 1.71d, 2352.87d}, new double[]{36.0d, 1.78d, 6812.77d}, new double[]{33.0d, 0.59d, 17789.85d}, new double[]{30.0d, 0.44d, 83996.85d}, new double[]{30.0d, 2.74d, 1349.87d}, new double[]{25.0d, 3.16d, 4690.48d}}, new double[][]{new double[]{6.28331966747E11d, 0.0d, 0.0d}, new double[]{206059.0d, 2.678235d, 6283.07585d}, new double[]{4303.0d, 2.6351d, 12566.1517d}, new double[]{425.0d, 1.59d, 3.523d}, new double[]{119.0d, 5.796d, 26.298d}, new double[]{109.0d, 2.966d, 1577.344d}, new double[]{93.0d, 2.59d, 18849.23d}, new double[]{72.0d, 1.14d, 529.69d}, new double[]{68.0d, 1.87d, 398.15d}, new double[]{67.0d, 4.41d, 5507.55d}, new double[]{59.0d, 2.89d, 5223.69d}, new double[]{56.0d, 2.17d, 155.42d}, new double[]{45.0d, 0.4d, 796.3d}, new double[]{36.0d, 0.47d, 775.52d}, new double[]{29.0d, 2.65d, 7.11d}, new double[]{21.0d, 5.34d, 0.98d}, new double[]{19.0d, 1.85d, 5486.78d}, new double[]{19.0d, 4.97d, 213.3d}, new double[]{17.0d, 2.99d, 6275.96d}, new double[]{16.0d, 0.03d, 2544.31d}, new double[]{16.0d, 1.43d, 2146.17d}, new double[]{15.0d, 1.21d, 10977.08d}, new double[]{12.0d, 2.83d, 1748.02d}, new double[]{12.0d, 3.26d, 5088.63d}, new double[]{12.0d, 5.27d, 1194.45d}, new double[]{12.0d, 2.08d, 4694.0d}, new double[]{11.0d, 0.77d, 553.57d}, new double[]{10.0d, 1.3d, 6286.6d}, new double[]{10.0d, 4.24d, 1349.87d}, new double[]{9.0d, 2.7d, 242.73d}, new double[]{9.0d, 5.64d, 951.72d}, new double[]{8.0d, 5.3d, 2352.87d}, new double[]{6.0d, 2.65d, 9437.76d}, new double[]{6.0d, 4.67d, 4690.48d}}, new double[][]{new double[]{52919.0d, 0.0d, 0.0d}, new double[]{8720.0d, 1.0721d, 6283.0758d}, new double[]{309.0d, 0.867d, 12566.152d}, new double[]{27.0d, 0.05d, 3.52d}, new double[]{16.0d, 5.19d, 26.3d}, new double[]{16.0d, 3.68d, 155.42d}, new double[]{10.0d, 0.76d, 18849.23d}, new double[]{9.0d, 2.06d, 77713.77d}, new double[]{7.0d, 0.83d, 775.52d}, new double[]{5.0d, 4.66d, 1577.34d}, new double[]{4.0d, 1.03d, 7.11d}, new double[]{4.0d, 3.44d, 5573.14d}, new double[]{3.0d, 5.14d, 796.3d}, new double[]{3.0d, 6.05d, 5507.55d}, new double[]{3.0d, 1.19d, 242.73d}, new double[]{3.0d, 6.12d, 529.69d}, new double[]{3.0d, 0.31d, 398.15d}, new double[]{3.0d, 2.28d, 553.57d}, new double[]{2.0d, 4.38d, 5223.69d}, new double[]{2.0d, 3.75d, 0.98d}}, new double[][]{new double[]{289.0d, 5.844d, 6283.076d}, new double[]{35.0d, 0.0d, 0.0d}, new double[]{17.0d, 5.49d, 12566.15d}, new double[]{3.0d, 5.2d, 155.42d}, new double[]{1.0d, 4.72d, 3.52d}, new double[]{1.0d, 5.3d, 18849.23d}, new double[]{1.0d, 5.97d, 242.73d}}, new double[][]{new double[]{114.0d, 3.142d, 0.0d}, new double[]{8.0d, 4.13d, 6283.08d}, new double[]{1.0d, 3.84d, 12566.15d}}, new double[][]{new double[]{1.0d, 3.14d, 0.0d}}};
    private static final double[][][] TERMS_B = {new double[][]{new double[]{280.0d, 3.199d, 84334.662d}, new double[]{102.0d, 5.422d, 5507.553d}, new double[]{80.0d, 3.88d, 5223.69d}, new double[]{44.0d, 3.7d, 2352.87d}, new double[]{32.0d, 4.0d, 1577.34d}}, new double[][]{new double[]{9.0d, 3.9d, 5507.55d}, new double[]{6.0d, 1.73d, 5223.69d}}};
    private static final double[][][] TERMS_R = {new double[][]{new double[]{1.00013989E8d, 0.0d, 0.0d}, new double[]{1670700.0d, 3.0984635d, 6283.07585d}, new double[]{13956.0d, 3.05525d, 12566.1517d}, new double[]{3084.0d, 5.1985d, 77713.7715d}, new double[]{1628.0d, 1.1739d, 5753.3849d}, new double[]{1576.0d, 2.8469d, 7860.4194d}, new double[]{925.0d, 5.453d, 11506.77d}, new double[]{542.0d, 4.564d, 3930.21d}, new double[]{472.0d, 3.661d, 5884.927d}, new double[]{346.0d, 0.964d, 5507.553d}, new double[]{329.0d, 5.9d, 5223.694d}, new double[]{307.0d, 0.299d, 5573.143d}, new double[]{243.0d, 4.273d, 11790.629d}, new double[]{212.0d, 5.847d, 1577.344d}, new double[]{186.0d, 5.022d, 10977.079d}, new double[]{175.0d, 3.012d, 18849.228d}, new double[]{110.0d, 5.055d, 5486.778d}, new double[]{98.0d, 0.89d, 6069.78d}, new double[]{86.0d, 5.69d, 15720.84d}, new double[]{86.0d, 1.27d, 161000.69d}, new double[]{65.0d, 0.27d, 17260.15d}, new double[]{63.0d, 0.92d, 529.69d}, new double[]{57.0d, 2.01d, 83996.85d}, new double[]{56.0d, 5.24d, 71430.7d}, new double[]{49.0d, 3.25d, 2544.31d}, new double[]{47.0d, 2.58d, 775.52d}, new double[]{45.0d, 5.54d, 9437.76d}, new double[]{43.0d, 6.01d, 6275.96d}, new double[]{39.0d, 5.36d, 4694.0d}, new double[]{38.0d, 2.39d, 8827.39d}, new double[]{37.0d, 0.83d, 19651.05d}, new double[]{37.0d, 4.9d, 12139.55d}, new double[]{36.0d, 1.67d, 12036.46d}, new double[]{35.0d, 1.84d, 2942.46d}, new double[]{33.0d, 0.24d, 7084.9d}, new double[]{32.0d, 0.18d, 5088.63d}, new double[]{32.0d, 1.78d, 398.15d}, new double[]{28.0d, 1.21d, 6286.6d}, new double[]{28.0d, 1.9d, 6279.55d}, new double[]{26.0d, 4.59d, 10447.39d}}, new double[][]{new double[]{103019.0d, 1.10749d, 6283.07585d}, new double[]{1721.0d, 1.0644d, 12566.1517d}, new double[]{702.0d, 3.142d, 0.0d}, new double[]{32.0d, 1.02d, 18849.23d}, new double[]{31.0d, 2.84d, 5507.55d}, new double[]{25.0d, 1.32d, 5223.69d}, new double[]{18.0d, 1.42d, 1577.34d}, new double[]{10.0d, 5.91d, 10977.08d}, new double[]{9.0d, 1.42d, 6275.96d}, new double[]{9.0d, 0.27d, 5486.78d}}, new double[][]{new double[]{4359.0d, 5.7846d, 6283.0758d}, new double[]{124.0d, 5.579d, 12566.152d}, new double[]{12.0d, 3.14d, 0.0d}, new double[]{9.0d, 3.63d, 77713.77d}, new double[]{6.0d, 1.87d, 5573.14d}, new double[]{3.0d, 5.47d, 18849.23d}}, new double[][]{new double[]{145.0d, 4.273d, 6283.076d}, new double[]{7.0d, 3.92d, 12566.15d}}, new double[][]{new double[]{4.0d, 2.56d, 6283.08d}}};
    private static final double[][] NUTATION_COEFFS = {new double[]{297.85036d, 445267.11148d, -0.0019142d, 5.277768981496142E-6d}, new double[]{357.52772d, 35999.05034d, -1.603E-4d, -3.3333333333333333E-6d}, new double[]{134.96298d, 477198.867398d, 0.0086972d, 1.7777777777777777E-5d}, new double[]{93.27191d, 483202.017538d, -0.0036825d, 3.0555810187307116E-6d}, new double[]{125.04452d, -1934.136261d, 0.0020708d, 2.222222222222222E-6d}};
    private static final double[][] TERMS_Y = {new double[]{0.0d, 0.0d, 0.0d, 0.0d, 1.0d}, new double[]{-2.0d, 0.0d, 0.0d, 2.0d, 2.0d}, new double[]{0.0d, 0.0d, 0.0d, 2.0d, 2.0d}, new double[]{0.0d, 0.0d, 0.0d, 0.0d, 2.0d}, new double[]{0.0d, 1.0d, 0.0d, 0.0d, 0.0d}, new double[]{0.0d, 0.0d, 1.0d, 0.0d, 0.0d}, new double[]{-2.0d, 1.0d, 0.0d, 2.0d, 2.0d}, new double[]{0.0d, 0.0d, 0.0d, 2.0d, 1.0d}, new double[]{0.0d, 0.0d, 1.0d, 2.0d, 2.0d}, new double[]{-2.0d, -1.0d, 0.0d, 2.0d, 2.0d}, new double[]{-2.0d, 0.0d, 1.0d, 0.0d, 0.0d}, new double[]{-2.0d, 0.0d, 0.0d, 2.0d, 1.0d}, new double[]{0.0d, 0.0d, -1.0d, 2.0d, 2.0d}, new double[]{2.0d, 0.0d, 0.0d, 0.0d, 0.0d}, new double[]{0.0d, 0.0d, 1.0d, 0.0d, 1.0d}, new double[]{2.0d, 0.0d, -1.0d, 2.0d, 2.0d}, new double[]{0.0d, 0.0d, -1.0d, 0.0d, 1.0d}, new double[]{0.0d, 0.0d, 1.0d, 2.0d, 1.0d}, new double[]{-2.0d, 0.0d, 2.0d, 0.0d, 0.0d}, new double[]{0.0d, 0.0d, -2.0d, 2.0d, 1.0d}, new double[]{2.0d, 0.0d, 0.0d, 2.0d, 2.0d}, new double[]{0.0d, 0.0d, 2.0d, 2.0d, 2.0d}, new double[]{0.0d, 0.0d, 2.0d, 0.0d, 0.0d}, new double[]{-2.0d, 0.0d, 1.0d, 2.0d, 2.0d}, new double[]{0.0d, 0.0d, 0.0d, 2.0d, 0.0d}, new double[]{-2.0d, 0.0d, 0.0d, 2.0d, 0.0d}, new double[]{0.0d, 0.0d, -1.0d, 2.0d, 1.0d}, new double[]{0.0d, 2.0d, 0.0d, 0.0d, 0.0d}, new double[]{2.0d, 0.0d, -1.0d, 0.0d, 1.0d}, new double[]{-2.0d, 2.0d, 0.0d, 2.0d, 2.0d}, new double[]{0.0d, 1.0d, 0.0d, 0.0d, 1.0d}, new double[]{-2.0d, 0.0d, 1.0d, 0.0d, 1.0d}, new double[]{0.0d, -1.0d, 0.0d, 0.0d, 1.0d}, new double[]{0.0d, 0.0d, 2.0d, -2.0d, 0.0d}, new double[]{2.0d, 0.0d, -1.0d, 2.0d, 1.0d}, new double[]{2.0d, 0.0d, 1.0d, 2.0d, 2.0d}, new double[]{0.0d, 1.0d, 0.0d, 2.0d, 2.0d}, new double[]{-2.0d, 1.0d, 1.0d, 0.0d, 0.0d}, new double[]{0.0d, -1.0d, 0.0d, 2.0d, 2.0d}, new double[]{2.0d, 0.0d, 0.0d, 2.0d, 1.0d}, new double[]{2.0d, 0.0d, 1.0d, 0.0d, 0.0d}, new double[]{-2.0d, 0.0d, 2.0d, 2.0d, 2.0d}, new double[]{-2.0d, 0.0d, 1.0d, 2.0d, 1.0d}, new double[]{2.0d, 0.0d, -2.0d, 0.0d, 1.0d}, new double[]{2.0d, 0.0d, 0.0d, 0.0d, 1.0d}, new double[]{0.0d, -1.0d, 1.0d, 0.0d, 0.0d}, new double[]{-2.0d, -1.0d, 0.0d, 2.0d, 1.0d}, new double[]{-2.0d, 0.0d, 0.0d, 0.0d, 1.0d}, new double[]{0.0d, 0.0d, 2.0d, 2.0d, 1.0d}, new double[]{-2.0d, 0.0d, 2.0d, 0.0d, 1.0d}, new double[]{-2.0d, 1.0d, 0.0d, 2.0d, 1.0d}, new double[]{0.0d, 0.0d, 1.0d, -2.0d, 0.0d}, new double[]{-1.0d, 0.0d, 1.0d, 0.0d, 0.0d}, new double[]{-2.0d, 1.0d, 0.0d, 0.0d, 0.0d}, new double[]{1.0d, 0.0d, 0.0d, 0.0d, 0.0d}, new double[]{0.0d, 0.0d, 1.0d, 2.0d, 0.0d}, new double[]{0.0d, 0.0d, -2.0d, 2.0d, 2.0d}, new double[]{-1.0d, -1.0d, 1.0d, 0.0d, 0.0d}, new double[]{0.0d, 1.0d, 1.0d, 0.0d, 0.0d}, new double[]{0.0d, -1.0d, 1.0d, 2.0d, 2.0d}, new double[]{2.0d, -1.0d, -1.0d, 2.0d, 2.0d}, new double[]{0.0d, 0.0d, 3.0d, 2.0d, 2.0d}, new double[]{2.0d, -1.0d, 0.0d, 2.0d, 2.0d}};
    private static final double[][] TERMS_PE = {new double[]{-171996.0d, -174.2d, 92025.0d, 8.9d}, new double[]{-13187.0d, -1.6d, 5736.0d, -3.1d}, new double[]{-2274.0d, -0.2d, 977.0d, -0.5d}, new double[]{2062.0d, 0.2d, -895.0d, 0.5d}, new double[]{1426.0d, -3.4d, 54.0d, -0.1d}, new double[]{712.0d, 0.1d, -7.0d, 0.0d}, new double[]{-517.0d, 1.2d, 224.0d, -0.6d}, new double[]{-386.0d, -0.4d, 200.0d, 0.0d}, new double[]{-301.0d, 0.0d, 129.0d, -0.1d}, new double[]{217.0d, -0.5d, -95.0d, 0.3d}, new double[]{-158.0d, 0.0d, 0.0d, 0.0d}, new double[]{129.0d, 0.1d, -70.0d, 0.0d}, new double[]{123.0d, 0.0d, -53.0d, 0.0d}, new double[]{63.0d, 0.0d, 0.0d, 0.0d}, new double[]{63.0d, 0.1d, -33.0d, 0.0d}, new double[]{-59.0d, 0.0d, 26.0d, 0.0d}, new double[]{-58.0d, -0.1d, 32.0d, 0.0d}, new double[]{-51.0d, 0.0d, 27.0d, 0.0d}, new double[]{48.0d, 0.0d, 0.0d, 0.0d}, new double[]{46.0d, 0.0d, -24.0d, 0.0d}, new double[]{-38.0d, 0.0d, 16.0d, 0.0d}, new double[]{-31.0d, 0.0d, 13.0d, 0.0d}, new double[]{29.0d, 0.0d, 0.0d, 0.0d}, new double[]{29.0d, 0.0d, -12.0d, 0.0d}, new double[]{26.0d, 0.0d, 0.0d, 0.0d}, new double[]{-22.0d, 0.0d, 0.0d, 0.0d}, new double[]{21.0d, 0.0d, -10.0d, 0.0d}, new double[]{17.0d, -0.1d, 0.0d, 0.0d}, new double[]{16.0d, 0.0d, -8.0d, 0.0d}, new double[]{-16.0d, 0.1d, 7.0d, 0.0d}, new double[]{-15.0d, 0.0d, 9.0d, 0.0d}, new double[]{-13.0d, 0.0d, 7.0d, 0.0d}, new double[]{-12.0d, 0.0d, 6.0d, 0.0d}, new double[]{11.0d, 0.0d, 0.0d, 0.0d}, new double[]{-10.0d, 0.0d, 5.0d, 0.0d}, new double[]{-8.0d, 0.0d, 3.0d, 0.0d}, new double[]{7.0d, 0.0d, -3.0d, 0.0d}, new double[]{-7.0d, 0.0d, 0.0d, 0.0d}, new double[]{-7.0d, 0.0d, 3.0d, 0.0d}, new double[]{-7.0d, 0.0d, 3.0d, 0.0d}, new double[]{6.0d, 0.0d, 0.0d, 0.0d}, new double[]{6.0d, 0.0d, -3.0d, 0.0d}, new double[]{6.0d, 0.0d, -3.0d, 0.0d}, new double[]{-6.0d, 0.0d, 3.0d, 0.0d}, new double[]{-6.0d, 0.0d, 3.0d, 0.0d}, new double[]{5.0d, 0.0d, 0.0d, 0.0d}, new double[]{-5.0d, 0.0d, 3.0d, 0.0d}, new double[]{-5.0d, 0.0d, 3.0d, 0.0d}, new double[]{-5.0d, 0.0d, 3.0d, 0.0d}, new double[]{4.0d, 0.0d, 0.0d, 0.0d}, new double[]{4.0d, 0.0d, 0.0d, 0.0d}, new double[]{4.0d, 0.0d, 0.0d, 0.0d}, new double[]{-4.0d, 0.0d, 0.0d, 0.0d}, new double[]{-4.0d, 0.0d, 0.0d, 0.0d}, new double[]{-4.0d, 0.0d, 0.0d, 0.0d}, new double[]{3.0d, 0.0d, 0.0d, 0.0d}, new double[]{-3.0d, 0.0d, 0.0d, 0.0d}, new double[]{-3.0d, 0.0d, 0.0d, 0.0d}, new double[]{-3.0d, 0.0d, 0.0d, 0.0d}, new double[]{-3.0d, 0.0d, 0.0d, 0.0d}, new double[]{-3.0d, 0.0d, 0.0d, 0.0d}, new double[]{-3.0d, 0.0d, 0.0d, 0.0d}, new double[]{-3.0d, 0.0d, 0.0d, 0.0d}};
    private static final double[] OBLIQUITY_COEFFS = {84381.448d, -4680.93d, -1.55d, 1999.25d, 51.38d, -249.67d, -39.05d, 7.12d, 27.87d, 5.79d, 2.45d};

    private SPA() {
    }

    /* loaded from: classes19.dex */
    public enum Horizon {
        SUNRISE_SUNSET(SPA.SUNRISE_SUNSET),
        CIVIL_TWILIGHT(-6.0d),
        NAUTICAL_TWILIGHT(-12.0d),
        ASTRONOMICAL_TWILIGHT(-18.0d);

        private final double elevation;

        public double elevation() {
            return this.elevation;
        }

        Horizon(double elevation) {
            this.elevation = elevation;
        }
    }

    public static AzimuthZenithAngle calculateSolarPosition(final ZonedDateTime date, final double latitude, final double longitude, final double elevation, final double deltaT, final double pressure, final double temperature) {
        MathUtil.checkLatLonRange(latitude, longitude);
        JulianDate jd = new JulianDate(date, deltaT);
        double jme = jd.getJulianEphemerisMillennium();
        double jce = jd.getJulianEphemerisCentury();
        double[] lTerms = calculateLBRTerms(jme, TERMS_L);
        double lDegrees = limitDegreesTo360(Math.toDegrees(calculateLBRPolynomial(jme, lTerms)));
        double[] bTerms = calculateLBRTerms(jme, TERMS_B);
        double bDegrees = limitDegreesTo360(Math.toDegrees(calculateLBRPolynomial(jme, bTerms)));
        double[] rTerms = calculateLBRTerms(jme, TERMS_R);
        double r = calculateLBRPolynomial(jme, rTerms);
        if (r == 0.0d) {
            throw new AssertionError();
        }
        double thetaDegrees = limitDegreesTo360(lDegrees + 180.0d);
        double betaDegrees = -bDegrees;
        double beta = Math.toRadians(betaDegrees);
        double[] xTerms = calculateNutationTerms(jce);
        double[] deltaPsiI = calculateDeltaPsiI(jce, xTerms);
        double[] deltaEpsilonI = calculateDeltaEpsilonI(jce, xTerms);
        double deltaPsi = calculateDeltaPsiEpsilon(deltaPsiI);
        double deltaEpsilon = calculateDeltaPsiEpsilon(deltaEpsilonI);
        double epsilonDegrees = calculateTrueObliquityOfEcliptic(jd, deltaEpsilon);
        double epsilon = Math.toRadians(epsilonDegrees);
        double deltaTau = (-20.4898d) / (r * 3600.0d);
        double lambdaDegrees = thetaDegrees + deltaPsi + deltaTau;
        double lambda = Math.toRadians(lambdaDegrees);
        double nuDegrees = calculateApparentSiderealTimeAtGreenwich(jd, deltaPsi, epsilonDegrees);
        double alphaDegrees = calculateGeocentricSunRightAscension(beta, epsilon, lambda);
        double deltaDegrees = Math.toDegrees(calculateGeocentricSunDeclination(beta, epsilon, lambda));
        double hDegrees = limitDegreesTo360((nuDegrees + longitude) - alphaDegrees);
        double h = Math.toRadians(hDegrees);
        double xiDegrees = 8.794d / (3600.0d * r);
        double xi = Math.toRadians(xiDegrees);
        double phi = Math.toRadians(latitude);
        double delta = Math.toRadians(deltaDegrees);
        double u = Math.atan(Math.tan(phi) * 0.99664719d);
        double x = Math.cos(u) + ((Math.cos(phi) * elevation) / 6378140.0d);
        double y = (Math.sin(u) * 0.99664719d) + ((Math.sin(phi) * elevation) / 6378140.0d);
        double x1 = Math.cos(delta) - ((Math.sin(xi) * x) * Math.cos(h));
        double deltaAlphaDegrees = Math.toDegrees(Math.atan2((-x) * Math.sin(xi) * Math.sin(h), x1));
        double deltaPrime = Math.atan2((Math.sin(delta) - (Math.sin(xi) * y)) * Math.cos(Math.toRadians(deltaAlphaDegrees)), x1);
        double hPrimeDegrees = hDegrees - deltaAlphaDegrees;
        double hPrime = Math.toRadians(hPrimeDegrees);
        return calculateTopocentricSolarPosition(pressure, temperature, phi, deltaPrime, hPrime);
    }

    public static AzimuthZenithAngle calculateSolarPosition(final ZonedDateTime date, final double latitude, final double longitude, final double elevation, final double deltaT) {
        return calculateSolarPosition(date, latitude, longitude, elevation, deltaT, Double.MIN_VALUE, Double.MIN_VALUE);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes19.dex */
    public static final class AlphaDelta {
        final double alpha;
        final double delta;

        AlphaDelta(double alpha, double delta) {
            this.alpha = alpha;
            this.delta = delta;
        }
    }

    public static SunriseTransitSet calculateSunriseTransitSet(final ZonedDateTime day, final double latitude, final double longitude, final double deltaT) {
        return calculateSunriseTransitSet(day, latitude, longitude, deltaT, Horizon.SUNRISE_SUNSET);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes19.dex */
    public static final class RiseSetParams {
        final AlphaDelta[] alphaDeltas;

        /* renamed from: m */
        final double[] f873m;
        final double nuDegrees;

        public RiseSetParams(double nuDegrees, AlphaDelta[] alphaDeltas, double[] m) {
            this.nuDegrees = nuDegrees;
            this.alphaDeltas = alphaDeltas;
            this.f873m = m;
        }
    }

    public static SunriseTransitSet calculateSunriseTransitSet(final ZonedDateTime day, final double latitude, final double longitude, final double deltaT, final Horizon horizon) {
        RiseSetParams params = calcRiseSetParams(day, latitude, longitude);
        return calcRiseAndSet(day, longitude, deltaT, horizon, Math.toRadians(latitude), params.nuDegrees, params.alphaDeltas, params.f873m);
    }

    public static Map<Horizon, SunriseTransitSet> calculateSunriseTransitSet(final ZonedDateTime day, final double latitude, final double longitude, final double deltaT, final Horizon... horizons) {
        Horizon[] horizonArr = horizons;
        RiseSetParams params = calcRiseSetParams(day, latitude, longitude);
        Map<Horizon, SunriseTransitSet> result = new HashMap<>(horizonArr.length + 1, 1.0f);
        int length = horizonArr.length;
        int i = 0;
        while (i < length) {
            Horizon horizon = horizonArr[i];
            result.put(horizon, calcRiseAndSet(day, longitude, deltaT, horizon, Math.toRadians(latitude), params.nuDegrees, params.alphaDeltas, params.f873m));
            i++;
            horizonArr = horizons;
        }
        return result;
    }

    private static RiseSetParams calcRiseSetParams(ZonedDateTime day, double latitude, double longitude) {
        MathUtil.checkLatLonRange(latitude, longitude);
        ZonedDateTime dayStart = startOfDayUT(day);
        JulianDate jd = new JulianDate(dayStart, 0.0d);
        double jce = jd.getJulianEphemerisCentury();
        double[] xTerms = calculateNutationTerms(jce);
        double[] deltaPsiI = calculateDeltaPsiI(jce, xTerms);
        double[] deltaEpsilonI = calculateDeltaEpsilonI(jce, xTerms);
        double deltaPsi = calculateDeltaPsiEpsilon(deltaPsiI);
        double deltaEpsilon = calculateDeltaPsiEpsilon(deltaEpsilonI);
        double epsilonDegrees = calculateTrueObliquityOfEcliptic(jd, deltaEpsilon);
        double nuDegrees = calculateApparentSiderealTimeAtGreenwich(jd, deltaPsi, epsilonDegrees);
        AlphaDelta[] alphaDeltas = new AlphaDelta[3];
        int i = 0;
        while (true) {
            double jce2 = jce;
            if (i < alphaDeltas.length) {
                JulianDate currentJd = new JulianDate((jd.getJulianDate() + i) - 1.0d, 0.0d);
                double currentJme = currentJd.getJulianEphemerisMillennium();
                double epsilonDegrees2 = epsilonDegrees;
                AlphaDelta ad = calculateAlphaDelta(currentJme, deltaPsi, epsilonDegrees2);
                alphaDeltas[i] = ad;
                i++;
                epsilonDegrees = epsilonDegrees2;
                xTerms = xTerms;
                jce = jce2;
                deltaPsiI = deltaPsiI;
                deltaEpsilonI = deltaEpsilonI;
                deltaEpsilon = deltaEpsilon;
                deltaPsi = deltaPsi;
            } else {
                double[] m = {((alphaDeltas[1].alpha - longitude) - nuDegrees) / 360.0d};
                return new RiseSetParams(nuDegrees, alphaDeltas, m);
            }
        }
    }

    private static SunriseTransitSet calcRiseAndSet(ZonedDateTime day, double longitude, double deltaT, Horizon horizon, double phi, double nuDegrees, AlphaDelta[] alphaDeltas, double[] m) {
        SunriseTransitSet.Type type;
        SunriseTransitSet.Type type2;
        ZonedDateTime zonedDateTime;
        ZonedDateTime zonedDateTime2;
        double acosArg = (Math.sin(Math.toRadians(horizon.elevation())) - (Math.sin(phi) * Math.sin(Math.toRadians(alphaDeltas[1].delta)))) / (Math.cos(phi) * Math.cos(Math.toRadians(alphaDeltas[1].delta)));
        if (acosArg < -1.0d) {
            type = SunriseTransitSet.Type.ALL_DAY;
        } else {
            type = acosArg > 1.0d ? SunriseTransitSet.Type.ALL_NIGHT : SunriseTransitSet.Type.NORMAL;
        }
        double h0 = Math.acos(acosArg);
        double h0Degrees = limitTo(Math.toDegrees(h0), 180.0d);
        m[1] = limitTo(m[0] - (h0Degrees / 360.0d), 1.0d);
        m[2] = limitTo(m[0] + (h0Degrees / 360.0d), 1.0d);
        m[0] = limitTo(m[0], 1.0d);
        double[] nu = new double[3];
        for (int i = 0; i < m.length; i++) {
            nu[i] = nuDegrees + (m[i] * 360.985647d);
        }
        double[] n = new double[3];
        for (int i2 = 0; i2 < m.length; i2++) {
            n[i2] = m[i2] + (deltaT / 86400.0d);
        }
        double a = limitIfNecessary(alphaDeltas[1].alpha - alphaDeltas[0].alpha);
        double aPrime = limitIfNecessary(alphaDeltas[1].delta - alphaDeltas[0].delta);
        double b = limitIfNecessary(alphaDeltas[2].alpha - alphaDeltas[1].alpha);
        double bPrime = limitIfNecessary(alphaDeltas[2].delta - alphaDeltas[1].delta);
        double c = b - a;
        double cPrime = bPrime - aPrime;
        AlphaDelta[] alphaDeltaPrimes = new AlphaDelta[3];
        int i3 = 0;
        while (true) {
            type2 = type;
            if (i3 >= alphaDeltaPrimes.length) {
                break;
            }
            AlphaDelta[] alphaDeltaPrimes2 = alphaDeltaPrimes;
            double alphaPrimeI = alphaDeltas[1].alpha + ((n[i3] * ((a + b) + (n[i3] * c))) / 2.0d);
            double a2 = a;
            double deltaPrimeI = alphaDeltas[1].delta + ((n[i3] * ((aPrime + bPrime) + (n[i3] * cPrime))) / 2.0d);
            alphaDeltaPrimes2[i3] = new AlphaDelta(alphaPrimeI, deltaPrimeI);
            i3++;
            alphaDeltaPrimes = alphaDeltaPrimes2;
            type = type2;
            a = a2;
            aPrime = aPrime;
        }
        AlphaDelta[] alphaDeltaPrimes3 = alphaDeltaPrimes;
        double[] hPrime = new double[3];
        for (int i4 = 0; i4 < hPrime.length; i4++) {
            double hPrimeI = (nu[i4] + longitude) - alphaDeltaPrimes3[i4].alpha;
            hPrime[i4] = limitHprime(hPrimeI);
        }
        double[] h = new double[3];
        for (int i5 = 0; i5 < h.length; i5++) {
            double deltaPrimeRad = Math.toRadians(alphaDeltaPrimes3[i5].delta);
            h[i5] = Math.toDegrees(Math.asin((Math.sin(phi) * Math.sin(deltaPrimeRad)) + (Math.cos(phi) * Math.cos(deltaPrimeRad) * Math.cos(Math.toRadians(hPrime[i5])))));
        }
        double t = m[0] - (hPrime[0] / 360.0d);
        double r = m[1] + ((h[1] - horizon.elevation()) / (((Math.cos(Math.toRadians(alphaDeltaPrimes3[1].delta)) * 360.0d) * Math.cos(phi)) * Math.sin(Math.toRadians(hPrime[1]))));
        double s = m[2] + ((h[2] - horizon.elevation()) / (((Math.cos(Math.toRadians(alphaDeltaPrimes3[2].delta)) * 360.0d) * Math.cos(phi)) * Math.sin(Math.toRadians(hPrime[2]))));
        if (type2 == SunriseTransitSet.Type.NORMAL) {
            zonedDateTime = day;
            zonedDateTime2 = addFractionOfDay(zonedDateTime, r);
        } else {
            zonedDateTime = day;
            zonedDateTime2 = null;
        }
        return new SunriseTransitSet(type2, zonedDateTime2, addFractionOfDay(zonedDateTime, t), type2 == SunriseTransitSet.Type.NORMAL ? addFractionOfDay(zonedDateTime, s) : null);
    }

    private static ZonedDateTime addFractionOfDay(ZonedDateTime day, double fraction) {
        int millisPlus = (int) (8.64E7d * fraction);
        return day.truncatedTo(ChronoUnit.DAYS).plus(millisPlus, (TemporalUnit) ChronoUnit.MILLIS);
    }

    private static double limitHprime(double hPrime) {
        double hPrime2 = hPrime / 360.0d;
        double limited = (hPrime2 - Math.floor(hPrime2)) * 360.0d;
        if (limited < -180.0d) {
            return 360.0d + limited;
        }
        if (limited > 180.0d) {
            return limited - 360.0d;
        }
        return limited;
    }

    private static double limitIfNecessary(double val) {
        return Math.abs(val) > 2.0d ? limitTo(val, 1.0d) : val;
    }

    private static AlphaDelta calculateAlphaDelta(double jme, double deltaPsi, double epsilonDegrees) {
        double[] bTerms = calculateLBRTerms(jme, TERMS_B);
        double bDegrees = limitDegreesTo360(Math.toDegrees(calculateLBRPolynomial(jme, bTerms)));
        double[] rTerms = calculateLBRTerms(jme, TERMS_R);
        double r = calculateLBRPolynomial(jme, rTerms);
        if (r != 0.0d) {
            double[] lTerms = calculateLBRTerms(jme, TERMS_L);
            double lDegrees = limitDegreesTo360(Math.toDegrees(calculateLBRPolynomial(jme, lTerms)));
            double thetaDegrees = limitDegreesTo360(180.0d + lDegrees);
            double betaDegrees = -bDegrees;
            double beta = Math.toRadians(betaDegrees);
            double epsilon = Math.toRadians(epsilonDegrees);
            double deltaTau = (-20.4898d) / (3600.0d * r);
            double lambdaDegrees = thetaDegrees + deltaPsi + deltaTau;
            double lambda = Math.toRadians(lambdaDegrees);
            double alphaDegrees = calculateGeocentricSunRightAscension(beta, epsilon, lambda);
            double deltaDegrees = Math.toDegrees(calculateGeocentricSunDeclination(beta, epsilon, lambda));
            return new AlphaDelta(alphaDegrees, deltaDegrees);
        }
        throw new AssertionError();
    }

    private static ZonedDateTime startOfDayUT(ZonedDateTime day) {
        return day.truncatedTo(ChronoUnit.DAYS);
    }

    private static AzimuthZenithAngle calculateTopocentricSolarPosition(final double p, final double t, final double phi, final double deltaPrime, final double hPrime) {
        double eZero = Math.asin((Math.sin(phi) * Math.sin(deltaPrime)) + (Math.cos(phi) * Math.cos(deltaPrime) * Math.cos(hPrime)));
        double eZeroDegrees = Math.toDegrees(eZero);
        double deltaEdegrees = 0.0d;
        if (p > 0.0d && p < 3000.0d && t > -273.0d && t < 273.0d && eZeroDegrees > SUNRISE_SUNSET) {
            deltaEdegrees = (((p / 1010.0d) * (283.0d / (t + 273.0d))) * 1.02d) / (Math.tan(Math.toRadians((10.3d / (5.11d + eZeroDegrees)) + eZeroDegrees)) * 60.0d);
        }
        double correctedEZeroDegrees = eZeroDegrees + deltaEdegrees;
        double topocentricZenithAngle = 90.0d - correctedEZeroDegrees;
        double gamma = Math.atan2(Math.sin(hPrime), (Math.cos(hPrime) * Math.sin(phi)) - (Math.tan(deltaPrime) * Math.cos(phi)));
        double gammaDegrees = limitDegreesTo360(Math.toDegrees(gamma));
        double topocentricAzimuthAngle = limitDegreesTo360(180.0d + gammaDegrees);
        return new AzimuthZenithAngle(topocentricAzimuthAngle, topocentricZenithAngle);
    }

    private static double calculateGeocentricSunDeclination(final double betaRad, final double epsilonRad, final double lambdaRad) {
        return Math.asin((Math.sin(betaRad) * Math.cos(epsilonRad)) + (Math.cos(betaRad) * Math.sin(epsilonRad) * Math.sin(lambdaRad)));
    }

    private static double calculateGeocentricSunRightAscension(final double betaRad, final double epsilonRad, final double lambdaRad) {
        double alpha = Math.atan2((Math.sin(lambdaRad) * Math.cos(epsilonRad)) - (Math.tan(betaRad) * Math.sin(epsilonRad)), Math.cos(lambdaRad));
        return limitDegreesTo360(Math.toDegrees(alpha));
    }

    private static double calculateTrueObliquityOfEcliptic(final JulianDate jd, final double deltaEpsilon) {
        double epsilon0 = MathUtil.polynomial(jd.getJulianEphemerisMillennium() / 10.0d, OBLIQUITY_COEFFS);
        return (epsilon0 / 3600.0d) + deltaEpsilon;
    }

    private static double calculateApparentSiderealTimeAtGreenwich(final JulianDate jd, final double deltaPsi, final double epsilonDegrees) {
        double nu0degrees = limitDegreesTo360(((((jd.getJulianDate() - 2451545.0d) * 360.98564736629d) + 280.46061837d) + (Math.pow(jd.getJulianCentury(), 2.0d) * 3.87933E-4d)) - (Math.pow(jd.getJulianCentury(), 2.0d) / 3.871E7d));
        return (Math.cos(Math.toRadians(epsilonDegrees)) * deltaPsi) + nu0degrees;
    }

    private static double calculateDeltaPsiEpsilon(final double[] deltaPsiOrEpsilonI) {
        double sum = 0.0d;
        for (double element : deltaPsiOrEpsilonI) {
            sum += element;
        }
        return sum / 3.6E7d;
    }

    private static double[] calculateDeltaPsiI(final double jce, final double[] x) {
        double[] deltaPsiI = new double[TERMS_PE.length];
        for (int i = 0; i < TERMS_PE.length; i++) {
            double a = TERMS_PE[i][0];
            double b = TERMS_PE[i][1];
            deltaPsiI[i] = ((b * jce) + a) * Math.sin(Math.toRadians(calculateXjYtermSum(i, x)));
        }
        return deltaPsiI;
    }

    private static double[] calculateDeltaEpsilonI(final double jce, final double[] x) {
        double[] deltaEpsilonI = new double[TERMS_PE.length];
        for (int i = 0; i < TERMS_PE.length; i++) {
            double c = TERMS_PE[i][2];
            double d = TERMS_PE[i][3];
            deltaEpsilonI[i] = ((d * jce) + c) * Math.cos(Math.toRadians(calculateXjYtermSum(i, x)));
        }
        return deltaEpsilonI;
    }

    private static double calculateXjYtermSum(final int i, final double[] x) {
        double sum = 0.0d;
        for (int j = 0; j < x.length; j++) {
            sum += x[j] * TERMS_Y[i][j];
        }
        return sum;
    }

    private static double[] calculateNutationTerms(final double jce) {
        double[] x = new double[NUTATION_COEFFS.length];
        for (int i = 0; i < x.length; i++) {
            x[i] = MathUtil.polynomial(jce, NUTATION_COEFFS[i]);
        }
        return x;
    }

    private static double limitDegreesTo360(final double degrees) {
        return limitTo(degrees, 360.0d);
    }

    private static double limitTo(final double degrees, final double max) {
        double dividedDegrees = degrees / max;
        double limited = (dividedDegrees - Math.floor(dividedDegrees)) * max;
        return limited < 0.0d ? limited + max : limited;
    }

    private static double calculateLBRPolynomial(final double jme, final double[] terms) {
        return MathUtil.polynomial(jme, terms) / 1.0E8d;
    }

    private static double[] calculateLBRTerms(final double jme, final double[][][] termCoeffs) {
        double[] lbrTerms = {0.0d, 0.0d, 0.0d, 0.0d, 0.0d, 0.0d};
        for (int i = 0; i < termCoeffs.length; i++) {
            double lbrSum = 0.0d;
            for (int v = 0; v < termCoeffs[i].length; v++) {
                double a = termCoeffs[i][v][0];
                double b = termCoeffs[i][v][1];
                double c = termCoeffs[i][v][2];
                lbrSum += Math.cos((c * jme) + b) * a;
            }
            lbrTerms[i] = lbrSum;
        }
        return lbrTerms;
    }
}
