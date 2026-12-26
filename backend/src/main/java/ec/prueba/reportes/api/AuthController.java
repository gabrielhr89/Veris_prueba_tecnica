package ec.prueba.reportes.api;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import ec.prueba.reportes.bo.AuthBO;
import ec.prueba.reportes.dto.LoginEntrada;
import ec.prueba.reportes.dto.LoginRespuesta;
import jakarta.validation.Valid;

// API: recibe la petición de login.
@RestController
public class AuthController {

    private final AuthBO authBO;

    public AuthController(AuthBO authBO) {
        this.authBO = authBO;
    }

    // @RequestBody lee el JSON y @Valid revisa las validaciones del DTO.
    @PostMapping("/v1/auth/login")
    public LoginRespuesta ingresar(@Valid @RequestBody LoginEntrada entrada) {
        return authBO.ingresar(entrada.usuario(), entrada.clave());
    }
}
