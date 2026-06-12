package com.example.exam_l3_assia;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

public class SecondActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "commit_notifications";
    private static final String CHANNEL_NAME = "Notifications de commits";
    private static final String CHANNEL_DESCRIPTION = "Alerte pour les commits contenant tt";
    private static final int REQUEST_CODE_POST_NOTIFICATIONS = 100;
    private boolean isRefreshing = false;
    private final ArrayList<String> allCommitEntries = new ArrayList<>();

    public static Intent getIntent(Context c, String owner, String repoName, String repoUrl) {
        Intent i = new Intent(c, SecondActivity.class);
        i.putExtra("owner", owner);
        i.putExtra("repo_name", repoName);
        i.putExtra("repo_url", repoUrl);
        return i;
    }

    public static void start(Context c, String owner, String repoName, String repoUrl) {
        c.startActivity(getIntent(c, owner, repoName, repoUrl));
    }



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.second_activity);

        String owner = getIntent().getStringExtra("owner");
        String repoName = getIntent().getStringExtra("repo_name");
        String repoUrl = getIntent().getStringExtra("repo_url");

        Button backButton = findViewById(R.id.backButton);
        Button refreshButton = findViewById(R.id.refreshBtn);
        EditText filterInput = findViewById(R.id.filterInput);
        Button filterButton = findViewById(R.id.filterBtn);
        TextView repoTitle = findViewById(R.id.repoTitle);
        TextView branchList = findViewById(R.id.branchList);
        TextView commitInfo = findViewById(R.id.commitInfo);

        backButton.setOnClickListener(v -> finish());

        branchList.setMovementMethod(ScrollingMovementMethod.getInstance());
        commitInfo.setMovementMethod(ScrollingMovementMethod.getInstance());

        repoTitle.setText("Dépôt : " + owner + "/" + repoName);
        branchList.setText("Chargement des branches...");
        commitInfo.setText("Chargement des commits...");

        new BranchAsyncTask(owner, repoName, branchList, commitInfo).execute();

        refreshButton.setOnClickListener(v->{
            if (isRefreshing) {
                Toast.makeText(this, "Actualisation déjà en cours...", Toast.LENGTH_SHORT).show();
                return;
            } else {
                isRefreshing = true;
                allCommitEntries.clear();
                repoTitle.setText("Dépôt : " + owner + "/" + repoName);
                branchList.setText("Chargement des branches...");
                commitInfo.setText("Chargement des commits...");
                new BranchAsyncTask(owner, repoName, branchList, commitInfo).execute();
            }

        });

        filterButton.setOnClickListener(v -> {
            String query = filterInput.getText().toString().trim();
            filterCommits(query);
        });




        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        createNotificationChannel();
        requestNotificationPermissionIfNeeded();
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_CODE_POST_NOTIFICATIONS);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_POST_NOTIFICATIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission notification accordée", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permission notification refusée", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESCRIPTION);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void sendCommitNotification(String title, String date, int notificationId) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(date)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(date))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat.from(this).notify(notificationId, builder.build());
    }

    private static class CommitNotification {
        final String title;
        final String date;

        CommitNotification(String title, String date) {
            this.title = title;
            this.date = date;
        }
    }

    private class BranchAsyncTask extends AsyncTask<Void, Void, ArrayList<Branche>> {
        private final String owner;
        private final String repoName;
        private final TextView branchList;
        private final TextView commitInfo;
        private final ArrayList<CommitNotification> notifications = new ArrayList<>();
        private String errorMessage;

        BranchAsyncTask(String owner, String repoName, TextView branchList, TextView commitInfo) {
            this.owner = owner;
            this.repoName = repoName;
            this.branchList = branchList;
            this.commitInfo = commitInfo;
        }

        @Override
        protected ArrayList<Branche> doInBackground(Void... voids) {
            try {
                String branchesUrl = "https://api.github.com/repos/" + owner + "/" + repoName + "/branches";
                URL url = new URL(branchesUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestProperty("User-Agent", "Mozilla/5.0");

                int code = conn.getResponseCode();

                if (code!=200) return null;

                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                br.close();
                conn.disconnect();

                JSONArray branchesArray = new JSONArray(sb.toString());
                ArrayList<Branche> branches = new ArrayList<>();

                for (int i = 0; i < branchesArray.length(); i++) {
                    JSONObject branchJson = branchesArray.getJSONObject(i);
                    String branchName = branchJson.getString("name");

                    ArrayList<String> commits = new ArrayList<>();
                    int page = 1;
                    boolean hasMore = true;
                    while (hasMore) {
                        String commitUrl = "https://api.github.com/repos/" + owner + "/" + repoName + "/commits?per_page=100&page=" + page + "&sha=" + URLEncoder.encode(branchName, "UTF-8");
                        URL commitRequest = new URL(commitUrl);
                        HttpURLConnection commitConn = (HttpURLConnection) commitRequest.openConnection();
                        commitConn.setRequestProperty("User-Agent", "Mozilla/5.0");

                        int commitCode = commitConn.getResponseCode();
                        if (commitCode != 200) {
                            if (page == 1) {
                                commits.add("Erreur chargement commit : " + commitCode);
                            }
                            hasMore = false;
                            commitConn.disconnect();
                            break;
                        }

                        BufferedReader commitReader = new BufferedReader(new InputStreamReader(commitConn.getInputStream()));
                        StringBuilder commitBuilder = new StringBuilder();
                        while ((line = commitReader.readLine()) != null) {
                            commitBuilder.append(line);
                        }
                        commitReader.close();
                        commitConn.disconnect();

                        JSONArray commitArray = new JSONArray(commitBuilder.toString());
                        if (commitArray.length() == 0) {
                            hasMore = false;
                            break;
                        }

                        for (int j = 0; j < commitArray.length(); j++) {
                            JSONObject commitJson = commitArray.getJSONObject(j);
                            String sha = commitJson.getString("sha");
                            JSONObject commitDetail = commitJson.getJSONObject("commit");
                            String message = commitDetail.optString("message", "Pas de message");
                            JSONObject authorObject = commitDetail.optJSONObject("author");
                            String author = authorObject != null ? authorObject.optString("name", "Inconnu") : "Inconnu";
                            String date = authorObject != null ? authorObject.optString("date", "Inconnue") : "Inconnue";
                            commits.add("SHA : " + sha + "\nTitre : " + message + "\nDate : " + date + "\nAuteur : " + author);
                            if (message.toLowerCase().contains("tt")) {
                                notifications.add(new CommitNotification(message, date));
                            }
                        }

                        page++;
                        hasMore = commitArray.length() == 100;
                    }

                    if (commits.isEmpty()) {
                        commits.add("Aucun commit trouvé pour cette branche.");
                    }

                    branches.add(new Branche(branchName, commits));
                }

                return branches;
            } catch (Exception e) {
                errorMessage = "Erreur : " + e.getMessage();
                return null;
            }
        }

        @Override
        protected void onPostExecute(ArrayList<Branche> branches) {
            if (branches == null) {
                branchList.setText("Erreur lors du chargement des branches.");
                commitInfo.setText(errorMessage);
                Toast.makeText(SecondActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                return;
            }

            isRefreshing = false;

            StringBuilder branchText = new StringBuilder();
            ArrayList<String> commitEntries = new ArrayList<>();
            for (Branche branche : branches) {
                branchText.append("- ").append(branche.getName()).append("\n");
                for (String commit : branche.getCommits()) {
                    String entry = "Branche : " + branche.getName() + "\n" + commit;
                    commitEntries.add(entry);
                }
            }

            branchList.setText(branchText.toString());
            allCommitEntries.clear();
            allCommitEntries.addAll(commitEntries);
            updateCommitInfo(allCommitEntries);

            for (int i = 0; i < notifications.size(); i++) {
                CommitNotification notif = notifications.get(i);
                sendCommitNotification(notif.title, notif.date, 1000 + i);
            }
        }
    }

    private void updateCommitInfo(ArrayList<String> commits) {
        StringBuilder commitText = new StringBuilder();
        for (String commit : commits) {
            commitText.append(commit).append("\n\n");
        }
        findViewById(R.id.commitInfo); // ensure view exists
        TextView commitInfo = findViewById(R.id.commitInfo);
        commitInfo.setText(commitText.toString().trim());
    }

    private void filterCommits(String query) {
        if (query.isEmpty()) {
            updateCommitInfo(allCommitEntries);
            return;
        }

        String lowerQuery = query.toLowerCase();
        ArrayList<String> filtered = new ArrayList<>();
        for (String commit : allCommitEntries) {
            if (commit.toLowerCase().contains(lowerQuery)) {
                filtered.add(commit);
            }
        }

        if (filtered.isEmpty()) {
            TextView commitInfo = findViewById(R.id.commitInfo);
            commitInfo.setText("Aucun commit ne contient : " + query);
        } else {
            updateCommitInfo(filtered);
        }
    }
}