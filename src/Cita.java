import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Cita {
    private String id;
    private LocalDateTime fechaHora;
    private String motivo;
    private String doctorId;
    private String pacienteId;

    public static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Cita(String id, LocalDateTime fechaHora, String motivo, String doctorId, String pacienteId) {
        this.id = id;
        this.fechaHora = fechaHora;
        this.motivo = motivo;
        this.doctorId = doctorId;
        this.pacienteId = pacienteId;
    }

    public String getId() { return id; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getMotivo() { return motivo; }
    public String getDoctorId() { return doctorId; }
    public String getPacienteId() { return pacienteId; }

    @Override
    public String toString() {
        return id + " | " + fechaHora.format(FORMAT) + " | " + motivo + " | DoctorID: " + doctorId + " | PacienteID: " + pacienteId;
    }
}
