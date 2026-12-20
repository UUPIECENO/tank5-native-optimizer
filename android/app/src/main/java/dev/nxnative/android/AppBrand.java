package dev.nxnative.android;

/** Product identity for the dedicated 8849 TANK 5 build. */
final class AppBrand {
    private static final String TANK5_SUFFIX = ".tank5";

    private AppBrand() {}

    static boolean isTank5() {
        String id = BuildConfig.APPLICATION_ID;
        return id != null && id.endsWith(TANK5_SUFFIX);
    }

    static String title() {
        return isTank5() ? "TANK5 原生最佳化器" : "Valhall Native";
    }

    static String about() {
        if (!isTank5()) {
            return !BuildConfig.NX_PEANUTS_ID.isEmpty()
                    ? "Valhall Native is a Mali-focused fork of Peanuts Native and Banana Native by moceure (GPL-3.0), based on nxnative by seedds. Not affiliated with Arm Ltd. Companions run on the Eden Duo runtime. LSFG from Eden (GPL-3.0)."
                    : "Based on nxnative by seedds. LSFG from Eden (GPL-3.0).";
        }
        if (I18n.isZhTW()) {
            return "TANK5 原生最佳化器是針對 8849 TANK 5（Dimensity 9400e／Immortalis-G720）打造的專用版本。"
                    + "本程式以 Valhall Native 為基礎，整合 Peanuts Native、Banana Native 與 nxnative 的開源成果。"
                    + "依各上游元件適用的 GPL-3.0／MIT 等授權散布。"
                    + "本專案與 8849、MediaTek、Arm、Nintendo 均無隸屬關係；不包含遊戲、金鑰或韌體。";
        }
        return "TANK5 Native Optimizer is a device-focused build for the 8849 TANK 5 (Dimensity 9400e / Immortalis-G720). "
                + "It is based on Valhall Native and incorporates open-source work from Peanuts Native, Banana Native and nxnative, "
                + "under the applicable GPL-3.0 / MIT licenses. Not affiliated with 8849, MediaTek, Arm or Nintendo. "
                + "No games, keys or firmware are included.";
    }
}
