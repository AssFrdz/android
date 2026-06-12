package com.example.exam_l3_assia;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RepoRecyclerViewAdapter extends RecyclerView.Adapter<RepoRecyclerViewAdapter.RepoViewHolder> {

    Context context;
    int cellLayoutResourceId;
    ArrayList<Repo> repos;
    LayoutInflater inflater;

    private OnItemClickListener clickListener;
    private OnItemLongClickListener longClickListener;
    private OnUrlClickListener urlClickListener;
    private OnBranchButtonClickListener branchButtonClickListener;
    private OnImageLongClickListener imageLongClickListener;

    public interface OnItemClickListener {
        void onItemClick(Repo repo);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Repo repo);
    }

    public interface OnUrlClickListener {
        void onUrlClick(String url);
    }

    public interface OnBranchButtonClickListener {
        void onBranchButtonClick(Repo repo);
    }

    public interface OnImageLongClickListener {
        void onImageLongClick(Repo repo, int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void setOnUrlClickListener(OnUrlClickListener listener) {
        this.urlClickListener = listener;
    }

    public void setOnBranchButtonClickListener(OnBranchButtonClickListener listener) {
        this.branchButtonClickListener = listener;
    }

    public void setOnImageLongClickListener(OnImageLongClickListener listener) {
        this.imageLongClickListener = listener;
    }

    public RepoRecyclerViewAdapter(Context context, int cellLayoutResourceId, ArrayList<Repo> repos) {
        this.context = context;
        this.cellLayoutResourceId = cellLayoutResourceId;
        this.repos = repos;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public RepoViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = inflater.inflate(cellLayoutResourceId, parent, false);
        return new RepoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(RepoViewHolder holder, int position) {
        Repo repo = repos.get(position);

        holder.name.setText(repo.getName());
        holder.id.setText("ID : " + repo.getId());
        holder.url.setText(repo.getUrl());
        holder.licence.setText("Licence : " + repo.getLicence());
        holder.issues.setText("Issues : " + repo.getOpenIssues());

        ExecutorService es = Executors.newSingleThreadExecutor();
        new ImageAsyncTask(context, es, holder.img).execute(repo.getAvatarUrl());

        holder.url.setOnClickListener(v -> {
            if (urlClickListener != null) {
                urlClickListener.onUrlClick(repo.getUrl());
            }
        });

        holder.btnBranches.setOnClickListener(v -> {
            if (branchButtonClickListener != null) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    branchButtonClickListener.onBranchButtonClick(repos.get(pos));
                }
            }
        });

        holder.img.setOnLongClickListener(v -> {
            if (imageLongClickListener != null) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    imageLongClickListener.onImageLongClick(repos.get(pos), pos);
                }
            }
            return true;
        });

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    clickListener.onItemClick(repos.get(pos));
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return repos.size();
    }

    static class RepoViewHolder extends RecyclerView.ViewHolder {

        TextView name, id, url, licence, issues;
        ImageView img;
        Button btnBranches;

        public RepoViewHolder(View view) {
            super(view);
            name = view.findViewById(R.id.repoName);
            id = view.findViewById(R.id.repoId);
            url = view.findViewById(R.id.repoUrl);
            licence = view.findViewById(R.id.repoLicence);
            issues = view.findViewById(R.id.repoIssues);
            img = view.findViewById(R.id.repoImage);
            btnBranches = view.findViewById(R.id.btnBranches);
        }
    }
}
