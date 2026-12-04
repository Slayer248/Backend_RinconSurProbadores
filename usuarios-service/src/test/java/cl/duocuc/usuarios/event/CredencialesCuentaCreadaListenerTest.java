package cl.duocuc.usuarios.event;

import cl.duocuc.usuarios.service.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CredencialesCuentaCreadaListenerTest {

    @Mock
    private EmailService emailService;

    @InjectMocks
    private CredencialesCuentaCreadaListener listener;

    private final CredencialesCuentaCreadaEvent evento =
            new CredencialesCuentaCreadaEvent("juan@rinconsur.cl", "Juan Pérez", "jperez", "Clave123", "ASISTENTE");

    @Test
    void alCrearCuenta_EnviaElCorreoConLasCredenciales() {
        listener.alCrearCuenta(evento);

        verify(emailService).enviarCredenciales("juan@rinconsur.cl", "Juan Pérez", "jperez", "Clave123", "ASISTENTE");
    }

    @Test
    void alCrearCuenta_SiFallaElSmtpNoPropagaLaExcepcion() {
        doThrow(new RuntimeException("SMTP lento")).when(emailService)
                .enviarCredenciales(any(), any(), any(), any(), any());

        assertDoesNotThrow(() -> listener.alCrearCuenta(evento));
    }
}
