/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parcial2.modelo;
import java.time.LocalDate;
import java.time.LocalTime;
/**
 *
 * @author bioer
 */
public class ReservaEvento extends Reserva {
   private TipoEvento tipoEvento;
    private int asistentesEstimados;

    public ReservaEvento(Aula aula, String responsable, LocalDate fecha, LocalTime horaIniciio, LocalTime horaFin,
                         TipoEvento tipoEvento, int asistentesEstimados) {
        super(aula, responsable, fecha, horaIniciio, horaFin);
        this.tipoEvento = tipoEvento;
        this.asistentesEstimados = asistentesEstimados;
    }

    public TipoEvento getTipoEvento() { return tipoEvento; }
    public int getAsistentesEstimados() { return asistentesEstimados; }

    @Override
    public boolean validar() throws Exception {
        if (!horaFin.isAfter(horaIniciio)) throw new Exception("Hora fin debe ser posterior a hora inicio.");
        if (asistentesEstimados > aula.getCapacidad()) throw new Exception("Capacidad insuficiente en el aula.");
        return true;
    }

    @Override
    public String toString() {
        return "Evento | " + super.toString() + String.format(" | Tipo:%s | Asist:%d", tipoEvento, asistentesEstimados);
    }

}
