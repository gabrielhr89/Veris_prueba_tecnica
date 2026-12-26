package ec.prueba.reportes.bo;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import ec.prueba.reportes.dao.UsuarioDAO;
import ec.prueba.reportes.dto.LoginRespuesta;
import ec.prueba.reportes.modelo.Usuario;

// BO: las reglas del login.
@Service
public class AuthBO {

    // El token dura 15 minutos.
    private static final long DURACION_SEGUNDOS = 900;

    private final UsuarioDAO usuarioDAO;
    private final PasswordEncoder cifrador;
    private final JwtEncoder generadorToken;

    public AuthBO(UsuarioDAO usuarioDAO, PasswordEncoder cifrador, JwtEncoder generadorToken) {
        this.usuarioDAO = usuarioDAO;
        this.cifrador = cifrador;
        this.generadorToken = generadorToken;
    }

    public LoginRespuesta ingresar(String username, String clave) {
        Usuario usuario = usuarioDAO.buscar(username);

        // matches compara la clave escrita con el hash guardado.
        // El mensaje es el mismo en ambos casos, para no revelar qué usuarios existen.
        if (usuario == null || !cifrador.matches(clave, usuario.claveHash())) {
            throw new NegocioException(HttpStatus.UNAUTHORIZED, "CREDENCIALES", "Usuario o clave incorrectos.");
        }

        // Datos que viajan dentro del token.
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .subject(usuario.username())
                .claim("empresaId", usuario.empresaId())
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(DURACION_SEGUNDOS))
                .build();

        // HS256: se firma con el secreto JWT_SECRET.
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = generadorToken.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();

        return new LoginRespuesta(token, DURACION_SEGUNDOS);
    }
}
