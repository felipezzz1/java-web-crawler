package com.fezor.backend.service;

import com.fezor.backend.model.CrawlJob;
import com.fezor.backend.parser.HtmlLinkExtractor;
import com.fezor.backend.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.*;

public class CrawlerService {

    private static final Logger log = LoggerFactory.getLogger(CrawlerService.class);

    private final String baseUrl;
    private final ConcurrentMap<String, CrawlJob> jobs = new ConcurrentHashMap<>();
    private final ExecutorService executor;

    private final HtmlFetcher fetcher = new HtmlFetcher();

    private final int maxPagesPerJob = 10000; // not required but is prudent

    public CrawlerService(String baseUrl) {
        this.baseUrl = Utils.normalizeBase(baseUrl);
        int threads = Math.max(2, Runtime.getRuntime().availableProcessors());
        this.executor = Executors.newFixedThreadPool(threads);
        log.info("CrawlerService created with base {} and {} threads", this.baseUrl, threads);
    }

    public String startCrawl(String keyword){
        String id = Utils.generateId(8);
        CrawlJob job = new CrawlJob(id, keyword, baseUrl);

        jobs.put(id, job);
        executor.submit(() -> runCrawl(job));
        log.info("Started crawl job {} for keyword '{}'", id, keyword);
        return id;
    }

    public CrawlJob getJob(String id){
        return jobs.get(id);
    }

    public void shutdown(){
        log.info("Shutting down executor...");
        executor.shutdownNow();
        try {
            if(!executor.awaitTermination(5, TimeUnit.SECONDS)){
                log.warn("Executor did not terminate in time");
            }
        } catch( InterruptedException e ){
            Thread.currentThread().interrupt();
        }
    }

    public void runCrawl(CrawlJob job){
        job.markActive();
        ConcurrentLinkedQueue<String> queue = new ConcurrentLinkedQueue<>();
        queue.add(job.getBaseUrl());
        int pagesvisited = 0;

        try {
            while (!queue.isEmpty()) {
                if(Thread.currentThread().isInterrupted()) {
                    log.info("Job {} interrupted", job.getId());
                    break;
                };

                String url = queue.poll();
                if (url == null) break;

                if( job.isVisited(url)) continue;

                job.markVisited(url);

                if(++pagesvisited > maxPagesPerJob) {
                    log.warn("Job {} reached max pages limit {}", job.getId(), maxPagesPerJob);
                    break;
                };

                HtmlFetcher.FetchResult result = fetcher.fetch(url);
                if (result == null || result.getBody() == null) continue;

                String body = result.getBody();

                if(Utils.containsIgnoreCase(body, job.getKeyword())){
                    job.addResult(url);
                }

                List<String> links = HtmlLinkExtractor.extractLinks(body, url);

                for( String link :links){
                    String normalized = Utils.normalizeUrl(link);
                    if(!Utils.isUnderBase(normalized, baseUrl)) continue;
                    if(!job.isVisited(normalized)){
                        queue.offer(normalized);
                    }
                }
            }
        } catch(Exception e){
            log.error("Error during crawl job" + job.getId(), e);
        } finally {
            job.markDone();
            log.info("Job {} finished (results: {})", job.getId(), job.getResults().size());
        }

    }


}
