package com.example.pp.service;

import com.example.pp.client.FeignClients;
import com.example.pp.config.PromoProperties;
import com.example.pp.dto.ClientDto;
import com.example.pp.dto.SmsMessage;
import com.example.pp.entity.ClientEntity;
import com.example.pp.mapper.ClientMapper;
import com.example.pp.repository.ClientsRepository;
import feign.RetryableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientsServiceTest {


    @Mock
    ClientsRepository clientsRepository;
    @Mock
    SmsProducer smsProducer;
    @Mock
    FeignClients feignClients;
    @Mock
    ClientMapper clientMapper;
    @Mock
    PromoProperties promoProps;


    @InjectMocks
    ClientsService clientsService;

    private ClientDto dto(LocalDate birthday, String phone, String name, String mid) {
        ClientDto d = mock(ClientDto.class);
        lenient().when(d.getBirthday()).thenReturn(birthday);
        lenient().when(d.getPhone()).thenReturn(phone);
        lenient().when(d.getName()).thenReturn(name);
        lenient().when(d.getMiddleName()).thenReturn(mid);
        return d;

    }


    @Test
    void sentSmsByPhoneTest() {
        var client = new ClientEntity();
        client.setId(42L);
        client.setFullname("Ivan Petrovich");
        client.setPhone("+79991234567");
        client.setBirthday(LocalDate.of(1995, 5, 10));
        client.setMessageSend(false);
        when(clientsRepository.findByPhone("+79991234567")).thenReturn(Optional.of(client));

        ClientEntity result = clientsService.sentSmsByPhone("+79991234567");

        assertTrue(result.getMessageSend(), "После отправки messageSend должен стать true");
        verify(clientsRepository).save(client);

        ArgumentCaptor<SmsMessage> captor = ArgumentCaptor.forClass(SmsMessage.class);
        verify(smsProducer).send(captor.capture());

        SmsMessage sent = captor.getValue();
        assertEquals("+79991234567", sent.getPhone());
        assertNotNull(sent.getMessage());
        assertFalse(sent.getMessage().isBlank());
    }

    @Test
    void sentSmsByPhoneExceptionTest() {
        when(clientsRepository.findByPhone("phone")).thenReturn(Optional.empty());


        var ex = assertThrows(IllegalArgumentException.class,
                () -> clientsService.sentSmsByPhone("phone"));

        assertTrue(ex.getMessage().contains("не найден"),
                "Сообщение должно объяснять, что клиент не найден");

        verify(smsProducer, never()).send(any());
        verify(clientsRepository, never()).save(any());
    }

    @Test
    void filteredClients_keepsOnlyEligible() {
        var ok = dto(LocalDate.now().withDayOfMonth(1), "+79990000007", "Ivan", "I.");
        var wrongMonth = dto(LocalDate.now().minusMonths(1), "+79990000007", "Petr", "P.");
        var wrongPhone = dto(LocalDate.now(), "+79990000008", "Olga", "O.");

        var result = clientsService.filteredClients(List.of(ok, wrongMonth, wrongPhone));

        assertEquals(1, result.size());
        assertSame(ok, result.get(0));
    }

    @Test
    void getClientByIdFoundTest() {
        var ok = dto(LocalDate.now(), "+79990000007", "Ivan", "I.");
        when(feignClients.getClient("123")).thenReturn(ok);

        var out = clientsService.getClientById("123");

        assertSame(ok, out);
        verify(feignClients).getClient("123");
    }


    @Test
    void getClientByIdNotFoundTest() {
        var bad = dto(LocalDate.now().minusMonths(1), "+79990000008", "Ivan", "I.");
        when(feignClients.getClient("321")).thenReturn(bad);

        assertThrows(com.example.pp.exception.ClientsNotEligibleException.class,
                () -> clientsService.getClientById("321"));
    }

    @Test
    void upsertFilteredClientsTest() {
        var d1 = dto(LocalDate.now(), "+7001", "Ivan", "Petrovich"); // уже есть в БД
        var d2 = dto(LocalDate.now(), "+7002", "Olga", "Ivanovna");  // нового нет

        var existing = new ClientEntity();
        existing.setId(10L);
        existing.setPhone("+7001");
        existing.setFullname("OLD NAME");

        when(clientsRepository.findByPhone("+7001")).thenReturn(Optional.of(existing));
        when(clientsRepository.findByPhone("+7002")).thenReturn(Optional.empty());

        clientsService.upsertFilteredClients(List.of(d1, d2));

        ArgumentCaptor<List<ClientEntity>> cap = ArgumentCaptor.forClass(List.class);
        verify(clientsRepository).saveAll(cap.capture());
        var saved = cap.getValue();
        assertEquals(2, saved.size());

        var updated = saved.stream().filter(e -> "+7001".equals(e.getPhone())).findFirst().orElseThrow();
        assertTrue(updated.getFullname().contains("Ivan"));
        assertEquals(d1.getBirthday(), updated.getBirthday());

        var inserted = saved.stream().filter(e -> "+7002".equals(e.getPhone())).findFirst().orElseThrow();
        assertFalse(inserted.getMessageSend());
    }

    @Test
    void upsertFilteredClientsEmptyTest() {
        clientsService.upsertFilteredClients(List.of());
        verify(clientsRepository, never()).saveAll(anyList());
    }

    @Test
    void upsertFilteredClientsSaveTest() {
        var ok = dto(LocalDate.now(), "+79990000007", "I", "I");
        var bad = dto(LocalDate.now().minusMonths(1), "+79990000008", "B", "B");
        when(feignClients.getClients()).thenReturn(List.of(ok, bad));

        int count = clientsService.sync();

        assertEquals(1, count);
        verify(clientsRepository).saveAll(anyList()); // upsert отработал
    }

    @Test
    void getClientEveryHourTest() {
        var pass = dto(LocalDate.now(), "+79990000007", "Ivan", "I");
        when(feignClients.getClients()).thenReturn(List.of(pass));

        when(promoProps.getZoneId()).thenReturn("UTC");
        when(promoProps.getStopHour()).thenReturn(24);

        var c1 = new ClientEntity();
        c1.setPhone("+7001");
        c1.setFullname("A A");
        c1.setMessageSend(false);
        var c2 = new ClientEntity();
        c2.setPhone("+7002");
        c2.setFullname("B B");
        c2.setMessageSend(false);
        when(clientsRepository.findAllByMessageSendFalse()).thenReturn(List.of(c1, c2));

        clientsService.getClientEveryHour();

        verify(smsProducer, times(2)).send(any(SmsMessage.class));
        verify(clientsRepository, atLeastOnce()).saveAll(anyList());
    }

}
