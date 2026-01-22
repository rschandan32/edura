package com.edura.sha;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class SHAPasswordEncoder implements PasswordEncoder {

    @Override
    public String encode(CharSequence rawPassword) {
        
        return getSHA(rawPassword.toString());
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        
        String rawPasswordHash = getSHA(rawPassword.toString());
        return rawPasswordHash.equals(encodedPassword);
    }

    private String getSHA(String input) {
    	 try { 
             // getInstance() method is called with algorithm SHA-512 
             MessageDigest md = MessageDigest.getInstance("SHA-256"); 
   
             // digest() method is called 
             // to calculate message digest of the input string 
             // returned as array of byte 
             byte[] messageDigest = md.digest(input.getBytes()); 
   
             // Convert byte array into signum representation 
             BigInteger no = new BigInteger(1, messageDigest); 
   
             // Convert message digest into hex value 
             String hashtext = no.toString(16); 
   
             // Add preceding 0s to make it 32 bit 
             while (hashtext.length() < 32) { 
                 hashtext = "0" + hashtext; 
             } 
   
             // return the HashText 
             return hashtext; 
         } 
   
         // For specifying wrong message digest algorithms 
         catch (NoSuchAlgorithmException e) { 
             throw new RuntimeException(e); 
         } 

    }
}