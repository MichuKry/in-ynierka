package com.wycena.cennik.repository;

import com.wycena.cennik.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
}
