package id.icapps.savera.devices.qhybrid;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import androidx.constraintlayout.core.motion.utils.TypedValues;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.image.ImageConverter;
import id.icapps.savera.util.BitmapUtil;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.TimeZone;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarTimeZone;

/* loaded from: classes13.dex */
public class HybridHRWatchfaceFactory {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HybridHRWatchfaceFactory.class);
    private static final int PREVIEW_HEIGHT = 192;
    private static final int PREVIEW_WIDTH = 192;
    private Bitmap background;
    private Bitmap previewImage;
    private HybridHRWatchfaceSettings settings;
    private String watchfaceName;
    private ArrayList<JSONObject> widgets = new ArrayList<>();
    private JSONObject menuStructure = new JSONObject();

    public HybridHRWatchfaceFactory(String name) {
        this.watchfaceName = name.replaceAll("[^-A-Za-z0-9]", "");
        if (this.watchfaceName.equals("")) {
            throw new AssertionError("name cannot be empty");
        }
        if (this.watchfaceName.endsWith("App")) {
            this.watchfaceName += "Watchface";
        }
    }

    public void setSettings(HybridHRWatchfaceSettings settings) {
        this.settings = settings;
    }

    public void setBackground(Bitmap background) {
        if (background.getWidth() == 240 && background.getHeight() == 240) {
            this.background = background;
        } else {
            this.background = Bitmap.createScaledBitmap(background, 240, 240, true);
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Failed to find 'out' block for switch in B:8:0x0098. Please report as an issue. */
    public void addWidget(HybridHRWatchfaceWidget widgetDesc) {
        char c;
        JSONObject widget = new JSONObject();
        try {
            String widgetType = widgetDesc.getWidgetType();
            switch (widgetType.hashCode()) {
                case -1399201202:
                    if (widgetType.equals("widgetHR")) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case -1399200795:
                    if (widgetType.equals("widgetUV")) {
                        c = '\n';
                        break;
                    }
                    c = 65535;
                    break;
                case -1227611888:
                    if (widgetType.equals("widgetWeather")) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                case -964785622:
                    if (widgetType.equals("widget2ndTZ")) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case -934128829:
                    if (widgetType.equals("widgetSteps")) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case -307692526:
                    if (widgetType.equals("widgetDate")) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 650055381:
                    if (widgetType.equals("widgetCustom")) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 1157825898:
                    if (widgetType.equals("widgetCalories")) {
                        c = 7;
                        break;
                    }
                    c = 65535;
                    break;
                case 1186806467:
                    if (widgetType.equals("widgetChanceOfRain")) {
                        c = '\t';
                        break;
                    }
                    c = 65535;
                    break;
                case 1484871147:
                    if (widgetType.equals("widgetActiveMins")) {
                        c = '\b';
                        break;
                    }
                    c = 65535;
                    break;
                case 1512675113:
                    if (widgetType.equals("widgetBattery")) {
                        c = 6;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    if (widgetDesc.getExtraConfigInt("update_timeout", -1) >= 0) {
                        JSONObject data = new JSONObject();
                        data.put("update_timeout", widgetDesc.getExtraConfigInt("update_timeout", -1));
                        data.put("timeout_hide_text", widgetDesc.getExtraConfigBoolean("timeout_hide_text", true));
                        data.put("timeout_show_circle", widgetDesc.getExtraConfigBoolean("timeout_show_circle", true));
                        if (widgetDesc.getBackground() != "") {
                            data.put("background", widgetDesc.getBackground() + widgetDesc.getColor() + ".rle");
                        }
                        widget.put("data", data);
                    }
                case 1:
                    if (widgetDesc.getExtraConfigString("tzName", null) != null) {
                        JSONObject data2 = new JSONObject();
                        TimeZone tz = DesugarTimeZone.getTimeZone(widgetDesc.getExtraConfigString("tzName", null));
                        String tzShortName = widgetDesc.getExtraConfigString("tzName", null).replaceAll(".*/", "");
                        int tzOffsetMins = (tz.getOffset(Calendar.getInstance().getTimeInMillis()) / 1000) / 60;
                        data2.put("tzName", widgetDesc.getExtraConfigString("tzName", null));
                        data2.put("loc", tzShortName);
                        data2.put("utc", tzOffsetMins);
                        data2.put("timeout_secs", widgetDesc.getExtraConfigInt("timeout_secs", 0));
                        widget.put("data", data2);
                    }
                case 2:
                case 3:
                case 4:
                case 5:
                case 6:
                case 7:
                case '\b':
                case '\t':
                case '\n':
                    widget.put("type", "comp");
                    widget.put("name", widgetDesc.getWidgetType());
                    widget.put("goal_ring", false);
                    widget.put(TypedValues.Custom.S_COLOR, widgetDesc.getColor() == HybridHRWatchfaceWidget.COLOR_WHITE ? "white" : "black");
                    if (!widgetDesc.getBackground().equals("")) {
                        widget.put("bg", widgetDesc.getBackground() + widgetDesc.getColor() + ".rle");
                    }
                    JSONObject size = new JSONObject();
                    size.put("w", widgetDesc.getWidth());
                    size.put("h", widgetDesc.getHeight());
                    widget.put("size", size);
                    JSONObject pos = new JSONObject();
                    pos.put("x", widgetDesc.getPosX());
                    pos.put("y", widgetDesc.getPosY());
                    widget.put("pos", pos);
                    this.widgets.add(widget);
                    return;
                default:
                    LOG.warn("Invalid widget name: " + widgetDesc.getWidgetType());
                    return;
            }
        } catch (JSONException e) {
            LOG.warn("JSON error", (Throwable) e);
        }
    }

    public void setMenuStructure(JSONObject menuStructure) {
        this.menuStructure = menuStructure;
    }

    public void addWidgets(ArrayList<HybridHRWatchfaceWidget> widgets) {
        Iterator<HybridHRWatchfaceWidget> it = widgets.iterator();
        while (it.hasNext()) {
            HybridHRWatchfaceWidget widget = it.next();
            addWidget(widget);
        }
    }

    private int includeWidget(String name) {
        int count = 0;
        Iterator<JSONObject> it = this.widgets.iterator();
        while (it.hasNext()) {
            JSONObject widget = it.next();
            try {
                if (widget.get("name").equals(name)) {
                    count++;
                }
            } catch (JSONException e) {
            }
        }
        return count;
    }

    private Boolean includeBackground(String name, int color) {
        Iterator<JSONObject> it = this.widgets.iterator();
        while (it.hasNext()) {
            JSONObject widget = it.next();
            if (widget.get("bg").toString().startsWith(name + color)) {
                return true;
            }
            continue;
        }
        return false;
    }

    private InputStream getWidgetBackgroundStream(Context context, String name, Boolean invert) throws IOException {
        Bitmap bgImage = BitmapFactory.decodeStream(context.getAssets().open("fossil_hr/" + name + ".png"));
        if (invert.booleanValue()) {
            bgImage = BitmapUtil.invertBitmapColors(bgImage);
        }
        return new ByteArrayInputStream(ImageConverter.encodeToRLEImage(ImageConverter.get2BitsRLEImageBytes(bgImage), 76, 76));
    }

    /* JADX WARN: Can't wrap try/catch for region: R(22:1|2|3|4|5|6|7|(26:8|9|(1:11)|12|(1:14)|15|(1:17)|18|(1:20)|21|(1:23)|24|(1:26)|27|(1:29)|30|(1:32)|33|(1:35)|36|(2:39|37)|40|41|(3:44|45|42)|46|47)|48|49|50|51|52|53|(52:54|55|56|57|(1:59)|60|(1:62)|63|(1:65)|66|(1:68)|69|(1:71)|72|(1:74)|75|(1:77)|78|(1:80)|81|(1:83)|84|(1:86)|87|(1:89)|90|(1:92)|93|(1:95)|96|(1:98)|99|(1:101)|102|(1:104)|105|(1:107)|108|(1:110)|111|112|(4:114|115|116|117)(1:150)|118|(1:120)(1:146)|121|(1:123)|124|(1:126)|127|(1:129)|130|(1:132))|134|(1:136)|137|(2:138|139)|140|141|(1:(0))) */
    /* JADX WARN: Code restructure failed: missing block: B:154:0x0444, code lost:
    
        r0 = e;
     */
    /* JADX WARN: Removed duplicated region for block: B:101:0x02d2 A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:104:0x02e7 A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:107:0x02fc A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:110:0x0311 A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:114:0x0331 A[Catch: IOException -> 0x0444, TRY_ENTER, TRY_LEAVE, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:120:0x0364 A[Catch: IOException -> 0x043c, TryCatch #6 {IOException -> 0x043c, blocks: (B:117:0x034e, B:118:0x0358, B:120:0x0364, B:121:0x0387, B:123:0x0395, B:124:0x03b7, B:126:0x03c3, B:127:0x03e1, B:129:0x03ef, B:130:0x0411, B:132:0x041d), top: B:116:0x034e }] */
    /* JADX WARN: Removed duplicated region for block: B:123:0x0395 A[Catch: IOException -> 0x043c, TryCatch #6 {IOException -> 0x043c, blocks: (B:117:0x034e, B:118:0x0358, B:120:0x0364, B:121:0x0387, B:123:0x0395, B:124:0x03b7, B:126:0x03c3, B:127:0x03e1, B:129:0x03ef, B:130:0x0411, B:132:0x041d), top: B:116:0x034e }] */
    /* JADX WARN: Removed duplicated region for block: B:126:0x03c3 A[Catch: IOException -> 0x043c, TryCatch #6 {IOException -> 0x043c, blocks: (B:117:0x034e, B:118:0x0358, B:120:0x0364, B:121:0x0387, B:123:0x0395, B:124:0x03b7, B:126:0x03c3, B:127:0x03e1, B:129:0x03ef, B:130:0x0411, B:132:0x041d), top: B:116:0x034e }] */
    /* JADX WARN: Removed duplicated region for block: B:129:0x03ef A[Catch: IOException -> 0x043c, TryCatch #6 {IOException -> 0x043c, blocks: (B:117:0x034e, B:118:0x0358, B:120:0x0364, B:121:0x0387, B:123:0x0395, B:124:0x03b7, B:126:0x03c3, B:127:0x03e1, B:129:0x03ef, B:130:0x0411, B:132:0x041d), top: B:116:0x034e }] */
    /* JADX WARN: Removed duplicated region for block: B:132:0x041d A[Catch: IOException -> 0x043c, TRY_LEAVE, TryCatch #6 {IOException -> 0x043c, blocks: (B:117:0x034e, B:118:0x0358, B:120:0x0364, B:121:0x0387, B:123:0x0395, B:124:0x03b7, B:126:0x03c3, B:127:0x03e1, B:129:0x03ef, B:130:0x0411, B:132:0x041d), top: B:116:0x034e }] */
    /* JADX WARN: Removed duplicated region for block: B:136:0x048b  */
    /* JADX WARN: Removed duplicated region for block: B:146:0x0385  */
    /* JADX WARN: Removed duplicated region for block: B:150:0x0356  */
    /* JADX WARN: Removed duplicated region for block: B:59:0x01ac A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:62:0x01c1 A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:65:0x01d6 A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:68:0x01eb A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:71:0x0200 A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:74:0x0215 A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:77:0x022a A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:80:0x023f A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:83:0x0254 A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:86:0x0269 A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:89:0x027e A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:92:0x0293 A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:95:0x02a8 A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Removed duplicated region for block: B:98:0x02bd A[Catch: IOException -> 0x0444, TryCatch #2 {IOException -> 0x0444, blocks: (B:52:0x018b, B:57:0x019d, B:59:0x01ac, B:60:0x01bb, B:62:0x01c1, B:63:0x01d0, B:65:0x01d6, B:66:0x01e5, B:68:0x01eb, B:69:0x01fa, B:71:0x0200, B:72:0x020f, B:74:0x0215, B:75:0x0224, B:77:0x022a, B:78:0x0239, B:80:0x023f, B:81:0x024e, B:83:0x0254, B:84:0x0263, B:86:0x0269, B:87:0x0278, B:89:0x027e, B:90:0x028d, B:92:0x0293, B:93:0x02a2, B:95:0x02a8, B:96:0x02b7, B:98:0x02bd, B:99:0x02cc, B:101:0x02d2, B:102:0x02e1, B:104:0x02e7, B:105:0x02f6, B:107:0x02fc, B:108:0x030b, B:110:0x0311, B:111:0x0320, B:114:0x0331), top: B:51:0x018b }] */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 3 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public byte[] getWapp(android.content.Context r26) throws java.io.IOException {
        /*
            Method dump skipped, instructions count: 1245
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.qhybrid.HybridHRWatchfaceFactory.getWapp(android.content.Context):byte[]");
    }

    private String getConfiguration() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        JSONArray jSONArray = new JSONArray();
        JSONObject background = new JSONObject();
        background.put("type", "image");
        background.put("name", "background.raw");
        JSONObject size = new JSONObject();
        size.put("w", 240);
        size.put("h", 240);
        background.put("size", size);
        JSONObject pos = new JSONObject();
        pos.put("x", 120);
        pos.put("y", 120);
        background.put("pos", pos);
        jSONArray.put(background);
        int count_widget2ndTZ = 0;
        int count_widgetCustom = 0;
        Iterator<JSONObject> it = this.widgets.iterator();
        while (it.hasNext()) {
            JSONObject widget = it.next();
            if (widget.get("name").equals("widget2ndTZ")) {
                widget.put("name", "widget2ndTZ" + count_widget2ndTZ);
                jSONArray.put(widget);
                count_widget2ndTZ++;
            } else if (widget.get("name").equals("widgetCustom")) {
                widget.put("name", "widgetCustom" + count_widgetCustom);
                jSONArray.put(widget);
                count_widgetCustom++;
            } else {
                jSONArray.put(widget);
            }
        }
        jSONObject.put("layout", jSONArray);
        JSONObject config = new JSONObject();
        config.put("timeout_display_full", this.settings.getDisplayTimeoutFull() * 60 * 1000);
        config.put("timeout_display_partial", this.settings.getDisplayTimeoutPartial() * 60 * 1000);
        config.put("wrist_flick_hands_relative", this.settings.isWristFlickHandsMoveRelative());
        config.put("wrist_flick_duration", this.settings.getWristFlickDuration());
        config.put("wrist_flick_move_hour", this.settings.getWristFlickMoveHour());
        config.put("wrist_flick_move_minute", this.settings.getWristFlickMoveMinute());
        config.put("toggle_widgets_event", this.settings.getToggleWidgetsEvent());
        config.put("toggle_backlight_event", this.settings.getToggleBacklightEvent());
        config.put("move_hands_event", this.settings.getMoveHandsEvent());
        config.put("powersave_display", this.settings.getPowersaveDisplay());
        config.put("powersave_hands", this.settings.getPowersaveHands());
        config.put("light_up_on_notification", this.settings.getLightUpOnNotification());
        jSONObject.put(DeviceService.EXTRA_CONFIG, config);
        jSONObject.put("menu_structure", this.menuStructure);
        return jSONObject.toString();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static HybridHRWatchfaceWidget parseWidgetJSON(JSONObject widgetJSON) throws JSONException {
        char c;
        String widgetName = widgetJSON.getString("name");
        switch (widgetName.hashCode()) {
            case -1806512052:
                if (widgetName.equals("activeMinutesSSE")) {
                    c = 6;
                    break;
                }
                c = 65535;
                break;
            case -412131546:
                if (widgetName.equals("chanceOfRainSSE")) {
                    c = 7;
                    break;
                }
                c = 65535;
                break;
            case 54415647:
                if (widgetName.equals("caloriesSSE")) {
                    c = 5;
                    break;
                }
                c = 65535;
                break;
            case 99524763:
                if (widgetName.equals("hrSSE")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 419730801:
                if (widgetName.equals("weatherSSE")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case 1189807116:
                if (widgetName.equals("timeZone2SSE")) {
                    c = '\b';
                    break;
                }
                c = 65535;
                break;
            case 1429424478:
                if (widgetName.equals("stepsSSE")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1443302263:
                if (widgetName.equals("dateSSE")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 1866382520:
                if (widgetName.equals("batterySSE")) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                widgetName = "widgetDate";
                break;
            case 1:
                widgetName = "widgetWeather";
                break;
            case 2:
                widgetName = "widgetSteps";
                break;
            case 3:
                widgetName = "widgetHR";
                break;
            case 4:
                widgetName = "widgetBattery";
                break;
            case 5:
                widgetName = "widgetCalories";
                break;
            case 6:
                widgetName = "widgetActiveMins";
                break;
            case 7:
                widgetName = "widgetChanceOfRain";
                break;
            case '\b':
                widgetName = "widget2ndTZ";
                break;
        }
        if (widgetName.startsWith("widget2ndTZ")) {
            widgetName = "widget2ndTZ";
        } else if (widgetName.startsWith("widgetCustom")) {
            widgetName = "widgetCustom";
        }
        int widgetColor = widgetJSON.getString(TypedValues.Custom.S_COLOR).equals("white") ? HybridHRWatchfaceWidget.COLOR_WHITE : HybridHRWatchfaceWidget.COLOR_BLACK;
        JSONObject widgetData = widgetJSON.optJSONObject("data");
        HybridHRWatchfaceWidget parsedWidget = new HybridHRWatchfaceWidget(widgetName, widgetJSON.getJSONObject("pos").getInt("x"), widgetJSON.getJSONObject("pos").getInt("y"), widgetJSON.getJSONObject("size").getInt("w"), widgetJSON.getJSONObject("size").getInt("h"), widgetColor, widgetData);
        String widgetBackground = widgetJSON.optString("bg", "");
        if (widgetBackground != "") {
            parsedWidget.setBackground(widgetBackground.replaceAll("[0-9]?\\.rle$", ""));
        }
        return parsedWidget;
    }

    public Bitmap getPreviewImage(Context context) {
        if (this.previewImage == null) {
            this.previewImage = BitmapUtil.getCircularBitmap(this.background);
            Canvas previewCanvas = new Canvas(this.previewImage);
            float scaleFactor = this.previewImage.getWidth() / 240;
            for (int i = 0; i < this.widgets.size(); i++) {
                try {
                    HybridHRWatchfaceWidget parsedWidget = parseWidgetJSON(this.widgets.get(i));
                    Bitmap widgetPreview = Bitmap.createScaledBitmap(parsedWidget.getPreviewImage(context), (int) (76 * scaleFactor), (int) (76 * scaleFactor), true);
                    int offsetFromCenter = (int) ((76 / 2) * scaleFactor);
                    previewCanvas.drawBitmap(widgetPreview, parsedWidget.getPosX() - offsetFromCenter, parsedWidget.getPosY() - offsetFromCenter, (Paint) null);
                } catch (IOException e) {
                    LOG.warn("Couldn't parse widget JSON", (Throwable) e);
                } catch (JSONException e2) {
                    LOG.warn("Couldn't parse widget JSON", (Throwable) e2);
                }
            }
        }
        return this.previewImage;
    }
}
