package com.example.exam_l3_assia;

import android.content.Context;
import android.os.AsyncTask;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class RepoAsyncTask extends AsyncTask<String, Void, Repo> {

    private Context context;
    private OnRepoLoaded listener;
    private String errorMessage = null;

    public interface OnRepoLoaded {
        void onSuccess(Repo repo);
        void onError(String message);
    }

    public RepoAsyncTask(Context context, OnRepoLoaded listener) {
        this.context = context;
        this.listener = listener;
    }

    @Override
    protected Repo doInBackground(String... params) {
        String owner = params[0];
        String repoName = params[1];

        try {
            String urlString = "https://api.github.com/repos/" + owner + "/" + repoName;
            URL url = new URL(urlString);

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            int code = conn.getResponseCode();

            if (code == 404) {
                errorMessage = "Projet introuvable : " + repoName;
                return null;
            }

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                sb.append(line);
            }

            br.close();
            conn.disconnect();

            JSONObject json = new JSONObject(sb.toString());

            return new Repo(
                    json.getString("name"),
                    json.getInt("id"),
                    json.getString("html_url"),
                    json.optJSONObject("license") != null ?
                            json.getJSONObject("license").optString("name", "Aucune licence") :
                            "Aucune licence",
                    json.getInt("open_issues_count"),
                    json.getJSONObject("owner").getString("avatar_url"),
                    owner,
                    repoName
            );

        } catch (Exception e) {
            errorMessage = "Erreur : " + e.getMessage();
            return null;
        }
    }

    @Override
    protected void onPostExecute(Repo repo) {
        if (repo != null) {
            listener.onSuccess(repo);
        } else {
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show();
            listener.onError(errorMessage);
        }
    }
}
