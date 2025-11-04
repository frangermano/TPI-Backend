package back.tpi.ms_GestionDeOperaciones.controller;

import back.tpi.ms_GestionDeOperaciones.domain.EstadoSolicitud;
import back.tpi.ms_GestionDeOperaciones.domain.SolicitudTraslado;
import back.tpi.ms_GestionDeOperaciones.dto.SolicitudTrasladoDTO;
import back.tpi.ms_GestionDeOperaciones.service.SolicitudTrasladoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitudes-traslado")
@RequiredArgsConstructor
public class SolicitudTrasladoController {

    private final SolicitudTrasladoService service;

    /**
     * Crea una solicitud COMPLETA:
     * - Registra/verifica cliente si no existe
     * - Crea contenedor con identificación única
     * - Registra solicitud con estado PENDIENTE
     */
    @PostMapping("/completa")
    public ResponseEntity<SolicitudTraslado> crearSolicitudCompleta(@RequestBody SolicitudTrasladoDTO solicitudDTO) {
        try {
            SolicitudTraslado nuevaSolicitud = service.crearSolicitudCompleta(solicitudDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevaSolicitud);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Crea una solicitud simple (requiere que contenedor y cliente ya existan)
     */
    @PostMapping
    public ResponseEntity<SolicitudTraslado> crearSolicitud(@RequestBody SolicitudTraslado solicitud) {
        try {
            SolicitudTraslado nuevaSolicitud = service.crearSolicitud(solicitud);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevaSolicitud);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<SolicitudTraslado>> obtenerTodas() {
        return ResponseEntity.ok(service.obtenerTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitudTraslado> obtenerPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.obtenerPorId(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/numero/{numero}")
    public ResponseEntity<SolicitudTraslado> obtenerPorNumero(@PathVariable Integer numero) {
        try {
            return ResponseEntity.ok(service.obtenerPorNumero(numero));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<SolicitudTraslado>> obtenerPorEstado(@PathVariable EstadoSolicitud estado) {
        return ResponseEntity.ok(service.obtenerPorEstado(estado));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<SolicitudTraslado> actualizarEstado(
            @PathVariable Long id,
            @RequestParam EstadoSolicitud nuevoEstado) {
        try {
            return ResponseEntity.ok(service.actualizarEstado(id, nuevoEstado));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<SolicitudTraslado> finalizarSolicitud(
            @PathVariable Long id,
            @RequestParam Double costoFinal,
            @RequestParam Double tiempoReal) {
        try {
            return ResponseEntity.ok(service.finalizarSolicitud(id, costoFinal, tiempoReal));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarSolicitud(@PathVariable Long id) {
        try {
            service.eliminarSolicitud(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}