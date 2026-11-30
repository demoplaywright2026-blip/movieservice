//package in.stackroute.config;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.MediaType;
//import org.springframework.security.access.AccessDeniedException;
//import org.springframework.security.web.access.AccessDeniedHandler;
//import org.springframework.stereotype.Component;
//
//import java.io.IOException;
//import java.time.LocalDateTime;
//import java.util.LinkedHashMap;
//import java.util.Map;
//
//@Component
//public class CustomAccessDeniedhandler implements AccessDeniedHandler {
//    @Override
//    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
//
//        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
//        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
//
////        CUSTOM MESSAGE THAT WILL BE SENT AS A RESPONSE BACK TO THE CLIENT
//
//        Map<String,Object> errorMessage=new LinkedHashMap<>();
//
//
//
//        errorMessage.put("timestamp", LocalDateTime.now().toString());
//        errorMessage.put("status", HttpStatus.FORBIDDEN.value());
//                errorMessage.put("error","FORBIDDEN");
//                        errorMessage.put("message","You don't have permission to access this resource");
//                        errorMessage.put("errorDetails",accessDeniedException.getMessage());
//
//        new ObjectMapper().writeValue(response.getOutputStream(),errorMessage);
//
//    }
//}
