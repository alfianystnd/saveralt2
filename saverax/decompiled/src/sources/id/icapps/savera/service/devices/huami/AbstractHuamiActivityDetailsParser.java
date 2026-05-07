package id.icapps.savera.service.devices.huami;

import id.icapps.savera.GBException;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.model.ActivityTrack;
import java.math.BigDecimal;
import java.math.RoundingMode;

/* loaded from: classes9.dex */
public abstract class AbstractHuamiActivityDetailsParser {
    private static final BigDecimal HUAMI_TO_DECIMAL_DEGREES_DIVISOR = new BigDecimal("3000000.0");

    public abstract ActivityTrack parse(byte[] bArr) throws GBException;

    public static double convertHuamiValueToDecimalDegrees(long huamiValue) {
        BigDecimal result = new BigDecimal(huamiValue).divide(HUAMI_TO_DECIMAL_DEGREES_DIVISOR, 6, RoundingMode.HALF_UP);
        return result.doubleValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public static String createActivityName(BaseActivitySummary summary) {
        String name = summary.getName();
        String nameText = "";
        Long id2 = summary.getId();
        if (name != null) {
            nameText = name + " - ";
        }
        return nameText + id2;
    }
}
