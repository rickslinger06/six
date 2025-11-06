package com.six_security_library.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.six_security_library.config.JwtProperties;
import com.six_security_library.config.SecurityIssuer;
import com.six_security_library.config.SecurityIssuersProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class JwtTokenProvider {

    private final Key key;
    private final JwtProperties jwtProperties;
    private final SecurityIssuersProperties securityIssuersProperties;

    @Autowired
    public JwtTokenProvider(JwtProperties jwtProperties,
                            SecurityIssuersProperties securityIssuersProperties) {
        this.jwtProperties = jwtProperties;
        this.securityIssuersProperties = securityIssuersProperties;
        this.key = Keys.hmacShaKeyFor(jwtProperties.getSecret()
                .getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(String username, Collection<String> roles) {
        return buildToken(username, roles, jwtProperties.getExpirationMs(),"access");
    }

    public String createRefreshToken(String username) {
        return buildToken(username, null, jwtProperties.getExpirationMs() * 2, "refresh");
    }

    private String buildToken(String subject, Collection<String> roles, long validityMs, String tokenType){
        Date now = new Date();
        Date expiry = new Date(now.getTime() + validityMs);

        JwtBuilder builder = Jwts.builder()
                .setSubject(subject)
                .setIssuer(jwtProperties.getIssuer())
                .setAudience(jwtProperties.getAudience())
                .setIssuedAt(now)
                .setExpiration(expiry)
                .claim("token_type", tokenType)
                .claim("client_id", jwtProperties.getClientId())
                .signWith(key, SignatureAlgorithm.HS256);

        if (roles != null && !roles.isEmpty()) {
            builder.claim("roles", roles);
        }

        return builder.compact();
    }

    public boolean validateToken(String token, String expectedType) {
        try {
            Jws<Claims> claimsJws = parseToken(token);
            String type = claimsJws.getBody().get("token_type", String.class);
            return type.equals(expectedType) && !claimsJws.getBody().getExpiration().before(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Jws<Claims> parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .requireIssuer(jwtProperties.getIssuer())
                .requireAudience(jwtProperties.getAudience())
                .require("client_id", jwtProperties.getClientId())
                .build()
                .parseClaimsJws(token);
    }

    public String getUsernameFromToken(String token) {
        try{
            final DecodedJWT decodedJwt = JWT.decode(token);

            final SecurityIssuer securityIssuer = securityIssuersProperties.getIssuers()
                    .stream()
                    .filter(issuer -> issuer.getIssuer().equals(decodedJwt.getIssuer()))
                    .filter(issuer -> decodedJwt.getAudience().contains(issuer.getAudience()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Unknown token issuer or audience"));


        return decodedJwt.getClaim(securityIssuer.getUserClaim()).asString();
    }catch (Exception e){
        throw new RuntimeException("Invalid token");
    }
    }

    public <T> T getClaimFromToken(String token, Function<Claims, T> resolver) {
        Claims claims = parseToken(token).getBody();
        return resolver.apply(claims);
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        Claims claims = parseToken(token).getBody();
        Object roles = claims.get("roles");
        if (roles instanceof List<?>) {
            return ((List<?>) roles).stream().map(Object::toString).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }


}
