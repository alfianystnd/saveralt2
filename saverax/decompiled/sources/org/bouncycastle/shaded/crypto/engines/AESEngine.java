package org.bouncycastle.shaded.crypto.engines;

import androidx.appcompat.app.AppCompatDelegate;
import id.icapps.savera.devices.colmi.ColmiR0xConstants;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.hplus.HPlusWeatherCode;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.devices.liveview.LiveviewConstants;
import id.icapps.savera.devices.makibeshr3.MakibesHR3Constants;
import id.icapps.savera.devices.miband.MiBandService;
import id.icapps.savera.devices.no1f1.No1F1Constants;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.devices.xwatch.XWatchService;
import id.icapps.savera.devices.zetime.ZeTimeConstants;
import id.icapps.savera.service.devices.casio.Casio2C2DSupport;
import id.icapps.savera.service.devices.cmfwatchpro.CmfWatchProSupport;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import java.lang.reflect.Array;
import org.bouncycastle.shaded.crypto.CipherParameters;
import org.bouncycastle.shaded.crypto.DataLengthException;
import org.bouncycastle.shaded.crypto.DefaultMultiBlockCipher;
import org.bouncycastle.shaded.crypto.MultiBlockCipher;
import org.bouncycastle.shaded.crypto.OutputLengthException;
import org.bouncycastle.shaded.crypto.params.KeyParameter;
import org.bouncycastle.shaded.util.Arrays;
import org.bouncycastle.shaded.util.Pack;

/* loaded from: classes8.dex */
public class AESEngine extends DefaultMultiBlockCipher {
    private static final int BLOCK_SIZE = 16;

    /* renamed from: m1 */
    private static final int f898m1 = -2139062144;

    /* renamed from: m2 */
    private static final int f899m2 = 2139062143;

    /* renamed from: m3 */
    private static final int f900m3 = 27;

    /* renamed from: m4 */
    private static final int f901m4 = -1061109568;

    /* renamed from: m5 */
    private static final int f902m5 = 1061109567;
    private int ROUNDS;
    private int[][] WorkingKey = null;
    private boolean forEncryption;

    /* renamed from: s */
    private byte[] f903s;

    /* renamed from: S */
    private static final byte[] f895S = {99, MakibesHR3Constants.CMD_SET_TIMEMODE, 119, HPlusConstants.INCOMING_CALL_STATE_DISABLED_THRESHOLD, PebbleColor.FashionMagenta, 107, ZeTimeConstants.CMD_PREAMBLE, PebbleColor.MidnightGreen, 48, 1, 103, 43, -2, PebbleColor.VeryLightBlue, -85, 118, PebbleColor.TiffanyBlue, -126, PebbleColor.JaegerGreen, MakibesHR3Constants.RPRT_REVERSE_FIND_DEVICE, -6, 89, 71, -16, -83, -44, -94, -81, -100, -92, MakibesHR3Constants.CMD_SEND_NOTIFICATION, PebbleColor.Black, -73, -3, MakibesHR3Constants.CMD_SET_DATE_TIME, 38, 54, 63, -9, PebbleColor.Green, P2P.f534id, CmfWatchProSupport.f655A5, -27, PebbleColor.Folly, 113, PebbleColor.KellyGreen, 49, 21, 4, PebbleColor.BlueMoon, 35, -61, 24, MakibesHR3Constants.CMD_96, 5, -102, 7, 18, Byte.MIN_VALUE, PebbleColor.Purple, PebbleColor.BabyBlueEyes, 39, -78, MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER, 9, -125, 44, 26, 27, 110, 90, -96, 82, Casio2C2DSupport.FEATURE_ADVERTISE_PARAMETER_MANAGER, -42, -77, 41, PebbleColor.VividViolet, ColmiR0xConstants.CMD_PACKET_SIZE, -124, ZeTimeConstants.CMD_DELETE_STEP_COUNT, -47, 0, PebbleColor.Inchworm, 32, -4, No1F1Constants.CMD_REALTIME_STEPS, 91, 106, PebbleColor.VividCerulean, -66, 57, 74, XWatchService.COMMAND_ACTION_BUTTON, 88, PebbleColor.Cyan, -48, -17, -86, -5, 67, 77, HPlusConstants.DATA_STATS, MakibesHR3Constants.CMD_85, Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, -7, 2, Byte.MAX_VALUE, 80, Message.MESSAGE_TRAILER, -97, -88, 81, -93, 64, ZeTimeConstants.CMD_END, MakibesHR3Constants.RPRT_SOFTWARE, -99, 56, PebbleColor.SunsetOrange, ColmiR0xConstants.CMD_BIG_DATA_V2, HPlusConstants.CMD_FACTORY_RESET, PebbleColor.CadetBlue, 33, 16, -1, -13, -46, -51, 12, 19, -20, HPlusConstants.CMD_SET_WEATHER_STATE, ZeTimeConstants.CMD_REMINDERS, 68, 23, PebbleColor.DarkGreen, -89, MakibesHR3Constants.CMD_7e, 61, 100, ZeTimeConstants.CMD_HEARTRATE_ALARM_LIMITS, 25, 115, ZeTimeConstants.CMD_CALORIES_TYPE, -127, 79, -36, 34, 42, ZeTimeConstants.CMD_SWITCH_SETTINGS, -120, XWatchService.COMMAND_ACTIVITY_TOTALS, PebbleColor.MintGreen, -72, 20, PebbleColor.MediumAquamarine, ZeTimeConstants.CMD_INACTIVITY_ALERT, 11, PebbleColor.PictonBlue, PebbleColor.DarkCandyAppleRed, 50, 58, 10, 73, 6, 36, ZeTimeConstants.CMD_AUTO_HEARTRATE, PebbleColor.DukeBlue, -45, -84, 98, MakibesHR3Constants.RPRT_BATTERY, MakibesHR3Constants.CMD_95, PebbleColor.WindsorTan, MakibesHR3Constants.CMD_SET_PHOTOGRAPH_MODE, PebbleColor.LavenderIndigo, PebbleColor.IslamicGreen, 55, 109, -115, -43, HPlusConstants.CMD_SET_BLOOD, -87, 108, ZeTimeConstants.CMD_GET_SLEEP_DATA, PebbleColor.Orange, PebbleColor.LightGray, 101, MakibesHR3Constants.CMD_SET_LOST_REMINDER, -82, 8, -70, MakibesHR3Constants.CMD_78, 37, HPlusConstants.DATA_VERSION1, 28, -90, -76, PebbleColor.CobaltBlue, -24, PebbleColor.ScreaminGreen, MakibesHR3Constants.CMD_SET_PERSONAL_INFORMATION, 31, 75, -67, -117, -118, ZeTimeConstants.CMD_REQUEST, 62, -75, 102, HPlusConstants.CMD_SET_UNITS, 3, -10, 14, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, HPlusConstants.CMD_SET_ALLDAY_HRM, 87, -71, -122, -63, 29, -98, PebbleColor.JazzberryJam, -8, -104, 17, ColmiR0xConstants.CMD_MANUAL_HEART_RATE, PebbleColor.MayGreen, -114, -108, -101, 30, -121, PebbleColor.Brass, PebbleColor.MediumSpringGreen, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 40, PebbleColor.ElectricBlue, -116, -95, -119, 13, -65, -26, LiveviewConstants.MSG_GETSCREENMODE, 104, 65, ZeTimeConstants.CMD_PUSH_CALENDAR_DAY, HPlusConstants.CMD_SET_GENDER, 15, -80, ZeTimeConstants.CMD_GET_STEP_COUNT, -69, 22};

