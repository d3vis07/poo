import java.nio.file.*;
import java.time.*;
import java.util.*;

public class PruebaLogica {
    static int ok = 0, fallos = 0;
    static void check(String nombre, boolean cond) {
        if (cond) { ok++; System.out.println("  [OK]   " + nombre); }
        else { fallos++; System.out.println("  [FALLO] " + nombre); }
    }
    static void esperaError(String nombre, Runnable r) {
        try { r.run(); fallos++; System.out.println("  [FALLO] debió fallar: " + nombre); }
        catch (RuntimeException ex) { ok++; System.out.println("  [OK]   " + nombre + " -> " + ex.getMessage()); }
    }
    interface R { void run() throws Exception; }
    static void fallaRegla(String nombre, R r) {
        try { r.run(); fallos++; System.out.println("  [FALLO] debió rechazar: " + nombre); }
        catch (ReglaNegocioException ex) { ok++; System.out.println("  [OK]   " + nombre + " -> " + ex.getMessage().replace("\n"," | ")); }
        catch (Exception ex) { fallos++; System.out.println("  [FALLO] excepción inesperada " + ex); }
    }

    public static void main(String[] a) throws Exception {
        Path dir = Files.createTempDirectory("duts");
        Repositorio<Persona> personas = new RepositorioArchivo<>(dir.resolve("personas.dat"));
        Repositorio<Evento> eventosRepo = new RepositorioArchivo<>(dir.resolve("eventos.dat"));
        ServicioFinanzas fin = new ServicioFinanzas(personas);
        ServicioCuentas cu = new ServicioCuentas(personas);
        ServicioEventos ev = new ServicioEventos(eventosRepo, fin);

        System.out.println("== Cuentas ==");
        check("admin inicial existe", cu.login("admin", "admin123") instanceof Administrador);
        fallaRegla("clave incorrecta", () -> cu.login("admin", "mala"));
        Estudiante ana = cu.registrar("ana.perez", "Ana Pérez", "ana@uts.edu.co", "Ingeniería de Sistemas", 3, "clave123", "clave123");
        Estudiante luis = cu.registrar("luis99", "Luis Gómez", "luis@uts.edu.co", "Administración", 5, "clave456", "clave456");
        fallaRegla("usuario duplicado", () -> cu.registrar("ana.perez", "X", "x@uts.edu.co", "P", 1, "abcdef", "abcdef"));
        fallaRegla("claves no coinciden", () -> cu.registrar("nuevo1", "X", "x@uts.edu.co", "P", 1, "abcdef", "abcdeg"));
        fallaRegla("clave corta", () -> cu.registrar("nuevo2", "X", "x@uts.edu.co", "P", 1, "abc", "abc"));
        fallaRegla("correo inválido", () -> cu.registrar("nuevo3", "X", "no-es-correo", "P", 1, "abcdef", "abcdef"));
        fallaRegla("semestre fuera de rango", () -> cu.registrar("nuevo4", "X", "x@uts.edu.co", "P", 13, "abcdef", "abcdef"));
        check("login estudiante correcto", cu.login("ANA.PEREZ", "clave123") == ana);

        System.out.println("== DUTS CRUD ==");
        fin.recargar(ana, 100, "Recarga inicial");
        fin.recargar(ana, 50.555, "Ahorro");
        check("saldo tras recargas = 150.56", Math.abs(ana.getSaldo() - 150.56) < 0.001);
        fallaRegla("recarga mayor al límite", () -> fin.recargar(ana, 1500, "x"));
        fallaRegla("monto cero", () -> fin.recargar(ana, 0, "x"));
        fin.retirar(ana, 20, "Fotocopias");
        check("saldo tras retiro = 130.56", Math.abs(ana.getSaldo() - 130.56) < 0.001);
        fallaRegla("retiro sin saldo", () -> fin.retirar(ana, 9999, "x"));
        String idRecarga = ana.getMovimientos().get(0).getId();
        fin.actualizarDescripcion(ana, idRecarga, "Recarga editada");
        check("UPDATE descripción", ana.buscarMovimiento(idRecarga).get().getDescripcion().equals("Recarga editada"));
        fin.eliminarMovimiento(ana, idRecarga);
        check("DELETE recarga revierte saldo (130.56-100=30.56)", Math.abs(ana.getSaldo() - 30.56) < 0.001);
        fallaRegla("eliminar transferencia no permitido", () -> { fin.recargar(luis, 60, "x"); fin.transferir(luis, "ana.perez", 10, "t"); fin.eliminarMovimiento(ana, ana.getMovimientos().stream().filter(t -> t instanceof TransferenciaRecibida).findFirst().get().getId()); });

        System.out.println("== Transferencias ==");
        fallaRegla("autotransferencia", () -> fin.transferir(ana, "ana.perez", 5, "x"));
        fallaRegla("destinatario inexistente", () -> fin.transferir(ana, "nadie", 5, "x"));
        fallaRegla("transferencia sobre límite de 500", () -> { fin.recargar(ana, 900, "x"); fin.transferir(ana, "luis99", 600, "x"); });
        double saldoLuisAntes = luis.getSaldo();
        double saldoAnaAntes = ana.getSaldo();
        fin.transferir(ana, "luis99", 25, "Pago libro");
        check("ana envió 25", Math.abs(ana.getSaldo() - (saldoAnaAntes - 25)) < 0.001);
        check("luis recibió 25", Math.abs(luis.getSaldo() - (saldoLuisAntes + 25)) < 0.001);
        check("transferencia enviada tiene contraparte", ana.getMovimientos().stream().anyMatch(t -> t.getContraparte().equals("Para: luis99")));

        System.out.println("== Promedios ==");
        Estadisticas.Resumen r = fin.promedio(ana, Periodo.ANIO);
        check("un solo año con actividad", r.cantidadPeriodos() == 1);
        check("promedio anual neto = saldo neto (un solo año)", Math.abs(r.promedioNeto() - ana.getSaldo()) < 0.01);
        check("semana: cantidad de periodos >= 1", fin.promedio(ana, Periodo.SEMANA).cantidadPeriodos() >= 1);
        check("mes y semestre calculan", fin.promedio(ana, Periodo.MES).cantidadPeriodos() >= 1 && fin.promedio(ana, Periodo.SEMESTRE).cantidadPeriodos() >= 1);
        // Prueba determinista de Estadisticas con fechas controladas
        List<Transaccion> lista = new ArrayList<>();
        Recarga r1 = new Recarga(100, "a"); Retiro r2 = new Retiro(40, "b");
        lista.add(r1); lista.add(r2);
        Estadisticas.Resumen det = Estadisticas.calcular(lista, Periodo.ANIO);
        check("promedio ingresos = 100, gastos = 40, neto = 60", det.promedioIngresos() == 100 && det.promedioGastos() == 40 && det.promedioNeto() == 60);
        check("semestre enero = 2026-1", Periodo.SEMESTRE.clave(LocalDate.of(2026,1,15)).equals("2026-1"));
        check("semestre agosto = 2026-2", Periodo.SEMESTRE.clave(LocalDate.of(2026,8,15)).equals("2026-2"));
        check("semana ISO de 2026-11-30", Periodo.SEMANA.clave(LocalDate.of(2026,11,30)).equals("2026-S49"));

        System.out.println("== Eventos ==");
        List<Evento> lst = ev.listar();
        check("eventos sembrados = 4", lst.size() == 4);
        check("hay eventos con DUTS", ev.listarConRecompensa().size() == 2);
        Evento feria = ev.listarConRecompensa().stream().filter(e -> e.getNombre().startsWith("Feria")).findFirst().get();
        double antes = luis.getSaldo();
        ev.inscribirse(luis, feria);
        check("inscripción acredita recompensa 20", Math.abs(luis.getSaldo() - (antes + 20)) < 0.001);
        fallaRegla("inscripción duplicada", () -> ev.inscribirse(luis, feria));
        ev.darseDeBaja(luis, feria);
        check("baja descuenta recompensa", Math.abs(luis.getSaldo() - antes) < 0.001);
        fallaRegla("baja sin inscripción", () -> ev.darseDeBaja(luis, feria));
        Evento torneo = lst.stream().filter(e -> e.getTipo().equals("General")).findFirst().get();
        ev.inscribirse(ana, torneo);
        check("inscripción general no cambia saldo", ana.getSaldo() == saldoAnaAntes - 25);
        check("cupos libres bajan a 29", torneo.cuposDisponibles() == 29);
        Evento nuevo = ev.crear("Con DUTS", "Congreso", "Auditorio", "2027-03-10", "5", "15");
        check("crear evento con DUTS", nuevo.getRecompensa() == 15 && nuevo.getTipo().equals("Con DUTS"));
        ev.actualizar(nuevo.getId(), "Congreso TI", "Auditorio 2", "2027-03-11", "8", "18");
        check("actualizar evento (nombre/cupo/recompensa)", nuevo.getNombre().equals("Congreso TI") && nuevo.getCupo() == 8 && nuevo.getRecompensa() == 18);
        fallaRegla("cupo menor a inscritos", () -> ev.actualizar(torneo.getId(), "T", "L", "2027-01-01", "0", ""));
        fallaRegla("fecha inválida", () -> ev.crear("General", "X", "L", "10/03/2027", "5", ""));
        fallaRegla("recompensa cero en evento con DUTS", () -> ev.crear("Con DUTS", "X", "L", "2027-01-01", "5", "0"));
        ev.eliminar(nuevo.getId());
        check("eliminar evento", ev.listar().stream().noneMatch(e -> e.getId().equals(nuevo.getId())));

        System.out.println("== Persistencia ==");
        Repositorio<Persona> personas2 = new RepositorioArchivo<>(dir.resolve("personas.dat"));
        Persona recargada = personas2.buscarPorId("ana.perez").get();
        check("saldo sobrevive reinicio", Math.abs(((Estudiante) recargada).getSaldo() - ana.getSaldo()) < 0.001);
        check("movimientos sobreviven reinicio", ((Estudiante) recargada).getMovimientos().size() == ana.getMovimientos().size());
        Repositorio<Evento> eventos2 = new RepositorioArchivo<>(dir.resolve("eventos.dat"));
        check("eventos sobreviven reinicio", eventos2.listar().size() == ev.listar().size());
        check("ficheros creados", Files.exists(dir.resolve("personas.dat")) && Files.exists(dir.resolve("eventos.dat")));
        check("contraseña guardada cifrada (no en texto plano)", !Files.readString(dir.resolve("personas.dat"), java.nio.charset.StandardCharsets.ISO_8859_1).contains("clave123"));

        System.out.println("== Perfil ==");
        cu.actualizarPerfil(ana, "Ana P. Pérez", "ana.nueva@uts.edu.co");
        check("perfil actualizado", ana.getNombre().equals("Ana P. Pérez"));
        fallaRegla("correo inválido al actualizar perfil", () -> cu.actualizarPerfil(ana, "Ana", "malcorreo"));
        check("perfil revertido tras error", ana.getCorreo().equals("ana.nueva@uts.edu.co"));
        cu.cambiarClave(ana, "clave123", "nueva123", "nueva123");
        check("cambio de clave", cu.login("ana.perez", "nueva123") == ana);
        fallaRegla("clave actual incorrecta", () -> cu.cambiarClave(ana, "xx", "yyyyyy", "yyyyyy"));

        System.out.println("\nRESULTADO: " + ok + " OK, " + fallos + " fallos");
        System.exit(fallos == 0 ? 0 : 1);
    }
}
