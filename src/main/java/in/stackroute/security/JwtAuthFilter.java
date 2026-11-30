//package in.stackroute.security;
//
//import io.jsonwebtoken.Claims;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.HttpHeaders;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//
//import java.util.Collections;
//
//@Component
//@RequiredArgsConstructor
//public class JwtAuthFilter extends OncePerRequestFilter {
//
//    private final JwTUtil jwTUtil;
//private static final String BEARER_PREFIX="Bearer ";
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//                                    HttpServletResponse response,
//                                    FilterChain filterChain) throws ServletException, IOException {
////        get The Authroization header
//
//        String authHeader=request.getHeader(HttpHeaders.AUTHORIZATION);
////        String authHeader=request.getHeader("Authorization");
//        if(authHeader !=null && authHeader.startsWith(BEARER_PREFIX))
//        {
//            String token=authHeader.substring(BEARER_PREFIX.length());
//
//            try{
//
//                Claims claims=jwTUtil.parseAndValidate(token);
//                String userId=claims.getSubject();
//
//
//                UsernamePasswordAuthenticationToken authetication=
//                        new UsernamePasswordAuthenticationToken(userId,null, Collections.emptyList());
//
//                SecurityContextHolder.getContext().setAuthentication(authetication);
//
//            }
//            catch(Exception exe)
//            {
//
//                SecurityContextHolder.clearContext();
//
//            }
//        }
//
//        filterChain.doFilter(request,response);
//    }
//}
