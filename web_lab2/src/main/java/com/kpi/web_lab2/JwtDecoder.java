package com.kpi.web_lab2;

import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;
import java.net.URL;
import java.security.interfaces.RSAPublicKey;
import java.util.List;

@Service
public class JwtDecoder {

    private final String jwksUrl = "https://localhost:9443/.well-known/jwks";

    public Claims decodeToken(String token) {
        try {
            JWKSet jwkSet = JWKSet.load(new URL(jwksUrl));

            List<JWK> keys = jwkSet.getKeys();
            if (keys.isEmpty()) {
                throw new RuntimeException("No keys found in JWK Set");
            }

            JWK jwk = keys.get(0);
            RSAPublicKey publicKey = (RSAPublicKey) jwk.toRSAKey().toPublicKey();

            return Jwts.parserBuilder()
                    .setSigningKey(publicKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

        } catch (Exception e) {
            throw new RuntimeException("Failed to decode token", e);
        }
    }
}
