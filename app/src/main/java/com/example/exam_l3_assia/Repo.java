package com.example.exam_l3_assia;

import java.util.ArrayList;

public class Repo {

    private String name;
    private int id;
    private String url;
    private String licence;
    private int openIssues;
    private String avatarUrl;
    private String owner;
    private String repoName;

    private ArrayList<Branche> lstBranches;

    public Repo(String name, int id, String url, String licence, int openIssues, String avatarUrl, String owner, String repoName) {
        this.name = name;
        this.id = id;
        this.url = url;
        this.licence = licence;
        this.openIssues = openIssues;
        this.avatarUrl = avatarUrl;
        this.owner = owner;
        this.repoName = repoName;
        this.lstBranches = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public String getLicence() {
        return licence;
    }

    public int getOpenIssues() {
        return openIssues;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public ArrayList<Branche> getLstBranches() {
        return lstBranches;
    }

    public void setLstBranches(ArrayList<Branche> lstBranches) {
        this.lstBranches = lstBranches;
    }

    public void addBranche(Branche b) {
        this.lstBranches.add(b);
    }

    public String getOwner() {
        return owner;
    }

    public String getRepoName() {
        return repoName;
    }
}
