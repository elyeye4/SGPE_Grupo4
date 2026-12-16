package SGEP_G4.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "FIDE_USUARIO_TB")
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_USUARIO")
    private Integer idUsuario;

    @Column(name = "USERNAME")
    private String username;

    @Column(name = "CONTRASENA")
    private String contrasena;

    @NotBlank(message = "{perfil.error.nombre}")
    @Size(max = 40, message = "{perfil.error.nombreLargo}")
    @Column(name = "NOMBRE_USUARIO")
    private String nombreUsuario;

    @NotBlank(message = "{perfil.error.apellido1}")
    @Size(max = 40, message = "{perfil.error.apellidoLargo}")
    @Column(name = "APELLIDO1")
    private String apellido1;

    @Size(max = 40, message = "{perfil.error.apellidoLargo}")
    @Column(name = "APELLIDO2")
    private String apellido2;

    @NotBlank(message = "{perfil.error.correo}")
    @Email(message = "{perfil.error.correoInvalido}")
    @Size(max = 100, message = "{perfil.error.correoLargo}")
    @Column(name = "CORREO")
    private String correo;

    @Size(max = 25, message = "{perfil.error.telefonoLargo}")
    @Column(name = "TELEFONO")
    private String telefono;

    @Column(name = "IDIOMA", length = 2)
    private String idioma;

    @ManyToOne
    @JoinColumn(name = "ID_ROL")
    private Rol rol;

    @ManyToOne
    @JoinColumn(name = "ID_ESTADO")
    private Estado estado;
}