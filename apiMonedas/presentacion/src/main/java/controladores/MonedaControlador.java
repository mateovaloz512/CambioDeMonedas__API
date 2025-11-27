package monedas.api.aplicacion.presentacion;

import java.util.List;
import java.util.Date;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import monedas.api.dominio.entidades.Moneda;
import monedas.api.dominio.entidades.CambioMoneda;
import monedas.api.dominio.DTOs.PeriodoDto;
import monedas.api.core.servicios.IMonedaServicio;

@RestController
@RequestMapping("/api/monedas")
public class MonedaControlador {

    private final IMonedaServicio servicio;

    public MonedaControlador(IMonedaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/listar")
    public List<Moneda> listar() {
        return servicio.listar();
    }

    @GetMapping("/obtener/{id}")
    public Moneda obtener(@PathVariable long id) {
        return servicio.obtener(id);
    }

    @GetMapping("/buscar/{nombre}")
    public List<Moneda> buscar(@PathVariable String nombre) {
        return servicio.buscar(nombre);
    }

    @GetMapping("/buscarporpais/{nombre}")
    public Moneda buscarPorPais(@PathVariable String nombre) {
        return servicio.buscarPorPais(nombre);
    }

    @PostMapping("/agregar")
    public Moneda crear(@RequestBody Moneda moneda) {
        return servicio.agregar(moneda);
    }

    @PutMapping("/modificar")
    public Moneda actualizar(@RequestBody Moneda moneda) {
        return servicio.modificar(moneda);
    }

    @DeleteMapping("/eliminar/{id}")
    public boolean eliminar(@PathVariable long id) {
        return servicio.eliminar(id);
    }

    @PostMapping("/listarporperiodo")
    public List<CambioMoneda> listarPorPeriodo(@RequestBody PeriodoDto periodo) {
        System.out.println("periodo=" + periodo.getDesde() + " " + periodo.getHasta() + " idmoneda=" + periodo.getIdMoneda());
        return servicio.listarPorPeriodo(periodo.getIdMoneda(), periodo.getDesde(), periodo.getHasta());
    }

    // NUEVO ENDPOINT - Para obtener datos formateados para Postman
    @PostMapping("/tipo-cambio/periodo")
    public ResponseEntity<?> obtenerTipoCambioPeriodo(@RequestBody PeriodoDto periodo) {
        try {
            // 1. Validar que vengan los parámetros (corregido para tipos primitivos)
            if (periodo.getIdMoneda() <= 0 || periodo.getDesde() == null || periodo.getHasta() == null) {
                return ResponseEntity.badRequest().body(new ErrorResponse(
                    "Faltan parámetros: idMoneda debe ser mayor a 0, desde y hasta son requeridos"
                ));
            }

            // 2. Usar tu servicio existente para obtener los datos
            List<CambioMoneda> cambios = servicio.listarPorPeriodo(
                periodo.getIdMoneda(), 
                periodo.getDesde(), 
                periodo.getHasta()
            );

            // 3. Retornar los datos en formato estructurado para Postman
            return ResponseEntity.ok(new TipoCambioResponse(
                true,
                periodo.getIdMoneda(),
                new Periodo(periodo.getDesde().toString(), periodo.getHasta().toString()),
                cambios.size(),
                cambios
            ));

        } catch (Exception error) {
            System.err.println("Error en consulta por periodo: " + error.getMessage());
            return ResponseEntity.internalServerError().body(new ErrorResponse(
                "Error interno del servidor",
                error.getMessage()
            ));
        }
    }

    // Clases internas para las respuestas estructuradas
    public static class TipoCambioResponse {
        private boolean success;
        private long moneda;
        private Periodo periodo;
        private int totalRegistros;
        private List<CambioMoneda> datos;

        public TipoCambioResponse(boolean success, long moneda, Periodo periodo, int totalRegistros, List<CambioMoneda> datos) {
            this.success = success;
            this.moneda = moneda;
            this.periodo = periodo;
            this.totalRegistros = totalRegistros;
            this.datos = datos;
        }

        // Getters y setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public long getMoneda() { return moneda; }
        public void setMoneda(long moneda) { this.moneda = moneda; }
        public Periodo getPeriodo() { return periodo; }
        public void setPeriodo(Periodo periodo) { this.periodo = periodo; }
        public int getTotalRegistros() { return totalRegistros; }
        public void setTotalRegistros(int totalRegistros) { this.totalRegistros = totalRegistros; }
        public List<CambioMoneda> getDatos() { return datos; }
        public void setDatos(List<CambioMoneda> datos) { this.datos = datos; }
    }

    public static class Periodo {
        private String desde;
        private String hasta;

        public Periodo(String desde, String hasta) {
            this.desde = desde;
            this.hasta = hasta;
        }

        // Getters y setters
        public String getDesde() { return desde; }
        public void setDesde(String desde) { this.desde = desde; }
        public String getHasta() { return hasta; }
        public void setHasta(String hasta) { this.hasta = hasta; }
    }

    public static class ErrorResponse {
        private String error;
        private String detalle;

        public ErrorResponse(String error) {
            this.error = error;
        }

        public ErrorResponse(String error, String detalle) {
            this.error = error;
            this.detalle = detalle;
        }

        // Getters y setters
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
        public String getDetalle() { return detalle; }
        public void setDetalle(String detalle) { this.detalle = detalle; }
    }
}