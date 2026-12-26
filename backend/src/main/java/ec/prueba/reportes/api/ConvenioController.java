package ec.prueba.reportes.api;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.prueba.reportes.bo.ConvenioBO;
import ec.prueba.reportes.dto.ConvenioDTO;

// API: recibe la petición.
@RestController
public class ConvenioController {

    private final ConvenioBO convenioBO;

    public ConvenioController(ConvenioBO convenioBO) {
        this.convenioBO = convenioBO;
    }

    // Jwt es el token ya validado. La empresa sale de ahí, nunca de lo que envía el front.
    @GetMapping("/v1/convenios")
    public List<ConvenioDTO> listar(@AuthenticationPrincipal Jwt token) {
        Number empresaId = token.getClaim("empresaId");
        return convenioBO.listar(empresaId.intValue());
    }
}
