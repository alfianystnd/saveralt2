package id.icapps.savera.util;

import id.icapps.savera.BuildConfig;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/* loaded from: classes3.dex */
public class GBToStringBuilder extends ToStringBuilder {
    public static final GBToStringStyle STYLE = new GBToStringStyle();
    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);

    public GBToStringBuilder(Object object) {
        super(object, STYLE);
    }

    /* loaded from: classes3.dex */
    public static class GBToStringStyle extends ToStringStyle {
        public GBToStringStyle() {
            setUseShortClassName(true);
            setUseIdentityHashCode(false);
            setContentStart("{");
            setContentEnd("}");
            setArrayStart("[");
            setArrayEnd("]");
            setFieldSeparator(", ");
            setFieldNameValueSeparator("=");
            setNullText(BuildConfig.GIT_HASH_SHORT);
        }

        @Override // org.apache.commons.lang3.builder.ToStringStyle
        public void append(StringBuffer buffer, String fieldName, Object value, Boolean fullDetail) {
            if (value != null) {
                if (value instanceof Date) {
                    super.append(buffer, fieldName, GBToStringBuilder.SDF.format(value), fullDetail);
                } else {
                    super.append(buffer, fieldName, value, fullDetail);
                }
            }
        }
    }
}
