package id.icapps.savera.database;

import android.content.Context;
import android.os.AsyncTask;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.util.C2505GB;

/* loaded from: classes15.dex */
public abstract class DBAccess extends AsyncTask {
    private final Context mContext;
    private Exception mError;
    private final String mTask;

    protected abstract void doInBackground(DBHandler dBHandler);

    public DBAccess(String task, Context context) {
        this.mTask = task;
        this.mContext = context;
    }

    public Context getContext() {
        return this.mContext;
    }

    @Override // android.os.AsyncTask
    protected Object doInBackground(Object[] params) {
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                doInBackground(db);
                if (db != null) {
                    db.close();
                    return null;
                }
                return null;
            } finally {
            }
        } catch (Exception e) {
            this.mError = e;
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public void onPostExecute(Object o) {
        if (this.mError != null) {
            displayError(this.mError);
        }
    }

    protected void displayError(Throwable error) {
        C2505GB.toast(getContext(), getContext().getString(C1661R.string.dbaccess_error_executing, error.getMessage()), 1, 3, error);
    }
}
