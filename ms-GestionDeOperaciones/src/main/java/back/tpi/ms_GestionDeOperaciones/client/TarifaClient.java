package back.tpi.ms_GestionDeOperaciones.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class TarifaClient {

    private final RestClient restClient;

    @Value("${microservices.gestion-tarifas.url:http://localhost:8081}")
    private String tarifasServiceUrl;

    /**
     * Verifica si existe una tarifa
     */
    public boolean existeTarifa(Long tarifaId) {
        try {
            Boolean existe = restClient.get()
                    .uri(tarifasServiceUrl + "/api/tarifas/{id}/existe", tarifaId)
                    .retrieve()
                    .body(Boolean.class);

            return existe != null && existe;
        } catch (Exception e) {
            log.error("Error al verificar tarifa: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene una tarifa por su ID
     */
    public Object getTarifa(Long tarifaId) {
        try {
            return restClient.get()
                    .uri(tarifasServiceUrl + "/api/tarifas/{id}", tarifaId)
                    .retrieve()
                    .body(Object.class);
        } catch (Exception e) {
            log.error("Error al obtener tarifa: {}", e.getMessage());
            throw new RuntimeException("Error al obtener tarifa: " + e.getMessage());
        }
    }

    /**
     * Calcula el costo estimado según la tarifa y distancia
     */
    public Double calcularCostoEstimado(Long tarifaId, Double distancia) {
        try {
            return restClient.get()
                    .uri(tarifasServiceUrl + "/api/tarifas/{id}/calcular-costo?distancia={distancia}",
                            tarifaId, distancia)
                    .retrieve()
                    .body(Double.class);
        } catch (Exception e) {
            log.error("Error al calcular costo: {}", e.getMessage());
            throw new RuntimeException("Error al calcular costo: " + e.getMessage());
        }
    }
}