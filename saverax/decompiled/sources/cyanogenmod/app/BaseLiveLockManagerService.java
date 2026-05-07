package cyanogenmod.app;

import android.app.AppGlobals;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.UserHandle;
import android.util.Log;
import cyanogenmod.app.ILiveLockScreenManagerProvider;
import cyanogenmod.platform.Manifest;
import org.apache.commons.lang3.StringUtils;

/* loaded from: classes19.dex */
public abstract class BaseLiveLockManagerService extends Service implements ILiveLockScreenManagerProvider {
    private static final String TAG = BaseLiveLockManagerService.class.getSimpleName();
    private final RemoteCallbackList<ILiveLockScreenChangeListener> mChangeListeners = new RemoteCallbackList<>();
    private final IBinder mService = new ILiveLockScreenManagerProvider.Stub() { // from class: cyanogenmod.app.BaseLiveLockManagerService.1
        @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
        public void enqueueLiveLockScreen(String pkg, int id2, LiveLockScreenInfo llsInfo, int[] idReceived, int userId) throws RemoteException {
            BaseLiveLockManagerService.this.enforceAccessPermission();
            BaseLiveLockManagerService.this.enforceSamePackageOrSystem(pkg, llsInfo);
            BaseLiveLockManagerService.this.enqueueLiveLockScreen(pkg, id2, llsInfo, idReceived, userId);
        }

        @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
        public void cancelLiveLockScreen(String pkg, int id2, int userId) throws RemoteException {
            BaseLiveLockManagerService.this.enforceAccessPermission();
            BaseLiveLockManagerService.this.cancelLiveLockScreen(pkg, id2, userId);
        }

        @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
        public LiveLockScreenInfo getCurrentLiveLockScreen() throws RemoteException {
            BaseLiveLockManagerService.this.enforceAccessPermission();
            return BaseLiveLockManagerService.this.getCurrentLiveLockScreen();
        }

        @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
        public void updateDefaultLiveLockScreen(LiveLockScreenInfo llsInfo) throws RemoteException {
            BaseLiveLockManagerService.this.enforcePrivateAccessPermission();
            BaseLiveLockManagerService.this.updateDefaultLiveLockScreen(llsInfo);
        }

        @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
        public boolean getLiveLockScreenEnabled() throws RemoteException {
            BaseLiveLockManagerService.this.enforceAccessPermission();
            return BaseLiveLockManagerService.this.getLiveLockScreenEnabled();
        }

        @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
        public boolean registerChangeListener(ILiveLockScreenChangeListener listener) throws RemoteException {
            BaseLiveLockManagerService.this.enforcePrivateAccessPermission();
            return BaseLiveLockManagerService.this.registerChangeListener(listener);
        }

        @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
        public boolean unregisterChangeListener(ILiveLockScreenChangeListener listener) throws RemoteException {
            BaseLiveLockManagerService.this.enforcePrivateAccessPermission();
            return BaseLiveLockManagerService.this.unregisterChangeListener(listener);
        }
    };

    @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
    public abstract void cancelLiveLockScreen(String str, int i, int i2) throws RemoteException;

    @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
    public abstract void enqueueLiveLockScreen(String str, int i, LiveLockScreenInfo liveLockScreenInfo, int[] iArr, int i2) throws RemoteException;

    @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
    public abstract LiveLockScreenInfo getCurrentLiveLockScreen() throws RemoteException;

    @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
    public abstract void updateDefaultLiveLockScreen(LiveLockScreenInfo liveLockScreenInfo) throws RemoteException;

    @Override // android.app.Service
    public final IBinder onBind(Intent intent) {
        return this.mService;
    }

    @Override // android.os.IInterface
    public final IBinder asBinder() {
        return this.mService;
    }

    @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
    public boolean getLiveLockScreenEnabled() throws RemoteException {
        return false;
    }

    @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
    public final boolean registerChangeListener(ILiveLockScreenChangeListener listener) throws RemoteException {
        return this.mChangeListeners.register(listener);
    }

    @Override // cyanogenmod.app.ILiveLockScreenManagerProvider
    public final boolean unregisterChangeListener(ILiveLockScreenChangeListener listener) throws RemoteException {
        return this.mChangeListeners.unregister(listener);
    }

    protected final void notifyChangeListeners(LiveLockScreenInfo llsInfo) {
        int N = this.mChangeListeners.beginBroadcast();
        for (int i = 0; i < N; i++) {
            ILiveLockScreenChangeListener listener = this.mChangeListeners.getBroadcastItem(i);
            try {
                listener.onLiveLockScreenChanged(llsInfo);
            } catch (RemoteException e) {
                Log.w(TAG, "Unable to notifiy change listener", e);
            }
        }
        this.mChangeListeners.finishBroadcast();
    }

    private final boolean hasPrivatePermissions() {
        return checkCallingPermission(Manifest.permission.LIVE_LOCK_SCREEN_MANAGER_ACCESS_PRIVATE) == 0;
    }

    protected final void enforceAccessPermission() {
        if (hasPrivatePermissions()) {
            return;
        }
        enforceCallingPermission(Manifest.permission.LIVE_LOCK_SCREEN_MANAGER_ACCESS, null);
    }

    protected final void enforcePrivateAccessPermission() {
        enforceCallingPermission(Manifest.permission.LIVE_LOCK_SCREEN_MANAGER_ACCESS_PRIVATE, null);
    }

    protected final void enforceSamePackageOrSystem(String pkg, LiveLockScreenInfo llsInfo) {
        if (hasPrivatePermissions()) {
            return;
        }
        if (llsInfo.component != null && !llsInfo.component.getPackageName().equals(pkg)) {
            throw new SecurityException("Modifying Live lock screen from different packages not allowed.  Calling package: " + pkg + " LLS package: " + llsInfo.component.getPackageName());
        }
        int uid = Binder.getCallingUid();
        try {
            ApplicationInfo ai = AppGlobals.getPackageManager().getApplicationInfo(pkg, 0, UserHandle.getCallingUserId());
            if (ai == null) {
                throw new SecurityException("Unknown package " + pkg);
            }
            if (!UserHandle.isSameApp(ai.uid, uid)) {
                throw new SecurityException("Calling uid " + uid + " gave package" + pkg + " which is owned by uid " + ai.uid);
            }
        } catch (RemoteException re) {
            throw new SecurityException("Unknown package " + pkg + StringUtils.f882LF + re);
        }
    }
}
