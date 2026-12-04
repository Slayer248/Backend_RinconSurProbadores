package cl.duocuc.usuarios.event;

/** Se publica al crear una cuenta; el correo con las credenciales se envía después, en segundo plano. */
public record CredencialesCuentaCreadaEvent(
        String correo,
        String nombre,
        String username,
        String contrasena,
        String rol
) {
}
