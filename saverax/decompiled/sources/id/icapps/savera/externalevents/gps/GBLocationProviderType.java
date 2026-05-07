package id.icapps.savera.externalevents.gps;

import android.content.Context;
import id.icapps.savera.externalevents.gps.providers.MockLocationProvider;
import id.icapps.savera.externalevents.gps.providers.PhoneLocationProvider;
import id.icapps.savera.util.C2505GB;

/* loaded from: classes4.dex */
public enum GBLocationProviderType {
    GPS { // from class: id.icapps.savera.externalevents.gps.GBLocationProviderType.1
        @Override // id.icapps.savera.externalevents.gps.GBLocationProviderType
        public GBLocationProvider newInstance(Context context, GBLocationListener locationListener) {
            return new PhoneLocationProvider(context, locationListener, C2505GB.NOTIFICATION_CHANNEL_ID_GPS);
        }
    },
    NETWORK { // from class: id.icapps.savera.externalevents.gps.GBLocationProviderType.2
        @Override // id.icapps.savera.externalevents.gps.GBLocationProviderType
        public GBLocationProvider newInstance(Context context, GBLocationListener locationListener) {
            return new PhoneLocationProvider(context, locationListener, "network");
        }
    },
    MOCK { // from class: id.icapps.savera.externalevents.gps.GBLocationProviderType.3
        @Override // id.icapps.savera.externalevents.gps.GBLocationProviderType
        public GBLocationProvider newInstance(Context context, GBLocationListener locationListener) {
            return new MockLocationProvider(context, locationListener);
        }
    };

    public abstract GBLocationProvider newInstance(Context context, GBLocationListener gBLocationListener);
}
