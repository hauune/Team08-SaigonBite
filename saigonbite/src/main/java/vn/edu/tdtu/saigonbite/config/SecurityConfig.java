package vn.edu.tdtu.saigonbite.config;

import static vn.edu.tdtu.saigonbite.persistence.Store.*;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import vn.edu.tdtu.saigonbite.persistence.Store;

@Configuration
public class SecurityConfig {
  @Bean
  UserDetailsService users(Store db) {
    return username ->
        db.read(
            c -> {
              var a =
                  one(c, "select * from accounts where username=? and status='ACTIVE'", username);
              if (a.isEmpty()) throw new UsernameNotFoundException("Unknown account");
              return User.withUsername(username)
                  .password(a.get("password_hash").toString())
                  .roles(a.get("role").toString())
                  .build();
            });
  }

  @Bean
  BCryptPasswordEncoder encoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  SecurityFilterChain chain(HttpSecurity h) throws Exception {
    return h.authorizeHttpRequests(
            a ->
                a.requestMatchers(
                        "/login", "/style.css", "/images/saigonbite.png", "/webjars/**", "/error")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
        .logout(l -> l.logoutSuccessUrl("/login?logout"))
        .build();
  }
}
