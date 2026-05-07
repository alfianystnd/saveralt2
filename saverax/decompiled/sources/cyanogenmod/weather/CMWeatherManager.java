package cyanogenmod.weather;

import android.content.Context;
import android.location.Location;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.util.ArraySet;
import android.util.Log;
import cyanogenmod.app.CMContextConstants;
import cyanogenmod.providers.CMSettings;
import cyanogenmod.weather.ICMWeatherManager;
import cyanogenmod.weather.IRequestInfoListener;
import cyanogenmod.weather.IWeatherServiceProviderChangeListener;
import cyanogenmod.weather.RequestInfo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import p010j$.util.DesugarCollections;

/* loaded from: classes19.dex */
public class CMWeatherManager {
    private static final String TAG = CMWeatherManager.class.getSimpleName();
    private static CMWeatherManager sInstance;
    private static ICMWeatherManager sWeatherManagerService;
    private Context mContext;
    private Handler mHandler;
    private Map<RequestInfo, WeatherUpdateRequestListener> mWeatherUpdateRequestListeners = DesugarCollections.synchronizedMap(new HashMap());
    private Map<RequestInfo, LookupCityRequestListener> mLookupNameRequestListeners = DesugarCollections.synchronizedMap(new HashMap());
    private Set<WeatherServiceProviderChangeListener> mProviderChangedListeners = new ArraySet();
    private final IWeatherServiceProviderChangeListener mProviderChangeListener = new IWeatherServiceProviderChangeListener.Stub() { // from class: cyanogenmod.weather.CMWeatherManager.1
        @Override // cyanogenmod.weather.IWeatherServiceProviderChangeListener
        public void onWeatherServiceProviderChanged(final String providerName) {
            CMWeatherManager.this.mHandler.post(new Runnable() { // from class: cyanogenmod.weather.CMWeatherManager.1.1
                @Override // java.lang.Runnable
                public void run() {
                    synchronized (CMWeatherManager.this.mProviderChangedListeners) {
                        List<WeatherServiceProviderChangeListener> deadListeners = new ArrayList<>();
                        for (WeatherServiceProviderChangeListener listener : CMWeatherManager.this.mProviderChangedListeners) {
                            try {
                                listener.onWeatherServiceProviderChanged(providerName);
                            } catch (Throwable th) {
                                deadListeners.add(listener);
                            }
                        }
                        if (deadListeners.size() > 0) {
                            Iterator i$ = deadListeners.iterator();
                            while (i$.hasNext()) {
                                CMWeatherManager.this.mProviderChangedListeners.remove(i$.next());
                            }
                        }
                    }
                }
            });
        }
    };
    private final IRequestInfoListener mRequestInfoListener = new IRequestInfoListener.Stub() { // from class: cyanogenmod.weather.CMWeatherManager.2
        @Override // cyanogenmod.weather.IRequestInfoListener
        public void onWeatherRequestCompleted(RequestInfo requestInfo, final int status, final WeatherInfo weatherInfo) {
            final WeatherUpdateRequestListener listener = (WeatherUpdateRequestListener) CMWeatherManager.this.mWeatherUpdateRequestListeners.remove(requestInfo);
            if (listener != null) {
                CMWeatherManager.this.mHandler.post(new Runnable() { // from class: cyanogenmod.weather.CMWeatherManager.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        listener.onWeatherRequestCompleted(status, weatherInfo);
                    }
                });
            }
        }

