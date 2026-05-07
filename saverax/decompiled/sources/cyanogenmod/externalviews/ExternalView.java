package cyanogenmod.externalviews;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewTreeObserver;
import cyanogenmod.externalviews.IExternalViewProvider;
import cyanogenmod.externalviews.IExternalViewProviderFactory;
import java.util.LinkedList;

/* loaded from: classes19.dex */
public class ExternalView extends View implements Application.ActivityLifecycleCallbacks, ViewTreeObserver.OnPreDrawListener {
    protected Context mContext;
    protected final ExternalViewProperties mExternalViewProperties;
    protected volatile IExternalViewProvider mExternalViewProvider;
    private LinkedList<Runnable> mQueue;
    private ServiceConnection mServiceConnection;

    public ExternalView(Context context, AttributeSet attrs) {
        this(context, attrs, (ComponentName) null);
    }

    public ExternalView(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs);
    }

    public ExternalView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        this(context, attrs);
    }

    public ExternalView(Context context, AttributeSet attributeSet, ComponentName componentName) {
        super(context, attributeSet);
        this.mQueue = new LinkedList<>();
        this.mServiceConnection = new ServiceConnection() { // from class: cyanogenmod.externalviews.ExternalView.1
            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName name, IBinder service) {
                try {
                    ExternalView.this.mExternalViewProvider = IExternalViewProvider.Stub.asInterface(IExternalViewProviderFactory.Stub.asInterface(service).createExternalView(null));
                    ExternalView.this.executeQueue();
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }

            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName name) {
                ExternalView.this.mExternalViewProvider = null;
            }
        };
        this.mContext = getContext();
        this.mExternalViewProperties = new ExternalViewProperties(this, this.mContext);
        Application app = this.mContext instanceof Activity ? ((Activity) this.mContext).getApplication() : (Application) this.mContext;
        app.registerActivityLifecycleCallbacks(this);
        if (componentName != null) {
            this.mContext.bindService(new Intent().setComponent(componentName), this.mServiceConnection, 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void executeQueue() {
        while (!this.mQueue.isEmpty()) {
            Runnable r = this.mQueue.pop();
            r.run();
        }
    }

    protected void performAction(Runnable r) {
        if (this.mExternalViewProvider != null) {
            r.run();
        } else {
            this.mQueue.add(r);
        }
    }

    @Override // android.view.ViewTreeObserver.OnPreDrawListener
    public boolean onPreDraw() {
        System.currentTimeMillis();
        if (!this.mExternalViewProperties.hasChanged()) {
            return true;
        }
        final int x = this.mExternalViewProperties.getX();
        final int y = this.mExternalViewProperties.getY();
        final int width = this.mExternalViewProperties.getWidth();
        final int height = this.mExternalViewProperties.getHeight();
        final boolean visible = this.mExternalViewProperties.isVisible();
        final Rect clipRect = this.mExternalViewProperties.getHitRect();
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.ExternalView.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ExternalView.this.mExternalViewProvider.alterWindow(x, y, width, height, visible, clipRect);
                } catch (RemoteException e) {
                }
            }
        });
        return true;
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityStarted(Activity activity) {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.ExternalView.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ExternalView.this.mExternalViewProvider.onStart();
                } catch (RemoteException e) {
                }
            }
        });
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityResumed(Activity activity) {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.ExternalView.4
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ExternalView.this.mExternalViewProvider.onResume();
                } catch (RemoteException e) {
                }
                ExternalView.this.getViewTreeObserver().addOnPreDrawListener(ExternalView.this);
            }
        });
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityPaused(Activity activity) {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.ExternalView.5
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ExternalView.this.mExternalViewProvider.onPause();
                } catch (RemoteException e) {
                }
                ExternalView.this.getViewTreeObserver().removeOnPreDrawListener(ExternalView.this);
            }
        });
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityStopped(Activity activity) {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.ExternalView.6
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ExternalView.this.mExternalViewProvider.onStop();
                } catch (RemoteException e) {
                }
            }
        });
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override // android.app.Application.ActivityLifecycleCallbacks
    public void onActivityDestroyed(Activity activity) {
        this.mExternalViewProvider = null;
        this.mContext.unbindService(this.mServiceConnection);
    }

    @Override // android.view.View
    public void onDetachedFromWindow() {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.ExternalView.7
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ExternalView.this.mExternalViewProvider.onDetach();
                } catch (RemoteException e) {
                }
            }
        });
    }

    @Override // android.view.View
    public void onAttachedToWindow() {
        performAction(new Runnable() { // from class: cyanogenmod.externalviews.ExternalView.8
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ExternalView.this.mExternalViewProvider.onAttach(null);
                } catch (RemoteException e) {
                }
            }
        });
    }

    public void setProviderComponent(ComponentName componentName) {
        if (this.mExternalViewProvider != null) {
            this.mContext.unbindService(this.mServiceConnection);
        }
        if (componentName != null) {
            this.mContext.bindService(new Intent().setComponent(componentName), this.mServiceConnection, 1);
        }
    }
}
