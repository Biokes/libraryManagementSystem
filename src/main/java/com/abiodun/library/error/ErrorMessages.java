package com.abiodun.library.error;

import lombok.Getter;

public enum ErrorMessages {
    INVALID_CREDENTIALS("Invalid Email PROVIDED"),
    INVALID_ID_PROVIDED("Invalid id PROVIDED"),
    BOOK_NOT_FOUND("Book Not Found"),
    IS_INVALID(" provided is Invalid");
    ErrorMessages(String message){
        this.message = message;
    }
    final String message;
    public String getMessage(){
        return this.message;
    }
}
