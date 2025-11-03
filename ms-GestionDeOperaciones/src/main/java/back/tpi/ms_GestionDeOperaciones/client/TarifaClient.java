package back.tpi.ms_GestionDeOperaciones.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class TarifaClient {

    private final RestTemplate restTemplate;

    @Value("${microservices.gestion-tarifas.url:http://localhost:8081}")
    private String tarifasServiceUrl;

    public boolean existeTarifa(Long tarifaId) {
        try {
            String url = tarifasServiceUrl + "/api/tarifas/" + tarifaId + "/existe";
            Boolean existe = restTemplate.getForObject(url, Boolean.class);
            return existe != null && existe;
        } catch (Exception e) {
            throw new RuntimeException("Error al verificar tarifa en ms-GestionDeCostosYTarifas: " + e.getMessage());
        }
    }

    public Object getTarifa(Long tarifaId) {
        try {
            String url = tarifasServiceUrl + "/api/tarifas/" + tarifaId;
            return restTemplate.getForObject(url, Object.class);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener tarifa: " + e.getMessage());
        }
    }

    public Double calcularCostoEstimado(Long tarifaId, Double distancia) {
        try {
            String url = tarifasServiceUrl + "/api/tarifas/" + tarifaId + "/calcular-costo?distancia=" + distancia;
            return restTemplate.getForObject(url, Double.class);
        } catch (Exception e) {
            throw new RuntimeException("Error al calcular costo: " + e.getMessage());
        }
    }
}
