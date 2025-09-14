package com.example.pp.controller;

import com.example.pp.dto.ClientResponseDto;
import com.example.pp.entity.ClientEntity;
import com.example.pp.mapper.ClientMapper;
import com.example.pp.service.ClientsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;   // ВАЖНО: все 3 эндпоинта — GET
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientsController.class)
class ClientsControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    ClientsService clientsService;

    @MockBean
    ClientMapper mapper;

    @Test
    void getClientsForSMSTest() throws Exception {
        var e = new ClientEntity();
        e.setId(10L);
        e.setFullname("Ivan Petrovich");
        e.setPhone("+79342345599");
        e.setBirthday(LocalDate.of(1995, 5, 10));
        e.setMessageSend(false);
        when(clientsService.getClientsForSentSms()).thenReturn(List.of(e));

        var dto = new ClientResponseDto(10L, "Ivan Petrovich", "+79342345599",
                LocalDate.of(1995, 5, 10), false);
        when(mapper.toResponseDto(e)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/getClientsForSMS")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].fullName").value("Ivan Petrovich"))
                .andExpect(jsonPath("$[0].phone").value("+79342345599"))
                .andExpect(jsonPath("$[0].messageSend").value(false));
    }

    @Test
    void getClientsSmsOkTest() throws Exception {

        var e = new ClientEntity();
        e.setId(20L);
        e.setFullname("Petr Ivanovich");
        e.setPhone("+788888888888");
        e.setBirthday(LocalDate.of(1990, 1, 1));
        e.setMessageSend(true);

        when(clientsService.getClientsSmsSentOk()).thenReturn(List.of(e));

        // Для этого эндпоинта контроллер вызывает **листовой** маппинг:
        // mapper.toResponseDto(List<ClientEntity>)
        var dto = new ClientResponseDto(20L, "Petr Ivanovich", "+788888888888",
                LocalDate.of(1990, 1, 1), true);
        when(mapper.toResponseDto(List.of(e))).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/getClientsSmsOk")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(20))
                .andExpect(jsonPath("$[0].fullName").value("Petr Ivanovich"))
                .andExpect(jsonPath("$[0].phone").value("+788888888888"))
                .andExpect(jsonPath("$[0].messageSend").value(true));
    }

    @Test
    void resentByPhoneTest() throws Exception {

        var e = new ClientEntity();
        e.setId(7L);
        e.setFullname("Resent Client");
        e.setPhone("+7777");
        e.setMessageSend(true);

        when(clientsService.sentSmsByPhone("+7777")).thenReturn(e);

        var dto = new ClientResponseDto(7L, "Resent Client", "+7777", null, true);
        when(mapper.toResponseDto(e)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/resent/{phone}", "+7777")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.fullName").value("Resent Client"))
                .andExpect(jsonPath("$.phone").value("+7777"))
                .andExpect(jsonPath("$.messageSend").value(true));
    }
}
