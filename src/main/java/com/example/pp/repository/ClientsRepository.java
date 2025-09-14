package com.example.pp.repository;

import com.example.pp.entity.ClientEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.awt.print.Pageable;
import java.util.List;
import java.util.Optional;

public interface ClientsRepository extends JpaRepository<ClientEntity, Long> {

    Optional<ClientEntity> findByPhone(String phone);

    List<ClientEntity> findAllByMessageSendFalse();

    List<ClientEntity> findAllByMessageSendTrue();


}
