package cyanogenmod.weather;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes19.dex */
public interface IWeatherServiceProviderChangeListener extends IInterface {
    void onWeatherServiceProviderChanged(String str) throws RemoteException;

    /* loaded from: classes19.dex */
    public static abstract class Stub extends Binder implements IWeatherServiceProviderChangeListener {
        private static final String DESCRIPTOR = "cyanogenmod.weather.IWeatherServiceProviderChangeListener";
        static final int TRANSACTION_onWeatherServiceProviderChanged_0 = 1;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IWeatherServiceProviderChangeListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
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
            switch (code) {
                case 1:
                    data.enforceInterface(DESCRIPTOR);
                    String _arg0 = data.readString();
                    onWeatherServiceProviderChanged(_arg0);
                    return true;
                case 1598968902:
                    reply.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        /* loaded from: classes19.dex */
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
                return Stub.DESCRIPTOR;
            }

            @Override // cyanogenmod.weather.IWeatherServiceProviderChangeListener
            public void onWeatherServiceProviderChanged(String providerLabel) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(providerLabel);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
