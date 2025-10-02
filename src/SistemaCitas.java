import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;

public class SistemaCitas {
    private Map<String, Doctor> doctores = new HashMap<>();
    private Map<String, Paciente> pacientes = new HashMap<>();
    private Map<String, Cita> citas = new HashMap<>();
    private List<Administrador> administradores = new ArrayList<>();

    // Archivos CSV
    private final String DOCTORES_FILE = "doctores.csv";
    private final String PACIENTES_FILE = "pacientes.csv";
    private final String CITAS_FILE = "citas.csv";
    private final String ADMINS_FILE = "admins.csv";

    public SistemaCitas() {
        // Carga inicial
        cargarAdministradores();
        cargarDoctores();
        cargarPacientes();
        cargarCitas();
    }

    // ----- Autenticación -----
    public boolean login(String usuario, String contrasena) {
        for (Administrador a : administradores) {
            if (a.getUsuario().equals(usuario) && a.getContrasena().equals(contrasena)) return true;
        }
        return false;
    }

    // ----- CRUD básico -----
    public void agregarDoctor(Doctor d) {
        if (doctores.containsKey(d.getId())) {
            System.out.println("Ya existe un doctor con ese ID.");
            return;
        }
        doctores.put(d.getId(), d);
        guardarDoctores();
        System.out.println("Doctor agregado correctamente.");
    }

    public void agregarPaciente(Paciente p) {
        if (pacientes.containsKey(p.getId())) {
            System.out.println("Ya existe un paciente con ese ID.");
            return;
        }
        pacientes.put(p.getId(), p);
        guardarPacientes();
        System.out.println("Paciente agregado correctamente.");
    }

    public void crearCita(Cita c) {
        if (citas.containsKey(c.getId())) {
            System.out.println("Ya existe una cita con ese ID.");
            return;
        }
        if (!doctores.containsKey(c.getDoctorId())) {
            System.out.println("Error: Doctor no encontrado (ID: " + c.getDoctorId() + ")");
            return;
        }
        if (!pacientes.containsKey(c.getPacienteId())) {
            System.out.println("Error: Paciente no encontrado (ID: " + c.getPacienteId() + ")");
            return;
        }
        citas.put(c.getId(), c);
        guardarCitas();
        System.out.println("Cita creada correctamente.");
    }

    public void listarDoctores() {
        if (doctores.isEmpty()) {
            System.out.println("No hay doctores registrados.");
            return;
        }
        doctores.values().forEach(System.out::println);
    }

    public void listarPacientes() {
        if (pacientes.isEmpty()) {
            System.out.println("No hay pacientes registrados.");
            return;
        }
        pacientes.values().forEach(System.out::println);
    }

    public void listarCitas() {
        if (citas.isEmpty()) {
            System.out.println("No hay citas registradas.");
            return;
        }
        citas.values().stream()
                .sorted(Comparator.comparing(Cita::getFechaHora))
                .forEach(c -> {
                    System.out.println(c);
                    // mostrar nombres legibles
                    Doctor d = doctores.get(c.getDoctorId());
                    Paciente p = pacientes.get(c.getPacienteId());
                    if (d != null) System.out.println("   -> Doctor: " + d.getNombreCompleto());
                    if (p != null) System.out.println("   -> Paciente: " + p.getNombreCompleto());
                });
    }

    // ----- Persistencia CSV -----
    private void cargarAdministradores() {
        // Si no existe archivo, crear uno con admin por defecto (admin/admin)
        if (!Files.exists(Paths.get(ADMINS_FILE))) {
            administradores.add(new Administrador("admin", "admin"));
            guardarAdministradores();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(ADMINS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 2) {
                    administradores.add(new Administrador(parts[0], parts[1]));
                }
            }
        } catch (IOException e) {
            System.out.println("Error al cargar administradores: " + e.getMessage());
        }
    }

    private void guardarAdministradores() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ADMINS_FILE))) {
            for (Administrador a : administradores) {
                bw.write(a.getUsuario() + "," + a.getContrasena());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error al guardar administradores: " + e.getMessage());
        }
    }

    private void cargarDoctores() {
        if (!Files.exists(Paths.get(DOCTORES_FILE))) return;
        try (BufferedReader br = new BufferedReader(new FileReader(DOCTORES_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 3) {
                    Doctor d = new Doctor(parts[0], parts[1], parts[2]);
                    doctores.put(d.getId(), d);
                }
            }
        } catch (IOException e) {
            System.out.println("Error al cargar doctores: " + e.getMessage());
        }
    }

    private void guardarDoctores() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DOCTORES_FILE))) {
            for (Doctor d : doctores.values()) {
                bw.write(String.join(",", d.getId(), d.getNombreCompleto(), d.getEspecialidad()));
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error al guardar doctores: " + e.getMessage());
        }
    }

    private void cargarPacientes() {
        if (!Files.exists(Paths.get(PACIENTES_FILE))) return;
        try (BufferedReader br = new BufferedReader(new FileReader(PACIENTES_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 2) {
                    Paciente p = new Paciente(parts[0], parts[1]);
                    pacientes.put(p.getId(), p);
                }
            }
        } catch (IOException e) {
            System.out.println("Error al cargar pacientes: " + e.getMessage());
        }
    }

    private void guardarPacientes() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(PACIENTES_FILE))) {
            for (Paciente p : pacientes.values()) {
                bw.write(String.join(",", p.getId(), p.getNombreCompleto()));
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error al guardar pacientes: " + e.getMessage());
        }
    }

    private void cargarCitas() {
        if (!Files.exists(Paths.get(CITAS_FILE))) return;
        try (BufferedReader br = new BufferedReader(new FileReader(CITAS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 5) {
                    try {
                        LocalDateTime fecha = LocalDateTime.parse(parts[1], Cita.FORMAT);
                        Cita c = new Cita(parts[0], fecha, parts[2], parts[3], parts[4]);
                        citas.put(c.getId(), c);
                    } catch (DateTimeParseException ex) {
                        System.out.println("Error parseando fecha de cita en archivo: " + ex.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error al cargar citas: " + e.getMessage());
        }
    }

    private void guardarCitas() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CITAS_FILE))) {
            for (Cita c : citas.values()) {
                // id,fechaHora,motivo,doctorId,pacienteId
                bw.write(String.join(",",
                        c.getId(),
                        c.getFechaHora().format(Cita.FORMAT),
                        c.getMotivo().replace(",", " "), // evitar comas dañinas
                        c.getDoctorId(),
                        c.getPacienteId()));
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error al guardar citas: " + e.getMessage());
        }
    }

    // ----- Utilitarios -----
    public boolean existeDoctor(String id) { return doctores.containsKey(id); }
    public boolean existePaciente(String id) { return pacientes.containsKey(id); }

    public Doctor obtenerDoctor(String id) { return doctores.get(id); }
    public Paciente obtenerPaciente(String id) { return pacientes.get(id); }
}
