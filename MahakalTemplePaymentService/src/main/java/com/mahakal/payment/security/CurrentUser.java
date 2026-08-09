package com.mahakal.payment.security;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CurrentUser {
    private String email;
    private String role;
    
}