package cyanogenmod.app;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.UserHandle;
import android.util.Log;
import android.util.Slog;
import cyanogenmod.app.CMContextConstants;
import cyanogenmod.app.ICMStatusBarManager;

/* loaded from: classes19.dex */
public class CMStatusBarManager {
    private static final String TAG = "CMStatusBarManager";
    private static boolean localLOGV = false;
    private static CMStatusBarManager sCMStatusBarManagerInstance;
    private static ICMStatusBarManager sService;
    private Context mContext;

    private CMStatusBarManager(Context context) {
        Context appContext = context.getApplicationContext();
        if (appContext != null) {
            this.mContext = appContext;
        } else {
            this.mContext = context;
        }
        sService = getService();
        if (context.getPackageManager().hasSystemFeature(CMContextConstants.Features.STATUSBAR) && sService == null) {
            Log.wtf(TAG, "Unable to get CMStatusBarService. The service either crashed, was not started, or the interface has been called to early in SystemServer init");
        }
    }

    public static CMStatusBarManager getInstance(Context context) {
        if (sCMStatusBarManagerInstance == null) {
            sCMStatusBarManagerInstance = new CMStatusBarManager(context);
        }
        return sCMStatusBarManagerInstance;
    }

    public void publishTile(int id2, CustomTile customTile) {
        publishTile(null, id2, customTile);
    }

    public void publishTile(String tag, int id2, CustomTile customTile) {
        if (sService == null) {
            Log.w(TAG, "not connected to CMStatusBarManagerService");
            return;
        }
        int[] idOut = new int[1];
        String pkg = this.mContext.getPackageName();
        if (localLOGV) {
            Log.v(TAG, pkg + ": create(" + id2 + ", " + customTile + ")");
        }
        try {
            sService.createCustomTileWithTag(pkg, this.mContext.getOpPackageName(), tag, id2, customTile, idOut, UserHandle.myUserId());
            if (id2 != idOut[0]) {
                Log.w(TAG, "notify: id corrupted: sent " + id2 + ", got back " + idOut[0]);
            }
        } catch (RemoteException e) {
            Slog.w(TAG, "warning: no cm status bar service");
        }
    }

    public void publishTileAsUser(String tag, int id2, CustomTile customTile, UserHandle user) {
        if (sService == null) {
            Log.w(TAG, "not connected to CMStatusBarManagerService");
            return;
        }
        int[] idOut = new int[1];
        String pkg = this.mContext.getPackageName();
        if (localLOGV) {
            Log.v(TAG, pkg + ": create(" + id2 + ", " + customTile + ")");
        }
        try {
            sService.createCustomTileWithTag(pkg, this.mContext.getOpPackageName(), tag, id2, customTile, idOut, user.getIdentifier());
            if (id2 != idOut[0]) {
                Log.w(TAG, "notify: id corrupted: sent " + id2 + ", got back " + idOut[0]);
            }
        } catch (RemoteException e) {
            Slog.w(TAG, "warning: no cm status bar service");
        }
    }

    public void removeTile(int id2) {
        removeTile(null, id2);
    }

    public void removeTile(String tag, int id2) {
        if (sService == null) {
            Log.w(TAG, "not connected to CMStatusBarManagerService");
            return;
        }
        String pkg = this.mContext.getPackageName();
        if (localLOGV) {
            Log.v(TAG, pkg + ": remove(" + id2 + ")");
        }
        try {
            sService.removeCustomTileWithTag(pkg, tag, id2, UserHandle.myUserId());
        } catch (RemoteException e) {
            Slog.w(TAG, "warning: no cm status bar service");
        }
    }

    public void removeTileAsUser(String tag, int id2, UserHandle user) {
        if (sService == null) {
            Log.w(TAG, "not connected to CMStatusBarManagerService");
            return;
        }
        String pkg = this.mContext.getPackageName();
        if (localLOGV) {
            Log.v(TAG, pkg + ": remove(" + id2 + ")");
        }
        try {
            sService.removeCustomTileWithTag(pkg, tag, id2, user.getIdentifier());
        } catch (RemoteException e) {
        }
    }

    public ICMStatusBarManager getService() {
        if (sService != null) {
            return sService;
        }
        IBinder b = ServiceManager.getService(CMContextConstants.CM_STATUS_BAR_SERVICE);
        if (b != null) {
            sService = ICMStatusBarManager.Stub.asInterface(b);
            return sService;
        }
        return null;
    }
}
