/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;
import com.mycompany.parcial2.modelo.Aula;
import com.mycompany.parcial2.modelo.Reserva;
import com.mycompany.parcial2.modelo.TipoAula;
import com.mycompany.parcial2.modelo.EstadoReserva;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 *
 * @author bioer
 */
public class GestonArchivos {
   //guardar aulas en csv: codigo,nombre,tipo,capacidad
    public static void guardarAulas(List<Aula>aulas,String ruta) throws IOException{
    try(BufferedWriter bw = Files.newBufferedWriter(Paths.get(ruta))) 
    {
        for(Aula a : aulas){
            bw.write(String.join(",", a.getCodigo(), a.getNombre(), a.getTipo().name(), String.valueOf(a.getCapacidad())));
            bw.newLine();
        }
    
    }
}
    
    public static List<Aula> cargarAulas(String ruta) throws IOException 
    {
        List<Aula> lista = new ArrayList<>();
        Path p = Paths.get(ruta);
        if(!Files.exists(p)) return lista;
        try(BufferedReader br = Files.newBufferedReader(p)){
        String line;
        while ((line = br.readLine()) !=null){
        String[] tok = line.split(",", -1);
        if(tok.length < 4) continue;
        String codigo = tok[0], nombre = tok[1];
        TipoAula tipo = TipoAula.valueOf(tok[2]);
        int cap = Integer.parseInt(tok[3]);
        lista.add(new Aula(codigo,nombre,tipo,cap));
       }
      }
        return lista;
    }
   //persistencia simple de reservas csv(formato de texto plano, es mas flexible para exportar) el id.el tipo de clase etc
     public static void guardarReservas(List<Reserva> reservas, String ruta) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(ruta))) {
            for (Reserva r : reservas) {
                // guardamos campos comunes; para campos específicos agregamos texto extra
                String base = String.join(";", r.getId(), r.getClass().getSimpleName(), r.getAula().getCodigo(),
                        r.gerResponsable(), r.getFecha().toString(), r.getHoraInicio().toString(), r.getHoraFin().toString(),
                        r.getEstado().name());
                String extra = "";
                if (r instanceof com.mycompany.parcial2.modelo.ReservaClase) {
                    com.mycompany.parcial2.modelo.ReservaClase rc = (com.mycompany.parcial2.modelo.ReservaClase) r;
                    extra = ";" + rc.getAsignatura() + ";" + rc.getEstudiantesEsperados();
                } else if (r instanceof com.mycompany.parcial2.modelo.ReservaEvento) {
                    com.mycompany.parcial2.modelo.ReservaEvento re = (com.mycompany.parcial2.modelo.ReservaEvento) r;
                    extra = ";" + re.getTipoEvento().name() + ";" + re.getAsistentesEstimados();
                } else if (r instanceof com.mycompany.parcial2.modelo.ReservaPractica) {
                    com.mycompany.parcial2.modelo.ReservaPractica rp = (com.mycompany.parcial2.modelo.ReservaPractica) r;
                    extra = ";" + rp.getEquipoNecesario() + ";" + rp.isrequiereSupervisor();
                }
                bw.write(base + extra);
                bw.newLine();
            }
        }
    }
    
     //metodo para cargas las reservas
      public static List<Reserva> cargarReservas(String ruta, Map<String, Aula> mapaAulas) throws IOException {
        List<Reserva> lista = new ArrayList<>();
        Path p = Paths.get(ruta);
        if (!Files.exists(p)) return lista;
        try (BufferedReader br = Files.newBufferedReader(p)) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] tok = line.split(";", -1);
                if (tok.length < 8) continue;
                String id = tok[0];
                String tipoClase = tok[1];
                String codigoAula = tok[2];
                Aula aula = mapaAulas.get(codigoAula);
                if (aula == null) continue;
                String responsable = tok[3];
                LocalDate fecha = LocalDate.parse(tok[4]);
                LocalTime hi = LocalTime.parse(tok[5]);
                LocalTime hf = LocalTime.parse(tok[6]);
                EstadoReserva estado = EstadoReserva.valueOf(tok[7]);

                Reserva r = null;
                try {
                    if ("ReservaClase".equals(tipoClase) && tok.length >= 10) {
                        String asig = tok[8];
                        int est = Integer.parseInt(tok[9]);
                        r = new com.mycompany.parcial2.modelo.ReservaClase(aula, responsable, fecha, hi, hf, asig, est);
                    } else if ("ReservaEvento".equals(tipoClase) && tok.length >= 10) {
                        com.mycompany.parcial2.modelo.TipoEvento te = com.mycompany.parcial2.modelo.TipoEvento.valueOf(tok[8]);
                        int ast = Integer.parseInt(tok[9]);
                        r = new com.mycompany.parcial2.modelo.ReservaEvento(aula, responsable, fecha, hi, hf, te, ast);
                    } else if ("ReservaPractica".equals(tipoClase) && tok.length >= 10) {
                        String equipo = tok[8];
                        boolean sup = Boolean.parseBoolean(tok[9]);
                        r = new com.mycompany.parcial2.modelo.ReservaPractica(aula, responsable, fecha, hi, hf, equipo, sup);
                    }
                    if (r != null) {
                        // Forzamos el id/estado (id es generado en constructor)
                        java.lang.reflect.Field fId = Reserva.class.getDeclaredField("id");
                        fId.setAccessible(true);
                        fId.set(r, id);
                        java.lang.reflect.Field fEstado = Reserva.class.getDeclaredField("estado");
                        fEstado.setAccessible(true);
                        fEstado.set(r, estado);
                        lista.add(r);
                    }
                } catch (Exception ex) {
                    // ignoramos registros corruptos
                }
            }
        }
        return lista;
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
}
