package ec.prueba.reportes.config;

import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

// Configuración de seguridad. Cada método con @Bean crea un objeto que Spring usa.
@Configuration
public class Seguridad {

    @Value("${app.jwt-secreto}")
    private String secreto;

    @Value("${app.cors-origen}")
    private String origenPermitido;

    // Qué peticiones pasan y cuáles necesitan token.
    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        // La sintaxis x -> ... es como una función flecha.
        http.csrf(csrf -> csrf.disable()); // no usamos cookies, el token va en la cabecera
        http.cors(Customizer.withDefaults());
        http.sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        http.authorizeHttpRequests(reglas -> reglas
                .requestMatchers(HttpMethod.POST, "/v1/auth/login").permitAll()
                .requestMatchers("/error").permitAll()
                .anyRequest().authenticated());
        http.oauth2ResourceServer(servidor -> servidor.jwt(Customizer.withDefaults()));
        return http.build();
    }

    // Para comparar claves contra el hash BCrypt.
    @Bean
    public PasswordEncoder cifrador() {
        return new BCryptPasswordEncoder();
    }

    // Firma los tokens.
    @Bean
    public JwtEncoder generadorToken() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(llave()));
    }

    // Revisa la firma y la fecha de los tokens que llegan.
    @Bean
    public JwtDecoder validadorToken() {
        return NimbusJwtDecoder.withSecretKey(llave()).macAlgorithm(MacAlgorithm.HS256).build();
    }

    // CORS: solo el front puede llamar a la API desde el navegador.
    // El nombre del método importa: Spring Security lo busca como "corsConfigurationSource".
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of(origenPermitido));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", cors);
        return fuente;
    }

    private SecretKey llave() {
        return new SecretKeySpec(secreto.getBytes(), "HmacSHA256");
    }
}
