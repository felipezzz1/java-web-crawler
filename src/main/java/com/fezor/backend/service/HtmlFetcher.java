package com.fezor.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HtmlFetcher {
    private static final Logger log = LoggerFactory.getLogger(HtmlFetcher.class);

    private final HttpClient client;

    public HtmlFetcher(){
        client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public static class FetchResult{
        private final int status;
        private final String body;

        public FetchResult(int status, String body) {
            this.status = status;
            this.body = body;
        }


        public String getBody() {
            return body;
        }
    }

    public FetchResult fetch(String urlStr) {
        try{
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(urlStr))
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .header("User-Agent", "backend-crawler/1.0")
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 400){
                log.debug("Skipping url {} because status {}", urlStr, response.statusCode());
                return null;
            }
            return new FetchResult(response.statusCode(), response.body());
        } catch (Exception e){
            log.debug("Faile to fetch {} : {}", urlStr, e.toString());
            return null;
        }
    }
}
