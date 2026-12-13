package ort.da.obligatorioDA.presentador;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import tools.jackson.databind.ObjectMapper;

// Una conexión SSE por sesión de navegador: por acá le llegan las actualizaciones automáticas.
@Component
@Scope("session")
public class BrowserConnection {
    private static final long TIMEOUT = 30 * 60 * 1000; // igual a la sesión por defecto

    private final ObjectMapper objectMapper;
    private SseEmitter emitter;

    public BrowserConnection(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void connect() {
        close(); // si la sesión ya tenía una conexión, se cierra
        emitter = new SseEmitter(TIMEOUT);
    }

    public SseEmitter getEmitter() {
        return emitter;
    }

    public void close() {
        if (emitter != null) {
            emitter.complete();
            emitter = null;
        }
    }

    public void sendJson(Object data) {
        if (emitter == null) {
            return;
        }
        try {
            emitter.send(objectMapper.writeValueAsString(data));
        } catch (Exception e) {
            // el navegador se fue: no es un error de negocio, se cierra la conexión
            close();
        }
    }
}