    /* renamed from: Si */
    private static final byte[] f896Si = {82, 9, 106, -43, 48, 54, CmfWatchProSupport.f655A5, 56, -65, 64, -93, -98, -127, -13, PebbleColor.VeryLightBlue, -5, MakibesHR3Constants.CMD_SET_TIMEMODE, PebbleColor.VividViolet, 57, -126, -101, ColmiR0xConstants.CMD_PACKET_SIZE, -1, -121, P2P.f534id, -114, 67, 68, PebbleColor.DarkGreen, PebbleColor.MediumAquamarine, PebbleColor.Brass, PebbleColor.VividCerulean, ZeTimeConstants.CMD_GET_STEP_COUNT, HPlusConstants.INCOMING_CALL_STATE_DISABLED_THRESHOLD, -108, 50, -90, PebbleColor.DukeBlue, 35, 61, PebbleColor.MintGreen, XWatchService.COMMAND_ACTION_BUTTON, MakibesHR3Constants.CMD_95, 11, LiveviewConstants.MSG_GETSCREENMODE, -6, -61, HPlusConstants.CMD_SET_BLOOD, 8, HPlusConstants.DATA_VERSION1, -95, 102, 40, PebbleColor.MayGreen, 36, -78, 118, 91, -94, 73, 109, -117, -47, 37, MakibesHR3Constants.CMD_SEND_NOTIFICATION, -8, -10, 100, -122, 104, -104, 22, -44, -92, ZeTimeConstants.CMD_AUTO_HEARTRATE, PebbleColor.Green, ZeTimeConstants.CMD_HEARTRATE_ALARM_LIMITS, 101, HPlusConstants.CMD_FACTORY_RESET, MakibesHR3Constants.RPRT_SOFTWARE, 108, ZeTimeConstants.CMD_REQUEST, HPlusConstants.CMD_SET_UNITS, 80, -3, PebbleColor.Inchworm, -71, PebbleColor.CadetBlue, ZeTimeConstants.CMD_INACTIVITY_ALERT, 21, XWatchService.COMMAND_ACTIVITY_TOTALS, 87, -89, -115, -99, -124, ZeTimeConstants.CMD_SWITCH_SETTINGS, PebbleColor.KellyGreen, -85, 0, -116, ColmiR0xConstants.CMD_BIG_DATA_V2, -45, 10, -9, PebbleColor.WindsorTan, 88, 5, -72, -77, Casio2C2DSupport.FEATURE_SETTING_FOR_USER_PROFILE, 6, -48, 44, 30, ZeTimeConstants.CMD_END, PebbleColor.TiffanyBlue, 63, 15, 2, -63, -81, -67, 3, 1, 19, -118, 107, 58, MakibesHR3Constants.RPRT_BATTERY, 17, 65, 79, 103, -36, PebbleColor.LightGray, ZeTimeConstants.CMD_REMINDERS, PebbleColor.FashionMagenta, PebbleColor.Cyan, PebbleColor.MediumSpringGreen, -16, -76, -26, 115, MakibesHR3Constants.CMD_96, -84, MakibesHR3Constants.CMD_SET_PERSONAL_INFORMATION, 34, PebbleColor.LavenderIndigo, -83, HPlusConstants.CMD_SET_ALLDAY_HRM, MakibesHR3Constants.CMD_85, PebbleColor.Purple, -7, 55, -24, 28, MakibesHR3Constants.CMD_SET_SEDENTARY_REMINDER, PebbleColor.ElectricBlue, 110, 71, PebbleColor.Folly, 26, 113, 29, 41, PebbleColor.MidnightGreen, -119, ZeTimeConstants.CMD_PREAMBLE, -73, 98, 14, -86, 24, -66, 27, -4, ZeTimeConstants.CMD_GET_SLEEP_DATA, 62, 75, PebbleColor.CobaltBlue, -46, MakibesHR3Constants.CMD_SET_PHOTOGRAPH_MODE, 32, -102, PebbleColor.PictonBlue, PebbleColor.Black, -2, MakibesHR3Constants.CMD_78, -51, 90, PebbleColor.Orange, 31, PebbleColor.ScreaminGreen, -88, HPlusConstants.DATA_STATS, -120, 7, PebbleColor.BlueMoon, 49, No1F1Constants.CMD_REALTIME_STEPS, 18, 16, 89, 39, Byte.MIN_VALUE, -20, HPlusConstants.CMD_SET_WEATHER_STATE, ZeTimeConstants.CMD_CALORIES_TYPE, 81, Byte.MAX_VALUE, -87, 25, -75, 74, 13, HPlusConstants.CMD_SET_GENDER, -27, MakibesHR3Constants.CMD_SET_LOST_REMINDER, -97, MakibesHR3Constants.CMD_SET_DATE_TIME, PebbleColor.JaegerGreen, -100, -17, -96, PebbleColor.DarkCandyAppleRed, Casio2C2DSupport.FEATURE_ADVERTISE_PARAMETER_MANAGER, 77, -82, 42, PebbleColor.SunsetOrange, -80, PebbleColor.IslamicGreen, PebbleColor.BabyBlueEyes, -69, Message.MESSAGE_TRAILER, -125, ZeTimeConstants.CMD_DELETE_STEP_COUNT, ZeTimeConstants.CMD_PUSH_CALENDAR_DAY, ZeTimeConstants.CMD_GET_HEARTRATE_EXDATA, 23, 43, 4, MakibesHR3Constants.CMD_7e, -70, 119, -42, 38, PebbleColor.JazzberryJam, ColmiR0xConstants.CMD_MANUAL_HEART_RATE, 20, 99, ZeTimeConstants.CMD_DELETE_SLEEP_DATA, 33, 12, MakibesHR3Constants.RPRT_REVERSE_FIND_DEVICE};
    private static final int[] rcon = {1, 2, 4, 8, 16, 32, 64, 128, 27, 54, AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR, 216, 171, 77, HPlusWeatherCode.OVERCAST_NIGHT, 47, 94, 188, 99, 198, 151, 53, 106, 212, 179, HuaweiConstants.CryptoTags.initVector, 250, MiBandService.NOTIFY_PAIR_CANCEL, 197, 145};

