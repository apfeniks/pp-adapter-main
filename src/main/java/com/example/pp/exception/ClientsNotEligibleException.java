package com.example.pp.exception;

public class ClientsNotEligibleException extends RuntimeException{
    public ClientsNotEligibleException(){super("Клиент найден, но не подходит под условия отбора.");}
}
