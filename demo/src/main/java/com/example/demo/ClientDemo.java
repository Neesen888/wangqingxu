package com.example.demo;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * HTTP Client 客户端
 * 直接运行 main 方法即可发送请求
 */
public class ClientDemo {

    private static final String BASE_URL = "http://localhost:8080";

    public static void main(String[] args) throws Exception {
        System.out.println("=== Spring Boot HTTP Client Demo ===\n");

        // 1. 检查服务器连接
        checkConnection();

        // 2. 插入数据
        insertUser("1", "张三");

        // 3. 查询所有用户
        getAllUsers();

        // 4. 插入另一条数据
        insertUser("2", "李四");

        // 5. 再次查询
        getAllUsers();

        System.out.println("\n=== 完成 ===");
    }

    // 1. 检查连接
    private static void checkConnection() throws Exception {
        System.out.println("【1】检查服务器连接...");
        String result = sendGet("/hello");
        System.out.println("结果: " + result);
        System.out.println();
    }

    // 2. 插入用户
    private static void insertUser(String id, String username) throws Exception {
        System.out.println("【插入】id=" + id + ", username=" + username);
        String params = "?id=" + URLEncoder.encode(id, StandardCharsets.UTF_8)
                      + "&username=" + URLEncoder.encode(username, StandardCharsets.UTF_8);
        String result = sendPost("/insert" + params);
        System.out.println("结果: " + result);
        System.out.println();
    }

    // 3. 查询所有用户
    private static void getAllUsers() throws Exception {
        System.out.println("【查询】获取所有用户...");
        String result = sendGet("/users");
        System.out.println("结果: " + result);
        System.out.println();
    }

    // GET 请求
    private static String sendGet(String path) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    // POST 请求
    private static String sendPost(String path) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }
}
