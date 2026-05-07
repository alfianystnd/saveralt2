package id.icapps.savera.service.devices.garmin.fit;

import android.content.Context;
import android.os.Handler;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.PendingFileProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.garmin.fit.FitAsyncProcessor;
import j$.util.Objects;
import java.io.File;
import java.util.Iterator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes7.dex */
public class FitAsyncProcessor {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FitAsyncProcessor.class);
    private final Context context;
    private final GBDevice gbDevice;
    private final Handler handler;

    /* loaded from: classes7.dex */
    public interface Callback {
        void onFinish();

        void onProgress(int i);
    }

    public FitAsyncProcessor(Context context, GBDevice gbDevice) {
        this.context = context;
        this.gbDevice = gbDevice;
        this.handler = new Handler(context.getMainLooper());
    }

    public void process(final List<File> files, final Callback callback) {
        LOG.debug("Starting processor for {} files", Integer.valueOf(files.size()));
        new Thread(new Runnable() { // from class: id.icapps.savera.service.devices.garmin.fit.FitAsyncProcessor$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                FitAsyncProcessor.this.m695x3cd496ad(files, callback);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$process$1$id-icapps-savera-service-devices-garmin-fit-FitAsyncProcessor, reason: not valid java name */
    public /* synthetic */ void m695x3cd496ad(List files, final Callback callback) {
        DBHandler handler;
        final int i = 0;
        try {
            Iterator it = files.iterator();
            while (it.hasNext()) {
                File file = (File) it.next();
                i++;
                LOG.debug("Parsing {}", file);
                this.handler.post(new Runnable() { // from class: id.icapps.savera.service.devices.garmin.fit.FitAsyncProcessor$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        FitAsyncProcessor.Callback.this.onProgress(i);
                    }
                });
                try {
                    FitImporter fitImporter = new FitImporter(this.context, this.gbDevice);
                    fitImporter.importFile(file);
                    try {
                        handler = GBApplication.acquireDB();
                    } catch (Exception e) {
                        LOG.error("Exception while removing pending file {}", file, e);
                    }
                } catch (Exception ex) {
                    LOG.error("Exception while importing {}", file, ex);
                }
                try {
                    DaoSession session = handler.getDaoSession();
                    PendingFileProvider pendingFileProvider = new PendingFileProvider(this.gbDevice, session);
                    pendingFileProvider.removePendingFile(file.getPath());
                    if (handler != null) {
                        handler.close();
                    }
                } catch (Throwable th) {
                    if (handler != null) {
                        try {
                            handler.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                    break;
                }
            }
        } catch (Exception e2) {
            LOG.error("Failed to parse from storage", (Throwable) e2);
        }
        Handler handler2 = this.handler;
        Objects.requireNonNull(callback);
        handler2.post(new Runnable() { // from class: id.icapps.savera.service.devices.garmin.fit.FitAsyncProcessor$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                FitAsyncProcessor.Callback.this.onFinish();
            }
        });
    }
}
