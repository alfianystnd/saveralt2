package cyanogenmod.app;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import cyanogenmod.app.ILiveLockScreenChangeListener;

/* loaded from: classes19.dex */
public interface ILiveLockScreenManager extends IInterface {
    void cancelLiveLockScreen(String str, int i, int i2) throws RemoteException;

    void enqueueLiveLockScreen(String str, int i, LiveLockScreenInfo liveLockScreenInfo, int[] iArr, int i2) throws RemoteException;

    LiveLockScreenInfo getCurrentLiveLockScreen() throws RemoteException;

    LiveLockScreenInfo getDefaultLiveLockScreen() throws RemoteException;

    boolean getLiveLockScreenEnabled() throws RemoteException;

    boolean registerChangeListener(ILiveLockScreenChangeListener iLiveLockScreenChangeListener) throws RemoteException;

    void setDefaultLiveLockScreen(LiveLockScreenInfo liveLockScreenInfo) throws RemoteException;

    void setLiveLockScreenEnabled(boolean z) throws RemoteException;

    boolean unregisterChangeListener(ILiveLockScreenChangeListener iLiveLockScreenChangeListener) throws RemoteException;

    /* loaded from: classes19.dex */
    public static abstract class Stub extends Binder implements ILiveLockScreenManager {
        private static final String DESCRIPTOR = "cyanogenmod.app.ILiveLockScreenManager";
        static final int TRANSACTION_cancelLiveLockScreen = 2;
        static final int TRANSACTION_enqueueLiveLockScreen = 1;
        static final int TRANSACTION_getCurrentLiveLockScreen = 3;
        static final int TRANSACTION_getDefaultLiveLockScreen = 4;
        static final int TRANSACTION_getLiveLockScreenEnabled = 7;
        static final int TRANSACTION_registerChangeListener = 8;
        static final int TRANSACTION_setDefaultLiveLockScreen = 5;
        static final int TRANSACTION_setLiveLockScreenEnabled = 6;
        static final int TRANSACTION_unregisterChangeListener = 9;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static ILiveLockScreenManager asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof ILiveLockScreenManager)) {
                return (ILiveLockScreenManager) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            LiveLockScreenInfo liveLockScreenInfo;
            LiveLockScreenInfo liveLockScreenInfo2;
            switch (i) {
                case 1:
                    parcel.enforceInterface(DESCRIPTOR);
                    String readString = parcel.readString();
                    int readInt = parcel.readInt();
                    if (parcel.readInt() != 0) {
                        liveLockScreenInfo = LiveLockScreenInfo.CREATOR.createFromParcel(parcel);
                    } else {
                        liveLockScreenInfo = null;
                    }
                    int[] createIntArray = parcel.createIntArray();
                    enqueueLiveLockScreen(readString, readInt, liveLockScreenInfo, createIntArray, parcel.readInt());
                    parcel2.writeNoException();
                    parcel2.writeIntArray(createIntArray);
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    cancelLiveLockScreen(parcel.readString(), parcel.readInt(), parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    LiveLockScreenInfo currentLiveLockScreen = getCurrentLiveLockScreen();
                    parcel2.writeNoException();
                    if (currentLiveLockScreen != null) {
                        parcel2.writeInt(1);
                        currentLiveLockScreen.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    LiveLockScreenInfo defaultLiveLockScreen = getDefaultLiveLockScreen();
                    parcel2.writeNoException();
                    if (defaultLiveLockScreen != null) {
                        parcel2.writeInt(1);
                        defaultLiveLockScreen.writeToParcel(parcel2, 1);
                    } else {
                        parcel2.writeInt(0);
                    }
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        liveLockScreenInfo2 = LiveLockScreenInfo.CREATOR.createFromParcel(parcel);
                    } else {
                        liveLockScreenInfo2 = null;
                    }
                    setDefaultLiveLockScreen(liveLockScreenInfo2);
                    parcel2.writeNoException();
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    setLiveLockScreenEnabled(parcel.readInt() != 0);
                    return true;
                case 7:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean liveLockScreenEnabled = getLiveLockScreenEnabled();
                    parcel2.writeNoException();
                    parcel2.writeInt(liveLockScreenEnabled ? 1 : 0);
                    return true;
                case 8:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean registerChangeListener = registerChangeListener(ILiveLockScreenChangeListener.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    parcel2.writeInt(registerChangeListener ? 1 : 0);
                    return true;
                case 9:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean unregisterChangeListener = unregisterChangeListener(ILiveLockScreenChangeListener.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    parcel2.writeInt(unregisterChangeListener ? 1 : 0);
                    return true;
                case 1598968902:
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        /* loaded from: classes19.dex */
        private static class Proxy implements ILiveLockScreenManager {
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

            @Override // cyanogenmod.app.ILiveLockScreenManager
            public void enqueueLiveLockScreen(String pkg, int id2, LiveLockScreenInfo lls, int[] idReceived, int userId) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(pkg);
                    _data.writeInt(id2);
                    if (lls != null) {
                        _data.writeInt(1);
                        lls.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    _data.writeIntArray(idReceived);
                    _data.writeInt(userId);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    _reply.readIntArray(idReceived);
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ILiveLockScreenManager
            public void cancelLiveLockScreen(String pkg, int id2, int userId) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(pkg);
                    _data.writeInt(id2);
                    _data.writeInt(userId);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ILiveLockScreenManager
            public LiveLockScreenInfo getCurrentLiveLockScreen() throws RemoteException {
                LiveLockScreenInfo _result;
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                    if (_reply.readInt() != 0) {
                        _result = LiveLockScreenInfo.CREATOR.createFromParcel(_reply);
                    } else {
                        _result = null;
                    }
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ILiveLockScreenManager
            public LiveLockScreenInfo getDefaultLiveLockScreen() throws RemoteException {
                LiveLockScreenInfo _result;
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                    if (_reply.readInt() != 0) {
                        _result = LiveLockScreenInfo.CREATOR.createFromParcel(_reply);
                    } else {
                        _result = null;
                    }
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ILiveLockScreenManager
            public void setDefaultLiveLockScreen(LiveLockScreenInfo llsInfo) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (llsInfo != null) {
                        _data.writeInt(1);
                        llsInfo.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ILiveLockScreenManager
            public void setLiveLockScreenEnabled(boolean enabled) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(enabled ? 1 : 0);
                    this.mRemote.transact(6, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ILiveLockScreenManager
            public boolean getLiveLockScreenEnabled() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ILiveLockScreenManager
            public boolean registerChangeListener(ILiveLockScreenChangeListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeStrongBinder(listener != null ? listener.asBinder() : null);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.app.ILiveLockScreenManager
            public boolean unregisterChangeListener(ILiveLockScreenChangeListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeStrongBinder(listener != null ? listener.asBinder() : null);
                    this.mRemote.transact(9, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
