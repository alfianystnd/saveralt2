package id.icapps.savera.activities.charts;

import android.view.ViewGroup;
import id.icapps.savera.impl.GBDevice;
import java.util.Date;

/* loaded from: classes15.dex */
public interface ChartsHost {
    public static final String DATE_PREV_DAY = ChartsHost.class.getName().concat(".date_prev_day");
    public static final String DATE_NEXT_DAY = ChartsHost.class.getName().concat(".date_next_day");
    public static final String DATE_PREV_WEEK = ChartsHost.class.getName().concat(".date_prev_week");
    public static final String DATE_NEXT_WEEK = ChartsHost.class.getName().concat(".date_next_week");
    public static final String DATE_PREV_MONTH = ChartsHost.class.getName().concat(".date_prev_month");
    public static final String DATE_NEXT_MONTH = ChartsHost.class.getName().concat(".date_next_month");
    public static final String REFRESH = ChartsHost.class.getName().concat(".refresh");

    void enableSwipeRefresh(boolean z);

    ViewGroup getDateBar();

    GBDevice getDevice();

    Date getEndDate();

    Date getStartDate();

    void setDateInfo(String str);

    void setEndDate(Date date);

    void setStartDate(Date date);
}
