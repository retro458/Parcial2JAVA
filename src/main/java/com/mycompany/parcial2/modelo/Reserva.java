/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parcial2.modelo;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
/**
 *
 * @author bioer
 */
public abstract class Reserva implements Validable{
    protected String id;
    protected Aula aula;
    protected String responsable;
    protected LocalDate fecha;
    protected LocalTime horaIniciio;
    protected LocalTime horaFin;
    protected EstadoReserva estado;
    
    public Reserva(Aula aula,String responsable,LocalDate fecha,LocalTime horaIniciio, LocalTime horaFin)
    {
        this.id = UUID.randomUUID().toString();
        this.aula = aula;
        this.responsable = responsable;
        this.fecha = fecha;
        this.horaIniciio = horaIniciio;
        this.horaFin = horaFin;
        this.estado = EstadoReserva.ACTIVA;
    }
    
    //get y set
    public String getId() {return id; }
    public Aula getAula() {return aula; }
    public String gerResponsable() {return responsable; }
    public LocalDate getFecha() {return fecha; }
    public LocalTime getHoraInicio() {return horaIniciio; }
    public LocalTime getHoraFin() {return horaFin; }
    public EstadoReserva getEstado() {return estado; }
    
    
    //set
    public void setResponsable(String responsable) {this.responsable = responsable; }
    public void setFecha(LocalDate fecha) {this.fecha = fecha; }
    public void setHoraInicio(LocalTime horaIniciio) {this.horaIniciio = horaIniciio; }
    public void setHoraFin(LocalTime horaFin) {this.horaFin = horaFin; }
    
    public void cancelar() {this.estado = EstadoReserva.CANCELADA; }
    public void marcarHistorica() {this.estado = EstadoReserva.HISTORICA; }
    
    public long horasReservadas()
    {
        return java.time.Duration.between(horaIniciio, horaFin).toHours();
    }
    
    @Override
    public String toString()
    {
        return String.format("ID:%s | %s %s-%s | Aula:%s | Resp:%s | Estado:%s",
                id, fecha, horaIniciio, horaFin, aula.getCodigo(), responsable, estado);
    }
    
}
