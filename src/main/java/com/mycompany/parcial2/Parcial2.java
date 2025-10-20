/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.parcial2;
import com.mycompany.parcial2.modelo.*;
import logica.GestorAulas;
import logica.GestorReservas;
import persistencia.GestonArchivos;
import excepciones.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.IOException;
import java.util.stream.Collectors;
/**
 *
 * @author bioer
 */
public class Parcial2 {
static Scanner sc = new Scanner(System.in);
    static GestorAulas gestorAulas = new GestorAulas();
    static GestorReservas gestorReservas = new GestorReservas();
    static DateTimeFormatter fmtDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    static DateTimeFormatter fmtTime = DateTimeFormatter.ofPattern("HH:mm");
    
    public static void main(String[] args) {
        // intentar cargar archivos al iniciar (rutas relativas)
        try {
            List<Aula> aulas = GestonArchivos.cargarAulas("aulas.csv");
            gestorAulas.setAulas(aulas);
            Map<String, Aula> mapa = aulas.stream().collect(Collectors.toMap(Aula::getCodigo, a -> a));
            gestorReservas.setReservas(GestonArchivos.cargarReservas("reservas.csv", mapa));
            System.out.println("Datos cargados.");
        } catch (IOException e) {
            System.out.println("No se encontraron archivos de datos o error al cargar: " + e.getMessage());
        }

        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1": registrarAula(); break;
                    case "2": listarAulas(); break;
                    case "3": modificarAula(); break;
                    case "4": registrarReserva(); break;
                    case "5": listarReservas(); break;
                    case "6": buscarPorResponsable(); break;
                    case "7": modificarReserva(); break;
                    case "8": cancelarReserva(); break;
                    case "9": exportarReportes(); break;
                    case "10": guardarDatos(); break;
                    case "0": guardarDatos(); salir = true; break;
                    default: System.out.println("Opcion invalida.");
                }
            } catch (Exception ex) {
                System.out.println("ERROR: " + ex.getMessage());
            }
        }
        System.out.println("Adios.");
    }

    static void mostrarMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1) Registrar aula");
        System.out.println("2) Listar aulas");
        System.out.println("3) Modificar aula");
        System.out.println("4) Registrar reserva (clase/evento/practica)");
        System.out.println("5) Listar reservas");
        System.out.println("6) Buscar reservas por responsable");
        System.out.println("7) Modificar reserva");
        System.out.println("8) Cancelar reserva");
        System.out.println("9) Exportar reportes (texto)");
        System.out.println("10) Guardar datos en CSV ahora");
        System.out.println("0) Guardar y salir");
        System.out.print("Elija opcion: ");
    }
    //metodos del menu
      static void registrarAula() {
        System.out.print("Codigo aula: "); String codigo = sc.nextLine().trim();
        System.out.print("Nombre: "); String nombre = sc.nextLine().trim();
        System.out.print("Tipo (TEORICA, LABORATORIO, AUDITORIO): "); TipoAula tipo = TipoAula.valueOf(sc.nextLine().trim().toUpperCase());
        System.out.print("Capacidad: "); int cap = Integer.parseInt(sc.nextLine().trim());
        Aula a = new Aula(codigo, nombre, tipo, cap);
        gestorAulas.agregarAula(a);
        System.out.println("Aula registrada.");
    }

    static void listarAulas() {
        gestorAulas.listarTodas().forEach(System.out::println);
    }

    static void modificarAula() throws Exception {
        System.out.print("Codigo aula a modificar: "); String codigo = sc.nextLine();
        System.out.print("Nuevo nombre: "); String nombre = sc.nextLine();
        System.out.print("Nuevo tipo (TEORICA, LABORATORIO, AUDITORIO): "); TipoAula tipo = TipoAula.valueOf(sc.nextLine().trim().toUpperCase());
        System.out.print("Nueva capacidad: "); int cap = Integer.parseInt(sc.nextLine());
        gestorAulas.modificarAula(codigo, nombre, tipo, cap);
        System.out.println("Aula modificada.");
    }

    static void registrarReserva() throws Exception {
        System.out.print("Tipo reserva (CLASE, EVENTO, PRACTICA): ");
        String tipo = sc.nextLine().trim().toUpperCase();
        System.out.print("Código aula: "); String codigo = sc.nextLine().trim();
        Aula aula = gestorAulas.buscarPorCodigo(codigo).orElseThrow(() -> new Exception("Aula no encontrada"));
        System.out.print("Responsable: "); String resp = sc.nextLine().trim();
        System.out.print("Fecha (yyyy-MM-dd): "); LocalDate fecha = LocalDate.parse(sc.nextLine().trim(), fmtDate);
        System.out.print("Hora inicio (HH:mm): "); LocalTime hi = LocalTime.parse(sc.nextLine().trim(), fmtTime);
        System.out.print("Hora fin (HH:mm): "); LocalTime hf = LocalTime.parse(sc.nextLine().trim(), fmtTime);

        if ("CLASE".equals(tipo)) {
            System.out.print("Asignatura: "); String asig = sc.nextLine().trim();
            System.out.print("Estudiantes esperados: "); int est = Integer.parseInt(sc.nextLine().trim());
            ReservaClase rc = new ReservaClase(aula, resp, fecha, hi, hf, asig, est);
            gestorReservas.agregarReserva(rc);
            System.out.println("Reserva de clase registrada. ID: " + rc.getId());
        } else if ("EVENTO".equals(tipo)) {
            System.out.print("Tipo evento (CONFERENCIA, TALLER, REUNION): "); TipoEvento te = TipoEvento.valueOf(sc.nextLine().trim().toUpperCase());
            System.out.print("Asistentes estimados: "); int ast = Integer.parseInt(sc.nextLine().trim());
            ReservaEvento re = new ReservaEvento(aula, resp, fecha, hi, hf, te, ast);
            gestorReservas.agregarReserva(re);
            System.out.println("Reserva de evento registrada. ID: " + re.getId());
        } else if ("PRACTICA".equals(tipo)) {
            System.out.print("Equipo necesario: "); String eq = sc.nextLine().trim();
            System.out.print("Requiere supervisor (true/false): "); boolean sup = Boolean.parseBoolean(sc.nextLine().trim());
            ReservaPractica rp = new ReservaPractica(aula, resp, fecha, hi, hf, eq, sup);
            gestorReservas.agregarReserva(rp);
            System.out.println("Reserva de práctica registrada. ID: " + rp.getId());
        } else {
            System.out.println("Tipo invalido.");
        }
    }

    static void listarReservas() {
        System.out.print("Ordenar por (fecha/aula/responsable): ");
        String orden = sc.nextLine().trim().toLowerCase();
        List<Reserva> lista;
        switch (orden) {
            case "aula":
                lista = gestorReservas.listarOrdenado(Comparator.comparing(r -> r.getAula().getCodigo()));
                break;
            case "responsable":
                lista = gestorReservas.listarOrdenado(Comparator.comparing(Reserva::gerResponsable));
                break;
            default:
                lista = gestorReservas.listarOrdenado(Comparator.comparing(Reserva::getFecha).thenComparing(Reserva::getHoraInicio));
        }
        lista.forEach(System.out::println);
    }

    static void buscarPorResponsable() {
        System.out.print("Texto a buscar en responsable: ");
        String t = sc.nextLine().trim();
        List<Reserva> res = gestorReservas.buscarPorResponsable(t);
        res.forEach(System.out::println);
    }

    static void modificarReserva() throws Exception {
        System.out.print("ID reserva a modificar: "); String id = sc.nextLine().trim();
        System.out.print("Nueva fecha (yyyy-MM-dd): "); LocalDate fecha = LocalDate.parse(sc.nextLine().trim(), fmtDate);
        System.out.print("Nueva hora inicio (HH:mm): "); LocalTime hi = LocalTime.parse(sc.nextLine().trim(), fmtTime);
        System.out.print("Nueva hora fin (HH:mm): "); LocalTime hf = LocalTime.parse(sc.nextLine().trim(), fmtTime);
        System.out.print("Nuevo responsable: "); String resp = sc.nextLine().trim();
        gestorReservas.modificarReserva(id, fecha, hi, hf, resp);
        System.out.println("Reserva modificada.");
    }

    static void cancelarReserva() throws Exception {
        System.out.print("ID reserva a cancelar: "); String id = sc.nextLine().trim();
        gestorReservas.cancelarReserva(id);
        System.out.println("Reserva cancelada.");
    }

    static void exportarReportes() throws Exception {
        // Top 3 aulas
        var top = gestorReservas.topAulasPorHoras(3);
        StringBuilder sb = new StringBuilder();
        sb.append("Top aulas por horas reservadas:\n");
        for (var e : top) sb.append(e.getKey()).append(" -> ").append(e.getValue()).append(" horas\n");

        // ocupacion por tipo de aula
        Map<String, Aula> mapaAulas = gestorAulas.listarTodas().stream().collect(Collectors.toMap(Aula::getCodigo, a->a));
        var ocup = gestorReservas.ocupacionPorTipoAula(mapaAulas);
        sb.append("\nOcupacion por tipo de aula:\n");
        ocup.forEach((k,v) -> sb.append(k).append(" -> ").append(v).append("\n"));

        // distribucion por tipo reserva
        var dist = gestorReservas.distribucionPorTipoReserva();
        sb.append("\nDistribucion por tipo de reserva:\n");
        dist.forEach((k,v) -> sb.append(k).append(" -> ").append(v).append("\n"));

        // guardar en archivo
        java.nio.file.Files.writeString(java.nio.file.Path.of("reporte.txt"), sb.toString());
        System.out.println("Reporte exportado a reporte.txt");
    }

    static void guardarDatos() {
        try {
            GestonArchivos.guardarAulas(gestorAulas.listarTodas(), "aulas.csv");
            GestonArchivos.guardarReservas(gestorReservas.listarTodas(), "reservas.csv");
            System.out.println("Datos guardados en CSV.");
        } catch (IOException e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }
  }

    


