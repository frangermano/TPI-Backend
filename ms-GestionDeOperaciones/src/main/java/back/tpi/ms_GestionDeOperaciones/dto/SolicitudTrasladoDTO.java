package back.tpi.ms_GestionDeOperaciones.dto;

import back.tpi.ms_GestionDeOperaciones.domain.Cliente;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitudTrasladoDTO {

    // Datos del Cliente (se registra si no existe)
    private ClienteDTO cliente;

    // Datos del Contenedor (se crea nuevo)
    private ContenedorDTO contenedor;

    // ID de la tarifa a aplicar
    private Long tarifaId;

    // Datos del traslado
    private String direccionOrigen;
    private Double coordOrigenLat;
    private Double coordOrigenLng;

    private String direccionDestino;
    private Double coordDestinoLat;
    private Double coordDestinoLng;
}