    /* renamed from: T0 */
    private static final int[] f897T0 = {-1520213050, -2072216328, -1720223762, -1921287178, 234025727, -1117033514, -1318096930, 1422247313, 1345335392, 50397442, -1452841010, 2099981142, 436141799, 1658312629, -424957107, -1703512340, 1170918031, -1652391393, 1086966153, -2021818886, 368769775, -346465870, -918075506, 200339707, -324162239, 1742001331, -39673249, -357585083, -1080255453, -140204973, -1770884380, 1539358875, -1028147339, 486407649, -1366060227, 1780885068, 1513502316, 1094664062, 49805301, 1338821763, 1546925160, -190470831, 887481809, 150073849, -1821281822, 1943591083, 1395732834, 1058346282, 201589768, 1388824469, 1696801606, 1589887901, 672667696, -1583966665, 251987210, -1248159185, 151455502, 907153956, -1686077413, 1038279391, 652995533, 1764173646, -843926913, -1619692054, 453576978, -1635548387, 1949051992, 773462580, 756751158, -1301385508, -296068428, -73359269, -162377052, 1295727478, 1641469623, -827083907, 2066295122, 1055122397, 1898917726, -1752923117, -179088474, 1758581177, 0, 753790401, 1612718144, 536673507, -927878791, -312779850, -1100322092, 1187761037, -641810841, 1262041458, -565556588, -733197160, -396863312, 1255133061, 1808847035, 720367557, -441800113, 385612781, -985447546, -682799718, 1429418854, -1803188975, -817543798, 284817897, 100794884, -2122350594, -263171936, 1144798328, -1163944155, -475486133, -212774494, -22830243, -1069531008, -1970303227, -1382903233, -1130521311, 1211644016, 83228145, -541279133, -1044990345, 1977277103, 1663115586, 806359072, 452984805, 250868733, 1842533055, 1288555905, 336333848, 890442534, 804056259, -513843266, -1567123659, -867941240, 957814574, 1472513171, -223893675, -2105639172, 1195195770, -1402706744, -413311558, 723065138, -1787595802, -1604296512, -1736343271, -783331426, 2145180835, 1713513028, 2116692564, -1416589253, -2088204277, -901364084, 703524551, -742868885, 1007948840, 2044649127, -497131844, 487262998, 1994120109, 1004593371, 1446130276, 1312438900, 503974420, -615954030, 168166924, 1814307912, -463709000, 1573044895, 1859376061, -273896381, -1503501628, -1466855111, -1533700815, 937747667, -1954973198, 854058965, 1137232011, 1496790894, -1217565222, -1936880383, 1691735473, -766620004, -525751991, -1267962664, -95005012, 133494003, 636152527, -1352309302, -1904575756, -374428089, 403179536, -709182865, -2005370640, 1864705354, 1915629148, 605822008, -240736681, -944458637, 1371981463, 602466507, 2094914977, -1670089496, 555687742, -582268010, -591544991, -2037675251, -2054518257, -1871679264, 1111375484, -994724495, -1436129588, -666351472, 84083462, 32962295, 302911004, -1553899070, 1597322602, -111716434, -793134743, -1853454825, 1489093017, 656219450, -1180787161, 954327513, 335083755, -1281845205, 856756514, -1150719534, 1893325225, -1987146233, -1483434957, -1231316179, 572399164, -1836611819, 552200649, 1238290055, -11184726, 2015897680, 2061492133, -1886614525, -123625127, -2138470135, 386731290, -624967835, 837215959, -968736124, -1201116976, -1019133566, -1332111063, 1999449434, 286199582, -877612933, -61582168, -692339859, 974525996};
    private static final int[] Tinv0 = {1353184337, 1399144830, -1012656358, -1772214470, -882136261, -247096033, -1420232020, -1828461749, 1442459680, -160598355, -1854485368, 625738485, -52959921, -674551099, -2143013594, -1885117771, 1230680542, 1729870373, -1743852987, -507445667, 41234371, 317738113, -1550367091, -956705941, -413167869, -1784901099, -344298049, -631680363, 763608788, -752782248, 694804553, 1154009486, 1787413109, 2021232372, 1799248025, -579749593, -1236278850, 397248752, 1722556617, -1271214467, 407560035, -2110711067, 1613975959, 1165972322, -529046351, -2068943941, 480281086, -1809118983, 1483229296, 436028815, -2022908268, -1208452270, 601060267, -503166094, 1468997603, 715871590, 120122290, 63092015, -1703164538, -1526188077, -226023376, -1297760477, -1167457534, 1552029421, 723308426, -1833666137, -252573709, -1578997426, -839591323, -708967162, 526529745, -1963022652, -1655493068, -1604979806, 853641733, 1978398372, 971801355, -1427152832, 111112542, 1360031421, -108388034, 1023860118, -1375387939, 1186850381, -1249028975, 90031217, 1876166148, -15380384, 620468249, -1746289194, -868007799, 2006899047, -1119688528, -2004121337, 945494503, -605108103, 1191869601, -384875908, -920746760, 0, -2088337399, 1223502642, -1401941730, 1316117100, -67170563, 1446544655, 517320253, 658058550, 1691946762, 564550760, -783000677, 976107044, -1318647284, 266819475, -761860428, -1634624741, 1338359936, -1574904735, 1766553434, 370807324, 179999714, -450191168, 1138762300, 488053522, 185403662, -1379431438, -1180125651, -928440812, -2061897385, 1275557295, -1143105042, -44007517, -1624899081, -1124765092, -985962940, 880737115, 1982415755, -590994485, 1761406390, 1676797112, -891538985, 277177154, 1076008723, 538035844, 2099530373, -130171950, 288553390, 1839278535, 1261411869, -214912292, -330136051, -790380169, 1813426987, -1715900247, -95906799, 577038663, -997393240, 440397984, -668172970, -275762398, -951170681, -1043253031, -22885748, 906744984, -813566554, 685669029, 646887386, -1530942145, -459458004, 227702864, -1681105046, 1648787028, -1038905866, -390539120, 1593260334, -173030526, -1098883681, 2090061929, -1456614033, -1290656305, 999926984, -1484974064, 1852021992, 2075868123, 158869197, -199730834, 28809964, -1466282109, 1701746150, 2129067946, 147831841, -420997649, -644094022, -835293366, -737566742, -696471511, -1347247055, 824393514, 815048134, -1067015627, 935087732, -1496677636, -1328508704, 366520115, 1251476721, -136647615, 240176511, 804688151, -1915335306, 1303441219, 1414376140, -553347356, -474623586, 461924940, -1205916479, 2136040774, 82468509, 1563790337, 1937016826, 776014843, 1511876531, 1389550482, 861278441, 323475053, -1939744870, 2047648055, -1911228327, -1992551445, -299390514, 902390199, -303751967, 1018251130, 1507840668, 1064563285, 2043548696, -1086863501, -355600557, 1537932639, 342834655, -2032450440, -2114736182, 1053059257, 741614648, 1598071746, 1925389590, 203809468, -1958134744, 1100287487, 1895934009, -558691320, -1662733096, -1866377628, 1636092795, 1890988757, 1952214088, 1113045200};

