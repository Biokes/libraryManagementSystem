package com.abiodun.library;

import com.abiodun.library.error.LibraryException;

import java.util.regex.Pattern;

import static com.abiodun.library.error.ErrorMessages.INVALID_CREDENTIALS;
import static com.abiodun.library.error.ErrorMessages.IS_INVALID;

public class utils {
    public static  void validateEmail(String email){
        if(!Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$").matcher(email).matches()){
            throw new LibraryException("Email format is invalid");
        };
    }
    public static void validate(String name, String fieldName){
        if(name == null || name.isBlank() || name.isEmpty()){
            throw new LibraryException(fieldName+IS_INVALID.getMessage());
        }
    }
    public static void validateUpdate(String name, String fieldName){
        if(name != null &&  (name.isBlank() || name.isEmpty())){
            throw new LibraryException(fieldName+IS_INVALID.getMessage());
        }
    }
}
