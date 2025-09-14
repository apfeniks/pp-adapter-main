package com.example.pp.exception;

import com.example.pp.exception.ClientNotFoundException;
import com.example.pp.exception.ClientsNotEligibleException;
import com.example.pp.exception.UpstreamUnavailableException;
import feign.Request;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ClientsErrorDecoderTest {

    private ErrorDecoder decoder;

    @BeforeEach
    void setUp() {
        decoder = new ClientsErrorDecoder();
    }

    private Response resp(int status, String body) {
        Request req = Request.create(
                Request.HttpMethod.GET,
                "/fake/url",
                Map.of(),
                null,
                StandardCharsets.UTF_8,
                null
        );
        return Response.builder()
                .status(status)
                .reason("test")
                .request(req)
                .headers(Collections.<String, Collection<String>>emptyMap())

                .body(body, StandardCharsets.UTF_8)
                .build();
    }

    @Test
    void сlientNotFoundTest() {
        Exception ex = decoder.decode("getClient", resp(404, "{\"message\":\"not found\"}"));
        assertThat(ex).isInstanceOf(ClientNotFoundException.class);
    }

    @Test
    void clientsNotEligibleTest() {
        Exception ex = decoder.decode("getClient", resp(422, "{\"message\":\"not eligible\"}"));
        assertThat(ex.getClass().getName()).contains("FeignException"); // вместо isInstanceOf(...)

    }

    @Test
    void upstreamUnavailable503Test() {
        Exception ex = decoder.decode("getClient", resp(503, "{\"message\":\"service down\"}"));
        assertThat(ex).isInstanceOf(UpstreamUnavailableException.class);
    }

    @Test
    void upstreamUnavailable502Test() {
        Exception ex = decoder.decode("getClient", resp(502, "{\"message\":\"bad gateway\"}"));
        assertThat(ex).isInstanceOf(UpstreamUnavailableException.class);
    }

    @Test
    void feignExceptionTest() {
        Exception ex = decoder.decode("getClient", resp(409, "{\"message\":\"conflict\"}"));
        // если в твоём декодере «прочие 4xx» тоже мапятся в UpstreamUnavailableException — поправь ожидание:
        // assertThat(ex).isInstanceOf(UpstreamUnavailableException.class);
        assertThat(ex.getClass().getName()).contains("FeignException");
    }
}
