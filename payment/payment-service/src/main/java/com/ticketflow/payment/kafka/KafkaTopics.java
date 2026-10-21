package com.ticketflow.payment.kafka;

public final class KafkaTopics {

    public static final String TICKET_PAID = "ticket.payment.paid";
    public static final String TICKET_ABORT = "ticket.payment.abort";

    private KafkaTopics() {
    }
}
