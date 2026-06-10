package br.edu.ppdm.missoesdodia;

import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import br.edu.ppdm.missoesdodia.databinding.ActivityMainBinding;
import br.edu.ppdm.missoesdodia.databinding.ItemMissionBinding;

@SuppressWarnings("deprecation")
public class MainActivity extends AppCompatActivity implements MissionAnalysisTask.Listener {
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", new Locale("pt", "BR"));

    private ActivityMainBinding binding;
    private MissionRepository repository;
    private PreferencesManager preferencesManager;

    private Long editingMissionId;
    private boolean serviceActive;
    private boolean receiverRegistered;

    private MissionAnalysisTask analysisTask;
    private BroadcastReceiver uiRefreshReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = MissionRepository.getInstance(getApplicationContext());
        preferencesManager = new PreferencesManager(getApplicationContext());

        setupSpinners();
        restorePreferences();
        setupUiReceiver();
        setupListeners();
        refreshAllUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        registerUiReceiver();
    }

    @Override
    protected void onStop() {
        if (receiverRegistered) {
            unregisterReceiver(uiRefreshReceiver);
            receiverRegistered = false;
        }
        super.onStop();
    }

    @Override
    protected void onPause() {
        persistPreferences();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (analysisTask != null) {
            analysisTask.cancel(true);
        }
        super.onDestroy();
    }

    @Override
    public void onAnalysisStarted() {
        binding.analysisProgressBar.setProgress(0);
        binding.analysisReportText.setText("Analisando missoes no AsyncTask...");
        binding.analyzeButton.setEnabled(false);
    }

    @Override
    public void onAnalysisProgress(int progress) {
        binding.analysisProgressBar.setProgress(progress);
    }

    @Override
    public void onAnalysisFinished(MissionReport report) {
        analysisTask = null;
        binding.analyzeButton.setEnabled(true);

        if (report == null) {
            binding.analysisReportText.setText("Analise cancelada.");
            return;
        }

        String analysisText = "Relatorio: " + report.getTotal() + " missoes | "
                + report.getPending() + " pendentes | "
                + report.getCompleted() + " concluidas | "
                + report.getCriticalPending() + " criticas | foco: "
                + report.getHighlightedMission();
        binding.analysisReportText.setText(analysisText);
        binding.analysisProgressBar.setProgress(100);
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.sort_options,
                android.R.layout.simple_spinner_item
        );
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.sortSpinner.setAdapter(sortAdapter);

        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.priority_options,
                android.R.layout.simple_spinner_item
        );
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.prioritySpinner.setAdapter(priorityAdapter);
        binding.prioritySpinner.setSelection(0);
    }

    private void restorePreferences() {
        binding.operatorNameInput.setText(preferencesManager.getOperatorName());
        binding.sortSpinner.setSelection(preferencesManager.getSortMode());
        binding.autoRadarSwitch.setChecked(preferencesManager.isAutoRadarEnabled());
        binding.analysisReportText.setText("Relatorio rapido ainda nao executado.");
    }

    private void setupListeners() {
        binding.saveMissionButton.setOnClickListener(view -> saveMission());
        binding.clearFormButton.setOnClickListener(view -> clearForm());
        binding.sendSignalButton.setOnClickListener(view -> dispatchSignal());
        binding.toggleServiceButton.setOnClickListener(view -> toggleRadar());
        binding.analyzeButton.setOnClickListener(view -> runAnalysis());

        binding.sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                preferencesManager.setSortMode(position);
                refreshMissionList();
                refreshSummary();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        binding.autoRadarSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferencesManager.setAutoRadarEnabled(isChecked);
            updateStatusBanner(isChecked
                    ? "Radar automatico sera acionado quando um sinal chegar."
                    : "Radar automatico desligado. O Service so roda manualmente.");
        });
    }

    private void setupUiReceiver() {
        uiRefreshReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(android.content.Context context, Intent intent) {
                String action = intent.getAction();
                if (AppConstants.ACTION_PULSE_UPDATE.equals(action)) {
                    serviceActive = true;
                    refreshRadarButton();
                    long generatedAt = intent.getLongExtra("generatedAt", 0L);
                    String highlight = intent.getStringExtra("highlight");
                    updateStatusBanner("Service varreu a base as "
                            + formatTimestamp(generatedAt)
                            + ". Proxima missao em destaque: "
                            + safeText(highlight, "nenhuma"));
                    refreshSummary();
                } else if (AppConstants.ACTION_SIGNAL_APPLIED.equals(action)) {
                    long receivedAt = intent.getLongExtra("receivedAt", 0L);
                    updateStatusBanner("BroadcastReceiver confirmou o sinal as "
                            + formatTimestamp(receivedAt) + ".");
                    refreshSummary();
                }
            }
        };
    }

    private void registerUiReceiver() {
        if (receiverRegistered) {
            return;
        }

        IntentFilter filter = new IntentFilter();
        filter.addAction(AppConstants.ACTION_PULSE_UPDATE);
        filter.addAction(AppConstants.ACTION_SIGNAL_APPLIED);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(uiRefreshReceiver, filter, RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(uiRefreshReceiver, filter);
        }
        receiverRegistered = true;
    }

    private void saveMission() {
        String title = binding.missionTitleInput.getText().toString().trim();
        String description = binding.missionDescriptionInput.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(description)) {
            showMessage("Preencha titulo e descricao.");
            return;
        }

        Mission mission;
        boolean updating = editingMissionId != null;

        if (updating) {
            mission = repository.getMission(editingMissionId);
            if (mission == null) {
                editingMissionId = null;
                showMessage("A missao em edicao nao foi encontrada.");
                return;
            }
        } else {
            mission = new Mission();
            mission.setStatus(AppConstants.STATUS_PENDING);
        }

        mission.setTitle(title);
        mission.setDescription(description);
        mission.setPriority(resolvePriorityFromSelection(binding.prioritySpinner.getSelectedItemPosition()));

        boolean success;
        if (updating) {
            success = repository.updateMission(mission);
        } else {
            success = repository.createMission(mission) != -1L;
        }

        if (!success) {
            showMessage("Nao foi possivel salvar a missao.");
            return;
        }

        clearForm();
        refreshAllUi();
        updateStatusBanner(updating
                ? "Missao atualizada com sucesso."
                : "Nova missao registrada na central.");
    }

    private void clearForm() {
        editingMissionId = null;
        binding.missionTitleInput.setText("");
        binding.missionDescriptionInput.setText("");
        binding.prioritySpinner.setSelection(0);
        binding.saveMissionButton.setText(R.string.action_save);
    }

    private void dispatchSignal() {
        Intent signalIntent = new Intent(AppConstants.ACTION_MISSION_SIGNAL);
        signalIntent.setClass(this, MissionSignalReceiver.class);
        sendBroadcast(signalIntent);
        updateStatusBanner("Sinal manual enviado. Aguardando retorno do BroadcastReceiver.");
    }

    private void toggleRadar() {
        Intent serviceIntent = new Intent(this, MissionPulseService.class);
        if (serviceActive) {
            stopService(serviceIntent);
            serviceActive = false;
            updateStatusBanner("Radar manual desligado.");
        } else {
            startService(serviceIntent);
            serviceActive = true;
            updateStatusBanner("Radar manual ativo. O Service vai emitir pulsos periodicos.");
        }
        refreshRadarButton();
    }

    private void runAnalysis() {
        if (analysisTask != null && analysisTask.getStatus() != AsyncTask.Status.FINISHED) {
            showMessage("Ja existe uma analise em execucao.");
            return;
        }

        analysisTask = new MissionAnalysisTask(repository, this);
        analysisTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    private void refreshAllUi() {
        refreshMissionList();
        refreshSummary();
        refreshRadarButton();
    }

    private void refreshMissionList() {
        List<Mission> missions = repository.getAllMissions(preferencesManager.getSortMode());
        binding.missionListContainer.removeAllViews();
        binding.emptyStateText.setVisibility(missions.isEmpty() ? View.VISIBLE : View.GONE);

        for (Mission mission : missions) {
            ItemMissionBinding itemBinding = ItemMissionBinding.inflate(
                    getLayoutInflater(),
                    binding.missionListContainer,
                    false
            );

            itemBinding.missionItemTitleText.setText(mission.getTitle());
            itemBinding.missionItemMetaText.setText(buildMissionMeta(mission));
            itemBinding.missionItemDescriptionText.setText(mission.getDescription());
            itemBinding.toggleMissionStatusButton.setText(
                    mission.isCompleted() ? R.string.action_reopen : R.string.action_complete
            );
            itemBinding.getRoot().setAlpha(mission.isCompleted() ? 0.7f : 1f);

            itemBinding.editMissionButton.setOnClickListener(view -> beginEdit(mission));
            itemBinding.toggleMissionStatusButton.setOnClickListener(
                    view -> toggleMissionStatus(mission.getId())
            );
            itemBinding.deleteMissionButton.setOnClickListener(
                    view -> deleteMission(mission.getId())
            );

            binding.missionListContainer.addView(itemBinding.getRoot());
        }
    }

    private void refreshSummary() {
        String operatorName = binding.operatorNameInput.getText().toString().trim();
        if (TextUtils.isEmpty(operatorName)) {
            operatorName = safeText(preferencesManager.getOperatorName(), "Operador");
        }

        int total = repository.countAll();
        int pending = repository.countPending();
        int completed = repository.countCompleted();
        int critical = repository.countCriticalPending();

        String summary = "Operador: " + operatorName
                + " | Total: " + total
                + " | Pendentes: " + pending
                + " | Concluidas: " + completed
                + " | Criticas: " + critical;
        binding.summaryText.setText(summary);

        long lastSignalAt = preferencesManager.getLastSignalAt();
        if (lastSignalAt == 0L) {
            binding.lastSignalText.setText("Ultimo sinal: nenhum broadcast recebido ainda.");
        } else {
            binding.lastSignalText.setText("Ultimo sinal confirmado em "
                    + formatTimestamp(lastSignalAt));
        }
    }

    private void refreshRadarButton() {
        binding.toggleServiceButton.setText(
                serviceActive ? R.string.action_stop_radar : R.string.action_start_radar
        );
    }

    private void beginEdit(Mission mission) {
        editingMissionId = mission.getId();
        binding.missionTitleInput.setText(mission.getTitle());
        binding.missionDescriptionInput.setText(mission.getDescription());
        binding.prioritySpinner.setSelection(resolveSelectionFromPriority(mission.getPriority()));
        binding.saveMissionButton.setText(R.string.action_update);
        updateStatusBanner("Modo de edicao ativado para a missao: " + mission.getTitle());
    }

    private void toggleMissionStatus(long missionId) {
        if (repository.toggleMissionStatus(missionId)) {
            refreshAllUi();
            updateStatusBanner("Status da missao alternado.");
        } else {
            showMessage("Nao foi possivel atualizar o status.");
        }
    }

    private void deleteMission(long missionId) {
        if (repository.deleteMission(missionId)) {
            if (editingMissionId != null && editingMissionId == missionId) {
                clearForm();
            }
            refreshAllUi();
            updateStatusBanner("Missao removida da central.");
        } else {
            showMessage("Nao foi possivel excluir a missao.");
        }
    }

    private void persistPreferences() {
        String operatorName = binding.operatorNameInput.getText().toString().trim();
        preferencesManager.setOperatorName(TextUtils.isEmpty(operatorName) ? "Operador" : operatorName);
        preferencesManager.setSortMode(binding.sortSpinner.getSelectedItemPosition());
        preferencesManager.setAutoRadarEnabled(binding.autoRadarSwitch.isChecked());
    }

    private String buildMissionMeta(Mission mission) {
        String status = mission.isCompleted() ? "Concluida" : "Pendente";
        return "Status: " + status
                + " | Prioridade: " + mission.getPriorityLabel()
                + " | Atualizada: " + formatTimestamp(mission.getUpdatedAt());
    }

    private int resolvePriorityFromSelection(int position) {
        switch (position) {
            case 1:
                return Mission.PRIORITY_MEDIUM;
            case 2:
                return Mission.PRIORITY_LOW;
            case 0:
            default:
                return Mission.PRIORITY_HIGH;
        }
    }

    private int resolveSelectionFromPriority(int priority) {
        switch (priority) {
            case Mission.PRIORITY_MEDIUM:
                return 1;
            case Mission.PRIORITY_LOW:
                return 2;
            case Mission.PRIORITY_HIGH:
            default:
                return 0;
        }
    }

    private void updateStatusBanner(String text) {
        binding.statusBannerText.setText(text);
    }

    private String formatTimestamp(long timestamp) {
        if (timestamp <= 0L) {
            return "--";
        }
        return dateFormat.format(new Date(timestamp));
    }

    private String safeText(String value, String fallback) {
        return TextUtils.isEmpty(value) ? fallback : value;
    }

    private void showMessage(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