    private static int shift(int r, int shift) {
        return (r >>> shift) | (r << (-shift));
    }

    private static int FFmulX(int x) {
        return ((f899m2 & x) << 1) ^ (((f898m1 & x) >>> 7) * 27);
    }

    private static int FFmulX2(int x) {
        int t0 = (f902m5 & x) << 2;
        int t1 = f901m4 & x;
        int t12 = t1 ^ (t1 >>> 1);
        return ((t12 >>> 2) ^ t0) ^ (t12 >>> 5);
    }

    private static int inv_mcol(int x) {
        int t1 = shift(x, 8) ^ x;
        int t0 = x ^ FFmulX(t1);
        int t12 = t1 ^ FFmulX2(t0);
        return t0 ^ (shift(t12, 16) ^ t12);
    }

    private static int subWord(int x) {
        return (f895S[x & 255] & 255) | ((f895S[(x >> 8) & 255] & 255) << 8) | ((f895S[(x >> 16) & 255] & 255) << 16) | (f895S[(x >> 24) & 255] << 24);
    }

    private int[][] generateWorkingKey(byte[] key, boolean forEncryption) {
        int keyLen = key.length;
        if (keyLen < 16 || keyLen > 32 || (keyLen & 7) != 0) {
            throw new IllegalArgumentException("Key length not 128/192/256 bits.");
        }
        int KC = keyLen >>> 2;
        this.ROUNDS = KC + 6;
        int colx = 0;
        int[][] W = (int[][]) Array.newInstance((Class<?>) Integer.TYPE, this.ROUNDS + 1, 4);
        int i = 8;
        int colx2 = 3;
        switch (KC) {
            case 4:
                int col0 = Pack.littleEndianToInt(key, 0);
                W[0][0] = col0;
                int col1 = Pack.littleEndianToInt(key, 4);
                W[0][1] = col1;
                int col2 = Pack.littleEndianToInt(key, 8);
                W[0][2] = col2;
                int col3 = Pack.littleEndianToInt(key, 12);
                W[0][3] = col3;
                for (int i2 = 1; i2 <= 10; i2++) {
                    int colx3 = subWord(shift(col3, 8)) ^ rcon[i2 - 1];
                    col0 ^= colx3;
                    W[i2][0] = col0;
                    col1 ^= col0;
                    W[i2][1] = col1;
                    col2 ^= col1;
                    W[i2][2] = col2;
                    col3 ^= col2;
                    W[i2][3] = col3;
                }
                break;
            case 5:
            case 7:
            default:
                throw new IllegalStateException("Should never get here");
            case 6:
                int col02 = Pack.littleEndianToInt(key, 0);
                W[0][0] = col02;
                int col12 = Pack.littleEndianToInt(key, 4);
                W[0][1] = col12;
                int col22 = Pack.littleEndianToInt(key, 8);
                W[0][2] = col22;
                int col32 = Pack.littleEndianToInt(key, 12);
                W[0][3] = col32;
                int col4 = Pack.littleEndianToInt(key, 16);
                int col5 = Pack.littleEndianToInt(key, 20);
                int i3 = 1;
                int rcon2 = 1;
                while (true) {
                    W[i3][colx] = col4;
                    W[i3][1] = col5;
                    int colx4 = subWord(shift(col5, 8)) ^ rcon2;
                    int rcon3 = rcon2 << 1;
                    int col03 = col02 ^ colx4;
                    W[i3][2] = col03;
                    int col13 = col12 ^ col03;
                    W[i3][3] = col13;
                    int col23 = col22 ^ col13;
                    W[i3 + 1][colx] = col23;
                    int col33 = col32 ^ col23;
                    W[i3 + 1][1] = col33;
                    int col42 = col4 ^ col33;
                    W[i3 + 1][2] = col42;
                    int col52 = col5 ^ col42;
                    W[i3 + 1][3] = col52;
                    int colx5 = subWord(shift(col52, 8)) ^ rcon3;
                    rcon2 = rcon3 << 1;
                    col02 = col03 ^ colx5;
                    W[i3 + 2][0] = col02;
                    col12 = col13 ^ col02;
                    W[i3 + 2][1] = col12;
                    col22 = col23 ^ col12;
                    W[i3 + 2][2] = col22;
                    col32 = col33 ^ col22;
                    W[i3 + 2][3] = col32;
                    i3 += 3;
                    if (i3 >= 13) {
                        break;
                    } else {
                        col4 = col42 ^ col32;
                        col5 = col52 ^ col4;
                        colx = 0;
                    }
                }
            case 8:
                int col04 = Pack.littleEndianToInt(key, 0);
                W[0][0] = col04;
                int col14 = Pack.littleEndianToInt(key, 4);
                W[0][1] = col14;
                int col24 = Pack.littleEndianToInt(key, 8);
                W[0][2] = col24;
                int col34 = Pack.littleEndianToInt(key, 12);
                W[0][3] = col34;
                int col43 = Pack.littleEndianToInt(key, 16);
                W[1][0] = col43;
                int col53 = Pack.littleEndianToInt(key, 20);
                W[1][1] = col53;
                int col6 = Pack.littleEndianToInt(key, 24);
                W[1][2] = col6;
                int col7 = Pack.littleEndianToInt(key, 28);
                W[1][3] = col7;
                int i4 = 2;
                int rcon4 = 1;
                while (true) {
                    int colx6 = subWord(shift(col7, i)) ^ rcon4;
                    rcon4 <<= 1;
                    col04 ^= colx6;
                    W[i4][0] = col04;
                    col14 ^= col04;
                    W[i4][1] = col14;
                    col24 ^= col14;
                    W[i4][2] = col24;
                    col34 ^= col24;
                    W[i4][colx2] = col34;
                    int i5 = i4 + 1;
                    if (i5 >= 15) {
                        break;
                    } else {
                        int colx7 = subWord(col34);
                        col43 ^= colx7;
                        W[i5][0] = col43;
                        col53 ^= col43;
                        W[i5][1] = col53;
                        col6 ^= col53;
                        W[i5][2] = col6;
                        col7 ^= col6;
                        W[i5][3] = col7;
                        i4 = i5 + 1;
                        i = 8;
                        colx2 = 3;
                    }
                }
        }
        if (!forEncryption) {
            for (int j = 1; j < this.ROUNDS; j++) {
                for (int i6 = 0; i6 < 4; i6++) {
                    W[j][i6] = inv_mcol(W[j][i6]);
                }
            }
        }
        return W;
    }

