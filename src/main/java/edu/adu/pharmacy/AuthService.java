package edu.adu.pharmacy;

import org.springframework.stereotype.Component;
import java.sql.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

@Component
public class AuthService {
    public record User(int id, String fullName, String username, String role) {}
    private final Map<String,User> sessions = new ConcurrentHashMap<>();
    private final Database db;
    public AuthService(Database db) { this.db = db; }

    public Map<String,Object> login(String username, String password) throws SQLException {
        if (username == null || password == null) return null;
        try (Connection c=db.connection(); PreparedStatement p=c.prepareStatement("SELECT id,full_name,username,password,role FROM employees WHERE username=?")) {
            p.setString(1, username.trim());
            try (ResultSet r=p.executeQuery()) {
                if (!r.next() || !passwordMatches(password, r.getString("password"))) return null;
                User user = new User(r.getInt("id"), r.getString("full_name"), r.getString("username"), r.getString("role"));
                String token = UUID.randomUUID().toString(); sessions.put(token,user);
                return Map.of("token",token,"id",user.id(),"fullName",user.fullName(),"username",user.username(),"role",user.role());
            }
        }
    }
    public User user(String token) { return token == null ? null : sessions.get(token); }
    public void logout(String token) { if (token != null) sessions.remove(token); }
    public static boolean passwordMatches(String raw, String stored) {
        if (stored == null) return false;
        if (!stored.startsWith("PBKDF2$")) return MessageDigest.isEqual(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8), stored.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        try {
            String[] parts=stored.split("\\$"); int iterations=Integer.parseInt(parts[1]);
            byte[] salt=Base64.getDecoder().decode(parts[2]); byte[] expected=Base64.getDecoder().decode(parts[3]);
            PBEKeySpec spec=new PBEKeySpec(raw.toCharArray(),salt,iterations,expected.length*8);
            byte[] actual=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); spec.clearPassword();
            return MessageDigest.isEqual(expected,actual);
        } catch (Exception e) { return false; }
    }
}
