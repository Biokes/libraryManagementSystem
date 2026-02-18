package com.abiodun.library.responses;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Optional;

@Builder
@Setter
@Getter
@ToString
public class ErrorResponse {
    private String errorMessage;

}
