package ec.prueba.reportes.api;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ec.prueba.reportes.bo.SolicitudBO;
import ec.prueba.reportes.dto.AnulacionEntrada;
import ec.prueba.reportes.dto.Pagina;
import ec.prueba.reportes.dto.SolicitudDetalle;
import ec.prueba.reportes.dto.SolicitudEntrada;
import jakarta.validation.Valid;

// API: las rutas de solicitudes. Empresa y usuario salen siempre del token.
@RestController
@RequestMapping("/v1/solicitudes")
public class SolicitudController {

    private final SolicitudBO solicitudBO;

    public SolicitudController(SolicitudBO solicitudBO) {
        this.solicitudBO = solicitudBO;
    }

    // Los @RequestParam son lo que va en la URL: ?estado=ING&page=0
    @GetMapping
    public Pagina consultar(
            @AuthenticationPrincipal Jwt token,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Integer convenioId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(name = "page", defaultValue = "0") int pagina,
            @RequestParam(name = "size", defaultValue = "10") int tamanio) {
        return solicitudBO.consultar(
                empresa(token), estado, convenioId, fechaDesde, fechaHasta, pagina, tamanio);
    }

    // Responde 201 (creado).
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> crear(@AuthenticationPrincipal Jwt token,
            @Valid @RequestBody SolicitudEntrada datos) {
        long id = solicitudBO.crear(empresa(token), token.getSubject(), datos);
        return Map.of("id", id);
    }

    // {id} es parte de la URL: /v1/solicitudes/5
    @GetMapping("/{id}")
    public SolicitudDetalle ver(@AuthenticationPrincipal Jwt token, @PathVariable long id) {
        return solicitudBO.ver(empresa(token), id);
    }

    @PutMapping("/{id}")
    public void editar(@AuthenticationPrincipal Jwt token, @PathVariable long id,
            @Valid @RequestBody SolicitudEntrada datos) {
        solicitudBO.editar(empresa(token), token.getSubject(), id, datos);
    }

    @PatchMapping("/{id}/anulacion")
    public void anular(@AuthenticationPrincipal Jwt token, @PathVariable long id,
            @Valid @RequestBody AnulacionEntrada datos) {
        solicitudBO.anular(empresa(token), token.getSubject(), id, datos.motivo());
    }

    // 202 = recibido; el reporte se arma después.
    @PostMapping("/{id}/generacion")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void generar(@AuthenticationPrincipal Jwt token, @PathVariable long id) {
        solicitudBO.generar(empresa(token), token.getSubject(), id);
    }

    @GetMapping("/{id}/descarga")
    public ResponseEntity<byte[]> descargar(@AuthenticationPrincipal Jwt token, @PathVariable long id) {
        byte[] archivo = solicitudBO.descargar(empresa(token), token.getSubject(), id);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=solicitud-" + id + ".csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=utf-8"))
                .body(archivo);
    }

    private int empresa(Jwt token) {
        Number empresaId = token.getClaim("empresaId");
        return empresaId.intValue();
    }
}
