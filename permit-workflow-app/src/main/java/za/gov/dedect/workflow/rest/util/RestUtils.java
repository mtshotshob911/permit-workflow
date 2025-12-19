package za.gov.dedect.workflow.rest.util;

import org.springframework.http.HttpHeaders;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

public class RestUtils {
    
    public static HttpHeaders Location(UriComponentsBuilder uriBuilder,String template, String value){
        HttpHeaders headers = new HttpHeaders();
        UriComponents uriComponents =  uriBuilder.path(template).buildAndExpand(value);
        headers.setLocation(uriComponents.toUri());
        return headers;
    }
    
    public static HttpHeaders Location(UriComponentsBuilder uriBuilder,String template, Map<String,String> values){
        HttpHeaders headers = new HttpHeaders();
        UriComponents uriComponents =  uriBuilder.path(template).buildAndExpand(values);
        headers.setLocation(uriComponents.toUri());
        return headers;
    }
}
