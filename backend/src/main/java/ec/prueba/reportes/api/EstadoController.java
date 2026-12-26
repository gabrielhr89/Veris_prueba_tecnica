package ec.prueba.reportes.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import ec.prueba.reportes.bo.EstadoBO;
import ec.prueba.reportes.dto.EstadoDTO;

// API: los estados para el filtro del front.
@RestController
public class EstadoController {

    private final EstadoBO estadoBO;

    public EstadoController(EstadoBO estadoBO) {
        this.estadoBO = estadoBO;
    }

    @GetMapping("/v1/estados")
    public List<EstadoDTO> listar() {
        return estadoBO.listar();
    }
}
