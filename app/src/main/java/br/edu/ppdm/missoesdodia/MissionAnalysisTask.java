package br.edu.ppdm.missoesdodia;

import android.os.AsyncTask;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.util.List;

@SuppressWarnings("deprecation")
public class MissionAnalysisTask extends AsyncTask<Void, Integer, MissionReport> {
    public interface Listener {
        void onAnalysisStarted();

        void onAnalysisProgress(int progress);

        void onAnalysisFinished(MissionReport report);
    }

    private final MissionRepository repository;
    private final WeakReference<Listener> listenerReference;

    public MissionAnalysisTask(MissionRepository repository, Listener listener) {
        this.repository = repository;
        this.listenerReference = new WeakReference<>(listener);
    }

    @Override
    protected void onPreExecute() {
        Listener listener = listenerReference.get();
        if (listener != null) {
            listener.onAnalysisStarted();
        }
    }

    @Override
    protected MissionReport doInBackground(Void... voids) {
        List<Mission> missions = repository.getAllMissions(AppConstants.SORT_RECENT);
        int total = missions.size();
        int pending = 0;
        int completed = 0;
        int criticalPending = 0;
        String highlightedMission = null;

        if (missions.isEmpty()) {
            publishProgress(100);
            SystemClock.sleep(150L);
            return new MissionReport(0, 0, 0, 0, "Nenhuma missao pendente");
        }

        publishProgress(15);
        SystemClock.sleep(120L);

        for (int i = 0; i < missions.size(); i++) {
            if (isCancelled()) {
                return null;
            }

            Mission mission = missions.get(i);
            if (mission.isCompleted()) {
                completed++;
            } else {
                pending++;
                if (mission.getPriority() == Mission.PRIORITY_HIGH) {
                    criticalPending++;
                }
                if (highlightedMission == null) {
                    highlightedMission = mission.getTitle();
                }
            }

            int progress = 20 + (int) (((i + 1) / (float) missions.size()) * 80);
            publishProgress(progress);
            SystemClock.sleep(90L);
        }

        if (highlightedMission == null) {
            highlightedMission = "Todas as missoes foram concluidas";
        }

        return new MissionReport(total, pending, completed, criticalPending, highlightedMission);
    }

    @Override
    protected void onProgressUpdate(Integer... values) {
        Listener listener = listenerReference.get();
        if (listener != null && values.length > 0) {
            listener.onAnalysisProgress(values[0]);
        }
    }

    @Override
    protected void onPostExecute(MissionReport report) {
        Listener listener = listenerReference.get();
        if (listener != null) {
            listener.onAnalysisFinished(report);
        }
    }

    @Override
    protected void onCancelled() {
        Listener listener = listenerReference.get();
        if (listener != null) {
            listener.onAnalysisFinished(null);
        }
    }
}

