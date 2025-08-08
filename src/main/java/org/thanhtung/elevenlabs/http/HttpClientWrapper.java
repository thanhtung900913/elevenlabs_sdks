package org.thanhtung.elevenlabs.http;

import org.apache.hc.client5.http.classic.methods.HttpDelete;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.util.Timeout;

import java.io.IOException;
import java.util.Map;

public class HttpClientWrapper {
    private final CloseableHttpClient client;
    private final String apiKey;
    private final String baseUrl;

    public HttpClientWrapper(String apiKey, String baseUrl) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.client = HttpClients.custom()
                .setDefaultRequestConfig(RequestConfig.custom()
                        .setResponseTimeout(Timeout.ofMilliseconds(30000))
                        .setConnectTimeout(Timeout.ofMilliseconds(10000))
                        .build())
                .build();
    }

    public <T> T get(String path, Class<T> type){
        HttpGet request = new HttpGet(fullUrl(path));
        setDefaultHeader(request);
        try (CloseableHttpResponse response = client.execute(request)){
            return ResponseHandler.handleResponse(response, type);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public <T> T postJson(String path, Object body, Class<T> type){
        HttpPost request = new HttpPost(fullUrl(path));
        setDefaultHeader(request);
        request.setEntity(RequestBuilder.buildJson(body));
        try (CloseableHttpResponse response = client.execute(request)){
            return ResponseHandler.handleResponse(response, type);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public <T> T postMultiPart(String path, Map<String, Object> parts, Class<T> type){
        HttpPost request = new HttpPost(fullUrl(path));
        setDefaultHeader(request);
        request.setEntity(RequestBuilder.buildMultiPart(parts));
        try (CloseableHttpResponse response = client.execute(request)){
           return ResponseHandler.handleResponse(response, type);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public <T> T putJson(String path, Object body, Class<T> type){
        HttpPut request = new HttpPut(fullUrl(path));
        setDefaultHeader(request);
        request.setEntity(RequestBuilder.buildJson(body));
        try(CloseableHttpResponse response = client.execute(request)) {
            return ResponseHandler.handleResponse(response, type);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public <T> T delete(String path, Class<T> type){
        HttpDelete delete = new HttpDelete(fullUrl(path));
        setDefaultHeader(delete);
        try(CloseableHttpResponse response = client.execute(delete)) {
            return ResponseHandler.handleResponse(response, type);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void setDefaultHeader(ClassicHttpRequest request){
        request.setHeader("Accept", "application/json");
        request.setHeader("User-Agent", "ElevenLabs-Java-SDK/1.0");
        request.setHeader("xi-api-key", apiKey);
    }
    private String fullUrl(String path){
        if(path.startsWith("http")){
            return path;
        }
        if(!path.startsWith("/")){
            path+="/";
        }
        return baseUrl+path;
    }
    private void close(){
        try {
            client.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
