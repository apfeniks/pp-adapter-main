package com.example.pp.mapper;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.mapstruct.factory.Mappers;

import com.example.pp.dto.ClientDto;
import com.example.pp.entity.ClientEntity;

import java.time.LocalDate;

class ClientMapperTest {

    private final ClientMapper mapper = Mappers.getMapper(ClientMapper.class);

    @Test
    void toNewEntityTest() {

        var dto = new ClientDto("CLI-001","Ivan","Petrovich","Sidorov",
                                30L,LocalDate.of(1995, 5, 10), "+79991234567");

        ClientEntity e = mapper.toNewEntity(dto);

        assertNull(e.getId(), "id должен игнорироваться маппером и оставаться null");
        assertEquals("Ivan Petrovich", e.getFullname(), "fullname собран некорректно");
        assertEquals(dto.getPhone(), e.getPhone());
        assertEquals(dto.getBirthday(), e.getBirthday());
        assertFalse(Boolean.TRUE.equals(e.getMessageSend()),"messageSend должен быть false для нового клиента");
    }
}
