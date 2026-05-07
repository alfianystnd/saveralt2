package de.greenrobot.dao;

import android.database.sqlite.SQLiteDatabase;
import de.greenrobot.dao.async.AsyncSession;
import de.greenrobot.dao.query.QueryBuilder;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import p010j$.util.DesugarCollections;

/* loaded from: classes19.dex */
public class AbstractDaoSession {

    /* renamed from: db */
    private final SQLiteDatabase f335db;
    private final Map<Class<?>, AbstractDao<?, ?>> entityToDao = new HashMap();

    public AbstractDaoSession(SQLiteDatabase db) {
        this.f335db = db;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public <T> void registerDao(Class<T> entityClass, AbstractDao<T, ?> dao) {
        this.entityToDao.put(entityClass, dao);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T> long insert(T entity) {
        return getDao(entity.getClass()).insert(entity);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T> long insertOrReplace(T entity) {
        return getDao(entity.getClass()).insertOrReplace(entity);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T> void refresh(T entity) {
        getDao(entity.getClass()).refresh(entity);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T> void update(T entity) {
        getDao(entity.getClass()).update(entity);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T> void delete(T entity) {
        getDao(entity.getClass()).delete(entity);
    }

    public <T> void deleteAll(Class<T> entityClass) {
        getDao(entityClass).deleteAll();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T, K> T load(Class<T> cls, K k) {
        return (T) getDao(cls).load(k);
    }

    public <T, K> List<T> loadAll(Class<T> cls) {
        return (List<T>) getDao(cls).loadAll();
    }

    public <T, K> List<T> queryRaw(Class<T> cls, String str, String... strArr) {
        return (List<T>) getDao(cls).queryRaw(str, strArr);
    }

    public <T> QueryBuilder<T> queryBuilder(Class<T> cls) {
        return (QueryBuilder<T>) getDao(cls).queryBuilder();
    }

    public AbstractDao<?, ?> getDao(Class<? extends Object> entityClass) {
        AbstractDao<?, ?> dao = this.entityToDao.get(entityClass);
        if (dao == null) {
            throw new DaoException("No DAO registered for " + entityClass);
        }
        return dao;
    }

    public void runInTx(Runnable runnable) {
        this.f335db.beginTransaction();
        try {
            runnable.run();
            this.f335db.setTransactionSuccessful();
        } finally {
            this.f335db.endTransaction();
        }
    }

    public <V> V callInTx(Callable<V> callable) throws Exception {
        this.f335db.beginTransaction();
        try {
            V result = callable.call();
            this.f335db.setTransactionSuccessful();
            return result;
        } finally {
            this.f335db.endTransaction();
        }
    }

    public <V> V callInTxNoException(Callable<V> callable) {
        this.f335db.beginTransaction();
        try {
            try {
                V result = callable.call();
                this.f335db.setTransactionSuccessful();
                return result;
            } catch (Exception e) {
                throw new DaoException("Callable failed", e);
            }
        } finally {
            this.f335db.endTransaction();
        }
    }

    public SQLiteDatabase getDatabase() {
        return this.f335db;
    }

    public Collection<AbstractDao<?, ?>> getAllDaos() {
        return DesugarCollections.unmodifiableCollection(this.entityToDao.values());
    }

    public AsyncSession startAsyncSession() {
        return new AsyncSession(this);
    }
}
