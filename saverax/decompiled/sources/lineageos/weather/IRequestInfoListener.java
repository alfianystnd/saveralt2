package lineageos.weather;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import java.util.List;

/* loaded from: classes8.dex */
public interface IRequestInfoListener extends IInterface {
    public static final String DESCRIPTOR = "lineageos.weather.IRequestInfoListener";

    void onLookupCityRequestCompleted(RequestInfo requestInfo, int i, List<WeatherLocation> list) throws RemoteException;

    void onWeatherRequestCompleted(RequestInfo requestInfo, int i, WeatherInfo weatherInfo) throws RemoteException;

    /* loaded from: classes8.dex */
    public static class Default implements IRequestInfoListener {
        @Override // lineageos.weather.IRequestInfoListener
        public void onWeatherRequestCompleted(RequestInfo requestInfo, int status, WeatherInfo weatherInfo) throws RemoteException {
        }

        @Override // lineageos.weather.IRequestInfoListener
        public void onLookupCityRequestCompleted(RequestInfo requestInfo, int status, List<WeatherLocation> weatherLocation) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    /* loaded from: classes8.dex */
    public static abstract class Stub extends Binder implements IRequestInfoListener {
        static final int TRANSACTION_onLookupCityRequestCompleted = 2;
        static final int TRANSACTION_onWeatherRequestCompleted = 1;

        public Stub() {
            attachInterface(this, IRequestInfoListener.DESCRIPTOR);
        }

        public static IRequestInfoListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IRequestInfoListener.DESCRIPTOR);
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
            if (code >= 1 && code <= 16777215) {
                data.enforceInterface(IRequestInfoListener.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IRequestInfoListener.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            RequestInfo _arg0 = (RequestInfo) _Parcel.readTypedObject(data, RequestInfo.CREATOR);
                            int _arg1 = data.readInt();
                            WeatherInfo _arg2 = (WeatherInfo) _Parcel.readTypedObject(data, WeatherInfo.CREATOR);
                            onWeatherRequestCompleted(_arg0, _arg1, _arg2);
                            reply.writeNoException();
                            return true;
                        case 2:
                            RequestInfo _arg02 = (RequestInfo) _Parcel.readTypedObject(data, RequestInfo.CREATOR);
                            int _arg12 = data.readInt();
                            List<WeatherLocation> _arg22 = data.createTypedArrayList(WeatherLocation.CREATOR);
                            onLookupCityRequestCompleted(_arg02, _arg12, _arg22);
                            reply.writeNoException();
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        /* loaded from: classes8.dex */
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
                return IRequestInfoListener.DESCRIPTOR;
            }

            @Override // lineageos.weather.IRequestInfoListener
            public void onWeatherRequestCompleted(RequestInfo requestInfo, int status, WeatherInfo weatherInfo) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRequestInfoListener.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, requestInfo, 0);
                    _data.writeInt(status);
                    _Parcel.writeTypedObject(_data, weatherInfo, 0);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // lineageos.weather.IRequestInfoListener
            public void onLookupCityRequestCompleted(RequestInfo requestInfo, int status, List<WeatherLocation> weatherLocation) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IRequestInfoListener.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, requestInfo, 0);
                    _data.writeInt(status);
                    _Parcel.writeTypedList(_data, weatherLocation, 0);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }

    /* loaded from: classes8.dex */
    public static class _Parcel {
        /* JADX INFO: Access modifiers changed from: private */
        public static <T> T readTypedObject(Parcel parcel, Parcelable.Creator<T> c) {
            if (parcel.readInt() != 0) {
                return c.createFromParcel(parcel);
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static <T extends Parcelable> void writeTypedObject(Parcel parcel, T value, int parcelableFlags) {
            if (value != null) {
                parcel.writeInt(1);
                value.writeToParcel(parcel, parcelableFlags);
            } else {
                parcel.writeInt(0);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static <T extends Parcelable> void writeTypedList(Parcel parcel, List<T> value, int parcelableFlags) {
            if (value == null) {
                parcel.writeInt(-1);
                return;
            }
            int N = value.size();
            parcel.writeInt(N);
            for (int i = 0; i < N; i++) {
                writeTypedObject(parcel, value.get(i), parcelableFlags);
            }
        }
    }
}
