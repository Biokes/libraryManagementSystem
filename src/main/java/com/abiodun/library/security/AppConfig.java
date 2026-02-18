package com.abiodun.library.security;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class AppConfig {
  @Bean
    public PasswordEncoder passwordEncoder(){
      return new BCryptPasswordEncoder();
  }
  @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception{
      http.csrf(httpSecurityCsrfConfigurer -> {
          httpSecurityCsrfConfigurer
                  .ignoringRequestMatchers("/h2-console/**")
                  .disable();
      })
              .headers(httpSecurityHeadersConfigurer -> {
                  httpSecurityHeadersConfigurer.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin);
              })
              .authorizeHttpRequests(
                      authorizationManagerRequestMatcherRegistry -> authorizationManagerRequestMatcherRegistry
                              .requestMatchers("/h2-console/**").permitAll()
                              .requestMatchers(HttpMethod.GET,"/api/v1/**").permitAll()
                              .requestMatchers(HttpMethod.POST, "/api/v1/**").authenticated()
                              .requestMatchers(HttpMethod.PUT, "/api/v1/**").authenticated()
                              .requestMatchers(HttpMethod.DELETE, "/api/v1/**").authenticated()

              ).httpBasic(Customizer.withDefaults());
      return http.build();
  }
  @Bean
    public UserDetailsService userDetailsService(){
      UserDetails user = User.builder()
              .password(passwordEncoder().encode("password"))
              .username("librarian")
              .roles("USER")
              .build();
      return new InMemoryUserDetailsManager(user);
  }
  @Bean
    public ModelMapper modelMapper(){
      return new ModelMapper();
  }
}
