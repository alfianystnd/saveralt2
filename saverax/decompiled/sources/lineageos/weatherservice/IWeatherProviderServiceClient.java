package lineageos.weatherservice;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import lineageos.weather.RequestInfo;

/* loaded from: classes11.dex */
public interface IWeatherProviderServiceClient extends IInterface {
    public static final String DESCRIPTOR = "lineageos.weatherservice.IWeatherProviderServiceClient";

    void setServiceRequestState(RequestInfo requestInfo, ServiceRequestResult serviceRequestResult, int i) throws RemoteException;

    /* loaded from: classes11.dex */
    public static class Default implements IWeatherProviderServiceClient {
        @Override // lineageos.weatherservice.IWeatherProviderServiceClient
        public void setServiceRequestState(RequestInfo requestInfo, ServiceRequestResult result, int state) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    /* loaded from: classes11.dex */
    public static abstract class Stub extends Binder implements IWeatherProviderServiceClient {
        static final int TRANSACTION_setServiceRequestState = 1;

        public Stub() {
            attachInterface(this, IWeatherProviderServiceClient.DESCRIPTOR);
        }

        public static IWeatherProviderServiceClient asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(IWeatherProviderServiceClient.DESCRIPTOR);
            if (iin != null && (iin instanceof IWeatherProviderServiceClient)) {
                return (IWeatherProviderServiceClient) iin;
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
                data.enforceInterface(IWeatherProviderServiceClient.DESCRIPTOR);
            }
            switch (code) {
                case 1598968902:
                    reply.writeString(IWeatherProviderServiceClient.DESCRIPTOR);
                    return true;
                default:
                    switch (code) {
                        case 1:
                            RequestInfo _arg0 = (RequestInfo) _Parcel.readTypedObject(data, RequestInfo.CREATOR);
                            ServiceRequestResult _arg1 = (ServiceRequestResult) _Parcel.readTypedObject(data, ServiceRequestResult.CREATOR);
                            int _arg2 = data.readInt();
                            setServiceRequestState(_arg0, _arg1, _arg2);
                            reply.writeNoException();
                            return true;
                        default:
                            return super.onTransact(code, data, reply, flags);
                    }
            }
        }

        /* loaded from: classes11.dex */
        private static class Proxy implements IWeatherProviderServiceClient {
            private IBinder mRemote;

            Proxy(IBinder remote) {
                this.mRemote = remote;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IWeatherProviderServiceClient.DESCRIPTOR;
            }

            @Override // lineageos.weatherservice.IWeatherProviderServiceClient
            public void setServiceRequestState(RequestInfo requestInfo, ServiceRequestResult result, int state) throws RemoteException {
                Parcel _data = Parcel.obtain();
                Parcel _reply = Parcel.obtain();
                try {
                    _data.writeInterfaceToken(IWeatherProviderServiceClient.DESCRIPTOR);
                    _Parcel.writeTypedObject(_data, requestInfo, 0);
                    _Parcel.writeTypedObject(_data, result, 0);
                    _data.writeInt(state);
                    this.mRemote.transact(1, _data, _reply, 0);
                    _reply.readException();
                } finally {
                    _reply.recycle();
                    _data.recycle();
                }
            }
        }
    }

    /* loaded from: classes11.dex */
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
