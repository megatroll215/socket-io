package com.mobi.demo.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.stereotype.Service;

import java.net.http.HttpClient;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.concurrent.*;

@Service
public class CompletableFutureDemo {

    private final HttpClient httpClient = HttpClient.newHttpClient();;

    // Pool cho HTTP async callbacks (tuỳ bạn; có thể dùng commonPool nhưng nên tách riêng cho I/O)
    private static final ExecutorService IO_POOL = Executors.newFixedThreadPool(16);

    // 1 thread chuyên ghi log để tránh 2 request ghi đè/đụng nhau
    private static final ExecutorService LOG_POOL = Executors.newSingleThreadExecutor();
    private static final Path LOG_FILE = Paths.get("app.log");


    private CompletableFuture<String> callApi(URI uri) {
        HttpRequest req = HttpRequest.newBuilder(uri).GET().build();
        // sendAsync trả CompletableFuture<HttpResponse<String>>
        return httpClient.sendAsync(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .thenApplyAsync(resp -> {
                    int code = resp.statusCode();
                    if (code < 200 || code >= 300) {
                        throw new RuntimeException("HTTP " + code + " from " + uri);
                    }
                    return resp.body();
                }, IO_POOL);
    }

    private  String buildLogLine(URI api1, URI api2, String body1, String body2) {
        // Log đơn giản: thời gian + độ dài response (tránh log full body nếu quá lớn/sensitive)
        return String.format(
                "%s | api1=%s len=%d | api2=%s len=%d%n",
                Instant.now(),
                api1, body1.length(),
                api2, body2.length()
        );
    }

    private String buildErrorLine(Throwable ex) {
        return String.format("%s | ERROR | %s%n", Instant.now(), ex.toString());
    }

    private CompletableFuture<String> appendLogAsync(String line) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Files.writeString(
                        LOG_FILE,
                        line,
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.WRITE,
                        StandardOpenOption.APPEND
                );
                return "OK";
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        }, LOG_POOL);
    }

    static void shutdown() {
        IO_POOL.shutdown();
        LOG_POOL.shutdown();
    }

    public static void main(String[] args) {
        var api1 = URI.create("https://api.sampleapis.com/coffee/hot");
        var api2 = URI.create("https://sampleapis.com/api-list/futurama");
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(CompletableFutureDemo.class);
        CompletableFutureDemo demo = context.getBean(CompletableFutureDemo.class);
        CompletableFuture<String> flow =
                demo.callApi(api1)
                        .orTimeout(2, TimeUnit.SECONDS)
                        .thenCombine(
                                demo.callApi(api2).orTimeout(4, TimeUnit.SECONDS),
                                (body1, body2) -> demo.buildLogLine(api1, api2, body1, body2)
                        )
                        .thenCompose(demo::appendLogAsync)     // ghi file async
                        .exceptionally(ex -> {
                            // nếu muốn vẫn log lỗi ra file:
                            demo.appendLogAsync(demo.buildErrorLine(ex)).join();
                            return "ERROR";
                        });
        // Demo: chờ xong để chương trình không thoát sớm
        flow.join();
        shutdown();
    }


}
