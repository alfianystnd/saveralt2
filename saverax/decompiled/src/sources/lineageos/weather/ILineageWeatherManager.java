package lineageos.weather;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import lineageos.weather.IWeatherServiceProviderChangeListener;

/* loaded from: classes8.dex */
public interface ILineageWeatherManager extends IInterface {
    public static final String DESCRIPTOR = "lineageos.weather.ILineageWeatherManager";

    void cancelRequest(int i) throws RemoteException;

    String getActiveWeatherServiceProviderLabel() throws RemoteException;

    void lookupCity(RequestInfo requestInfo) throws RemoteException;

    void registerWeatherServiceProviderChangeListener(IWeatherServiceProviderChangeListener iWeatherServiceProviderChangeListener) throws RemoteException;

    void unregisterWeatherServiceProviderChangeListener(IWeatherServiceProviderChangeListener iWeatherServiceProviderChangeListener) throws RemoteException;

    void updateWeather(RequestInfo requestInfo) throws RemoteException;

    /* loaded from: classes8.dex */
    public static class Default implements ILineageWeatherManager {
        @Override // lineageos.weather.ILineageWeatherManager
        public void updateWeather(RequestInfo info) throws RemoteException {
        }

        @Override // lineageos.weather.ILineageWeatherManager
        public void lookupCity(RequestInfo info) throws RemoteException {
        }

        @Override // lineageos.weather.ILineageWeatherManager
        public void registerWeatherServiceProviderChangeListener(IWeatherServiceProviderChangeListener listener) throws RemoteException {
        }

        @Override // lineageos.weather.ILineageWeatherManager
        public void unregisterWeatherServiceProviderChangeListener(IWeatherServiceProviderChangeListener listener) throws RemoteException {
        }

        @Override // lineageos.weather.ILineageWeatherManager
        public String getActiveWeatherServiceProviderLabel() throws RemoteException {
            return null;
        }

        @Override // lineageos.weather.ILineageWeatherManager
        public void cancelRequest(int requestId) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    /* loaded from: classes8.dex */
    public static abstract class Stub extends Binder implements ILineageWeatherManager {
        static final int TRANSACTION_cancelRequest = 6;
        static final int TRANSACTION_getActiveWeatherServiceProviderLabel = 5;
        static final int TRANSACTION_lookupCity = 2;
        static final int TRANSACTION_registerWeatherServiceProviderChangeListener = 3;
        static final int TRANSACTION_unregisterWeatherServiceProviderChangeListener = 4;
        static final int TRANSACTION_updateWeather = 1;

        public Stub() {
            attachInterface(this, ILineageWeatherManager.DESCRIPTOR);
        }

        public static ILineageWeatherManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(ILineageWeatherManager.DESCRIPTOR);
            if (iin != null && (iin instanceof ILineageWeatherManager)) {
                return (ILineageWeatherManager) iin;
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
                data.enforceInterface(ILineageWeatherManager.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(ILineageWeatherManager.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            RequestInfo _arg0 = (RequestInfo) _Parcel.readTypedObject(data, RequestInfo.CREATOR);
                            updateWeather(_arg0);
                            return true;
                        case 2:
                            RequestInfo _arg02 = (RequestInfo) _Parcel.readTypedObject(data, RequestInfo.CREATOR);
                            lookupCity(_arg02);
                            return true;
                        case 3:
                            IWeatherServiceProviderChangeListener _arg03 = IWeatherServiceProviderChangeListener.Stub.asInterface(data.readStrongBinder());
                            registerWeatherServiceProviderChangeListener(_arg03);
                            return true;
                        case 4:
                            IWeatherServiceProviderChangeListener _arg04 = IWeatherServiceProviderChangeListener.Stub.asInterface(data.readStrongBinder());
                            unregisterWeatherServiceProviderChangeListener(_arg04);
                            return true;
                        case 5:
                            String _result = getActiveWeatherServiceProviderLabel();
                            reply.writeNoException();
                            reply.writeString(_result);
                            return true;
                        case 6:
                            int _arg05 = data.readInt();
                            cancelRequest(_arg05);
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        /* loaded from: classes8.dex */
        private static class Proxy implements ILineageWeatherManager {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return ILineageWeatherManager.DESCRIPTOR;
            }

            @Override // lineageos.weather.ILineageWeatherManager
            public void updateWeather(RequestInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(ILineageWeatherManager.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, info, 0);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // lineageos.weather.ILineageWeatherManager
            public void lookupCity(RequestInfo info) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(ILineageWeatherManager.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, info, 0);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // lineageos.weather.ILineageWeatherManager
            public void registerWeatherServiceProviderChangeListener(IWeatherServiceProviderChangeListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(ILineageWeatherManager.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // lineageos.weather.ILineageWeatherManager
            public void unregisterWeatherServiceProviderChangeListener(IWeatherServiceProviderChangeListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(ILineageWeatherManager.DESCRIPTOR);
                    _data.writeStrongInterface(listener);
                    this.mRemote.transact(4, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // lineageos.weather.ILineageWeatherManager
            public String getActiveWeatherServiceProviderLabel() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(ILineageWeatherManager.DESCRIPTOR);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    String _result = _reply.readString();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // lineageos.weather.ILineageWeatherManager
            public void cancelRequest(int requestId) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(ILineageWeatherManager.DESCRIPTOR);
                    _data.writeInt(requestId);
                    this.mRemote.transact(6, _data, null, 1);
                } finally {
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
    }
}