    public static MultiBlockCipher newInstance() {
        return new AESEngine();
    }

    @Override // org.bouncycastle.shaded.crypto.BlockCipher
    public void init(boolean forEncryption, CipherParameters params) {
        if (params instanceof KeyParameter) {
            this.WorkingKey = generateWorkingKey(((KeyParameter) params).getKey(), forEncryption);
            this.forEncryption = forEncryption;
            if (forEncryption) {
                this.f903s = Arrays.clone(f895S);
                return;
            } else {
                this.f903s = Arrays.clone(f896Si);
                return;
            }
        }
        throw new IllegalArgumentException("invalid parameter passed to AES init - " + params.getClass().getName());
    }

    @Override // org.bouncycastle.shaded.crypto.BlockCipher
    public String getAlgorithmName() {
        return "AES";
    }

    @Override // org.bouncycastle.shaded.crypto.BlockCipher
    public int getBlockSize() {
        return 16;
    }

    @Override // org.bouncycastle.shaded.crypto.BlockCipher
    public int processBlock(byte[] in, int inOff, byte[] out, int outOff) {
        if (this.WorkingKey == null) {
            throw new IllegalStateException("AES engine not initialised");
        }
        if (inOff > in.length - 16) {
            throw new DataLengthException("input buffer too short");
        }
        if (outOff > out.length - 16) {
            throw new OutputLengthException("output buffer too short");
        }
        if (this.forEncryption) {
            encryptBlock(in, inOff, out, outOff, this.WorkingKey);
        } else {
            decryptBlock(in, inOff, out, outOff, this.WorkingKey);
        }
        return 16;
    }

