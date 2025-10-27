/**
 * Backend Crawler Application
 * ---------------------------
 * Exposes a REST API for keyword search across HTML pages under BASE_URL.
 *
 * Routes:
 *  - POST /crawl { "keyword": "..." } -> Starts a crawl job, returns job id
 *  - GET /crawl/:id -> Returns job status and found URLs
 *
 * Concurrency:
 *  - Each job runs independently using a fixed thread pool.
 *
 * Author: Felipe Zorzo
 */


package com.fezor.backend;

import com.fezor.backend.controller.CrawlController;
import com.fezor.backend.service.CrawlerService;
import com.fezor.backend.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static spark.Spark.*;

public class Main {
    private static final Logger log =  LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        String baseUrl = System.getenv("BASE_URL");
        if(baseUrl == null || baseUrl.isBlank()){
            System.err.println("URL environment variable is required");
            System.exit(1);
        }

        baseUrl = Utils.normalizeBase(baseUrl);

        port(4567);

        CrawlerService service = new CrawlerService(baseUrl);
        CrawlController controller = new CrawlController(service);
        controller.registerRoutes();

        log.info("Crawler service started on port 4567 with base {}", baseUrl);

        Runtime.getRuntime().addShutdownHook(
                new Thread(()->{
                    log.info("Shutdown requested, stopping service...");
                    service.shutdown();
                })
        );
    }
}
