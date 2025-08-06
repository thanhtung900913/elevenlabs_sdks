package org.thanhtung.elevenlabs.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.entity.mime.FileBody;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.StringEntity;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class RequestBuilder {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static HttpEntity buildJson(Object body){
        if(body == null){
            return new StringEntity("", ContentType.APPLICATION_JSON);
        }try {
            String json = mapper.writeValueAsString(body);
            return new StringEntity(json, ContentType.APPLICATION_JSON);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
    public static HttpEntity buildMultiPart(Map<String, Object> parts){
        MultipartEntityBuilder builder = MultipartEntityBuilder.create().setCharset(StandardCharsets.UTF_8);
        for(Map.Entry<String, Object> part: parts.entrySet()){
            String key = part.getKey();
            Object value = part.getValue();
            if(value instanceof String){
                builder.addTextBody(key, (String) value, ContentType.TEXT_PLAIN.withCharset(StandardCharsets.UTF_8));
            }else if(value instanceof String[]){
                for (String s : (String[]) value) {
                    builder.addTextBody(key, s, ContentType.TEXT_PLAIN.withCharset(StandardCharsets.UTF_8));
                }
            }else if(value instanceof File){
                builder.addPart(key, new FileBody((File) value));
            }else if(value instanceof File[]){
                for (File f: (File[]) value) {
                    builder.addPart(key, new FileBody((File) f));
                }
            }else if(value instanceof Map){
                Map<?, ?> nestedMap = (Map<?, ?>) value;
                for (Map.Entry<?,?> m: nestedMap.entrySet()) {
                    builder.addTextBody(key+"["+m.getKey()+"]", (String) m.getValue(), ContentType.TEXT_PLAIN.withCharset(StandardCharsets.UTF_8));
                }
            }else if (value != null){
                builder.addTextBody(key, (String) value, ContentType.TEXT_PLAIN.withCharset(StandardCharsets.UTF_8));
            }
        }
        return builder.build();
    }
}
