package com.digitaladdress.common.exception;

public class AddressNotFoundException extends RuntimeException {
    public AddressNotFoundException(String addressCode) {
        super("No address found with code: " + addressCode);
    }
}
