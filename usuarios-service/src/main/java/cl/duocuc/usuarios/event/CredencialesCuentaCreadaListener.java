package cl.duocuc.usuarios.event;

import cl.duocuc.usuarios.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Envía el correo de credenciales solo cuando la cuenta ya quedó confirmada en la base de datos
 * (AFTER_COMMIT) y en otro hilo, para que un SMTP lento no retrase ni haga fallar la respuesta al cliente.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class CredencialesCuentaCreadaListener {

    private final EmailService emailService;

    @Async
    @TransactionalEventListener(fallbackExecution = true)
    public void alCrearCuenta(CredencialesCuentaCreadaEvent evento) {
        try {
            emailService.enviarCredenciales(
                    evento.correo(), evento.nombre(), evento.username(), evento.contrasena(), evento.rol());
        } catch (Exception e) {
            // La cuenta ya existe: no se deshace. Se puede reenviar una clave con "Recuperar contraseña".
            log.error("No se pudo enviar el correo de credenciales a {} (cuenta '{}'): {}",
                    evento.correo(), evento.username(), e.getMessage(), e);
        }
    }
}
