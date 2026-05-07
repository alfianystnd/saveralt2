package id.icapps.savera.capabilities.widgets;

import id.icapps.savera.impl.GBDevice;
import java.util.List;

/* loaded from: classes7.dex */
public interface WidgetManager {
    void deleteScreen(WidgetScreen widgetScreen);

    GBDevice getDevice();

    int getMaxScreens();

    int getMinScreens();

    List<WidgetLayout> getSupportedWidgetLayouts();

    List<WidgetPart> getSupportedWidgetParts(WidgetType widgetType);

    List<WidgetScreen> getWidgetScreens();

    void saveScreen(WidgetScreen widgetScreen);

    void sendToDevice();
}