    @Override // org.bouncycastle.shaded.crypto.BlockCipher
    public void reset() {
    }

    private void encryptBlock(byte[] in, int inOff, byte[] out, int outOff, int[][] KW) {
        int r3 = Pack.littleEndianToInt(in, inOff + 0);
        int C1 = Pack.littleEndianToInt(in, inOff + 4);
        int C2 = Pack.littleEndianToInt(in, inOff + 8);
        int C3 = Pack.littleEndianToInt(in, inOff + 12);
        int t0 = KW[0][0] ^ r3;
        int r1 = 1;
        int t1 = KW[0][1] ^ C1;
        int t2 = KW[0][2] ^ C2;
        int r = 1;
        int r2 = KW[0][3] ^ C3;
        while (r < this.ROUNDS - r1) {
            int r0 = (((f897T0[t0 & 255] ^ shift(f897T0[(t1 >> 8) & 255], 24)) ^ shift(f897T0[(t2 >> 16) & 255], 16)) ^ shift(f897T0[(r2 >> 24) & 255], 8)) ^ KW[r][0];
            int r12 = (((shift(f897T0[(t2 >> 8) & 255], 24) ^ f897T0[t1 & 255]) ^ shift(f897T0[(r2 >> 16) & 255], 16)) ^ shift(f897T0[(t0 >> 24) & 255], 8)) ^ KW[r][1];
            int r22 = (((shift(f897T0[(r2 >> 8) & 255], 24) ^ f897T0[t2 & 255]) ^ shift(f897T0[(t0 >> 16) & 255], 16)) ^ shift(f897T0[(t1 >> 24) & 255], 8)) ^ KW[r][2];
            int C0 = r3;
            int C02 = t0 >> 8;
            int shift = ((shift(f897T0[C02 & 255], 24) ^ f897T0[r2 & 255]) ^ shift(f897T0[(t1 >> 16) & 255], 16)) ^ shift(f897T0[(t2 >> 24) & 255], 8);
            int r4 = r + 1;
            int r32 = shift ^ KW[r][3];
            t0 = (((f897T0[r0 & 255] ^ shift(f897T0[(r12 >> 8) & 255], 24)) ^ shift(f897T0[(r22 >> 16) & 255], 16)) ^ shift(f897T0[(r32 >> 24) & 255], 8)) ^ KW[r4][0];
            t1 = (((f897T0[r12 & 255] ^ shift(f897T0[(r22 >> 8) & 255], 24)) ^ shift(f897T0[(r32 >> 16) & 255], 16)) ^ shift(f897T0[(r0 >> 24) & 255], 8)) ^ KW[r4][1];
            t2 = (((f897T0[r22 & 255] ^ shift(f897T0[(r32 >> 8) & 255], 24)) ^ shift(f897T0[(r0 >> 16) & 255], 16)) ^ shift(f897T0[(r12 >> 24) & 255], 8)) ^ KW[r4][2];
            int r33 = (((f897T0[r32 & 255] ^ shift(f897T0[(r0 >> 8) & 255], 24)) ^ shift(f897T0[(r12 >> 16) & 255], 16)) ^ shift(f897T0[(r22 >> 24) & 255], 8)) ^ KW[r4][3];
            r = r4 + 1;
            r1 = 1;
            r2 = r33;
            r3 = C0;
        }
        int r02 = (((f897T0[t0 & 255] ^ shift(f897T0[(t1 >> 8) & 255], 24)) ^ shift(f897T0[(t2 >> 16) & 255], 16)) ^ shift(f897T0[(r2 >> 24) & 255], 8)) ^ KW[r][0];
        int r13 = (((f897T0[t1 & 255] ^ shift(f897T0[(t2 >> 8) & 255], 24)) ^ shift(f897T0[(r2 >> 16) & 255], 16)) ^ shift(f897T0[(t0 >> 24) & 255], 8)) ^ KW[r][1];
        int r23 = (((f897T0[t2 & 255] ^ shift(f897T0[(r2 >> 8) & 255], 24)) ^ shift(f897T0[(t0 >> 16) & 255], 16)) ^ shift(f897T0[(t1 >> 24) & 255], 8)) ^ KW[r][2];
        int r5 = r + 1;
        int r34 = (((f897T0[r2 & 255] ^ shift(f897T0[(t0 >> 8) & 255], 24)) ^ shift(f897T0[(t1 >> 16) & 255], 16)) ^ shift(f897T0[(t2 >> 24) & 255], 8)) ^ KW[r][3];
        int C03 = ((((f895S[r02 & 255] & 255) ^ ((f895S[(r13 >> 8) & 255] & 255) << 8)) ^ ((this.f903s[(r23 >> 16) & 255] & 255) << 16)) ^ (this.f903s[(r34 >> 24) & 255] << 24)) ^ KW[r5][0];
        int C12 = r23 >> 8;
        int C13 = (((((f895S[C12 & 255] & 255) << 8) ^ (this.f903s[r13 & 255] & 255)) ^ ((f895S[(r34 >> 16) & 255] & 255) << 16)) ^ (this.f903s[(r02 >> 24) & 255] << 24)) ^ KW[r5][1];
        int C22 = r34 >> 8;
        int C23 = (((((f895S[C22 & 255] & 255) << 8) ^ (this.f903s[r23 & 255] & 255)) ^ ((f895S[(r02 >> 16) & 255] & 255) << 16)) ^ (f895S[(r13 >> 24) & 255] << 24)) ^ KW[r5][2];
        int C32 = r02 >> 8;
        int C33 = (((((this.f903s[C32 & 255] & 255) << 8) ^ (this.f903s[r34 & 255] & 255)) ^ ((this.f903s[(r13 >> 16) & 255] & 255) << 16)) ^ (f895S[(r23 >> 24) & 255] << 24)) ^ KW[r5][3];
        Pack.intToLittleEndian(C03, out, outOff + 0);
        Pack.intToLittleEndian(C13, out, outOff + 4);
        Pack.intToLittleEndian(C23, out, outOff + 8);
        Pack.intToLittleEndian(C33, out, outOff + 12);
    }

