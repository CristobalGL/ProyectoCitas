import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        SistemaCitas sistema = new SistemaCitas();
        Scanner sc = new Scanner(System.in);

        System.out.println("=== Sistema de Administración de Citas ===");

        // Autenticación simple
        boolean autenticado = false;
        int intentos = 0;
        while (!autenticado && intentos < 3) {
            System.out.print("Usuario: ");
            String usuario = sc.nextLine().trim();
            System.out.print("Contraseña: ");
            String contrasena = sc.nextLine().trim();

            if (sistema.login(usuario, contrasena)) {
                autenticado = true;
            } else {
                intentos++;
                System.out.println("Credenciales incorrectas. Intentos: " + intentos + "/3");
            }
        }

        if (!autenticado) {
            System.out.println("No se pudo iniciar sesión. Saliendo.");
            return;
        }

        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            System.out.print("Selecciona una opción: ");
            String opcion = sc.nextLine().trim();

            switch (opcion) {
                case "1":
                    // Agregar doctor
                    try {
                        System.out.print("ID doctor: ");
                        String id = sc.nextLine().trim();
                        System.out.print("Nombre completo: ");
                        String nombre = sc.nextLine().trim();
                        System.out.print("Especialidad: ");
                        String esp = sc.nextLine().trim();
                        sistema.agregarDoctor(new Doctor(id, nombre, esp));
                    } catch (Exception e) {
                        System.out.println("Error al registrar doctor: " + e.getMessage());
                    }
                    break;
                case "2":
                    // Agregar paciente
                    try {
                        System.out.print("ID paciente: ");
                        String idp = sc.nextLine().trim();
                        System.out.print("Nombre completo: ");
                        String np = sc.nextLine().trim();
                        sistema.agregarPaciente(new Paciente(idp, np));
                    } catch (Exception e) {
                        System.out.println("Error al registrar paciente: " + e.getMessage());
                    }
                    break;
                case "3":
                    // Crear cita
                    try {
                        System.out.print("ID cita: ");
                        String idc = sc.nextLine().trim();
                        System.out.print("Fecha y hora (yyyy-MM-dd HH:mm) : ");
                        String fh = sc.nextLine().trim();
                        LocalDateTime fecha = LocalDateTime.parse(fh, Cita.FORMAT);
                        System.out.print("Motivo: ");
                        String motivo = sc.nextLine().trim();
                        System.out.print("ID Doctor: ");
                        String idDoc = sc.nextLine().trim();
                        System.out.print("ID Paciente: ");
                        String idPac = sc.nextLine().trim();

                        sistema.crearCita(new Cita(idc, fecha, motivo, idDoc, idPac));
                    } catch (DateTimeParseException dtp) {
                        System.out.println("Formato de fecha incorrecto. Use yyyy-MM-dd HH:mm");
                    } catch (Exception e) {
                        System.out.println("Error al crear cita: " + e.getMessage());
                    }
                    break;
                case "4":
                    // Listar doctores
                    sistema.listarDoctores();
                    break;
                case "5":
                    // Listar pacientes
                    sistema.listarPacientes();
                    break;
                case "6":
                    // Listar citas
                    sistema.listarCitas();
                    break;
                case "7":
                    System.out.println("Saliendo... guardando datos.");
                    salir = true;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
            System.out.println();
        }

        sc.close();
    }

    private static void mostrarMenu() {
        System.out.println("\n--- Menú ---");
        System.out.println("1) Dar de alta doctor");
        System.out.println("2) Dar de alta paciente");
        System.out.println("3) Crear cita");
        System.out.println("4) Listar doctores");
        System.out.println("5) Listar pacientes");
        System.out.println("6) Listar citas");
        System.out.println("7) Salir");
    }
}
