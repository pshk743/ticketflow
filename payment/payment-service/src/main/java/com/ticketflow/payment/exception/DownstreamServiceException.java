package com.ticketflow.payment.exception;

import lombok.Getter;

@Getter
public class DownstreamServiceException extends RuntimeException {
    private final String serviceName;

    public DownstreamServiceException(String serviceName, String message, Throwable cause) {
        super(message, cause);
        this.serviceName = serviceName;
    }
}
