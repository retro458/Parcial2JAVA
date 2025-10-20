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
public class ReservaPractica extends Reserva {
    private String equipoNecesario;
    private boolean requiereSupervisor;
    
    public  ReservaPractica(Aula aula,String responsable,LocalDate fecha,LocalTime horaIniciio, LocalTime horaFin, String equipoNecesario, boolean  requiereSupervisor)
    {
        super(aula,responsable,fecha, horaIniciio, horaFin);
        this.equipoNecesario = equipoNecesario;
        this.requiereSupervisor =  requiereSupervisor;
    }
    
    public String getEquipoNecesario() {return equipoNecesario; }
    public boolean isrequiereSupervisor() {return  requiereSupervisor; }
    
    @Override
    public boolean validar() throws Exception {
        if (!horaFin.isAfter(horaIniciio)) throw new Exception("Hora fin debe ser posterior a hora inicio.");
     
        return true;
    }
    
    @Override
    public String toString() {
        return "Práctica | " + super.toString() + String.format(" | Equipo:%s | Sup:%b", equipoNecesario, requiereSupervisor);
    }
}