        @Override // cyanogenmod.weather.IRequestInfoListener
        public void onLookupCityRequestCompleted(RequestInfo requestInfo, final int status, final List<WeatherLocation> weatherLocations) {
            final LookupCityRequestListener listener = (LookupCityRequestListener) CMWeatherManager.this.mLookupNameRequestListeners.remove(requestInfo);
            if (listener != null) {
                CMWeatherManager.this.mHandler.post(new Runnable() { // from class: cyanogenmod.weather.CMWeatherManager.2.2
                    @Override // java.lang.Runnable
                    public void run() {
                        listener.onLookupCityRequestCompleted(status, weatherLocations);
                    }
                });
            }
        }
    };

    /* loaded from: classes19.dex */
    public interface LookupCityRequestListener {
        void onLookupCityRequestCompleted(int i, List<WeatherLocation> list);
    }

    /* loaded from: classes19.dex */
    public interface WeatherServiceProviderChangeListener {
        void onWeatherServiceProviderChanged(String str);
    }

    /* loaded from: classes19.dex */
    public interface WeatherUpdateRequestListener {
        void onWeatherRequestCompleted(int i, WeatherInfo weatherInfo);
    }

    /* loaded from: classes19.dex */
    public static final class RequestStatus {
        public static final int ALREADY_IN_PROGRESS = -3;
        public static final int COMPLETED = 1;
        public static final int FAILED = -1;
        public static final int NO_MATCH_FOUND = -4;
        public static final int SUBMITTED_TOO_SOON = -2;

        private RequestStatus() {
        }
    }

    private CMWeatherManager(Context context) {
        Context appContext = context.getApplicationContext();
        this.mContext = appContext != null ? appContext : context;
        sWeatherManagerService = getService();
        if (context.getPackageManager().hasSystemFeature(CMContextConstants.Features.WEATHER_SERVICES) && sWeatherManagerService == null) {
            Log.wtf(TAG, "Unable to bind the CMWeatherManagerService");
        }
        this.mHandler = new Handler(appContext.getMainLooper());
    }

    public static CMWeatherManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new CMWeatherManager(context);
        }
        return sInstance;
    }

    public static ICMWeatherManager getService() {
        if (sWeatherManagerService != null) {
            return sWeatherManagerService;
        }
        IBinder binder = ServiceManager.getService(CMContextConstants.CM_WEATHER_SERVICE);
        if (binder != null) {
            sWeatherManagerService = ICMWeatherManager.Stub.asInterface(binder);
            return sWeatherManagerService;
        }
        return null;
    }

    public int requestWeatherUpdate(Location location, WeatherUpdateRequestListener listener) {
        if (sWeatherManagerService == null) {
            return -1;
        }
        try {
            int tempUnit = CMSettings.Global.getInt(this.mContext.getContentResolver(), CMSettings.Global.WEATHER_TEMPERATURE_UNIT, 2);
            RequestInfo info = new RequestInfo.Builder(this.mRequestInfoListener).setLocation(location).setTemperatureUnit(tempUnit).build();
            if (listener != null) {
                this.mWeatherUpdateRequestListeners.put(info, listener);
            }
            sWeatherManagerService.updateWeather(info);
            return info.hashCode();
        } catch (RemoteException e) {
            return -1;
        }
    }

    public int requestWeatherUpdate(WeatherLocation weatherLocation, WeatherUpdateRequestListener listener) {
        if (sWeatherManagerService == null) {
            return -1;
        }
        try {
            int tempUnit = CMSettings.Global.getInt(this.mContext.getContentResolver(), CMSettings.Global.WEATHER_TEMPERATURE_UNIT, 2);
            RequestInfo info = new RequestInfo.Builder(this.mRequestInfoListener).setWeatherLocation(weatherLocation).setTemperatureUnit(tempUnit).build();
            if (listener != null) {
                this.mWeatherUpdateRequestListeners.put(info, listener);
            }
            sWeatherManagerService.updateWeather(info);
            return info.hashCode();
        } catch (RemoteException e) {
            return -1;
        }
    }

    public int lookupCity(String city, LookupCityRequestListener listener) {
        if (sWeatherManagerService == null) {
            return -1;
        }
        try {
            RequestInfo info = new RequestInfo.Builder(this.mRequestInfoListener).setCityName(city).build();
            if (listener != null) {
                this.mLookupNameRequestListeners.put(info, listener);
            }
            sWeatherManagerService.lookupCity(info);
            return info.hashCode();
        } catch (RemoteException e) {
            return -1;
        }
    }

    public void cancelRequest(int requestId) {
        if (sWeatherManagerService == null) {
            return;
        }
        try {
            sWeatherManagerService.cancelRequest(requestId);
        } catch (RemoteException e) {
        }
    }

    public void registerWeatherServiceProviderChangeListener(WeatherServiceProviderChangeListener listener) {
        if (sWeatherManagerService == null) {
            return;
        }
        synchronized (this.mProviderChangedListeners) {
            if (this.mProviderChangedListeners.contains(listener)) {
                throw new IllegalArgumentException("Listener already registered");
            }
            if (this.mProviderChangedListeners.size() == 0) {
                try {
                    sWeatherManagerService.registerWeatherServiceProviderChangeListener(this.mProviderChangeListener);
                } catch (RemoteException e) {
                }
            }
            this.mProviderChangedListeners.add(listener);
        }
    }

    public void unregisterWeatherServiceProviderChangeListener(WeatherServiceProviderChangeListener listener) {
        if (sWeatherManagerService == null) {
            return;
        }
        synchronized (this.mProviderChangedListeners) {
            if (!this.mProviderChangedListeners.contains(listener)) {
                throw new IllegalArgumentException("Listener was never registered");
            }
            this.mProviderChangedListeners.remove(listener);
            if (this.mProviderChangedListeners.size() == 0) {
                try {
                    sWeatherManagerService.unregisterWeatherServiceProviderChangeListener(this.mProviderChangeListener);
                } catch (RemoteException e) {
                }
            }
        }
    }

    public String getActiveWeatherServiceProviderLabel() {
        if (sWeatherManagerService == null) {
            return null;
        }
        try {
            return sWeatherManagerService.getActiveWeatherServiceProviderLabel();
        } catch (RemoteException e) {
            return null;
        }
    }
}
