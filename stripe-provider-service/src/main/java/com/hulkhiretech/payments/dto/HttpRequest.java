package com.hulkhiretech.payments.dto;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HttpRequest {

    private HttpMethod method;
    private String url;
    private HttpHeaders headers;
    private Object reqBody;
}
