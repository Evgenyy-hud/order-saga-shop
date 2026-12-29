package com.example.dto;

//Принимаем JSON-ответ от сервиса склада с данными о товаре
public record ProductInfo(String id, String name, int priceRub) {
}