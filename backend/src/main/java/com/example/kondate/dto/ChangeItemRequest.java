package com.example.kondate.dto;

/** 献立の1つの欄に入れる料理。dishId が null なら「なし」にする。 */
public record ChangeItemRequest(Long dishId) {
}
