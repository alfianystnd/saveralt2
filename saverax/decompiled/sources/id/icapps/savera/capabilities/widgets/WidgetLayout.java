package id.icapps.savera.capabilities.widgets;

import id.icapps.savera.C1661R;

/* loaded from: classes7.dex */
public enum WidgetLayout {
    TOP_1_BOT_2(C1661R.string.widget_layout_top_1_bot_2, WidgetType.WIDE, WidgetType.SMALL, WidgetType.SMALL),
    TOP_2_BOT_1(C1661R.string.widget_layout_top_2_bot_1, WidgetType.SMALL, WidgetType.SMALL, WidgetType.SMALL),
    TOP_2_BOT_2(C1661R.string.widget_layout_top_2_bot_2, WidgetType.SMALL, WidgetType.SMALL, WidgetType.SMALL, WidgetType.SMALL),
    TWO_BY_TWO_SINGLE(C1661R.string.widget_layout_single, WidgetType.LARGE),
    ONE_BY_TWO_SINGLE(C1661R.string.widget_layout_single, WidgetType.TALL),
    TWO(C1661R.string.widget_layout_two, WidgetType.SMALL, WidgetType.SMALL),
    TOP_2_BOT_2X2(C1661R.string.widget_layout_top_2_bot_1, WidgetType.SMALL, WidgetType.SMALL, WidgetType.LARGE),
    TOP_2X2_BOT_2(C1661R.string.widget_layout_top_1_bot_2, WidgetType.LARGE, WidgetType.SMALL, WidgetType.SMALL),
    TOP_1_BOT_2X2(C1661R.string.widget_layout_top_wide_bot_large, WidgetType.WIDE, WidgetType.LARGE),
    TOP_2X2_BOT_1(C1661R.string.widget_layout_top_large_bot_wide, WidgetType.LARGE, WidgetType.WIDE),
    TWO_BY_THREE_SINGLE(C1661R.string.widget_layout_single, WidgetType.PORTRAIT_LARGE);

    private final int name;
    private final WidgetType[] widgetTypes;

    WidgetLayout(int name, WidgetType... widgetTypes) {
        this.name = name;
        this.widgetTypes = widgetTypes;
    }

    public int getName() {
        return this.name;
    }

    public WidgetType[] getWidgetTypes() {
        return this.widgetTypes;
    }
}
