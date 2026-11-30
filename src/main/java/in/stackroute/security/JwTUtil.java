//package in.stackroute.security;
//
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.JwtException;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.SignatureAlgorithm;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import javax.crypto.SecretKey;
//import java.nio.charset.StandardCharsets;
//import java.sql.Date;
//import java.time.Instant;
//
//@Component
//public class JwTUtil {
//    private final SecretKey secretKey;
////    private final long expirationTime;
//    private final String issuer;
//
//            public JwTUtil(
//                    @Value("${jwt.secret}")
//                    String secretKey,
//                    @Value("${jwt.issuer}")
//                    String issuer
////                    @Value("${jwt.expiration-minutes}")
////                    long expirationTime
//            )
//            {
//                this.secretKey= io.jsonwebtoken.security.Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
//                this.issuer=issuer;
////                this.expirationTime=expirationTime;
//            }
//
//
//    public Claims parseAndValidate(String token)
//    {
//        return Jwts.parser()
//                .setSigningKey(secretKey)
//                .requireIssuer(issuer)
//                .build()
//                .parseClaimsJws(token)
//                .getBody();
//    }
//
//    public boolean isValid(String token)
//    {
//        try
//        {
//            parseAndValidate(token);
//            return true;
//
//        }
//        catch(JwtException | IllegalArgumentException exe)
//        {
//            return false;
//        }
//    }
//
//
//
//
//}
