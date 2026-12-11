package com.wycena.cennik.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "clients")
@Data
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firma;
    private String imie;
    private String nazwisko;
    private String nip;
    private String telefon;
    private String email;
}
