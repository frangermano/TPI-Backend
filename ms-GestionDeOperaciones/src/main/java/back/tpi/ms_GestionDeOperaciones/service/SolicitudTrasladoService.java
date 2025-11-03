package back.tpi.ms_GestionDeOperaciones.service;

import back.tpi.ms_GestionDeOperaciones.client.ContenedorClient;
import back.tpi.ms_GestionDeOperaciones.client.TarifaClient;
import back.tpi.ms_GestionDeOperaciones.domain.EstadoSolicitud;
import back.tpi.ms_GestionDeOperaciones.domain.SolicitudTraslado;
import back.tpi.ms_GestionDeOperaciones.repository.SolicitudTrasladoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SolicitudTrasladoService {

    private final SolicitudTrasladoRepository repository;
    private final ContenedorClient contenedorClient;
    private final TarifaClient tarifaClient;

    @Transactional
    public SolicitudTraslado crearSolicitud(SolicitudTraslado solicitud) {
        // Validar que exista el contenedor en el otro microservicio
        if (!contenedorClient.existeContenedor(solicitud.getContenedorId())) {
            throw new RuntimeException("El contenedor con ID " + solicitud.getContenedorId() + " no existe");
        }

        // Validar que exista la tarifa en el otro microservicio
        if (!tarifaClient.existeTarifa(solicitud.getTarifaId())) {
            throw new RuntimeException("La tarifa con ID " + solicitud.getTarifaId() + " no existe");
        }

        // Establecer valores iniciales
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        solicitud.setFechaSolicitud(LocalDateTime.now());

        // Calcular costo estimado (ejemplo simple)
        Double distancia = calcularDistancia(
                solicitud.getCoordOrigenLat(),
                solicitud.getCoordOrigenLng(),
                solicitud.getCoordDestinoLat(),
                solicitud.getCoordDestinoLng()
        );

        Double costoEstimado = tarifaClient.calcularCostoEstimado(solicitud.getTarifaId(), distancia);
        solicitud.setCostoEstimado(costoEstimado);

        // Estimar tiempo (ejemplo: 50 km/h promedio)
        solicitud.setTiempoEstimado(distancia / 50.0);

        return repository.save(solicitud);
    }

    @Transactional(readOnly = true)
    public List<SolicitudTraslado> obtenerTodas() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public SolicitudTraslado obtenerPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada con ID: " + id));
    }

    @Transactional(readOnly = true)
    public SolicitudTraslado obtenerPorNumero(Integer numero) {
        return repository.findByNumero(numero)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada con número: " + numero));
    }

    @Transactional(readOnly = true)
    public List<SolicitudTraslado> obtenerPorEstado(EstadoSolicitud estado) {
        return repository.findByEstado(estado);
    }


    @Transactional
    public SolicitudTraslado actualizarEstado(Long id, EstadoSolicitud nuevoEstado) {
        SolicitudTraslado solicitud = obtenerPorId(id);
        solicitud.setEstado(nuevoEstado);

        // Actualizar fechas según el estado
        switch (nuevoEstado) {
            case EN_PROCESO:
                solicitud.setFechaInicio(LocalDateTime.now());
                break;
            case COMPLETADA:
            case CANCELADA:
                solicitud.setFechaFinalizacion(LocalDateTime.now());
                break;
        }

        return repository.save(solicitud);
    }



    @Transactional
    public SolicitudTraslado finalizarSolicitud(Long id, Double costoFinal, Double tiempoReal) {
        SolicitudTraslado solicitud = obtenerPorId(id);
        solicitud.setEstado(EstadoSolicitud.COMPLETADA);
        solicitud.setCostoFinal(costoFinal);
        solicitud.setTiempoReal(tiempoReal);
        solicitud.setFechaFinalizacion(LocalDateTime.now());

        return repository.save(solicitud);
    }

    @Transactional
    public void eliminarSolicitud(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Solicitud no encontrada con ID: " + id);
        }
        repository.deleteById(id);
    }

    // Metodo auxiliar para calcular distancia entre coordenadas (fórmula de Haversine)
    private Double calcularDistancia(Double lat1, Double lon1, Double lat2, Double lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return 100.0; // Distancia por defecto si no hay coordenadas
        }

        final int R = 6371; // Radio de la Tierra en km

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }
}