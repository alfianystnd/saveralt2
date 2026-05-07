package cyanogenmod.media;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;
import java.util.List;

/* loaded from: classes19.dex */
public interface ICMAudioService extends IInterface {
    List<AudioSessionInfo> listAudioSessions(int i) throws RemoteException;

    /* loaded from: classes19.dex */
    public static abstract class Stub extends Binder implements ICMAudioService {
        private static final String DESCRIPTOR = "cyanogenmod.media.ICMAudioService";
        static final int TRANSACTION_listAudioSessions_0 = 1;

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static ICMAudioService asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin != null && (iin instanceof ICMAudioService)) {
                return (ICMAudioService) iin;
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
                    int _arg0 = data.readInt();
                    List<AudioSessionInfo> _result = listAudioSessions(_arg0);
                    reply.writeNoException();
                    reply.writeTypedList(_result);
                    return true;
                case 1598968902:
                    reply.writeString(DESCRIPTOR);
                    return true;
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }

        /* loaded from: classes19.dex */
        private static class Proxy implements ICMAudioService {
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

            @Override // cyanogenmod.media.ICMAudioService
            public List<AudioSessionInfo> listAudioSessions(int streamType) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(Stub.DESCRIPTOR);
                    _data.writeInt(streamType);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                    List<AudioSessionInfo> _result = _reply.createTypedArrayList(AudioSessionInfo.CREATOR);
                    return _result;
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }
}
