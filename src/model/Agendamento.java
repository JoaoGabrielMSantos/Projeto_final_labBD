package model;

import java.util.ArrayList;
import java.util.List;

public class Agendamento {
    private Integer id;
    private Usuario usuario;
    private Sala sala;
    private String dataReserva; // YYYY-MM-DD
    private String horaInicio;   // HH:MM
    private String horaFim;      // HH:MM
    private String status;       // 'CONFIRMADO', 'CANCELADO'
    private String objetivo;
    private List<Equipamento> equipamentos = new ArrayList<>();

    public Agendamento() {}

    public Agendamento(Integer id, Usuario usuario, Sala sala, String dataReserva, 
                       String horaInicio, String horaFim, String status, String objetivo) {
        this.id = id;
        this.usuario = usuario;
        this.sala = sala;
        this.dataReserva = dataReserva;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.status = status;
        this.objetivo = objetivo;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
    }

    public String getDataReserva() {
        return dataReserva;
    }

    public void setDataReserva(String dataReserva) {
        this.dataReserva = dataReserva;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(String horaFim) {
        this.horaFim = horaFim;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(String objetivo) {
        this.objetivo = objetivo;
    }

    public List<Equipamento> getEquipamentos() {
        return equipamentos;
    }

    public void setEquipamentos(List<Equipamento> equipamentos) {
        this.equipamentos = equipamentos != null ? equipamentos : new ArrayList<>();
    }

    public void addEquipamento(Equipamento eq) {
        if (eq != null && !this.equipamentos.contains(eq)) {
            this.equipamentos.add(eq);
        }
    }

    public void removeEquipamento(Equipamento eq) {
        this.equipamentos.remove(eq);
    }

    @Override
    public String toString() {
        return "Reserva #" + id + " - " + sala.getNome() + " em " + dataReserva + " (" + horaInicio + "-" + horaFim + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Agendamento that = (Agendamento) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
