package com.nexora.order.service;
public class OrderNotFoundException extends RuntimeException { public OrderNotFoundException(String id) { super("Order " + id + " was not found"); } }
