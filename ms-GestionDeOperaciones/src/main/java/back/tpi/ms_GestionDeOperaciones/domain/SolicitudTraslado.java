package back.tpi.ms_GestionDeOperaciones.domain;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitud_traslado")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SolicitudTraslado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(unique = true, nullable = false)
    Integer numero;

    // ====== IDs DE REFERENCIA A OTROS MICROSERVICIOS ======
    @Column(nullable = false)
    Long contenedorId;  // ID del contenedor (en ms-contenedores)

    @Column(nullable = false)
    Long tarifaId;      // ID de la tarifa (en ms-tarifas o donde esté)

    // ====== DATOS DE LA SOLICITUD ======
    @Column(nullable = false)
    Cliente cliente;

    @Column(nullable = false)
    String direccionOrigen;

    Double coordOrigenLat;
    Double coordOrigenLng;

    @Column(nullable = false)
    String direccionDestino;

    Double coordDestinoLat;
    Double coordDestinoLng;

    @Column(nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    EstadoSolicitud estado;

    Double costoEstimado;
    Double tiempoEstimado; // en horas
    Double tiempoReal;     // en horas
    Double costoFinal;

    @Column(nullable = false)
    LocalDateTime fechaSolicitud;

    LocalDateTime fechaInicio;
    LocalDateTime fechaFinalizacion;

}
