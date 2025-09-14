package com.example.pp.entity;

import com.example.pp.dto.ClientDto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "clients")
public class ClientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "full_name", nullable = false, length = 255)
    private String fullname;
    @Column(name = "phone",unique = true, nullable = false, length = 255)
    private String phone;
    @Column(name = "birthday",nullable = false)
    private LocalDate birthday;
    @Column(name = "message_send", nullable = false)
    private Boolean messageSend;

    private ClientEntity toNewEntity(ClientDto dto) {
        var e = new ClientEntity();
        e.setFullname(dto.getName() + " " + dto.getMiddleName());
        e.setPhone(dto.getPhone());
        e.setBirthday(dto.getBirthday());
        e.setMessageSend(false); // очень важно!
        return e;
    }
}