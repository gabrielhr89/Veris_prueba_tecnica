package ec.prueba.reportes.bo;

import java.util.List;

import org.springframework.stereotype.Service;

import ec.prueba.reportes.dao.ConvenioDAO;
import ec.prueba.reportes.dto.ConvenioDTO;

// BO: las reglas. Aquí solo pide la lista.
@Service
public class ConvenioBO {

    private final ConvenioDAO convenioDAO;

    public ConvenioBO(ConvenioDAO convenioDAO) {
        this.convenioDAO = convenioDAO;
    }

    public List<ConvenioDTO> listar(int empresaId) {
        return convenioDAO.listar(empresaId);
    }
}
