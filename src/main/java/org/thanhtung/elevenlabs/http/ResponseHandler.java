package org.thanhtung.elevenlabs.http;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import java.io.*;
import java.nio.file.Files;
import java.util.List;

public class ResponseHandler {
    private static final ObjectMapper mapper = new ObjectMapper();

    private static final List<String> FILE_RESULT_TYPE = List.of("application/octet-stream", "audio/mpeg", "application/zip");

    public static <T> T handleJsonResponse(CloseableHttpResponse response, Class<T> type){
        try {
            String json = EntityUtils.toString(response.getEntity());
            if(type == String.class){
                return (T) json;
            }
            return mapper.readValue(json, type);
        } catch (JsonMappingException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    public static File handleFileResponse(CloseableHttpResponse response){
        try{
            HttpEntity entity = response.getEntity();
            File tmp = Files.createTempFile("elevenlabs_", ".bin").toFile();
            try (InputStream in = entity.getContent();
                 OutputStream out = new FileOutputStream(tmp)){
                in.transferTo(out);
            }
            return tmp;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T handleResponse(CloseableHttpResponse response, Class<T> type){
        int statusCode = response.getCode();
        String contentType = (response.getEntity().getContentType() != null) ? response.getEntity().getContentType() : "";

        checkStatus(statusCode, response);
        if(FILE_RESULT_TYPE.stream().anyMatch(contentType::contains)){
            if (File.class.isAssignableFrom(type)){
                return (T) handleFileResponse(response);
            }else {
                throw new RuntimeException();
            }
        }
        return handleJsonResponse(response,type);
    }

    public static void checkStatus(int statusCode, CloseableHttpResponse response){
        if(statusCode >= 200 && statusCode < 300){
            return;
        }else if(statusCode >= 400 && statusCode < 500){
            System.out.println("Client error");
        }else {
            System.out.println("Sever error");
        }

    }
    public static void closeQuietly(CloseableHttpResponse response){
        try{
            if (response != null){
                response.close();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