    private void decryptBlock(byte[] in, int inOff, byte[] out, int outOff, int[][] KW) {
        int r3 = Pack.littleEndianToInt(in, inOff + 0);
        int C1 = Pack.littleEndianToInt(in, inOff + 4);
        int C2 = Pack.littleEndianToInt(in, inOff + 8);
        int C3 = Pack.littleEndianToInt(in, inOff + 12);
        int t0 = KW[this.ROUNDS][0] ^ r3;
        int r1 = 1;
        int t1 = KW[this.ROUNDS][1] ^ C1;
        int t2 = KW[this.ROUNDS][2] ^ C2;
        int r = this.ROUNDS - 1;
        int r2 = KW[this.ROUNDS][3] ^ C3;
        while (r > r1) {
            int r0 = (((shift(Tinv0[(r2 >> 8) & 255], 24) ^ Tinv0[t0 & 255]) ^ shift(Tinv0[(t2 >> 16) & 255], 16)) ^ shift(Tinv0[(t1 >> 24) & 255], 8)) ^ KW[r][0];
            int r12 = (((Tinv0[t1 & 255] ^ shift(Tinv0[(t0 >> 8) & 255], 24)) ^ shift(Tinv0[(r2 >> 16) & 255], 16)) ^ shift(Tinv0[(t2 >> 24) & 255], 8)) ^ KW[r][1];
            int r22 = (((shift(Tinv0[(t1 >> 8) & 255], 24) ^ Tinv0[t2 & 255]) ^ shift(Tinv0[(t0 >> 16) & 255], 16)) ^ shift(Tinv0[(r2 >> 24) & 255], 8)) ^ KW[r][2];
            int C0 = r3;
            int C02 = t2 >> 8;
            int r4 = r - 1;
            int r32 = (((shift(Tinv0[C02 & 255], 24) ^ Tinv0[r2 & 255]) ^ shift(Tinv0[(t1 >> 16) & 255], 16)) ^ shift(Tinv0[(t0 >> 24) & 255], 8)) ^ KW[r][3];
            t0 = (((Tinv0[r0 & 255] ^ shift(Tinv0[(r32 >> 8) & 255], 24)) ^ shift(Tinv0[(r22 >> 16) & 255], 16)) ^ shift(Tinv0[(r12 >> 24) & 255], 8)) ^ KW[r4][0];
            t1 = (((Tinv0[r12 & 255] ^ shift(Tinv0[(r0 >> 8) & 255], 24)) ^ shift(Tinv0[(r32 >> 16) & 255], 16)) ^ shift(Tinv0[(r22 >> 24) & 255], 8)) ^ KW[r4][1];
            t2 = (((Tinv0[r22 & 255] ^ shift(Tinv0[(r12 >> 8) & 255], 24)) ^ shift(Tinv0[(r0 >> 16) & 255], 16)) ^ shift(Tinv0[(r32 >> 24) & 255], 8)) ^ KW[r4][2];
            int r33 = (((Tinv0[r32 & 255] ^ shift(Tinv0[(r22 >> 8) & 255], 24)) ^ shift(Tinv0[(r12 >> 16) & 255], 16)) ^ shift(Tinv0[(r0 >> 24) & 255], 8)) ^ KW[r4][3];
            r = r4 - 1;
            r1 = 1;
            r2 = r33;
            r3 = C0;
        }
        int r02 = (((Tinv0[t0 & 255] ^ shift(Tinv0[(r2 >> 8) & 255], 24)) ^ shift(Tinv0[(t2 >> 16) & 255], 16)) ^ shift(Tinv0[(t1 >> 24) & 255], 8)) ^ KW[r][0];
        int r13 = (((Tinv0[t1 & 255] ^ shift(Tinv0[(t0 >> 8) & 255], 24)) ^ shift(Tinv0[(r2 >> 16) & 255], 16)) ^ shift(Tinv0[(t2 >> 24) & 255], 8)) ^ KW[r][1];
        int r23 = (((Tinv0[t2 & 255] ^ shift(Tinv0[(t1 >> 8) & 255], 24)) ^ shift(Tinv0[(t0 >> 16) & 255], 16)) ^ shift(Tinv0[(r2 >> 24) & 255], 8)) ^ KW[r][2];
        int r34 = (((Tinv0[r2 & 255] ^ shift(Tinv0[(t2 >> 8) & 255], 24)) ^ shift(Tinv0[(t1 >> 16) & 255], 16)) ^ shift(Tinv0[(t0 >> 24) & 255], 8)) ^ KW[r][3];
        int C03 = ((((f896Si[r02 & 255] & 255) ^ ((this.f903s[(r34 >> 8) & 255] & 255) << 8)) ^ ((this.f903s[(r23 >> 16) & 255] & 255) << 16)) ^ (f896Si[(r13 >> 24) & 255] << 24)) ^ KW[0][0];
        int C12 = r02 >> 8;
        int C13 = (((((this.f903s[C12 & 255] & 255) << 8) ^ (this.f903s[r13 & 255] & 255)) ^ ((f896Si[(r34 >> 16) & 255] & 255) << 16)) ^ (this.f903s[(r23 >> 24) & 255] << 24)) ^ KW[0][1];
        int C22 = r13 >> 8;
        int C23 = (((((f896Si[C22 & 255] & 255) << 8) ^ (this.f903s[r23 & 255] & 255)) ^ ((f896Si[(r02 >> 16) & 255] & 255) << 16)) ^ (this.f903s[(r34 >> 24) & 255] << 24)) ^ KW[0][2];
        int C32 = r23 >> 8;
        int C33 = (((((this.f903s[C32 & 255] & 255) << 8) ^ (f896Si[r34 & 255] & 255)) ^ ((this.f903s[(r13 >> 16) & 255] & 255) << 16)) ^ (this.f903s[(r02 >> 24) & 255] << 24)) ^ KW[0][3];
        Pack.intToLittleEndian(C03, out, outOff + 0);
        Pack.intToLittleEndian(C13, out, outOff + 4);
        Pack.intToLittleEndian(C23, out, outOff + 8);
        Pack.intToLittleEndian(C33, out, outOff + 12);
    }

    private int bitsOfSecurity() {
        if (this.WorkingKey == null) {
            return 256;
        }
        return (this.WorkingKey.length - 7) << 5;
    }
}
