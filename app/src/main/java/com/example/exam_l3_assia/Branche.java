package com.example.exam_l3_assia;

import java.util.ArrayList;

public class Branche {

    private String name;
    private ArrayList<String> commits;

    public Branche(String name, ArrayList<String> commits){
        this.name=name;
        this.commits = commits;
    }
    public String getName() {
        return name;
    }

    public ArrayList<String> getCommits() {
        return commits;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCommits(ArrayList<String> commits) {
        this.commits = commits;
    }

}
