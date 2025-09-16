package com.nexdew.sum.healthcare.util;

import java.util.Arrays;
import java.util.Base64;

public class PasswordEncryiptAndDecryipt {
   
	public String  passwordEncrypt(String password) {
		Base64.Encoder encoder = Base64.getEncoder();  
		byte[] bytes = password.getBytes();
		 return Arrays.toString(encoder.encode(bytes));
	}
	
	public String passwordDecrypt(String password) {
		  Base64.Decoder decoder = Base64.getDecoder();  
		  byte[] bytes = password.getBytes();
		  return Arrays.toString(decoder.decode(bytes));
	}
	
}
