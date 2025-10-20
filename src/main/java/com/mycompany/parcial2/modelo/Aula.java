/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.parcial2.modelo;

/**
 *
 * @author bioer
 */
public class Aula {
    private String codigo;
    private String nombre;
    private TipoAula tipo;
    private int capacidad;
    
    public Aula(String codigo, String nombre, TipoAula tipo, int capacidad)
    {
        this.codigo = codigo;
        this.nombre = nombre;
        this.tipo = tipo;
        this.capacidad = capacidad;
    }
    
    //get y set
    public String getCodigo() {return codigo; }
    public String getNombre() {return nombre; }
    public TipoAula getTipo() {return tipo; }
    public int getCapacidad() {return capacidad; }
    
    //set
    public void setNombre(String nombre){this.nombre = nombre; }
    public void setTipo(TipoAula tipo){this.tipo = tipo; }
    public void setCapacidad(int capacidad){this.capacidad = capacidad; }
    
    @Override
     public String toString() {
        return String.format("%s - %s (%s) cap: %d", codigo, nombre, tipo, capacidad);
     }
}
