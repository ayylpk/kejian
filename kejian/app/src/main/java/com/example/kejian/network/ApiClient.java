package com.example.kejian.network;

import android.util.Log;
import android.webkit.CookieManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import static android.content.ContentValues.TAG;
import static com.example.kejian.common.constant.BASE_URL;
import static com.example.kejian.common.constant.terms;

/**
 * 网络请求客户端。
 * WebView 登录后 Cookie 自动存入 CookieManager，
 * 这里发请求时从 CookieManager 取 Cookie 带上即可。
 */
public class ApiClient {
    private final OkHttpClient client = new OkHttpClient();

    /// 获取学期列表
    public static List<String> getTerms() { return terms; }
    /// 添加学期（不重复）
    public static void addTerm(String term) {
        if (term != null && !term.isEmpty() && !terms.contains(term)) terms.add(term);
    }

    /// 检查是否有登录 Cookie
    public boolean hasCookie(String url) {
        String cookies = CookieManager.getInstance().getCookie(url);
        return cookies != null && !cookies.isEmpty();
    }

    ///打印当前 Cookie 内容
    public String dumpCookie(String url) {
        String cookies = CookieManager.getInstance().getCookie(url);
        Log.i(TAG, "Cookie for " + url + " → " + cookies);
        return cookies;
    }

    ///GET 请求，返回响应体字符串
    public String get(String path) throws IOException {
        String url = path.startsWith("http") ? path : BASE_URL + path;

        String cookies = CookieManager.getInstance().getCookie(url);
        Log.i(TAG, "请求: " + url);
        Log.i(TAG, "Cookie: " + (cookies != null ? cookies.substring(0, Math.min(100, cookies.length())) + "..." : "null"));

        if (cookies == null || cookies.isEmpty()) {
            throw new IOException("Cookie 为空，请先在 WebView 中登录教务系统");
        }

        Request request = new Request.Builder()
                .url(url)
                .header("Cookie", cookies)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
                .header("Referer", BASE_URL + "/student/index")
                .header("Accept", "application/json, text/javascript, */*; q=0.01")
                .header("X-Requested-With", "XMLHttpRequest")
                .build();

        try (Response response = client.newCall(request).execute()) {
            int code = response.code();
            String body = response.body() != null ? response.body().string() : "";
            Log.i(TAG, "响应码: " + code + ", body长度: " + body.length());

            if (!response.isSuccessful()) {
                throw new IOException("HTTP " + code + " → " + url + "\n响应: " + body.substring(0, Math.min(200, body.length())));
            }

            // 检查是否被重定向到登录页
            if (body.contains("TextBox1") || body.contains("login") || body.contains("登录")) {
                throw new IOException("请求被重定向到登录页，Cookie 可能已过期");
            }

            return body;
        }
    }
}
