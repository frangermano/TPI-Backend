package back.tpi.ms_GestionDeCostosYTarifas.domain;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Entity
@Table(name = "tarifa")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Tarifa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    String nombre;

    // Referencia al camión en otro microservicio
    @Column(name = "patente_camion")
    String patenteCamion;

    @Column(nullable = false)
    double valor_combustible_litro;

    @Column(nullable = false)
    double cargo_gestion_trama;

    @Column(nullable = false)
    @Temporal(TemporalType.DATE)
    Date fecha_vigencia;

    // IDs de referencia a otros microservicios
    @Column(name = "id_tipo_camion")
    Long idTipoCamion;

    @Column(name = "id_deposito")
    Long idDeposito;
}