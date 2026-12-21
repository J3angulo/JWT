package ec.edu.proyectojwt.service;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import ec.edu.proyectojwt.config.AppConfig;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;

public final class JwtService {
    private JwtService() {}

    private static String resourceText(String name) throws Exception {
        try (InputStream in = JwtService.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) throw new IllegalStateException("No se encontró el recurso " + name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String pemBody(String pem) {
        return pem.replaceAll("-----BEGIN [^-]+-----", "")
                  .replaceAll("-----END [^-]+-----", "")
                  .replaceAll("\\s", "");
    }

    private static PrivateKey privateKey() throws Exception {
        byte[] bytes = Base64.getDecoder().decode(pemBody(resourceText("keys/privateKey.pem")));
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(bytes));
    }

    private static PublicKey publicKey() throws Exception {
        byte[] bytes = Base64.getDecoder().decode(pemBody(resourceText("keys/publicKey.pem")));
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(bytes));
    }

    public static String create(String username, String role) throws Exception {
        Instant now = Instant.now();
        long minutes = Long.parseLong(AppConfig.get("JWT_MINUTES", "15"));
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
            .issuer(AppConfig.get("JWT_ISSUER", "proyecto-jwt-glassfish"))
            .subject(username)
            .claim("groups", List.of(role == null || role.trim().isEmpty() ? "USER" : role))
            .issueTime(Date.from(now))
            .expirationTime(Date.from(now.plusSeconds(minutes * 60)))
            .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
        jwt.sign(new RSASSASigner(privateKey()));
        return jwt.serialize();
    }

    public static JWTClaimsSet verify(String token) throws Exception {
        SignedJWT jwt = SignedJWT.parse(token);
        if (!jwt.verify(new RSASSAVerifier((RSAPublicKey) publicKey()))) {
            throw new SecurityException("Firma JWT inválida");
        }
        JWTClaimsSet claims = jwt.getJWTClaimsSet();
        if (claims.getExpirationTime() == null || !claims.getExpirationTime().after(new Date())) {
            throw new SecurityException("JWT expirado");
        }
        if (!AppConfig.get("JWT_ISSUER", "proyecto-jwt-glassfish").equals(claims.getIssuer())) {
            throw new SecurityException("Emisor JWT inválido");
        }
        return claims;
    }
}
