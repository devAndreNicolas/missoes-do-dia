package br.edu.ppdm.missoesdodia;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class MissionSignalReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        PreferencesManager preferencesManager = new PreferencesManager(context.getApplicationContext());
        long receivedAt = System.currentTimeMillis();
        preferencesManager.setLastSignalAt(receivedAt);

        if (preferencesManager.isAutoRadarEnabled()) {
            context.startService(new Intent(context, MissionPulseService.class));
        }

        Intent appliedIntent = new Intent(AppConstants.ACTION_SIGNAL_APPLIED);
        appliedIntent.setPackage(context.getPackageName());
        appliedIntent.putExtra("receivedAt", receivedAt);
        context.sendBroadcast(appliedIntent);
    }
}
