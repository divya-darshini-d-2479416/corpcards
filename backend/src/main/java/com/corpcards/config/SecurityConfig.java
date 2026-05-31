//This file decides who has access to what
package com.corpcards.config;

import com.corpcards.security.CustomUserDetailsService;
import com.corpcards.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration //this class has application settings
@EnableWebSecurity //to enable spring security
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter; //to check jwt token
    private final CustomUserDetailsService userDetailsService; //loads user from db

    private static final String[] PUBLIC_URLS = {
            "/auth/**", "/v3/api-docs/**", "/swagger-ui/**",
            "/swagger-ui.html", "/actuator/health", "/actuator/info"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception { //all the rules are defined in this method
        return http.csrf(AbstractHttpConfigurer::disable) //cross site request forgery
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) //cross-origin resource sharing
                .headers(h -> h.frameOptions(f -> f.disable()))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_URLS).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // Anyone logged in can READ orgs, programs, users (for dropdowns)
                        .requestMatchers(HttpMethod.GET, "/organizations/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/programs/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/users/**").authenticated()
                        // Only Admin/CorpAdmin can CREATE orgs and programs
                        .requestMatchers(HttpMethod.POST, "/organizations/**").hasAnyRole("CORP_ADMIN","ADMIN")
                        .requestMatchers(HttpMethod.POST, "/programs/**").hasAnyRole("CORP_ADMIN","ADMIN")
                        // Card issuance - IssuerOps or Admin
                        .requestMatchers("/cards/issuance/**").hasAnyRole("ISSUER_OPS","ADMIN")
                        // Finance - statements and exports
                        .requestMatchers("/exports/**", "/statements/**").hasAnyRole("FINANCE","ADMIN","CORP_ADMIN","ISSUER_OPS")
                        .requestMatchers("/breaches/**").hasAnyRole("COMPLIANCE","ADMIN","MANAGER","FINANCE")
                        // Compliance
                        .requestMatchers("/compliance/**", "/audit/**").hasAnyRole("COMPLIANCE","ADMIN")
                        // All other authenticated
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider p = new DaoAuthenticationProvider();
        p.setUserDetailsService(userDetailsService);
        p.setPasswordEncoder(passwordEncoder());
        return p;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration c) throws Exception {
        return c.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(List.of("http://localhost:3000","http://localhost:3002","http://localhost:4200"));
        c.setAllowedMethods(Arrays.asList("GET","POST","PUT","DELETE","PATCH","OPTIONS"));
        c.setAllowedHeaders(Arrays.asList("Authorization","Content-Type","X-Requested-With"));
        c.setExposedHeaders(List.of("Authorization"));
        c.setAllowCredentials(true);
        c.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/**", c);
        return s;
    }
}