package id.icapps.savera.service.devices.huawei;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Collection;
import p010j$.util.DesugarCollections;
import p010j$.util.function.Predicate$CC;

/* loaded from: classes3.dex */
public class ResponseManager {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ResponseManager.class);
    private final AsynchronousResponse asynchronousResponse;
    private final List<Request> handlers = DesugarCollections.synchronizedList(new ArrayList());
    private HuaweiPacket receivedPacket;
    private final HuaweiSupportProvider support;

    public ResponseManager(HuaweiSupportProvider support) {
        this.asynchronousResponse = new AsynchronousResponse(support);
        this.support = support;
    }

    public void addHandler(Request handler) {
        synchronized (this.handlers) {
            this.handlers.add(handler);
        }
    }

    public void removeHandler(Request handler) {
        synchronized (this.handlers) {
            this.handlers.remove(handler);
        }
    }

    public void removeHandler(final Class<?> handlerClass) {
        synchronized (this.handlers) {
            Collection.EL.removeIf(this.handlers, new Predicate() { // from class: id.icapps.savera.service.devices.huawei.ResponseManager$$ExternalSyntheticLambda0
                @Override // java.util.function.Predicate
                public /* synthetic */ Predicate and(Predicate predicate) {
                    return Predicate$CC.$default$and(this, predicate);
                }

                @Override // java.util.function.Predicate
                public /* synthetic */ Predicate negate() {
                    return Predicate$CC.$default$negate(this);
                }

                @Override // java.util.function.Predicate
                /* renamed from: or */
                public /* synthetic */ Predicate mo298or(Predicate predicate) {
                    return Predicate$CC.$default$or(this, predicate);
                }

                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return ResponseManager.lambda$removeHandler$0(handlerClass, (Request) obj);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$removeHandler$0(Class handlerClass, Request request) {
        return request.getClass() == handlerClass;
    }

    public void handleData(byte[] data) {
        int left = 0;
        do {
            if (left > 0) {
                data = Arrays.copyOfRange(data, data.length - left, data.length);
            }
            try {
                if (this.receivedPacket == null) {
                    this.receivedPacket = new HuaweiPacket(this.support.getParamsProvider()).parse(data);
                } else {
                    this.receivedPacket = this.receivedPacket.parse(data);
                }
                left = this.receivedPacket.getLeft();
                if (this.receivedPacket.complete) {
                    Request handler = null;
                    synchronized (this.handlers) {
                        Iterator<Request> it = this.handlers.iterator();
                        while (true) {
                            if (!it.hasNext()) {
                                break;
                            }
                            Request req = it.next();
                            if (req.handleResponse(this.receivedPacket)) {
                                handler = req;
                                break;
                            }
                        }
                    }
                    if (handler == null) {
                        LOG.debug("Service: " + Integer.toHexString(this.receivedPacket.serviceId & 255) + ", command: " + Integer.toHexString(this.receivedPacket.commandId & 255) + ", asynchronous response.");
                        this.asynchronousResponse.handleResponse(this.receivedPacket);
                    } else {
                        LOG.debug("Service: " + Integer.toHexString(this.receivedPacket.serviceId & 255) + ", command: " + Integer.toHexString(this.receivedPacket.commandId & 255) + ", handled by: " + handler.getClass());
                        if (handler.autoRemoveFromResponseHandler()) {
                            synchronized (this.handlers) {
                                this.handlers.remove(handler);
                            }
                        }
                        handler.handleResponse();
                    }
                    this.receivedPacket = null;
                }
            } catch (HuaweiPacket.ParseException e) {
                LOG.error("Packet parse exception", (Throwable) e);
                this.receivedPacket = null;
                return;
            }
        } while (left > 0);
    }
}
