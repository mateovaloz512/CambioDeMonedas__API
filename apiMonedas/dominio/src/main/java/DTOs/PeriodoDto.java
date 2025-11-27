package monedas.api.dominio.DTOs;

import java.util.Date;

public class PeriodoDto {

    private int idMoneda;
    private Date desde;
    private Date hasta;

    public PeriodoDto(int idMoneda, Date desde, Date hasta) {
        this.idMoneda = idMoneda;
        this.desde = desde;
        this.hasta = hasta;
    }

    public int getIdMoneda() {
        return idMoneda;
    }

    public void setIdMoneda(int idMoneda) {
        this.idMoneda = idMoneda;
    }

    public Date getDesde() {
        return desde;
    }

    public void setDesde(Date desde) {
        this.desde = desde;
    }

    public Date getHasta() {
        return hasta;
    }

    public void setHasta(Date hasta) {
        this.hasta = hasta;
    }
}