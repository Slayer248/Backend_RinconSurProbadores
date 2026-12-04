package cl.duocuc.usuarios.controller;

import cl.duocuc.usuarios.dto.*;
import cl.duocuc.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Endpoints para autenticación, gestión CRUD, contraseñas y bloqueo de usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation(summary = "Iniciar sesión", description = "Valida las credenciales del usuario y retorna sus datos de perfil.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Autenticación exitosa"),
            @ApiResponse(responseCode = "400", description = "Usuario y contraseña obligatorios o cuerpo de la solicitud mal formado"),
            @ApiResponse(responseCode = "401", description = "Usuario o contraseña incorrectos"),
            @ApiResponse(responseCode = "403", description = "Cuenta bloqueada"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/login")
    public UsuarioResponse login(@RequestBody LoginRequest datos) {
        return usuarioService.login(datos);
    }

    @Operation(summary = "Listar usuarios", description = "Obtiene todos los usuarios registrados, permitiendo filtrar opcionalmente por texto de búsqueda o ID de rol.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado de usuarios obtenido correctamente"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    public List<UsuarioResponse> listar(
            @Parameter(description = "Texto para filtrar por nombre, username o correo") @RequestParam(required = false) String buscar,
            @Parameter(description = "ID del rol para filtrar usuarios") @RequestParam(required = false) Long rolId
    ) {
        return usuarioService.listar(buscar, rolId);
    }

    @Operation(summary = "Obtener usuario por ID", description = "Busca y retorna un usuario específico mediante su identificador numérico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "400", description = "El ID indicado no tiene un formato válido"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    public UsuarioResponse obtenerPorId(@Parameter(description = "ID del usuario") @PathVariable Long id) {
        return usuarioService.obtenerPorId(id);
    }

    @Operation(summary = "Obtener usuario por username", description = "Busca y retorna un usuario mediante su nombre de usuario único.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/username/{username}")
    public UsuarioResponse obtenerPorUsername(@Parameter(description = "Nombre de usuario") @PathVariable String username) {
        return usuarioService.obtenerPorUsername(username);
    }

    @Operation(summary = "Registrar nuevo usuario", description = "Crea un usuario en el sistema y envía sus credenciales iniciales por correo electrónico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, rol inexistente o cuerpo de la solicitud mal formado"),
            @ApiResponse(responseCode = "409", description = "El usuario o el correo ya existen"),
            @ApiResponse(responseCode = "500", description = "Error interno o fallo al enviar el correo de credenciales"),
            @ApiResponse(responseCode = "503", description = "El servicio de roles no está disponible")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crear(@RequestBody RegistroUsuarioRequest datos) {
        return usuarioService.crear(datos);
    }

    @Operation(summary = "Actualizar usuario", description = "Modifica los datos de un usuario existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, rol inexistente o cuerpo de la solicitud mal formado"),
            @ApiResponse(responseCode = "403", description = "Operación no permitida sobre el administrador principal"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "409", description = "El usuario o el correo ya están en uso"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor"),
            @ApiResponse(responseCode = "503", description = "El servicio de roles no está disponible")
    })
    @PutMapping("/{id}")
    public UsuarioResponse actualizar(
            @Parameter(description = "ID del usuario") @PathVariable Long id,
            @RequestBody ActualizarUsuarioRequest datos
    ) {
        return usuarioService.actualizar(id, datos);
    }

    @Operation(summary = "Cambiar contraseña", description = "Actualiza la contraseña del usuario validando su clave actual.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Contraseña actualizada correctamente"),
            @ApiResponse(responseCode = "400", description = "La nueva contraseña es inválida, igual a la actual o cuerpo de la solicitud mal formado"),
            @ApiResponse(responseCode = "401", description = "La contraseña actual es incorrecta"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}/contrasena")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarContrasena(
            @Parameter(description = "ID del usuario") @PathVariable Long id,
            @RequestBody CambiarContrasenaRequest datos
    ) {
        usuarioService.cambiarContrasena(id, datos);
    }

    @Operation(summary = "Recuperar contraseña", description = "Genera una clave temporal y la envía al correo asociado al username.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Correo de recuperación enviado"),
            @ApiResponse(responseCode = "400", description = "El nombre de usuario es obligatorio o cuerpo de la solicitud mal formado"),
            @ApiResponse(responseCode = "403", description = "Cuenta bloqueada"),
            @ApiResponse(responseCode = "404", description = "No existe un usuario con ese username"),
            @ApiResponse(responseCode = "500", description = "Error interno o fallo al enviar el correo de recuperación")
    })
    @PostMapping("/recuperar")
    @ResponseStatus(HttpStatus.OK)
    public void recuperarContrasena(@RequestBody RecuperarContrasenaRequest datos) {
        usuarioService.recuperarContrasena(datos.username());
    }

    @Operation(summary = "Bloquear o desbloquear usuario", description = "Cambia el estado de bloqueo de una cuenta de usuario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estado de bloqueo actualizado"),
            @ApiResponse(responseCode = "400", description = "Cuerpo de la solicitud mal formado o ID inválido"),
            @ApiResponse(responseCode = "403", description = "No se puede bloquear al administrador principal ni la propia cuenta"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PatchMapping("/{id}/bloqueo")
    public UsuarioResponse cambiarBloqueo(
            @Parameter(description = "ID del usuario") @PathVariable Long id,
            @RequestBody BloqueoRequest datos,
            @Parameter(description = "ID del administrador que ejecuta la acción") @RequestHeader(value = "X-Admin-Id", required = false) Long adminId
    ) {
        return usuarioService.cambiarBloqueo(id, datos.bloqueado(), adminId);
    }

    @Operation(summary = "Inhabilitar usuario", description = "Elimina la cuenta de usuarios y guarda una copia permanente en cuentas-inhabilitadas-service. No se puede reactivar.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cuenta archivada y eliminada de usuarios"),
            @ApiResponse(responseCode = "400", description = "El ID indicado no tiene un formato válido"),
            @ApiResponse(responseCode = "403", description = "No se puede inhabilitar al administrador principal ni la propia cuenta"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor"),
            @ApiResponse(responseCode = "502", description = "El servicio de cuentas inhabilitadas respondió con error; no se eliminó nada"),
            @ApiResponse(responseCode = "503", description = "Un servicio dependiente (cuentas inhabilitadas o roles) no está disponible; no se eliminó nada")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(
            @Parameter(description = "ID del usuario") @PathVariable Long id,
            @Parameter(description = "ID del administrador que ejecuta la acción") @RequestHeader(value = "X-Admin-Id", required = false) Long adminId
    ) {
        usuarioService.eliminar(id, adminId);
    }
}