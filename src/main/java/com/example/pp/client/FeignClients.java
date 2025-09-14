package com.example.pp.client;

import com.example.pp.config.FeignClientsConfig;
import com.example.pp.dto.ClientDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@FeignClient(name = "Clients-master", url = "http://localhost:8081", configuration = FeignClientsConfig.class)
public interface FeignClients {


    @PostMapping("/api/v1/getClient")
    List<ClientDto> getClients();

    @PostMapping("/api/v1/getClient/{clientId}")
    ClientDto getClient(@PathVariable("clientId")String clientId);

}