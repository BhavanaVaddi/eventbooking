
package com.bhavana.eventbooking;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GeneratePasswordHash {

    public static void main(String[] args) {

        String newPassword = "CHANGE_TO_A_NEW_PASSWORD";

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String hashedPassword = encoder.encode(newPassword);

        System.out.println(hashedPassword);
    }
}
