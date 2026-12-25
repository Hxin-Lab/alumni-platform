package com.alumni.back.portal;
import java.security.*;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
public final class Passwords {
 private Passwords() {}
 public static String hash(String value) {
  byte[] bytes=new byte[16]; new SecureRandom().nextBytes(bytes);
  String salt=HexFormat.of().formatHex(bytes);
  return "pbkdf2$210000$"+salt+"$"+derive(value,salt,210000);
 }
 private static String derive(String value,String salt,int rounds) {
  try {
   PBEKeySpec spec=new PBEKeySpec(value.toCharArray(),salt.getBytes(java.nio.charset.StandardCharsets.UTF_8),rounds,256);
   try { return HexFormat.of().formatHex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded()); }
   finally { spec.clearPassword(); }
  } catch(Exception e) { throw new IllegalStateException("Password hashing failed",e); }
 }
 public static boolean matches(String value,String encoded) {
  try { String[] parts=encoded.split("\\$"); if(parts.length!=4 || !parts[0].equals("pbkdf2")) return false;
   int rounds=Integer.parseInt(parts[1]); if(rounds<100000 || rounds>1000000) return false;
   return MessageDigest.isEqual(HexFormat.of().parseHex(parts[3]),HexFormat.of().parseHex(derive(value,parts[2],rounds)));
  } catch(Exception e) { return false; }
 }
}
