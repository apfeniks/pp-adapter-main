package com.example.pp.exception;

public class UpstreamUnavailableException extends RuntimeException{
    public UpstreamUnavailableException() { super("Нет связи с сервисом."); }
    public UpstreamUnavailableException(Throwable cause) { super("Нет связи с сервисом.", cause); }
}

