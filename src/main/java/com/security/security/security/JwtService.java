package com.security.security.security;

import com.security.security.dto.TokenPair;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class JwtService {
    @Value("${app.jwt.secret}")
    private String jwtSecret;
    @Value("${app.jwt.expiration}")
    private Long jwtExpirationMs;
    @Value("${app.jwt.refresh-expiration}")
    private Long refreshExpirationMs;


    // Generate acces token
    public String generateAccessToken(Authentication authentication){
        return generateToken(authentication,jwtExpirationMs,new HashMap<>());
    }


    // Generate refresh token
    public String generateRefreshToken(Authentication authentication){
        Map<String,String> claims = new HashMap<>();
        claims.put("tokenType","refresh");
        claims.put("username",authentication.getName());
        return generateToken(authentication,refreshExpirationMs,claims);
    }
    // Validate token
    public boolean isValidateToken(String token, CustomUserDetails customUserDetails){
        final String username = extractUsernameFromToken(token); // Extract username from token
        if(!username.equals(customUserDetails.getUsername())){
            return false;
        }
        try{
            Jwts.parser()
                    .setSigningKey(getSignInKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        }catch (SignatureException e){
    log.error("Invalid JWT Signature: {}",e.getMessage());
        }catch (MalformedJwtException e){
            log.error("Invalid JWT Token: {}",e.getMessage());

        }catch (ExpiredJwtException e){
            log.error("JWT Token is expired: {}",e.getMessage());

        }catch (UnsupportedJwtException e){
            log.error("JWT Token is Unsupported: {}",e.getMessage());

        }catch (IllegalArgumentException e){
            log.error("JWT claims string is empty: {}",e.getMessage());

        }
        return false;
    }

    public String extractUsernameFromToken(String token) {
        return Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    // Validate if the token is refresh token

    public boolean isRefreshToken(String token){
        Claims claims=Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return "refresh".equals(claims.get("tokentype"));
    }


    private SecretKey getSignInKey() {
        byte[] keyBytes= Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Generate token
    public String generateToken(Authentication authentication,Long expirationMs, Map<String,String> claims){
        CustomUserDetails customUserDetails=(CustomUserDetails)authentication.getPrincipal();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime()+expirationMs);
        return Jwts.builder()
                .header()
                .add("type","Jwt")
                .and()
                .setSubject(customUserDetails.getUsername())
                .setIssuedAt(now)
                .setClaims(claims)
                .setExpiration(expiryDate)
                .signWith(getSignInKey())
                .compact();
    }

    public TokenPair generateTokenPair(Authentication authentication) {
        CustomUserDetails customUserDetails =
                (CustomUserDetails) authentication.getPrincipal();

        // ✅ get username
        String username = customUserDetails.getUsername();

        // ✅ get role (assuming single role)
        String role = customUserDetails.getAuthorities()
                .stream()
                .findFirst()
                .get()
                .getAuthority();
        String accessToken = generateAccessToken(authentication);
        String refreshToken= generateRefreshToken(authentication);
        return  new TokenPair(username,role,accessToken,refreshToken);
    }
}
