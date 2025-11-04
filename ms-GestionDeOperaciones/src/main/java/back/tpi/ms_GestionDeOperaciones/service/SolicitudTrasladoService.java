package back.tpi.ms_GestionDeOperaciones.service;

import back.tpi.ms_GestionDeOperaciones.client.TarifaClient;
import back.tpi.ms_GestionDeOperaciones.domain.Cliente;
import back.tpi.ms_GestionDeOperaciones.domain.Contenedor;
import back.tpi.ms_GestionDeOperaciones.domain.EstadoSolicitud;
import back.tpi.ms_GestionDeOperaciones.domain.SolicitudTraslado;
import back.tpi.ms_GestionDeOperaciones.dto.SolicitudTrasladoDTO;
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
    private final ClienteService clienteService;
    private final ContenedorService contenedorService;
    private final TarifaClient tarifaClient;

    /**
     * Crea una nueva solicitud de traslado completa:
     * a) Crea el contenedor con peso y volumen (identificación única implícita en el ID)
     * b) Registra el cliente si no existe previamente
     * c) Las solicitudes registran estado PENDIENTE
     */
    @Transactional
    public SolicitudTraslado crearSolicitudCompleta(SolicitudTrasladoDTO solicitudDTO) {
        log.info("Iniciando creación de solicitud de traslado completa");

        // b) REGISTRAR O VERIFICAR CLIENTE (LOCAL)
        Cliente cliente = clienteService.obtenerORegistrarCliente(solicitudDTO.getCliente());
        log.info("Cliente procesado con ID: {}", cliente.getId());

        // a) CREAR CONTENEDOR CON IDENTIFICACIÓN ÚNICA (peso y volumen)
        Contenedor contenedor = contenedorService.crearContenedor(solicitudDTO.getContenedor(), cliente);
        log.info("Contenedor creado con ID: {}, peso: {}kg, volumen: {}m³",
                contenedor.getId(), contenedor.getPeso(), contenedor.getVolumen());

        // VALIDAR TARIFA (REMOTO)
        if (!tarifaClient.existeTarifa(solicitudDTO.getTarifaId())) {
            throw new RuntimeException("La tarifa con ID " + solicitudDTO.getTarifaId() + " no existe");
        }

        // CALCULAR DISTANCIA Y COSTOS
        Double distancia = calcularDistancia(
                solicitudDTO.getCoordOrigenLat(),
                solicitudDTO.getCoordOrigenLng(),
                solicitudDTO.getCoordDestinoLat(),
                solicitudDTO.getCoordDestinoLng()
        );

        // El costo puede depender de distancia, peso y volumen
        Double costoEstimado = tarifaClient.calcularCostoEstimado(solicitudDTO.getTarifaId(), distancia);
        Double tiempoEstimado = distancia / 50.0; // 50 km/h promedio

        // c) CREAR SOLICITUD DE TRASLADO CON ESTADO PENDIENTE
        SolicitudTraslado solicitud = SolicitudTraslado.builder()
                .numero(generarNumeroSolicitud())
                .cliente(cliente)
                .contenedor(contenedor)
                .tarifaId(solicitudDTO.getTarifaId())
                .direccionOrigen(solicitudDTO.getDireccionOrigen())
                .coordOrigenLat(solicitudDTO.getCoordOrigenLat())
                .coordOrigenLng(solicitudDTO.getCoordOrigenLng())
                .direccionDestino(solicitudDTO.getDireccionDestino())
                .coordDestinoLat(solicitudDTO.getCoordDestinoLat())
                .coordDestinoLng(solicitudDTO.getCoordDestinoLng())
                .estado(EstadoSolicitud.PENDIENTE) // c) Estado inicial
                .costoEstimado(costoEstimado)
                .tiempoEstimado(tiempoEstimado)
                .fechaSolicitud(LocalDateTime.now())
                .build();

        SolicitudTraslado solicitudGuardada = repository.save(solicitud);
        log.info("Solicitud de traslado creada exitosamente con ID: {}, número: {} y estado: {}",
                solicitudGuardada.getId(),
                solicitudGuardada.getNumero(),
                solicitudGuardada.getEstado());

        return solicitudGuardada;
    }

    /**
     * Método para crear solicitud simple (requiere que cliente y contenedor ya existan)
     */
    @Transactional
    public SolicitudTraslado crearSolicitud(SolicitudTraslado solicitud) {
        // Validar que exista la tarifa
        if (!tarifaClient.existeTarifa(solicitud.getTarifaId())) {
            throw new RuntimeException("La tarifa con ID " + solicitud.getTarifaId() + " no existe");
        }

        // Establecer valores iniciales
        solicitud.setNumero(generarNumeroSolicitud());
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);
        solicitud.setFechaSolicitud(LocalDateTime.now());

        // Calcular costo estimado
        Double distancia = calcularDistancia(
                solicitud.getCoordOrigenLat(),
                solicitud.getCoordOrigenLng(),
                solicitud.getCoordDestinoLat(),
                solicitud.getCoordDestinoLng()
        );

        Double costoEstimado = tarifaClient.calcularCostoEstimado(solicitud.getTarifaId(), distancia);
        solicitud.setCostoEstimado(costoEstimado);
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

    // ========== MÉTODOS AUXILIARES ==========

    /**
     * Genera un número único para la solicitud
     */
    private Integer generarNumeroSolicitud() {
        return repository.findAll().stream()
                .map(SolicitudTraslado::getNumero)
                .max(Integer::compareTo)
                .map(n -> n + 1)
                .orElse(1000);
    }

    /**
     * Calcula distancia entre coordenadas (fórmula de Haversine)
     */
    private Double calcularDistancia(Double lat1, Double lon1, Double lat2, Double lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return 100.0; // Distancia por defecto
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