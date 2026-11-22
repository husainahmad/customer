package com.harmoni.pos.customer.application.port.out;

public interface MessagingPort {

    void send(String phone, String message);
}
