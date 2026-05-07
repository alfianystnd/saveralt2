package lineageos.weather;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes8.dex */
public interface IWeatherServiceProviderChangeListener extends IInterface {
    public static final String DESCRIPTOR = "lineageos.weather.IWeatherServiceProviderChangeListener";

    void onWeatherServiceProviderChanged(String str) throws RemoteException;

    /* loaded from: classes8.dex */
    public static class Default implements IWeatherServiceProviderChangeListener {
        @Override // lineageos.weather.IWeatherServiceProviderChangeListener
        public void onWeatherServiceProviderChanged(String providerLabel) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    /* loaded from: classes8.dex */
    public static abstract class Stub extends Binder implements IWeatherServiceProviderChangeListener {
        static final int TRANSACTION_onWeatherServiceProviderChanged = 1;

        public Stub() {
            attachInterface(this, IWeatherServiceProviderChangeListener.DESCRIPTOR);
        }

        public static IWeatherServiceProviderChangeListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IWeatherServiceProviderChangeListener.DESCRIPTOR);
            if (iin != null && (iin instanceof IWeatherServiceProviderChangeListener)) {
                return (IWeatherServiceProviderChangeListener) iin;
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
                data.enforceInterface(IWeatherServiceProviderChangeListener.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IWeatherServiceProviderChangeListener.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            String _arg0 = data.readString();
                            onWeatherServiceProviderChanged(_arg0);
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        /* loaded from: classes8.dex */
        private static class Proxy implements IWeatherServiceProviderChangeListener {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IWeatherServiceProviderChangeListener.DESCRIPTOR;
            }

            @Override // lineageos.weather.IWeatherServiceProviderChangeListener
            public void onWeatherServiceProviderChanged(String providerLabel) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IWeatherServiceProviderChangeListener.DESCRIPTOR);
                    _data.writeString(providerLabel);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
