package back.tpi.ms_GestionDeOperaciones.domain;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "tramo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Tramo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    String origen;

    @Column(nullable = false)
    String destino;

    @Column(nullable = false)
    String tipo_tramo;

    @Column(nullable = false)
    String estado;

    @Column(nullable = false)
    double costo_aproximado;

    @Column(nullable = false)
    double costo_real;

    @Column(nullable = false)
    DateTimeFormatter fecha_hora_inicio;

    @Column(nullable = false)
    DateTimeFormatter fecha_hora_fin;

    @Column(nullable = false)
    long camion_id;

    @Column(nullable = false)
    Ruta ruta;
}
