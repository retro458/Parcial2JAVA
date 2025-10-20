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
public class ReservaClase extends Reserva{
    private String asignatura;
    private int estudiantesEsperados;
    
  public ReservaClase(Aula aula, String responsable, LocalDate fecha, LocalTime horaIniciio, LocalTime horaFin,
                        String asignatura, int estudiantesEsperados) {
        super(aula, responsable, fecha, horaIniciio, horaFin);
        this.asignatura = asignatura;
        this.estudiantesEsperados = estudiantesEsperados;
    }
    public String getAsignatura() {return asignatura; }
    public int getEstudiantesEsperados() {return estudiantesEsperados;}
    
    @Override
    public boolean validar() throws Exception 
    {
    if (!horaFin.isAfter(horaIniciio)) throw new Exception("Hora fin debe ser posterior a hora inicio.");
    if (estudiantesEsperados > aula.getCapacidad()) throw new Exception("Capacidad insuficiente en el aula.");
     return true;
    }
    
    @Override
    public String toString()
    {
       return "Clase | " + super.toString() + String.format(" | Asig:%s | Est:%d", asignatura, estudiantesEsperados); 
    }
}
