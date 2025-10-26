package com.fezor.backend.controller;

import com.fezor.backend.model.CrawlJob;
import com.fezor.backend.service.CrawlerService;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static spark.Spark.*;

import spark.Request;
import spark.Response;

import java.util.Map;

public class CrawlController {
    private static final Logger log = LoggerFactory.getLogger(CrawlController.class);
    private final CrawlerService service;
    private final Gson gson = new Gson();

    public CrawlController(CrawlerService service){
        this.service = service;
    }

    public void registerRoutes(){
        // POST /crawl
        post("/crawl", "application/json", this::handlePost);

        // GET /crawl/:id
        get("/crawl/:id", "application/json", this::handleGet);
    }

    private Object handlePost(Request request, Response response) {
        response.type("application/json");
        try {
            Map body = gson.fromJson(request.body(), Map.class);
            if(body == null || !body.containsKey("keyword")) {
                response.status(400);
                return gson.toJson(Map.of("error", "missing keyword"));
            }
            String keyword = String.valueOf(body.get("keyword"));
            if(keyword == null) keyword = "";
            keyword = keyword.trim();
            if(keyword.length() < 4 || keyword.length() > 32){
                response.status(400);
                return gson.toJson(Map.of("error", "keyword length must be between 4 and 32"));
            }

            String id = service.startCrawl(keyword);
            response.status(200);
            return gson.toJson(Map.of("id", id));
        } catch (Exception e){
            log.error("Error in POSt /crawl", e);
            response.status(500);
            return gson.toJson(Map.of("error", "internal error"));
        }
    }

    private Object handleGet(Request request, Response response) {
        response.type("application/json");
        try{
            String id = request.params(":id");
            if(id == null || id.isBlank()){
                response.status(400);
                return gson.toJson(Map.of("error", "invalid id"));
            }
            CrawlJob job = service.getJob(id);
            if (job == null){
                response.status(404);
                return gson.toJson(Map.of("error", "not found"));
            }

            JsonObject out = new JsonObject();
            out.addProperty("id", job.getId());
            out.addProperty("status", job.isDone() ? "done" : "active");
            out.add("urls", gson.toJsonTree(job.getResults()));
            response.status(200);
            return gson.toJson(out);
        } catch (Exception e) {
            log.error("Error in GET /crawl/:id", e);
            response.status(500);
            return gson.toJson(Map.of("error", "internal error"));
        }
    }
}
