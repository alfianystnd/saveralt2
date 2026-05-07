package cyanogenmod.themes;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import cyanogenmod.themes.IThemeChangeListener;
import cyanogenmod.themes.IThemeProcessingListener;

/* loaded from: classes19.dex */
public interface IThemeService extends IInterface {
    void applyDefaultTheme() throws RemoteException;

    int getLastThemeChangeRequestType() throws RemoteException;

    long getLastThemeChangeTime() throws RemoteException;

    int getProgress() throws RemoteException;

    boolean isThemeApplying() throws RemoteException;

    boolean isThemeBeingProcessed(String str) throws RemoteException;

    boolean processThemeResources(String str) throws RemoteException;

    void rebuildResourceCache() throws RemoteException;

    void registerThemeProcessingListener(IThemeProcessingListener iThemeProcessingListener) throws RemoteException;

    void removeUpdates(IThemeChangeListener iThemeChangeListener) throws RemoteException;

    void requestThemeChange(ThemeChangeRequest themeChangeRequest, boolean z) throws RemoteException;

    void requestThemeChangeUpdates(IThemeChangeListener iThemeChangeListener) throws RemoteException;

    void unregisterThemeProcessingListener(IThemeProcessingListener iThemeProcessingListener) throws RemoteException;

    /* loaded from: classes19.dex */
    public static abstract class Stub extends Binder implements IThemeService {
        private static final String DESCRIPTOR = "cyanogenmod.themes.IThemeService";
        static final int TRANSACTION_applyDefaultTheme = 4;
        static final int TRANSACTION_getLastThemeChangeRequestType = 13;
        static final int TRANSACTION_getLastThemeChangeTime = 12;
        static final int TRANSACTION_getProgress = 6;
        static final int TRANSACTION_isThemeApplying = 5;
        static final int TRANSACTION_isThemeBeingProcessed = 8;
        static final int TRANSACTION_processThemeResources = 7;
        static final int TRANSACTION_rebuildResourceCache = 11;
        static final int TRANSACTION_registerThemeProcessingListener = 9;
        static final int TRANSACTION_removeUpdates = 2;
        static final int TRANSACTION_requestThemeChange = 3;
        static final int TRANSACTION_requestThemeChangeUpdates_0 = 1;
        static final int TRANSACTION_unregisterThemeProcessingListener = 10;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IThemeService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IThemeService)) {
                return (IThemeService) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            ThemeChangeRequest themeChangeRequest;
            switch (i) {
                case 1:
                    parcel.enforceInterface(DESCRIPTOR);
                    requestThemeChangeUpdates(IThemeChangeListener.Stub.asInterface(parcel.readStrongBinder()));
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    removeUpdates(IThemeChangeListener.Stub.asInterface(parcel.readStrongBinder()));
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        themeChangeRequest = ThemeChangeRequest.CREATOR.createFromParcel(parcel);
                    } else {
                        themeChangeRequest = null;
                    }
                    requestThemeChange(themeChangeRequest, parcel.readInt() != 0);
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    applyDefaultTheme();
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean isThemeApplying = isThemeApplying();
                    parcel2.writeNoException();
                    parcel2.writeInt(isThemeApplying ? 1 : 0);
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    int progress = getProgress();
                    parcel2.writeNoException();
                    parcel2.writeInt(progress);
                    return true;
                case 7:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean processThemeResources = processThemeResources(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(processThemeResources ? 1 : 0);
                    return true;
                case 8:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean isThemeBeingProcessed = isThemeBeingProcessed(parcel.readString());
                    parcel2.writeNoException();
                    parcel2.writeInt(isThemeBeingProcessed ? 1 : 0);
                    return true;
                case 9:
                    parcel.enforceInterface(DESCRIPTOR);
                    registerThemeProcessingListener(IThemeProcessingListener.Stub.asInterface(parcel.readStrongBinder()));
                    return true;
                case 10:
                    parcel.enforceInterface(DESCRIPTOR);
                    unregisterThemeProcessingListener(IThemeProcessingListener.Stub.asInterface(parcel.readStrongBinder()));
                    return true;
                case 11:
                    parcel.enforceInterface(DESCRIPTOR);
                    rebuildResourceCache();
                    return true;
                case 12:
                    parcel.enforceInterface(DESCRIPTOR);
                    long lastThemeChangeTime = getLastThemeChangeTime();
                    parcel2.writeNoException();
                    parcel2.writeLong(lastThemeChangeTime);
                    return true;
                case 13:
                    parcel.enforceInterface(DESCRIPTOR);
                    int lastThemeChangeRequestType = getLastThemeChangeRequestType();
                    parcel2.writeNoException();
                    parcel2.writeInt(lastThemeChangeRequestType);
                    return true;
                case 1598968902:
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        /* loaded from: classes19.dex */
        private static class Proxy implements IThemeService {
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

            @Override // cyanogenmod.themes.IThemeService
            public void requestThemeChangeUpdates(IThemeChangeListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeStrongBinder(listener != null ? listener.asBinder() : null);
                    this.mRemote.transact(1, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.themes.IThemeService
            public void removeUpdates(IThemeChangeListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeStrongBinder(listener != null ? listener.asBinder() : null);
                    this.mRemote.transact(2, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.themes.IThemeService
            public void requestThemeChange(ThemeChangeRequest request, boolean removePerAppThemes) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (request != null) {
                        _data.writeInt(1);
                        request.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    _data.writeInt(removePerAppThemes ? 1 : 0);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.themes.IThemeService
            public void applyDefaultTheme() throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(4, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.themes.IThemeService
            public boolean isThemeApplying() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.themes.IThemeService
            public int getProgress() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.themes.IThemeService
            public boolean processThemeResources(String themePkgName) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(themePkgName);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.themes.IThemeService
            public boolean isThemeBeingProcessed(String themePkgName) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeString(themePkgName);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.themes.IThemeService
            public void registerThemeProcessingListener(IThemeProcessingListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeStrongBinder(listener != null ? listener.asBinder() : null);
                    this.mRemote.transact(9, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.themes.IThemeService
            public void unregisterThemeProcessingListener(IThemeProcessingListener listener) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeStrongBinder(listener != null ? listener.asBinder() : null);
                    this.mRemote.transact(10, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.themes.IThemeService
            public void rebuildResourceCache() throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(11, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.themes.IThemeService
            public long getLastThemeChangeTime() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(12, _data, _reply, 0);
                    _reply.readException();
                    long _result = _reply.readLong();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.themes.IThemeService
            public int getLastThemeChangeRequestType() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(13, _data, _reply, 0);
                    _reply.readException();
                    int _result = _reply.readInt();
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
