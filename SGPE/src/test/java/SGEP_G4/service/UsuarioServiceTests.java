package SGEP_G4.service;

import SGEP_G4.domain.Estado;
import SGEP_G4.domain.Rol;
import SGEP_G4.domain.Usuario;
import SGEP_G4.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UsuarioServiceTests {

    @Test
    void actualizarPerfilConservaIdentidadCredencialesYPermisos() {
        var repository = mock(UsuarioRepository.class);
        var service = new UsuarioService(repository);
        var original = new Usuario();
        original.setIdUsuario(2);
        original.setUsername("andres");
        original.setContrasena("hashOriginal");
        var rol = new Rol();
        var estado = new Estado();
        original.setRol(rol);
        original.setEstado(estado);
        when(repository.findByUsername("andres")).thenReturn(Optional.of(original));
        var datos = datosPerfil();
        datos.setIdUsuario(1);
        datos.setUsername("admin");
        datos.setContrasena("otraClave");
        datos.setRol(new Rol());
        datos.setEstado(new Estado());

        service.actualizarPerfil("andres", datos);

        assertEquals(2, original.getIdUsuario());
        assertEquals("andres", original.getUsername());
        assertEquals("hashOriginal", original.getContrasena());
        assertSame(rol, original.getRol());
        assertSame(estado, original.getEstado());
        assertEquals("Andres", original.getNombreUsuario());
        assertEquals("nuevo@sgpe.com", original.getCorreo());
        verify(repository).saveAndFlush(original);
    }

    @Test
    void correoDeOtraCuentaNoModificaElPerfil() {
        var repository = mock(UsuarioRepository.class);
        var service = new UsuarioService(repository);
        var original = new Usuario();
        original.setIdUsuario(2);
        original.setNombreUsuario("Original");
        when(repository.findByUsername("andres")).thenReturn(Optional.of(original));
        when(repository.existsByCorreoIgnoreCaseAndIdUsuarioNot("nuevo@sgpe.com", 2))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.actualizarPerfil("andres", datosPerfil()));
        assertEquals("Original", original.getNombreUsuario());
        verify(repository, never()).saveAndFlush(any());
    }

    private Usuario datosPerfil() {
        var datos = new Usuario();
        datos.setNombreUsuario(" Andres ");
        datos.setApellido1(" Sanchez ");
        datos.setApellido2(" Morales ");
        datos.setCorreo(" nuevo@sgpe.com ");
        datos.setTelefono(" 88888888 ");
        return datos;
    }
}
