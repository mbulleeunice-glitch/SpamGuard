package com.supptic.spamguard.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.supptic.spamguard.R;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.network.RetrofitClient;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

public class MainActivity extends AppCompatActivity {

    private AnalyseViewModel viewModel;
    private TextInputLayout tilMessage;
    private MaterialButton btnAnalyser;
    private LinearProgressIndicator progress;
    private MaterialCardView cardResultat;
    private Chip chipServeur;
    private TextView tvTempsReponse;

    private long debutAnalyseMs = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tilMessage = findViewById(R.id.tilMessage);
        btnAnalyser = findViewById(R.id.btnAnalyser);
        progress = findViewById(R.id.progress);
        cardResultat = findViewById(R.id.cardResultat);
        chipServeur = findViewById(R.id.chipServeur);
        tvTempsReponse = findViewById(R.id.tvTempsReponse);

        // Menu Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_historique) {
                startActivity(new Intent(this, HistoriqueActivity.class));
                return true;
            } else if (id == R.id.action_modele) {
                startActivity(new Intent(this, ModeleActivity.class));
                return true;
            } else if (id == R.id.action_changer_serveur) {
                afficherDialogChangerServeur();
                return true;
            }
            return false;
        });

        // Paste button
        findViewById(R.id.btnColler).setOnClickListener(v -> collerDepuisPressePapiers());

        // Chips examples
        findViewById(R.id.chipArnaque).setOnClickListener(v -> {
            if (tilMessage.getEditText() != null) {
                tilMessage.getEditText().setText(R.string.texte_exemple_arnaque);
            }
        });
        findViewById(R.id.chipNormal).setOnClickListener(v -> {
            if (tilMessage.getEditText() != null) {
                tilMessage.getEditText().setText(R.string.texte_exemple_normal);
            }
        });

        // Chip Server Check Click
        chipServeur.setOnClickListener(v -> viewModel.verifierServeur());

        // ViewModel
        viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);

        // Observer Server Status (Partie C)
        viewModel.getEtatServeur().observe(this, resultat -> {
            switch (resultat.etat) {
                case CHARGEMENT:
                    chipServeur.setText(R.string.serveur_verification);
                    chipServeur.setChipBackgroundColor(ColorStateList.valueOf(
                            ContextCompat.getColor(this, R.color.on_primary_20)));
                    break;
                case SUCCES:
                    boolean ok = resultat.donnees != null && resultat.donnees.isOk();
                    chipServeur.setText(ok ? R.string.serveur_en_ligne : R.string.serveur_hors_ligne);
                    chipServeur.setChipBackgroundColor(ColorStateList.valueOf(
                            ContextCompat.getColor(this, ok ? R.color.safe : R.color.danger)));
                    break;
                case ERREUR:
                    chipServeur.setText(R.string.serveur_hors_ligne);
                    chipServeur.setChipBackgroundColor(ColorStateList.valueOf(
                            ContextCompat.getColor(this, R.color.danger)));
                    break;
            }
        });

        // Observer Analysis
        viewModel.getAnalyse().observe(this, resultat -> {
            switch (resultat.etat) {
                case CHARGEMENT:
                    progress.setVisibility(View.VISIBLE);
                    btnAnalyser.setEnabled(false);
                    break;
                case SUCCES:
                    long dureeMs = System.currentTimeMillis() - debutAnalyseMs;
                    progress.setVisibility(View.GONE);
                    btnAnalyser.setEnabled(true);
                    afficherResultat(resultat.donnees, dureeMs);
                    break;
                case ERREUR:
                    progress.setVisibility(View.GONE);
                    btnAnalyser.setEnabled(true);
                    tvTempsReponse.setVisibility(View.GONE);
                    Snackbar.make(findViewById(R.id.racine), resultat.message, Snackbar.LENGTH_LONG)
                            .setAction(R.string.reessayer, v -> lancerAnalyse())
                            .show();
                    break;
            }
        });

        btnAnalyser.setOnClickListener(v -> lancerAnalyse());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.verifierServeur();
        }
    }

    private void lancerAnalyse() {
        if (tilMessage.getEditText() == null) return;
        String texte = tilMessage.getEditText().getText().toString().trim();
        if (texte.isEmpty()) {
            tilMessage.setError(getString(R.string.erreur_vide));
            return;
        }
        tilMessage.setError(null);
        cacherClavier();
        debutAnalyseMs = System.currentTimeMillis();
        viewModel.analyser(texte);
    }

    private void afficherResultat(ReponseAnalyse r, long dureeMs) {
        if (r == null) return;
        boolean spam = r.isSpam();
        int couleur = ContextCompat.getColor(this, spam ? R.color.danger : R.color.safe);
        int fond = ContextCompat.getColor(this, spam ? R.color.danger_container : R.color.safe_container);

        cardResultat.setCardBackgroundColor(fond);
        cardResultat.setStrokeColor(couleur);

        ImageView ivVerdict = findViewById(R.id.ivVerdict);
        ivVerdict.setImageResource(spam ? R.drawable.ic_dangerous : R.drawable.ic_check_circle);
        ivVerdict.setBackgroundTintList(ColorStateList.valueOf(couleur));
        ImageViewCompat.setImageTintList(ivVerdict,
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.on_primary)));

        TextView tvVerdict = findViewById(R.id.tvVerdict);
        tvVerdict.setText(spam ? R.string.verdict_spam : R.string.verdict_fiable);
        tvVerdict.setTextColor(couleur);
        ((TextView) findViewById(R.id.tvConfiance))
                .setText(getString(R.string.confiance_format, r.getConfiance()));
        ((TextView) findViewById(R.id.tvConseil))
                .setText(spam ? R.string.conseil_spam : R.string.conseil_fiable);

        LinearProgressIndicator barre = findViewById(R.id.barreConfiance);
        barre.setIndicatorColor(couleur);
        barre.setProgressCompat(0, false);
        barre.setProgressCompat(r.getConfiance(), true);

        // Bonus 1: Response time display
        if (dureeMs > 0) {
            tvTempsReponse.setText(getString(R.string.temps_reponse_format, dureeMs));
            tvTempsReponse.setVisibility(View.VISIBLE);
        } else {
            tvTempsReponse.setVisibility(View.GONE);
        }

        cardResultat.setVisibility(View.VISIBLE);
        cardResultat.setAlpha(0f);
        cardResultat.setTranslationY(48f);
        cardResultat.animate().alpha(1f).translationY(0f).setDuration(350).start();

        NestedScrollView scroll = findViewById(R.id.scroll);
        scroll.post(() -> scroll.smoothScrollTo(0, cardResultat.getTop()));
    }

    private void collerDepuisPressePapiers() {
        ClipboardManager cm = getSystemService(ClipboardManager.class);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
            ClipData.Item item = cm.getPrimaryClip().getItemAt(0);
            if (tilMessage.getEditText() != null) {
                tilMessage.getEditText().setText(item.coerceToText(this));
            }
        } else {
            Snackbar.make(findViewById(R.id.racine), R.string.presse_papiers_vide,
                    Snackbar.LENGTH_SHORT).show();
        }
    }

    private void cacherClavier() {
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }

    // Bonus 2: Server API Switcher Dialog
    private void afficherDialogChangerServeur() {
        String[] options = {
                getString(R.string.option_serveur_heberge),
                getString(R.string.option_serveur_local)
        };
        String currentUrl = RetrofitClient.getSavedBaseUrl(this);
        int selectionIndex = currentUrl.contains("192.168") ? 1 : 0;

        new AlertDialog.Builder(this)
                .setTitle(R.string.titre_dialog_serveur)
                .setSingleChoiceItems(options, selectionIndex, (dialog, which) -> {
                    String selectedUrl = which == 1 ? RetrofitClient.LOCAL_URL : RetrofitClient.HOSTED_URL;
                    RetrofitClient.setSavedBaseUrl(this, selectedUrl);
                    viewModel.verifierServeur();
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
