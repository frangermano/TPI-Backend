package back.tpi.ms_GestionDeOperaciones.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class ContenedorClient {

    private final RestTemplate restTemplate;

    @Value("${microservices.gestion-infraestructura.url:http://localhost:8082}")
    private String infraestructuraServiceUrl;


    public boolean existeContenedor(Long contenedorId) {
        try {
            String url = infraestructuraServiceUrl + "/api/contenedores/" + contenedorId + "/existe";
            Boolean existe = restTemplate.getForObject(url, Boolean.class);
            return existe != null && existe;
        } catch (Exception e) {
            throw new RuntimeException("Error al verificar contenedor en ms-GestionDeInfraestructura: " + e.getMessage());
        }
    }

    public Object getContenedor(Long contenedorId) {
        try {
            String url = infraestructuraServiceUrl + "/api/contenedores/" + contenedorId;
            return restTemplate.getForObject(url, Object.class);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener contenedor: " + e.getMessage());
        }
    }
}
