package ma.projet.restclient;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import ma.projet.restclient.adapter.CompteAdapter;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.repository.CompteRepository;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity
        implements CompteAdapter.OnDeleteClickListener, CompteAdapter.OnUpdateClickListener {

    private RecyclerView recyclerView;
    private CompteAdapter adapter;
    private RadioGroup formatGroup;
    private FloatingActionButton addbtn;

    // Format affiche actuellement (JSON ou XML) : utilise pour recharger la liste
    private String currentFormat = "JSON";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();
        setupFormatSelection();
        setupAddButton();

        loadData(currentFormat);
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        formatGroup = findViewById(R.id.formatGroup);
        addbtn = findViewById(R.id.fabAdd);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CompteAdapter(this, this);
        recyclerView.setAdapter(adapter);
    }

    private void setupFormatSelection() {
        formatGroup.setOnCheckedChangeListener((group, checkedId) -> {
            currentFormat = checkedId == R.id.radioJson ? "JSON" : "XML";
            loadData(currentFormat);
        });
    }

    private void setupAddButton() {
        addbtn.setOnClickListener(v -> showAddCompteDialog());
    }

    // ---------- AJOUT ----------
    private void showAddCompteDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);
        EditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioGroup typeGroup = dialogView.findViewById(R.id.typeGroup);

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setTitle("Ajouter un compte")
                .setPositiveButton("Ajouter", (dialog, which) -> {
                    Double solde = parseSolde(etSolde.getText().toString());
                    if (solde == null) {
                        showToast("Solde invalide");
                        return;
                    }
                    String type = typeGroup.getCheckedRadioButtonId() == R.id.radioCourant ? "COURANT" : "EPARGNE";
                    addCompte(new Compte(null, solde, type, getCurrentDateFormatted()));
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private Double parseSolde(String s) {
        try {
            return Double.parseDouble(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String getCurrentDateFormatted() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private void addCompte(Compte compte) {
        new CompteRepository("JSON").addCompte(compte, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    showToast("Compte ajouté");
                    loadData(currentFormat);
                } else {
                    showToast("Erreur serveur : " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                showToast("Erreur lors de l'ajout : " + t.getMessage());
            }
        });
    }

    // ---------- LISTE ----------
    private void loadData(String format) {
        new CompteRepository(format).getAllCompte(new Callback<List<Compte>>() {
            @Override
            public void onResponse(Call<List<Compte>> call, Response<List<Compte>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Compte> comptes = response.body();
                    runOnUiThread(() -> adapter.updateData(comptes));
                } else {
                    showToast("Erreur serveur : " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Compte>> call, Throwable t) {
                showToast("Erreur: " + t.getMessage());
            }
        });
    }

    // ---------- MODIFICATION ----------
    @Override
    public void onUpdateClick(Compte compte) {
        showUpdateCompteDialog(compte);
    }

    private void showUpdateCompteDialog(Compte compte) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);
        EditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioGroup typeGroup = dialogView.findViewById(R.id.typeGroup);

        etSolde.setText(String.valueOf(compte.getSolde()));
        if ("EPARGNE".equalsIgnoreCase(compte.getType())) {
            typeGroup.check(R.id.radioEpargne);
        } else {
            typeGroup.check(R.id.radioCourant);
        }

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setTitle("Modifier un compte")
                .setPositiveButton("Modifier", (dialog, which) -> {
                    Double solde = parseSolde(etSolde.getText().toString());
                    if (solde == null) {
                        showToast("Solde invalide");
                        return;
                    }
                    compte.setSolde(solde);
                    compte.setType(typeGroup.getCheckedRadioButtonId() == R.id.radioCourant ? "COURANT" : "EPARGNE");
                    updateCompte(compte);
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void updateCompte(Compte compte) {
        new CompteRepository("JSON").updateCompte(compte.getId(), compte, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    showToast("Compte modifié");
                    loadData(currentFormat);
                } else {
                    showToast("Erreur serveur : " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                showToast("Erreur lors de la modification : " + t.getMessage());
            }
        });
    }

    // ---------- SUPPRESSION ----------
    @Override
    public void onDeleteClick(Compte compte) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Voulez-vous vraiment supprimer ce compte ?")
                .setPositiveButton("Oui", (dialog, which) -> deleteCompte(compte))
                .setNegativeButton("Non", null)
                .show();
    }

    private void deleteCompte(Compte compte) {
        new CompteRepository("JSON").deleteCompte(compte.getId(), new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    showToast("Compte supprimé");
                    loadData(currentFormat);
                } else {
                    showToast("Erreur serveur : " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showToast("Erreur lors de la suppression : " + t.getMessage());
            }
        });
    }

    private void showToast(String message) {
        runOnUiThread(() -> Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show());
    }
}
