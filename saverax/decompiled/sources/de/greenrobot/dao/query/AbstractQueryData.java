package de.greenrobot.dao.query;

import android.os.Process;
import android.util.SparseArray;
import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.query.AbstractQuery;
import java.lang.ref.WeakReference;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes19.dex */
public abstract class AbstractQueryData<T, Q extends AbstractQuery<T>> {
    final AbstractDao<T, ?> dao;
    final String[] initialValues;
    final SparseArray<WeakReference<Q>> queriesForThreads = new SparseArray<>();
    final String sql;

    protected abstract Q createQuery();

    /* JADX INFO: Access modifiers changed from: package-private */
    public AbstractQueryData(AbstractDao<T, ?> dao, String sql, String[] initialValues) {
        this.dao = dao;
        this.sql = sql;
        this.initialValues = initialValues;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public Q forCurrentThread(Q query) {
        if (Thread.currentThread() == query.ownerThread) {
            System.arraycopy(this.initialValues, 0, query.parameters, 0, this.initialValues.length);
            return query;
        }
        return forCurrentThread();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public Q forCurrentThread() {
        Q query;
        int threadId = Process.myTid();
        if (threadId == 0) {
            long id2 = Thread.currentThread().getId();
            if (id2 < 0 || id2 > 2147483647L) {
                throw new RuntimeException("Cannot handle thread ID: " + id2);
            }
            threadId = (int) id2;
        }
        synchronized (this.queriesForThreads) {
            WeakReference<Q> queryRef = this.queriesForThreads.get(threadId);
            query = queryRef != null ? queryRef.get() : null;
            if (query == null) {
                m418gc();
                query = createQuery();
                this.queriesForThreads.put(threadId, new WeakReference<>(query));
            } else {
                System.arraycopy(this.initialValues, 0, query.parameters, 0, this.initialValues.length);
            }
        }
        return query;
    }

    /* renamed from: gc */
    void m418gc() {
        synchronized (this.queriesForThreads) {
            for (int i = this.queriesForThreads.size() - 1; i >= 0; i--) {
                if (this.queriesForThreads.valueAt(i).get() == null) {
                    this.queriesForThreads.remove(this.queriesForThreads.keyAt(i));
                }
            }
        }
    }
}
