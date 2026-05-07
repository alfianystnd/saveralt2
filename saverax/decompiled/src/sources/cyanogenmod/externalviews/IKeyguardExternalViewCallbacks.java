package cyanogenmod.externalviews;

import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes19.dex */
public interface IKeyguardExternalViewCallbacks extends IInterface {
    void collapseNotificationPanel() throws RemoteException;

    void onAttachedToWindow() throws RemoteException;

    void onDetachedFromWindow() throws RemoteException;

    boolean requestDismiss() throws RemoteException;

    boolean requestDismissAndStartActivity(Intent intent) throws RemoteException;

    void setInteractivity(boolean z) throws RemoteException;

    void slideLockscreenIn() throws RemoteException;

    /* loaded from: classes19.dex */
    public static abstract class Stub extends Binder implements IKeyguardExternalViewCallbacks {
        private static final String DESCRIPTOR = "cyanogenmod.externalviews.IKeyguardExternalViewCallbacks";
        static final int TRANSACTION_collapseNotificationPanel_2 = 3;
        static final int TRANSACTION_onAttachedToWindow = 5;
        static final int TRANSACTION_onDetachedFromWindow = 6;
        static final int TRANSACTION_requestDismissAndStartActivity_1 = 2;
        static final int TRANSACTION_requestDismiss_0 = 1;
        static final int TRANSACTION_setInteractivity = 4;
        static final int TRANSACTION_slideLockscreenIn = 7;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IKeyguardExternalViewCallbacks asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof IKeyguardExternalViewCallbacks)) {
                return (IKeyguardExternalViewCallbacks) iin;
            }
            return new Proxy(obj);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            Intent intent;
            switch (i) {
                case 1:
                    parcel.enforceInterface(DESCRIPTOR);
                    boolean requestDismiss = requestDismiss();
                    parcel2.writeNoException();
                    parcel2.writeInt(requestDismiss ? 1 : 0);
                    return true;
                case 2:
                    parcel.enforceInterface(DESCRIPTOR);
                    if (parcel.readInt() != 0) {
                        intent = (Intent) Intent.CREATOR.createFromParcel(parcel);
                    } else {
                        intent = null;
                    }
                    boolean requestDismissAndStartActivity = requestDismissAndStartActivity(intent);
                    parcel2.writeNoException();
                    parcel2.writeInt(requestDismissAndStartActivity ? 1 : 0);
                    return true;
                case 3:
                    parcel.enforceInterface(DESCRIPTOR);
                    collapseNotificationPanel();
                    return true;
                case 4:
                    parcel.enforceInterface(DESCRIPTOR);
                    setInteractivity(parcel.readInt() != 0);
                    return true;
                case 5:
                    parcel.enforceInterface(DESCRIPTOR);
                    onAttachedToWindow();
                    return true;
                case 6:
                    parcel.enforceInterface(DESCRIPTOR);
                    onDetachedFromWindow();
                    return true;
                case 7:
                    parcel.enforceInterface(DESCRIPTOR);
                    slideLockscreenIn();
                    return true;
                case 1598968902:
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        /* loaded from: classes19.dex */
        private static class Proxy implements IKeyguardExternalViewCallbacks {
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

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public boolean requestDismiss() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public boolean requestDismissAndStartActivity(Intent intent) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (intent != null) {
                        _data.writeInt(1);
                        intent.writeToParcel(_data, 0);
                    } else {
                        _data.writeInt(0);
                    }
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                    boolean _result = _reply.readInt() != 0;
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public void collapseNotificationPanel() throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(3, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public void setInteractivity(boolean isInteractive) throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(isInteractive ? 1 : 0);
                    this.mRemote.transact(4, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public void onAttachedToWindow() throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(5, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public void onDetachedFromWindow() throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(6, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }

            @Override // cyanogenmod.externalviews.IKeyguardExternalViewCallbacks
            public void slideLockscreenIn() throws RemoteException {
                Parcel _data = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    this.mRemote.transact(7, _data, null, 1);
                } finally {
                    _data.recycle();
                }
            }
        }
    }
}
