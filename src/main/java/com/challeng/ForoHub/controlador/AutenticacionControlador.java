package com.challeng.ForoHub.controlador;

import com.challeng.ForoHub.dto.DatosAutenticacion;
import com.challeng.ForoHub.dto.DatosTokenJWT;
import com.challeng.ForoHub.infra.seguridad.TokenServicio;
import com.challeng.ForoHub.modelo.Usuario;
import com.challeng.ForoHub.repositorio.UsuarioRepositorio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Autenticación", description = "Endpoints para registro, login y autenticación de usuarios")
public class AutenticacionControlador {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenServicio tokenServicio;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuario", description = "Genera un token JWT para acceder a los endpoints protegidos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token generado exitosamente",
                    content = @Content(schema = @Schema(implementation = DatosTokenJWT.class))),
            @ApiResponse(responseCode = "400", description = "Credenciales inválidas")
    })
    public ResponseEntity<?> login(@RequestBody @Valid DatosAutenticacion datos) {
        System.out.println("🔐 Intento de login para usuario: " + datos.getLogin());
        
        try {
            var authenticationToken = new UsernamePasswordAuthenticationToken(
                    datos.getLogin(),
                    datos.getContraseña()
            );
            
            Authentication authentication = authenticationManager.authenticate(authenticationToken);
            
            var usuario = (Usuario) authentication.getPrincipal();
            var tokenJWT = tokenServicio.generarToken(usuario);
            
            System.out.println("✅ Login exitoso para usuario: " + datos.getLogin());
            System.out.println("🔑 Token generado: " + tokenJWT.substring(0, 20) + "...");
            
            return ResponseEntity.ok(new DatosTokenJWT(tokenJWT));
        } catch (Exception e) {
            System.out.println("❌ Error en login: " + e.getMessage());
            return ResponseEntity.badRequest().body(new java.util.HashMap<String, String>() {{
                put("error", "Credenciales inválidas");
            }});
        }
    }

    @PostMapping("/autenticacion")
    @Operation(summary = "Autenticar usuario (alternativo)", description = "Endpoint alternativo para autenticación y generación de JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token generado exitosamente",
                    content = @Content(schema = @Schema(implementation = DatosTokenJWT.class))),
            @ApiResponse(responseCode = "400", description = "Credenciales inválidas")
    })
    public ResponseEntity<?> autenticar(@RequestBody @Valid DatosAutenticacion datos) {
        System.out.println("🔐 Intento de autenticación para usuario: " + datos.getLogin());
        
        try {
            var authenticationToken = new UsernamePasswordAuthenticationToken(
                    datos.getLogin(),
                    datos.getContraseña()
            );
            
            Authentication authentication = authenticationManager.authenticate(authenticationToken);
            
            var usuario = (Usuario) authentication.getPrincipal();
            var tokenJWT = tokenServicio.generarToken(usuario);
            
            System.out.println("✅ Autenticación exitosa para usuario: " + datos.getLogin());
            
            return ResponseEntity.ok(new DatosTokenJWT(tokenJWT));
        } catch (Exception e) {
            System.out.println("❌ Error en autenticación: " + e.getMessage());
            return ResponseEntity.badRequest().body(new java.util.HashMap<String, String>() {{
                put("error", "Credenciales inválidas");
                put("mensaje", "El login o la contraseña no son correctos");
            }});
        }
    }

    @PostMapping("/autenticacion/registro")
    @Operation(summary = "Registrar nuevo usuario", description = "Crea un nuevo usuario en la aplicación")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "El usuario ya existe o datos inválidos")
    })
    public ResponseEntity<?> registrarUsuario(@RequestBody @Valid DatosAutenticacion datos) {
        System.out.println("📝 Registrando nuevo usuario: " + datos.getLogin());
        
        try {
            // Verificar si el usuario ya existe
            if (usuarioRepositorio.findByLogin(datos.getLogin()) != null) {
                return ResponseEntity.badRequest().body(new java.util.HashMap<String, String>() {{
                    put("error", "El usuario ya existe");
                }});
            }
            
            // Crear nuevo usuario con contraseña hasheada
            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setLogin(datos.getLogin());
            nuevoUsuario.setContraseña(passwordEncoder.encode(datos.getContraseña()));
            
            usuarioRepositorio.save(nuevoUsuario);
            
            System.out.println("✅ Usuario registrado exitosamente: " + datos.getLogin());
            
            return ResponseEntity.ok(new java.util.HashMap<String, String>() {{
                put("mensaje", "Usuario registrado exitosamente");
                put("login", datos.getLogin());
            }});
        } catch (Exception e) {
            System.out.println("❌ Error en registro: " + e.getMessage());
            return ResponseEntity.badRequest().body(new java.util.HashMap<String, String>() {{
                put("error", "Error al registrar el usuario");
            }});
        }
    }
}
