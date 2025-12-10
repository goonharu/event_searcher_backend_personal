package com.example.ssc.security;

import com.example.ssc.config.PasswordEncoderBean;
import com.example.ssc.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.PasswordManagementDsl;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoderBean passwordEncoderBean;

    public SecurityConfig(JwtFilter jwtFilter, CustomUserDetailsService userDetailsService, PasswordEncoderBean passwordEncoderBean) {
        this.jwtFilter = jwtFilter;
        this.userDetailsService = userDetailsService;
        this.passwordEncoderBean = passwordEncoderBean;
    }

   @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoderBean.encoder()); // Use the injected bean
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> {
                CorsConfiguration config = new CorsConfiguration();
                config.addAllowedOriginPattern("*");
                config.addAllowedHeader("*");
                config.addAllowedMethod("*");
                config.setAllowCredentials(true);
                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", config);
                cors.configurationSource(source);
            })
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider()) // Register the provider
            .authorizeHttpRequests(auth -> auth
                    // auth endpoints
                .requestMatchers("/api/auth/**").permitAll()

                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .requestMatchers("/error").permitAll()
                    .requestMatchers("/api/auth/validate").permitAll()

                    // public event endpoints
                    .requestMatchers("/api/event/events", "/api/event/events/{id}").permitAll()

                    .requestMatchers("/api/event/popular").permitAll()
                    .requestMatchers("/api/event/upcoming").permitAll()

                    // payment anyone can pay us ;)
                    .requestMatchers("/product", "/product/**").permitAll()

                    .requestMatchers("/api/transaction", "/api/transaction/owned_transactions/**").authenticated()
                    // allow webhook
                    .requestMatchers("/api/webhook","/api/webhook/**" ).permitAll()

                    // must login to create events
                    .requestMatchers("/api/event/create").authenticated()

                    .requestMatchers("/api/booking/my").authenticated()
                    .requestMatchers("/api/event/hostedEvents").authenticated()

                    // must login to book events
                    .requestMatchers("/api/booking/book").authenticated()

                    .requestMatchers("/api/stage/**").permitAll()

                    .anyRequest().authenticated()
            )

            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
