package vista;

public record ClienteVista(
        String id,
        String nombres,
        String apellidos,
        String cedula,
        String telefono,
        String correo,
        String direccion,
        String ciudad) {
}
