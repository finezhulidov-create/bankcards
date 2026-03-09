package com.example.bankcards.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordEncoder extends BCryptPasswordEncoder {

    public PasswordEncoder(){super(12);}

    public String encode(CharSequence rawPass, String encodedPass){
        return super.encode(rawPass);
    }

    public boolean matches(CharSequence rawPass, String encodedPass){
        return super.matches(rawPass, encodedPass);
    }

    public boolean upgradeEncoding( String encodedPass ){
        return super.upgradeEncoding(encodedPass);
    }
}
