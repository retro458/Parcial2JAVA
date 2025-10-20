/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logica;
import com.mycompany.parcial2.modelo.Aula;
import com.mycompany.parcial2.modelo.TipoAula;

import java.util.*;
import java.util.stream.Collectors;
/**
 *
 * @author bioer
 */
public class GestorAulas {
    private List<Aula> aulas = new ArrayList<>();
    
    public void agregarAula(Aula a)
    {
        aulas.add(a);
    }
    
    public Optional<Aula> buscarPorCodigo(String codigo){
        return aulas.stream().filter(x -> x.getCodigo().equalsIgnoreCase(codigo)).findFirst();
    }
    public List<Aula> listarTodas(){
        return new ArrayList<>(aulas);
    }
    public void modificarAula(String codigo, String nuevoNombre, TipoAula nuevoTipo, int nuevaCap) throws Exception {
        Aula a = buscarPorCodigo(codigo).orElseThrow(() -> new Exception("Aula no encontrada"));
        a.setNombre(nuevoNombre);
        a.setTipo(nuevoTipo);
        a.setCapacidad(nuevaCap);
    }

    public Map<TipoAula, Long> ocupacionPorTipo() {
        return aulas.stream().collect(Collectors.groupingBy(Aula::getTipo, Collectors.counting()));
    }

    public void setAulas(List<Aula> lista) {
        this.aulas = lista;
    }
    
}
