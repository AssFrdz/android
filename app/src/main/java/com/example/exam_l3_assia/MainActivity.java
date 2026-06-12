package com.example.exam_l3_assia;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private RepoRecyclerViewAdapter adapter;

    private ArrayList<Repo> lstRepo;


    public static Intent getIntent(Context c) {
        return new Intent(c, MainActivity.class);
    }

    public static void start(Context c) {
        c.startActivity(getIntent(c));
    }

    public static void start(Context c, int idRepo) {
        Intent i = new Intent(c, MainActivity.class);
        i.putExtra("id_repo", idRepo);
        c.startActivity(i);
    }


    private void fetchRepo(String owner, String repoName) {
        new RepoAsyncTask(this, new RepoAsyncTask.OnRepoLoaded() {
            @Override
            public void onSuccess(Repo repo) {
                lstRepo.add(repo);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onError(String msg) {}
        }).execute(owner, repoName);
    }

    private void showAddRepoDialog() {
        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle("Ajouter un dépôt");

        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(50, 40, 50, 10);

        EditText owner = new EditText(this);
        owner.setHint("Organisation");
        l.addView(owner);

        EditText repo = new EditText(this);
        repo.setHint("Projet");
        l.addView(repo);

        b.setView(l);

        b.setPositiveButton("OK", (d, w) -> {
            String o = owner.getText().toString().trim();
            String r = repo.getText().toString().trim();
            if (!o.isEmpty() && !r.isEmpty()) fetchRepo(o, r);
        });

        b.setNegativeButton("Annuler", null);
        b.show();
    }



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);


        Button BtnAddRepo = findViewById(R.id.addRepoBtn);
        Button BtnUpdateList = findViewById(R.id.updateListBtn);
        Button BtnClearList = findViewById(R.id.clearListBtn);
        Button BtnSaveRepo = findViewById(R.id.saveRepoBtn);

        lstRepo = new ArrayList<>();

        RecyclerView recyclerView = findViewById(R.id.listRepos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new RepoRecyclerViewAdapter(this, R.layout.repo, lstRepo);
        recyclerView.setAdapter(adapter);

        adapter.setOnUrlClickListener(url -> {
            try {
                Intent browser = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(browser);
            } catch (ActivityNotFoundException e) {
                e.printStackTrace();
            }
        });

        adapter.setOnBranchButtonClickListener(repo -> SecondActivity.start(this, repo.getOwner(), repo.getRepoName(), repo.getUrl()));

        adapter.setOnImageLongClickListener((repo, position) -> {
            new AlertDialog.Builder(this)
                    .setTitle("Supprimer le dépôt ?")
                    .setMessage("Voulez-vous vraiment supprimer " + repo.getName() + " ?")
                    .setPositiveButton("Oui", (dialog, which) -> {
                        if (position >= 0 && position < lstRepo.size()) {
                            lstRepo.remove(position);
                            adapter.notifyItemRemoved(position);
                        }
                    })
                    .setNegativeButton("Non", null)
                    .show();
        });

        BtnAddRepo.setOnClickListener(v -> showAddRepoDialog());
        BtnUpdateList.setOnClickListener(v -> adapter.notifyDataSetChanged());
        BtnClearList.setOnClickListener(v -> {
            lstRepo.clear();
            adapter.notifyDataSetChanged();
        });
        BtnSaveRepo.setOnClickListener(v -> saveRepoList());





        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

    }

    private void saveRepoList() {
        SharedPreferences prefs = getSharedPreferences("repo_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        JSONArray jsonArray = new JSONArray();
        for (Repo repo : lstRepo) {
            try {
                JSONObject json = new JSONObject();
                json.put("name", repo.getName());
                json.put("id", repo.getId());
                json.put("url", repo.getUrl());
                json.put("licence", repo.getLicence());
                json.put("openIssues", repo.getOpenIssues());
                json.put("avatarUrl", repo.getAvatarUrl());
                json.put("owner", repo.getOwner());
                json.put("repoName", repo.getRepoName());
                jsonArray.put(json);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        editor.putString("saved_repos", jsonArray.toString());
        editor.apply();
        Toast.makeText(this, "Dépôts sauvegardés", Toast.LENGTH_SHORT).show();
    }


}