package com.example.pp.exception;

public class ClientNotFoundException extends RuntimeException{
    public ClientNotFoundException(){
        super("Клиент с указанным id не наиден. Проверьте введденный id или введите другой для проверки. ");}
}
