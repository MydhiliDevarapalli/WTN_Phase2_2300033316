package com.nexora.payment;

class PaymentConflictException extends RuntimeException {
    PaymentConflictException(String message) { super(message); }
}

class PaymentProviderUnavailableException extends RuntimeException {
    PaymentProviderUnavailableException(String message) { super(message); }
}
