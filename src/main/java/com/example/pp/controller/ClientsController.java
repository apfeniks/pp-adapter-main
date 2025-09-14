package com.example.pp.controller;

import com.example.pp.dto.ClientDto;
import com.example.pp.dto.ClientResponseDto;
import com.example.pp.mapper.ClientMapper;
import com.example.pp.service.ClientsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.kafka.common.message.LeaderAndIsrResponseData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;


@RestController
@RequestMapping("/api/v1")
@Tag(name = "Clients", description = "Эндпоинты для работы с клиентами и рассылкой")
public class ClientsController {

    private final ClientsService clientsService;
    private final ClientMapper mapper;

    @Autowired
    public ClientsController(ClientsService clientsService, ClientMapper mapper) {
        this.clientsService = clientsService;
        this.mapper = mapper;
    }


    @GetMapping("/getClient/{clientId}")
    @Operation(summary = "Ищет клиента во внешнем сервисе по ID",
            description = "Выводит DTO клиента в случае соответствия условиям отбора")
    public ClientDto getClientById(@PathVariable String clientId) {

        return clientsService.getClientById(clientId);
    }

    @GetMapping("/sync")
    @Operation(
            summary = "Ручной запуск синхронизации",
            description = "Тянет клиентов из внешнего сервиса, фильтрует по условию и сохраняет/обновляет в БД",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Синхронизация выполнена")
            }
    )
    public String syncClients() {
        return clientsService.sync() + " клиент(а/ов) получены и будут добавленные в рассылку, если им еще не отправлены SMS";

    }

    @GetMapping("/resent/{phone}")
    @Operation(
            summary = "Переотправить сообщение одному клиенту по телефону",
            description = "Отправляет SMS заново и проставляет messageSend=true")
    @ApiResponse(responseCode = "200", description = "Клиент наиден, SMS отправлено")
    @ApiResponse(responseCode = "500", description = "Не найден")
    public ClientResponseDto resentByPhone(@PathVariable String phone) {
        return mapper.toResponseDto(clientsService.sentSmsByPhone(phone));

    }

    @GetMapping("/getClientsForSMS")
    @Operation(
            summary = "Список клиентов, которым ещё не отправлено",
            description = "messageSend = false")
    public List<ClientResponseDto> getClientsForSMS() {
        return clientsService.getClientsForSentSms().stream().map(mapper::toResponseDto).toList();

    }
    @GetMapping("/getClientsSmsOk")
    @Operation(
            summary = "Список клиентов, которым уже отправлено SMS",
            description = "messageSend = true")

    public List<ClientResponseDto> getClientsSmsOk() {
       return mapper.toResponseDto(clientsService.getClientsSmsSentOk());
    }


}
