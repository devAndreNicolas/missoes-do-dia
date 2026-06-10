package br.edu.ppdm.missoesdodia;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

public class MissionPulseService extends Service {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private MissionRepository repository;
    private boolean running;

    private final Runnable pulseRunnable = new Runnable() {
        @Override
        public void run() {
            sendPulse();
            if (running) {
                handler.postDelayed(this, AppConstants.PULSE_INTERVAL_MS);
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        repository = MissionRepository.getInstance(getApplicationContext());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!running) {
            running = true;
            handler.post(pulseRunnable);
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        handler.removeCallbacks(pulseRunnable);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void sendPulse() {
        Intent pulseIntent = new Intent(AppConstants.ACTION_PULSE_UPDATE);
        pulseIntent.setPackage(getPackageName());
        pulseIntent.putExtra("total", repository.countAll());
        pulseIntent.putExtra("pending", repository.countPending());
        pulseIntent.putExtra("completed", repository.countCompleted());
        pulseIntent.putExtra("critical", repository.countCriticalPending());
        pulseIntent.putExtra("highlight", repository.getTopPendingMissionTitle());
        pulseIntent.putExtra("generatedAt", System.currentTimeMillis());
        sendBroadcast(pulseIntent);
    }
}