package id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming;

import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.GlyphRequestHandler;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class IncomingMessageHandlerFactory {
    private static IncomingMessageHandlerFactory instance;
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) IncomingMessageHandlerFactory.class);
    private Map<Short, IncomingMessageHandler> handlers = new HashMap();
    private final WithingsSteelHRDeviceSupport support;

    private IncomingMessageHandlerFactory(WithingsSteelHRDeviceSupport support) {
        this.support = support;
    }

    public static IncomingMessageHandlerFactory getInstance(WithingsSteelHRDeviceSupport support) {
        if (instance == null) {
            instance = new IncomingMessageHandlerFactory(support);
        }
        return instance;
    }

    public IncomingMessageHandler getHandler(Message message) {
        IncomingMessageHandler handler = this.handlers.get(Short.valueOf(message.getType()));
        switch (message.getType()) {
            case 317:
            case 318:
            case 323:
                if (handler == null) {
                    this.handlers.put(Short.valueOf(message.getType()), new LiveWorkoutHandler(this.support));
                    break;
                }
                break;
            case 320:
                if (handler == null) {
                    this.handlers.put(Short.valueOf(message.getType()), new LiveHeartrateHandler(this.support));
                    break;
                }
                break;
            case 321:
                if (handler == null) {
                    this.handlers.put(Short.valueOf(message.getType()), new SyncRequestHandler(this.support));
                    break;
                }
                break;
            case 2403:
                if (handler == null) {
                    this.handlers.put(Short.valueOf(message.getType()), new GlyphRequestHandler(this.support));
                    break;
                }
                break;
            case 2404:
                if (handler == null) {
                    this.handlers.put(Short.valueOf(message.getType()), new NotificationRequestHandler(this.support));
                    break;
                }
                break;
            default:
                logger.warn("Unhandled incoming message type: " + ((int) message.getType()));
                break;
        }
        return this.handlers.get(Short.valueOf(message.getType()));
    }
}
