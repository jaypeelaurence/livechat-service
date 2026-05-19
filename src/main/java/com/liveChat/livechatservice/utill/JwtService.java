package com.liveChat.livechatservice.utill;


import com.liveChat.livechatservice.exception.CustomException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    @Value("${application.security.jwt.secret-key}")
    private String secretKey;
    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;
    @Value("${application.security.jwt.refresh-token.expiration}")
    private long refreshExpiration;


    public UUID extractUserId(String token) {
        return UUID.fromString(extractClaim(token, claims -> claims.get("userID").toString()));
    }
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
// ... other methods ...

    public boolean isTokenValid(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(getSignInKey()).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public UUID extractUserIdFromToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSignInKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            return UUID.fromString(claims.get("userID").toString());
        } catch (ExpiredJwtException e) {
            throw new CustomException("TOKEN_EXPIRED", "The provided token has expired.", HttpStatus.UNAUTHORIZED);

        } catch (Exception e) {
            e.printStackTrace();
            throw new CustomException("TOKEN_ERROR", e.getMessage(), HttpStatus.UNAUTHORIZED);
        }
    }
    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public UUID getUserID(String token){
        if (token == null || token.isEmpty()) {
            return null;
        }
        String tokenReplace = token.replace("Bearer ", "");
        return extractUserIdFromToken(tokenReplace);
    }
    public String getDisplayName(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        String tokenReplace = token.replace("Bearer ", "");
        return extractDisplayName(tokenReplace);
    }

    private String extractDisplayName(String token) {
        return extractClaim(token, claims -> claims.get("displayName").toString());
    }
    public String extractUserName(String token) {
        return extractClaim(token, Claims::getSubject);  // "sub" is the standard claim for "subject"
    }

    public List<String> getRoles(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        String tokenReplace = token.replace("Bearer ", "");
        return extractRoles(tokenReplace);
    }

    private List<String> extractRoles(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("roles", List.class); // Extracting roles as a List
    }

    public String getUserName(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        String tokenReplace = token.replace("Bearer ", "");
        return extractUserName(tokenReplace);
    }
}