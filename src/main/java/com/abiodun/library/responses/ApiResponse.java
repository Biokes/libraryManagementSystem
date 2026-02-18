package com.abiodun.library.responses;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ApiResponse<T>{
    private boolean isSuccessful;
    private T data;
}
