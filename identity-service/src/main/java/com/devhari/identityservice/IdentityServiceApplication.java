package com.devhari.identityservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class IdentityServiceApplication {

    static void main(String[] args) {
        SpringApplication.run(IdentityServiceApplication.class, args);
        //SecretKey key = Jwts.SIG.HS256.key().build();
        //String base64Key = Encoders.BASE64.encode(key.getEncoded());
        //System.out.println("JWT Secret: " + base64Key);
    }

}
