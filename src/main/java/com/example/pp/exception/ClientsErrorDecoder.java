package com.example.pp.exception;

import feign.Response;
import feign.codec.ErrorDecoder;

public class ClientsErrorDecoder implements ErrorDecoder {
    @Override
    public Exception decode(String methodKey, Response response) {
        int status = response.status();
        if (status == 404) {
            return new ClientNotFoundException();
        }
        if (status >= 500) {
            return new UpstreamUnavailableException();
        }
        return feign.FeignException.errorStatus(methodKey, response);
    }
}
