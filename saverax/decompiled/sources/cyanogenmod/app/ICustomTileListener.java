package cyanogenmod.app;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import org.cyanogenmod.internal.statusbar.IStatusBarCustomTileHolder;

/* loaded from: classes19.dex */
public interface ICustomTileListener extends IInterface {
    void onCustomTilePosted(IStatusBarCustomTileHolder iStatusBarCustomTileHolder) throws RemoteException;

    void onCustomTileRemoved(IStatusBarCustomTileHolder iStatusBarCustomTileHolder) throws RemoteException;

    void onListenerConnected() throws RemoteException;

    /* loaded from: classes19.dex */
    public static abstract class Stub extends Binder implements ICustomTileListener {
        private static final String DESCRIPTOR = "cyanogenmod.app.ICustomTileListener";
        static final int TRANSACTION_onCustomTilePosted = 2;
        static final int TRANSACTION_onCustomTileRemoved = 3;
        static final int TRANSACTION_onListenerConnected_0 = 1;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static ICustomTileListener asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof ICustomTileListener)) {
                return (ICustomTileListener) iin;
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
                    onListenerConnected();
                    return true;
                case 2:
                    data.enforceInterface(DESCRIPTOR);
                    IStatusBarCustomTileHolder _arg0 = IStatusBarCustomTileHolder.Stub.asInterface(data.readStrongBinder());
                    onCustomTilePosted(_arg0);
                    return true;
                case 3:
                    data.enforceInterface(DESCRIPTOR);
                    IStatusBarCustomTileHolder _arg02 = IStatusBarCustomTileHolder.Stub.asInterface(data.readStrongBinder());
                    onCustomTileRemoved(_arg02);
                    return true;
                case 1598968902:
                    reply.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        /* loaded from: classes19.dex */
        private static class Proxy implements ICustomTileListener {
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

            @Override // cyanogenmod.app.ICustomTileListener
            public void onListenerConnected() throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ICustomTileListener
            public void onCustomTilePosted(IStatusBarCustomTileHolder customTileHolder) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeStrongBinder(customTileHolder != null ? customTileHolder.asBinder() : null);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ICustomTileListener
            public void onCustomTileRemoved(IStatusBarCustomTileHolder customTileHolder) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeStrongBinder(customTileHolder != null ? customTileHolder.asBinder() : null);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
