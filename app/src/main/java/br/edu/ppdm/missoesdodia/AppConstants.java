package br.edu.ppdm.missoesdodia;

public final class AppConstants {
    public static final String ACTION_MISSION_SIGNAL =
            "br.edu.ppdm.missoesdodia.ACTION_MISSION_SIGNAL";
    public static final String ACTION_SIGNAL_APPLIED =
            "br.edu.ppdm.missoesdodia.ACTION_SIGNAL_APPLIED";
    public static final String ACTION_PULSE_UPDATE =
            "br.edu.ppdm.missoesdodia.ACTION_PULSE_UPDATE";

    public static final String PREFS_NAME = "mission_control_prefs";
    public static final String PREF_OPERATOR_NAME = "operator_name";
    public static final String PREF_SORT_MODE = "sort_mode";
    public static final String PREF_AUTO_RADAR = "auto_radar";
    public static final String PREF_LAST_SIGNAL_AT = "last_signal_at";

    public static final int SORT_RECENT = 0;
    public static final int SORT_PRIORITY = 1;
    public static final int SORT_STATUS = 2;

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_COMPLETED = "COMPLETED";

    public static final long PULSE_INTERVAL_MS = 8000L;

    private AppConstants() {
    }
}

