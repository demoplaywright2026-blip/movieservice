//package in.stackroute.config;
//
//
//import in.stackroute.security.JwtAuthFilter;
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//@Configuration
//@EnableWebSecurity
//@RequiredArgsConstructor
//public class SecurityConfig {
//
//    private final JwtAuthFilter jwtAuthFilter;
//
//    private final CustomAccessDeniedhandler customAccessDeniedhandler;
//    private final CustomAuthenticatedEntryPoint customAuthenticatedEntryPoint;
//
//
//    @Bean
//    public PasswordEncoder passwordEncoder()
//    {
//        return new BCryptPasswordEncoder(12);
//    }
//
//
//@Bean
//    public SecurityFilterChain securityFilter(HttpSecurity httpSecurity)
//        throws Exception
//    {
//        httpSecurity.csrf(csrf -> csrf.disable())
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests( auth ->
//
//                        auth.requestMatchers("/api/v1/hello").permitAll()
//                                .anyRequest().authenticated()
//
//                        )
//                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
//
//                .exceptionHandling(exe ->
//                        exe.authenticationEntryPoint(customAuthenticatedEntryPoint)
//                                .accessDeniedHandler(customAccessDeniedhandler)
//                );
//
//        return httpSecurity.build();
//
//    }
//}
