/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logica;
import  com.mycompany.parcial2.modelo.*;
import excepciones.AulaNoDisponibleException;
import excepciones.FechaInvalidaException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
/**
 *
 * @author bioer
 */
public class GestorReservas {
    private List<Reserva> reservas = new ArrayList<>();

    public void agregarReserva(Reserva r) throws Exception {
        // validaciones básicas
        if (r.getFecha().isBefore(LocalDate.now())) throw new FechaInvalidaException("Fecha en el pasado.");
        if (!r.getHoraFin().isAfter(r.getHoraInicio())) throw new FechaInvalidaException("Hora fin debe ser posterior a hora inicio.");
        // conflicto: misma aula, misma fecha, solapamiento horario y estado ACTIVA
        boolean conflicto = reservas.stream()
                .filter(x -> x.getAula().getCodigo().equals(r.getAula().getCodigo()))
                .filter(x -> x.getFecha().equals(r.getFecha()))
                .filter(x -> x.getEstado() == EstadoReserva.ACTIVA)
                .anyMatch(x -> horariosSeSolapan(x.getHoraInicio(), x.getHoraFin(), r.getHoraInicio(), r.getHoraFin()));
        if (conflicto) throw new AulaNoDisponibleException("Aula no disponible en ese horario.");
        // validaciones específicas del tipo
        r.validar();
        reservas.add(r);
    }

    private boolean horariosSeSolapan(LocalTime aStart, LocalTime aEnd, LocalTime bStart, LocalTime bEnd) {
        return !aEnd.isBefore(bStart) && !bEnd.isBefore(aStart);
    }

    public List<Reserva> listarTodas() { return new ArrayList<>(reservas); }

    public Optional<Reserva> buscarPorId(String id) {
        return reservas.stream().filter(r -> r.getId().equals(id)).findFirst();
    }
    //metdo para buscar por responsable
    public List<Reserva> buscarPorResponsable(String texto) {
        String t = texto.toLowerCase();
        return reservas.stream().filter(r -> r.gerResponsable().toLowerCase().contains(t)).collect(Collectors.toList());
    }

    public void cancelarReserva(String id) throws Exception {
        Reserva r = buscarPorId(id).orElseThrow(() -> new Exception("Reserva no encontrada"));
        r.cancelar();
    }

    public void modificarReserva(String id, LocalDate fecha, LocalTime hi, LocalTime hf, String responsable) throws Exception {
        Reserva r = buscarPorId(id).orElseThrow(() -> new Exception("Reserva no encontrada"));
        // comprobaciones similares a agregar
        if (fecha.isBefore(LocalDate.now())) throw new FechaInvalidaException("Fecha en el pasado.");
        // temporalmente cambiamos y verificamos conflictos (sacar la reserva actual de la lista durante la comprobación)
        List<Reserva> others = reservas.stream().filter(x -> !x.getId().equals(id)).collect(Collectors.toList());
        boolean conflicto = others.stream()
                .filter(x -> x.getAula().getCodigo().equals(r.getAula().getCodigo()))
                .filter(x -> x.getFecha().equals(fecha))
                .filter(x -> x.getEstado() == EstadoReserva.ACTIVA)
                .anyMatch(x -> horariosSeSolapan(x.getHoraInicio(), x.getHoraFin(), hi, hf));
        if (conflicto) throw new AulaNoDisponibleException("Aula no disponible en ese horario.");
        r.setFecha(fecha);
        r.setHoraInicio(hi);
        r.setHoraFin(hf);
        r.setResponsable(responsable);
    }

    // Reportes
    // 1) Top 3 aulas con más horas reservadas
    public List<Map.Entry<String, Long>> topAulasPorHoras(int topN) {
        Map<String, Long> mapa = reservas.stream()
                .filter(r -> r.getEstado() == EstadoReserva.ACTIVA || r.getEstado() == EstadoReserva.HISTORICA)
                .collect(Collectors.groupingBy(r -> r.getAula().getCodigo(),
                        Collectors.summingLong(r -> r.horasReservadas())));
        return mapa.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(topN)
                .collect(Collectors.toList());
    }

    // 2) Ocupación por tipo de aula: recibir gestorAulas para mapear codigo->tipo
    public Map<TipoAula, Long> ocupacionPorTipoAula(Map<String, Aula> mapaAulas) {
        return reservas.stream()
                .filter(r -> r.getEstado() == EstadoReserva.ACTIVA || r.getEstado() == EstadoReserva.HISTORICA)
                .map(r -> mapaAulas.get(r.getAula().getCodigo()))
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Aula::getTipo, Collectors.counting()));
    }

    // 3) Distribución por tipo de reserva
    public Map<String, Long> distribucionPorTipoReserva() {
        return reservas.stream()
                .collect(Collectors.groupingBy(r -> r.getClass().getSimpleName(), Collectors.counting()));
    }

    // Guardar / cargar
    public void setReservas(List<Reserva> lista) { this.reservas = lista; }

    // Ordenamiento configurable
    public List<Reserva> listarOrdenado(Comparator<Reserva> cmp) {
        return reservas.stream().sorted(cmp).collect(Collectors.toList());
    }
}
