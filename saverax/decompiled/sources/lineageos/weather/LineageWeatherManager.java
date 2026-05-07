package lineageos.weather;

import android.content.Context;
import android.location.Location;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.ArraySet;
import android.util.Log;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lineageos.app.LineageContextConstants;
import lineageos.weather.ILineageWeatherManager;
import lineageos.weather.IRequestInfoListener;
import lineageos.weather.IWeatherServiceProviderChangeListener;
import lineageos.weather.RequestInfo;
import p010j$.util.DesugarCollections;

/* loaded from: classes8.dex */
public class LineageWeatherManager {
    private static final String TAG = LineageWeatherManager.class.getSimpleName();
    private static LineageWeatherManager sInstance;
    private static ILineageWeatherManager sWeatherManagerService;
    private Context mContext;
    private Handler mHandler;
    private Map<RequestInfo, WeatherUpdateRequestListener> mWeatherUpdateRequestListeners = DesugarCollections.synchronizedMap(new HashMap());
    private Map<RequestInfo, LookupCityRequestListener> mLookupNameRequestListeners = DesugarCollections.synchronizedMap(new HashMap());
    private Set<WeatherServiceProviderChangeListener> mProviderChangedListeners = new ArraySet();
    private final IWeatherServiceProviderChangeListener mProviderChangeListener = new IWeatherServiceProviderChangeListener.Stub() { // from class: lineageos.weather.LineageWeatherManager.1
        @Override // lineageos.weather.IWeatherServiceProviderChangeListener
        public void onWeatherServiceProviderChanged(final String providerName) {
            LineageWeatherManager.this.mHandler.post(new Runnable() { // from class: lineageos.weather.LineageWeatherManager.1.1
                @Override // java.lang.Runnable
                public void run() {
                    synchronized (LineageWeatherManager.this.mProviderChangedListeners) {
                        List<WeatherServiceProviderChangeListener> deadListeners = new ArrayList<>();
                        for (WeatherServiceProviderChangeListener listener : LineageWeatherManager.this.mProviderChangedListeners) {
                            try {
                                listener.onWeatherServiceProviderChanged(providerName);
                            } catch (Throwable th) {
                                deadListeners.add(listener);
                            }
                        }
                        if (deadListeners.size() > 0) {
                            Iterator<WeatherServiceProviderChangeListener> it = deadListeners.iterator();
                            while (it.hasNext()) {
                                LineageWeatherManager.this.mProviderChangedListeners.remove(it.next());
                            }
                        }
                    }
                }
            });
        }
    };
    private final IRequestInfoListener mRequestInfoListener = new IRequestInfoListener.Stub() { // from class: lineageos.weather.LineageWeatherManager.2
        @Override // lineageos.weather.IRequestInfoListener
        public void onWeatherRequestCompleted(RequestInfo requestInfo, final int status, final WeatherInfo weatherInfo) {
            final WeatherUpdateRequestListener listener = (WeatherUpdateRequestListener) LineageWeatherManager.this.mWeatherUpdateRequestListeners.remove(requestInfo);
            if (listener != null) {
                LineageWeatherManager.this.mHandler.post(new Runnable() { // from class: lineageos.weather.LineageWeatherManager.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        listener.onWeatherRequestCompleted(status, weatherInfo);
                    }
                });
            }
        }

        @Override // lineageos.weather.IRequestInfoListener
        public void onLookupCityRequestCompleted(RequestInfo requestInfo, final int status, final List<WeatherLocation> weatherLocations) {
            final LookupCityRequestListener listener = (LookupCityRequestListener) LineageWeatherManager.this.mLookupNameRequestListeners.remove(requestInfo);
            if (listener != null) {
                LineageWeatherManager.this.mHandler.post(new Runnable() { // from class: lineageos.weather.LineageWeatherManager.2.2
                    @Override // java.lang.Runnable
                    public void run() {
                        listener.onLookupCityRequestCompleted(status, weatherLocations);
                    }
                });
            }
        }
    };

    /* loaded from: classes8.dex */
    public interface LookupCityRequestListener {
        void onLookupCityRequestCompleted(int i, List<WeatherLocation> list);
    }

    /* loaded from: classes8.dex */
    public interface WeatherServiceProviderChangeListener {
        void onWeatherServiceProviderChanged(String str);
    }

    /* loaded from: classes8.dex */
    public interface WeatherUpdateRequestListener {
        void onWeatherRequestCompleted(int i, WeatherInfo weatherInfo);
    }

    /* loaded from: classes8.dex */
    public static final class RequestStatus {
        public static final int ALREADY_IN_PROGRESS = -3;
        public static final int COMPLETED = 1;
        public static final int FAILED = -1;
        public static final int NO_MATCH_FOUND = -4;
        public static final int SUBMITTED_TOO_SOON = -2;

        private RequestStatus() {
        }
    }

    private LineageWeatherManager(Context context) {
        Context appContext = context.getApplicationContext();
        this.mContext = appContext != null ? appContext : context;
        sWeatherManagerService = getService();
        if (context.getPackageManager().hasSystemFeature("org.lineageos.weather") && sWeatherManagerService == null) {
            Log.wtf(TAG, "Unable to bind the LineageWeatherManagerService");
        }
        this.mHandler = new Handler(appContext.getMainLooper());
    }

    public static LineageWeatherManager getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new LineageWeatherManager(context);
        }
        return sInstance;
    }

    public static ILineageWeatherManager getService() {
        if (sWeatherManagerService != null) {
            return sWeatherManagerService;
        }
        IBinder binder = null;
        try {
            Class localClass = Class.forName("android.os.ServiceManager");
            Method getService = localClass.getMethod("getService", String.class);
            Object result = getService.invoke(localClass, LineageContextConstants.LINEAGE_WEATHER_SERVICE);
            if (result != null) {
                binder = (IBinder) result;
            }
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e2) {
            e2.printStackTrace();
        } catch (NoSuchMethodException e3) {
            e3.printStackTrace();
        } catch (InvocationTargetException e4) {
            e4.printStackTrace();
        }
        if (binder != null) {
            sWeatherManagerService = ILineageWeatherManager.Stub.asInterface(binder);
            return sWeatherManagerService;
        }
        return null;
    }

    public int requestWeatherUpdate(Location location, WeatherUpdateRequestListener listener) {
        if (sWeatherManagerService == null) {
            return -1;
        }
        try {
            RequestInfo info = new RequestInfo.Builder(this.mRequestInfoListener).setLocation(location).setTemperatureUnit(1).build();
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
            RequestInfo info = new RequestInfo.Builder(this.mRequestInfoListener).setWeatherLocation(weatherLocation).setTemperatureUnit(1).build();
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
