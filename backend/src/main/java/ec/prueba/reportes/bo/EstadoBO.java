package ec.prueba.reportes.bo;

import java.util.List;

import org.springframework.stereotype.Service;

import ec.prueba.reportes.dao.EstadoDAO;
import ec.prueba.reportes.dto.EstadoDTO;

// BO: aquí solo pide la lista.
@Service
public class EstadoBO {

    private final EstadoDAO estadoDAO;

    public EstadoBO(EstadoDAO estadoDAO) {
        this.estadoDAO = estadoDAO;
    }

    public List<EstadoDTO> listar() {
        return estadoDAO.listar();
    }
}
