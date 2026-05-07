package net.osmand.aidlapi;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import android.view.KeyEvent;
import java.util.List;
import net.osmand.aidlapi.gpx.AGpxBitmap;
import net.osmand.aidlapi.navigation.ADirectionInfo;
import net.osmand.aidlapi.navigation.OnVoiceNavigationParams;
import net.osmand.aidlapi.search.SearchResult;

/* loaded from: classes6.dex */
public interface IOsmAndAidlCallback extends IInterface {
    public static final String DESCRIPTOR = "net.osmand.aidlapi.IOsmAndAidlCallback";

    void onAppInitialized() throws RemoteException;

    void onContextMenuButtonClicked(int i, String str, String str2) throws RemoteException;

    void onGpxBitmapCreated(AGpxBitmap aGpxBitmap) throws RemoteException;

    void onKeyEvent(KeyEvent keyEvent) throws RemoteException;

    void onSearchComplete(List<SearchResult> list) throws RemoteException;

    void onUpdate() throws RemoteException;

    void onVoiceRouterNotify(OnVoiceNavigationParams onVoiceNavigationParams) throws RemoteException;

    void updateNavigationInfo(ADirectionInfo aDirectionInfo) throws RemoteException;

    /* loaded from: classes6.dex */
    public static class Default implements IOsmAndAidlCallback {
        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onSearchComplete(List<SearchResult> resultSet) throws RemoteException {
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onUpdate() throws RemoteException {
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onAppInitialized() throws RemoteException {
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onGpxBitmapCreated(AGpxBitmap bitmap) throws RemoteException {
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void updateNavigationInfo(ADirectionInfo directionInfo) throws RemoteException {
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onContextMenuButtonClicked(int buttonId, String pointId, String layerId) throws RemoteException {
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onVoiceRouterNotify(OnVoiceNavigationParams params) throws RemoteException {
        }

        @Override // net.osmand.aidlapi.IOsmAndAidlCallback
        public void onKeyEvent(KeyEvent params) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    /* loaded from: classes6.dex */
    public static abstract class Stub extends Binder implements IOsmAndAidlCallback {
        static final int TRANSACTION_onAppInitialized = 3;
        static final int TRANSACTION_onContextMenuButtonClicked = 6;
        static final int TRANSACTION_onGpxBitmapCreated = 4;
        static final int TRANSACTION_onKeyEvent = 8;
        static final int TRANSACTION_onSearchComplete = 1;
        static final int TRANSACTION_onUpdate = 2;
        static final int TRANSACTION_onVoiceRouterNotify = 7;
        static final int TRANSACTION_updateNavigationInfo = 5;

        public Stub() {
            attachInterface(this, IOsmAndAidlCallback.DESCRIPTOR);
        }

        public static IOsmAndAidlCallback asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IOsmAndAidlCallback.DESCRIPTOR);
            if (iin != null && (iin instanceof IOsmAndAidlCallback)) {
                return (IOsmAndAidlCallback) iin;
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
                data.enforceInterface(IOsmAndAidlCallback.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IOsmAndAidlCallback.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            List<SearchResult> _arg0 = data.createTypedArrayList(SearchResult.CREATOR);
                            onSearchComplete(_arg0);
                            reply.writeNoException();
                            return true;
                        case 2:
                            onUpdate();
                            reply.writeNoException();
                            return true;
                        case 3:
                            onAppInitialized();
                            reply.writeNoException();
                            return true;
                        case 4:
                            AGpxBitmap _arg02 = (AGpxBitmap) _Parcel.readTypedObject(data, AGpxBitmap.CREATOR);
                            onGpxBitmapCreated(_arg02);
                            reply.writeNoException();
                            return true;
                        case 5:
                            ADirectionInfo _arg03 = (ADirectionInfo) _Parcel.readTypedObject(data, ADirectionInfo.CREATOR);
                            updateNavigationInfo(_arg03);
                            reply.writeNoException();
                            return true;
                        case 6:
                            int _arg04 = data.readInt();
                            String _arg1 = data.readString();
                            String _arg2 = data.readString();
                            onContextMenuButtonClicked(_arg04, _arg1, _arg2);
                            reply.writeNoException();
                            return true;
                        case 7:
                            OnVoiceNavigationParams _arg05 = (OnVoiceNavigationParams) _Parcel.readTypedObject(data, OnVoiceNavigationParams.CREATOR);
                            onVoiceRouterNotify(_arg05);
                            reply.writeNoException();
                            return true;
                        case 8:
                            KeyEvent _arg06 = (KeyEvent) _Parcel.readTypedObject(data, KeyEvent.CREATOR);
                            onKeyEvent(_arg06);
                            reply.writeNoException();
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        /* loaded from: classes6.dex */
        private static class Proxy implements IOsmAndAidlCallback {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IOsmAndAidlCallback.DESCRIPTOR;
            }

            @Override // net.osmand.aidlapi.IOsmAndAidlCallback
            public void onSearchComplete(List<SearchResult> resultSet) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IOsmAndAidlCallback.DESCRIPTOR);
                    _Parcel.writeTypedList(_data, resultSet, 0);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // net.osmand.aidlapi.IOsmAndAidlCallback
            public void onUpdate() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IOsmAndAidlCallback.DESCRIPTOR);
                    this.mRemote.transact(2, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // net.osmand.aidlapi.IOsmAndAidlCallback
            public void onAppInitialized() throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IOsmAndAidlCallback.DESCRIPTOR);
                    this.mRemote.transact(3, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // net.osmand.aidlapi.IOsmAndAidlCallback
            public void onGpxBitmapCreated(AGpxBitmap bitmap) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IOsmAndAidlCallback.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, bitmap, 0);
                    this.mRemote.transact(4, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // net.osmand.aidlapi.IOsmAndAidlCallback
            public void updateNavigationInfo(ADirectionInfo directionInfo) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IOsmAndAidlCallback.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, directionInfo, 0);
                    this.mRemote.transact(5, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // net.osmand.aidlapi.IOsmAndAidlCallback
            public void onContextMenuButtonClicked(int buttonId, String pointId, String layerId) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IOsmAndAidlCallback.DESCRIPTOR);
                    _data.writeInt(buttonId);
                    _data.writeString(pointId);
                    _data.writeString(layerId);
                    this.mRemote.transact(6, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // net.osmand.aidlapi.IOsmAndAidlCallback
            public void onVoiceRouterNotify(OnVoiceNavigationParams params) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IOsmAndAidlCallback.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, params, 0);
                    this.mRemote.transact(7, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }

            @Override // net.osmand.aidlapi.IOsmAndAidlCallback
            public void onKeyEvent(KeyEvent params) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IOsmAndAidlCallback.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, params, 0);
                    this.mRemote.transact(8, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }

    /* loaded from: classes6.dex */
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
