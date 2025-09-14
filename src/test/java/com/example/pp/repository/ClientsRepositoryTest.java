package com.example.pp.repository;

import com.example.pp.entity.ClientEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.liquibase.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ImportAutoConfiguration(exclude = LiquibaseAutoConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class ClientsRepositoryTest {

    @Autowired
    ClientsRepository repo;

    private ClientEntity newClient(String name, String phone, boolean sent) {
        var e = new ClientEntity();
        e.setFullname(name);
        e.setPhone(phone);
        e.setBirthday(LocalDate.of(1990, 1, 1));
        e.setMessageSend(sent);
        return e;
    }

    @Test
    void findByPhoneTest() {
        var saved = repo.save(newClient("Ivan Petrovich", "+7999", false));

        var foundPhone = repo.findByPhone("+7999");

        // Assert
        assertTrue(foundPhone.isPresent());
        var found = foundPhone.get();
        assertEquals(saved.getId(), found.getId());
        assertEquals("Ivan Petrovich", found.getFullname());
        assertEquals("+7999", found.getPhone());
        assertFalse(found.getMessageSend());
    }

    @Test
    void findByPhoneNotExistsTest() {
        assertTrue(repo.findByPhone("+7000").isEmpty());
    }

    @Test
    void findAllByMessageSendFalseTest() {

        repo.saveAll(List.of(
                newClient("A", "+7001", false),
                newClient("B", "+7002", true),
                newClient("C", "+7003", false)
        ));

        var list = repo.findAllByMessageSendFalse();

        assertEquals(2, list.size());
        assertTrue(list.stream().allMatch(c -> !Boolean.TRUE.equals(c.getMessageSend())));
    }

    @Test
    void findAllByMessageSendTrueTest() {

        repo.saveAll(List.of(
                newClient("A", "+7011", true),
                newClient("B", "+7012", true),
                newClient("C", "+7013", false)
        ));


        var list = repo.findAllByMessageSendTrue();


        assertEquals(2, list.size());
        assertTrue(list.stream().allMatch(c -> Boolean.TRUE.equals(c.getMessageSend())));
    }
}
