package SGEP_G4.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "FIDE_DEVOLUCION_TB")
public class Devolucion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_DEVOLUCION")
    private Integer idDevolucion;

    @OneToOne
    @JoinColumn(name = "ID_PRESTAMO", unique = true)
    private Prestamo prestamo;

    @Column(name = "FECHA_DEVOLUCION_REAL", nullable = false)
    private LocalDateTime fechaDevolucionReal;

    @Column(name = "OBSERVACIONES_DEVOLUCION", length = 250)
    private String observacionesDevolucion;

    @ManyToOne
    @JoinColumn(name = "ID_USUARIO_ADMINISTRADOR")
    private Usuario usuarioAdministrador;

    @ManyToOne
    @JoinColumn(name = "ID_ESTADO")
    private Estado estado;
}
