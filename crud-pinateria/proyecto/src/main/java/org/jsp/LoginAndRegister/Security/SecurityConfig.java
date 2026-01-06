package org.jsp.LoginAndRegister.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        @SuppressWarnings("deprecation")
        @Bean
        public org.springframework.security.crypto.password.PasswordEncoder passwordEncoder() {
                return org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance();
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .authorizeHttpRequests((requests) -> requests
                                                .requestMatchers("/", "/login", "/register", "/css/**", "/js/**",
                                                                "/images/**", "/cart/catalogo", "/cart/view",
                                                                "/logout-success")
                                                .permitAll() // Ver catálogo y carrito vacío es público
                                                .requestMatchers("/cart/add/**", "/cart/checkout", "/cart/remove/**")
                                                .authenticated() // Agregar, Pagar, Eliminar requiere Login
                                                .anyRequest().authenticated())
                                .formLogin((form) -> form
                                                .loginPage("/login")
                                                .defaultSuccessUrl("/dashboard", true)
                                                .permitAll())
                                .logout((logout) -> logout
                                                .logoutUrl("/logout")
                                                .logoutSuccessUrl("/logout-success")
                                                .permitAll());

                return http.build();
        }
}
