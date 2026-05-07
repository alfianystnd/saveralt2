package cyanogenmod.weather;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import java.util.List;

/* loaded from: classes19.dex */
public interface IRequestInfoListener extends IInterface {
    void onLookupCityRequestCompleted(RequestInfo requestInfo, int i, List<WeatherLocation> list) throws RemoteException;

    void onWeatherRequestCompleted(RequestInfo requestInfo, int i, WeatherInfo weatherInfo) throws RemoteException;

    /* loaded from: classes19.dex */
    public static abstract class Stub extends Binder implements IRequestInfoListener {
        private static final String DESCRIPTOR = "cyanogenmod.weather.IRequestInfoListener";
        static final int TRANSACTION_onLookupCityRequestCompleted = 2;
        static final int TRANSACTION_onWeatherRequestCompleted = 1;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IRequestInfoListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IRequestInfoListener)) {
                return (IRequestInfoListener) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            RequestInfo _arg0;
            WeatherInfo _arg2;
            RequestInfo _arg02;
            switch (code) {
                case 1:
                    data.enforceInterface(DESCRIPTOR);
                    if (data.readInt() != 0) {
                        _arg0 = RequestInfo.CREATOR.createFromParcel(data);
                    } else {
                        _arg0 = null;
                    }
                    int _arg1 = data.readInt();
                    if (data.readInt() != 0) {
                        _arg2 = WeatherInfo.CREATOR.createFromParcel(data);
                    } else {
                        _arg2 = null;
                    }
                    onWeatherRequestCompleted(_arg0, _arg1, _arg2);
                    return true;
                case 2:
                    data.enforceInterface(DESCRIPTOR);
                    if (data.readInt() != 0) {
                        _arg02 = RequestInfo.CREATOR.createFromParcel(data);
                    } else {
                        _arg02 = null;
                    }
                    int _arg12 = data.readInt();
                    List<WeatherLocation> _arg22 = data.createTypedArrayList(WeatherLocation.CREATOR);
                    onLookupCityRequestCompleted(_arg02, _arg12, _arg22);
                    return true;
                case 1598968902:
                    reply.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        /* loaded from: classes19.dex */
        private static class Proxy implements IRequestInfoListener {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return Stub.DESCRIPTOR;
            }

            @Override // cyanogenmod.weather.IRequestInfoListener
            public void onWeatherRequestCompleted(RequestInfo requestInfo, int status, WeatherInfo weatherInfo) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (requestInfo != null) {
                        _data.writeInt(1);
                        requestInfo.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    _data.writeInt(status);
                    if (weatherInfo != null) {
                        _data.writeInt(1);
                        weatherInfo.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.weather.IRequestInfoListener
            public void onLookupCityRequestCompleted(RequestInfo requestInfo, int status, List<WeatherLocation> weatherLocation) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (requestInfo != null) {
                        _data.writeInt(1);
                        requestInfo.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    _data.writeInt(status);
                    _data.writeTypedList(weatherLocation);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
