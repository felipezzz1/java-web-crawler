package com.fezor.backend.model;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class CrawlJob {
    private final String id;
    private final String keyword;
    private final String baseUrl;

    private final CopyOnWriteArrayList<String> results = new CopyOnWriteArrayList<>();
    private final ConcurrentMap<String, Boolean> visited = new ConcurrentHashMap<>();
    private volatile boolean done = false;

    public CrawlJob(String id, String keyword, String baseUrl) {
        this.id = id;
        this.keyword = keyword;
        this.baseUrl = baseUrl;
    }

    public String getId() {
        return id;
    }

    public String getKeyword() {
        return keyword;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public List<String> getResults() {
        return results;
    }

    public void addResult(String url){
        if (!results.contains(url)) results.add(url);
    }

    public boolean isVisited(String url) {
        return visited.containsKey(url);
    }

    public void markVisited(String url) {
        visited.put(url, Boolean.TRUE);
    }

    public boolean isDone(){
        return done;
    }

    public void markActive(){
        this.done = false;
    }

    public void markDone(){
        this.done = true;
    }
}
