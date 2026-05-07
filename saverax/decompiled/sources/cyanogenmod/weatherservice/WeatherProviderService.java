package cyanogenmod.weatherservice;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import cyanogenmod.weather.RequestInfo;
import cyanogenmod.weatherservice.IWeatherProviderService;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.WeakHashMap;

/* loaded from: classes19.dex */
public abstract class WeatherProviderService extends Service {
    public static final String SERVICE_INTERFACE = "cyanogenmod.weatherservice.WeatherProviderService";
    public static final String SERVICE_META_DATA = "cyanogenmod.weatherservice";
    private IWeatherProviderServiceClient mClient;
    private Handler mHandler;
    private Set<ServiceRequest> mWeakRequestsSet = Collections.newSetFromMap(new WeakHashMap());
    private final IWeatherProviderService.Stub mBinder = new IWeatherProviderService.Stub() { // from class: cyanogenmod.weatherservice.WeatherProviderService.1
        @Override // cyanogenmod.weatherservice.IWeatherProviderService
        public void processWeatherUpdateRequest(RequestInfo info) {
            WeatherProviderService.this.mHandler.obtainMessage(2, info).sendToTarget();
        }

        @Override // cyanogenmod.weatherservice.IWeatherProviderService
        public void processCityNameLookupRequest(RequestInfo info) {
            WeatherProviderService.this.mHandler.obtainMessage(2, info).sendToTarget();
        }

        @Override // cyanogenmod.weatherservice.IWeatherProviderService
        public void setServiceClient(IWeatherProviderServiceClient client) {
            WeatherProviderService.this.mHandler.obtainMessage(1, client).sendToTarget();
        }

        @Override // cyanogenmod.weatherservice.IWeatherProviderService
        public void cancelOngoingRequests() {
            synchronized (WeatherProviderService.this.mWeakRequestsSet) {
                for (ServiceRequest request : WeatherProviderService.this.mWeakRequestsSet) {
                    request.cancel();
                    WeatherProviderService.this.mWeakRequestsSet.remove(request);
                    WeatherProviderService.this.mHandler.obtainMessage(3, request).sendToTarget();
                }
            }
        }

        @Override // cyanogenmod.weatherservice.IWeatherProviderService
        public void cancelRequest(int requestId) {
            synchronized (WeatherProviderService.this.mWeakRequestsSet) {
                Iterator i$ = WeatherProviderService.this.mWeakRequestsSet.iterator();
                while (true) {
                    if (!i$.hasNext()) {
                        break;
                    }
                    ServiceRequest request = (ServiceRequest) i$.next();
                    if (request.getRequestInfo().hashCode() == requestId) {
                        WeatherProviderService.this.mWeakRequestsSet.remove(request);
                        request.cancel();
                        WeatherProviderService.this.mHandler.obtainMessage(3, request).sendToTarget();
                        break;
                    }
                }
            }
        }
    };

    protected abstract void onRequestCancelled(ServiceRequest serviceRequest);

    protected abstract void onRequestSubmitted(ServiceRequest serviceRequest);

    @Override // android.app.Service, android.content.ContextWrapper
    protected final void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        this.mHandler = new ServiceHandler(base.getMainLooper());
    }

    @Override // android.app.Service
    public final IBinder onBind(Intent intent) {
        return this.mBinder;
    }

    /* loaded from: classes19.dex */
    private class ServiceHandler extends Handler {
        public static final int MSG_CANCEL_REQUEST = 3;
        public static final int MSG_ON_NEW_REQUEST = 2;
        public static final int MSG_SET_CLIENT = 1;

        public ServiceHandler(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    WeatherProviderService.this.mClient = (IWeatherProviderServiceClient) msg.obj;
                    if (WeatherProviderService.this.mClient != null) {
                        WeatherProviderService.this.onConnected();
                        return;
                    } else {
                        WeatherProviderService.this.onDisconnected();
                        return;
                    }
                case 2:
                    RequestInfo info = (RequestInfo) msg.obj;
                    if (info != null) {
                        ServiceRequest request = new ServiceRequest(info, WeatherProviderService.this.mClient);
                        synchronized (WeatherProviderService.this.mWeakRequestsSet) {
                            WeatherProviderService.this.mWeakRequestsSet.add(request);
                        }
                        WeatherProviderService.this.onRequestSubmitted(request);
                        return;
                    }
                    return;
                case 3:
                    WeatherProviderService.this.onRequestCancelled((ServiceRequest) msg.obj);
                    return;
                default:
                    return;
            }
        }
    }

    protected void onConnected() {
    }

    protected void onDisconnected() {
    }
}
