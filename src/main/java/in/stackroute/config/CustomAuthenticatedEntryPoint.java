//package in.stackroute.config;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.MediaType;
//import org.springframework.security.core.AuthenticationException;
//import org.springframework.security.web.AuthenticationEntryPoint;
//import org.springframework.stereotype.Component;
//
//import java.io.IOException;
//import java.time.LocalDateTime;
//import java.util.LinkedHashMap;
//import java.util.Map;
//
//@Component
//public class CustomAuthenticatedEntryPoint implements AuthenticationEntryPoint {
//    @Override
//    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
//
//        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
//        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//
////        CUSTOM MESSAGE THAT WILL BE SENT AS A RESPONSE BACK TO THE CLIENT
//
//        Map<String,Object> errorMessage=new LinkedHashMap<>();
//
//
//
//        errorMessage.put("timestamp", LocalDateTime.now().toString());
//        errorMessage.put("status", HttpStatus.UNAUTHORIZED.value());
//        errorMessage.put("error","UnAuthorized");
//        errorMessage.put("message","Authentication is required to access this resource");
//        errorMessage.put("errorDetails",authException.getMessage());
//
//        new ObjectMapper().writeValue(response.getOutputStream(),errorMessage);
//    }
//}
