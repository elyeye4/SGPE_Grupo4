package SGEP_G4.service;

import SGEP_G4.domain.Prestamo;
import SGEP_G4.repository.PrestamoRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import SGEP_G4.domain.Devolucion;
import SGEP_G4.domain.Movimiento;
import SGEP_G4.repository.DevolucionRepository;
import SGEP_G4.repository.EstadoRepository;
import SGEP_G4.repository.EquipoRepository;
import SGEP_G4.repository.MovimientoRepository;
import SGEP_G4.repository.UsuarioRepository;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EquipoRepository equipoRepository;
    private final EstadoRepository estadoRepository;
    private final MovimientoRepository movimientoRepository;
    private final DevolucionRepository devolucionRepository;

    @Transactional(readOnly = true)
    public List<Prestamo> getMisSolicitudes(String username) {
        return prestamoRepository
                .findByUsuarioSolicitante_UsernameOrderByFechaSolicitudDesc(
                        username);
    }

    @Transactional(readOnly = true)
    public Optional<Prestamo> getMiSolicitud(
            Integer idPrestamo, String username) {

        return prestamoRepository
                .findByIdPrestamoAndUsuarioSolicitante_Username(
                        idPrestamo, username);
    }

    @Transactional
    public Prestamo guardarSolicitud(
            Prestamo prestamo,
            String username,
            Integer idEquipo) {

        var usuario = usuarioRepository.findByUsername(username)
                .orElseThrow();

        var equipo = equipoRepository.findById(idEquipo)
                .orElseThrow();

        var estado = estadoRepository.findByNombreEstado("PENDIENTE")
                .orElseThrow();

        prestamo.setUsuarioSolicitante(usuario);
        prestamo.setEquipo(equipo);
        prestamo.setEstado(estado);
        prestamo.setFechaSolicitud(LocalDateTime.now());

        return prestamoRepository.save(prestamo);
    }

    // HU18 - Solicitudes que esperan revisión del administrador
    @Transactional(readOnly = true)
    public List<Prestamo> getSolicitudesPendientes() {
        return prestamoRepository
                .findByEstado_NombreEstadoOrderByFechaSolicitudAsc("PENDIENTE");
    }

    // HU18 - Aprobar una solicitud de préstamo.
    // Si no se puede aprobar lanza IllegalStateException cuyo mensaje es
    // la clave de messages.properties que explica el motivo.
    @Transactional
    public Prestamo aprobarSolicitud(Integer idPrestamo, String usernameAdmin) {

        var prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new IllegalStateException(
                "prestamo.error.noExiste"));

        if (!"PENDIENTE".equals(prestamo.getEstado().getNombreEstado())) {
            throw new IllegalStateException("prestamo.error.noPendiente");
        }

        var equipo = prestamo.getEquipo();

        if (equipo.getEstado() == null
                || !"DISPONIBLE".equals(equipo.getEstado().getNombreEstado())) {
            throw new IllegalStateException(
                    "prestamo.error.equipoNoDisponible");
        }

        var administrador = usuarioRepository.findByUsername(usernameAdmin)
                .orElseThrow();

        var aprobado = estadoRepository.findByNombreEstado("APROBADO")
                .orElseThrow();

        var prestado = estadoRepository.findByNombreEstado("PRESTADO")
                .orElseThrow();

        var ahora = LocalDateTime.now();

        prestamo.setEstado(aprobado);
        prestamo.setFechaAprobacion(ahora);
        prestamo.setUsuarioAdministrador(administrador);

        // El equipo queda reservado para este préstamo
        equipo.setEstado(prestado);
        equipoRepository.save(equipo);

        var movimiento = new Movimiento();
        movimiento.setPrestamo(prestamo);
        movimiento.setUsuario(administrador);
        movimiento.setTipoMovimiento("SOLICITUD_APROBADA");
        movimiento.setDescripcionMovimiento(
                "El administrador aprobó la solicitud de préstamo.");
        movimiento.setEstado(aprobado);
        movimiento.setFechaMovimiento(ahora);
        movimientoRepository.save(movimiento);

        return prestamoRepository.save(prestamo);
    }

    @Transactional
    public Prestamo rechazarSolicitud(Integer idPrestamo, String motivo,
            String usernameAdmin) {

        var prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new IllegalStateException(
                "prestamo.error.noExiste"));

        if (!"PENDIENTE".equals(prestamo.getEstado().getNombreEstado())) {
            throw new IllegalStateException("prestamo.error.noPendienteRechazo");
        }

        var motivoRechazo = motivo == null ? "" : motivo.trim();

        if (motivoRechazo.isEmpty()) {
            throw new IllegalStateException("prestamo.error.motivoRequerido");
        }

        if (motivoRechazo.length() > 200) {
            throw new IllegalStateException("prestamo.error.motivoLargo");
        }

        var administrador = usuarioRepository.findByUsername(usernameAdmin)
                .orElseThrow();

        var rechazado = estadoRepository.findByNombreEstado("RECHAZADO")
                .orElseThrow();

        prestamo.setEstado(rechazado);
        prestamo.setUsuarioAdministrador(administrador);

        var movimiento = new Movimiento();
        movimiento.setPrestamo(prestamo);
        movimiento.setUsuario(administrador);
        movimiento.setTipoMovimiento("SOLICITUD_RECHAZADA");
        movimiento.setDescripcionMovimiento(motivoRechazo);
        movimiento.setEstado(rechazado);
        movimiento.setFechaMovimiento(LocalDateTime.now());
        movimientoRepository.save(movimiento);

        return prestamoRepository.save(prestamo);
    }

    @Transactional(readOnly = true)
    public Optional<String> getMotivoRechazo(Integer idPrestamo) {
        return movimientoRepository
                .findFirstByPrestamo_IdPrestamoAndTipoMovimientoOrderByFechaMovimientoDesc(
                        idPrestamo, "SOLICITUD_RECHAZADA")
                .map(Movimiento::getDescripcionMovimiento);
    }

    @Transactional(readOnly = true)
    public List<Prestamo> getPrestamosActivos() {
        return prestamoRepository
                .findByEstado_NombreEstadoOrderByFechaDevolucionLimiteAsc(
                        "APROBADO");
    }

    @Transactional
    public Devolucion registrarDevolucion(Integer idPrestamo,
            String observaciones, String usernameAdmin) {

        var prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new IllegalStateException(
                "prestamo.error.noExiste"));

        if (!"APROBADO".equals(prestamo.getEstado().getNombreEstado())
                || devolucionRepository.existsByPrestamo_IdPrestamo(idPrestamo)) {
            throw new IllegalStateException("devolucion.error.noActivo");
        }

        var observacionesDevolucion = observaciones == null
                ? "" : observaciones.trim();

        if (observacionesDevolucion.length() > 250) {
            throw new IllegalStateException("devolucion.error.observacionesLargas");
        }

        var administrador = usuarioRepository.findByUsername(usernameAdmin)
                .orElseThrow();

        var devuelto = estadoRepository.findByNombreEstado("DEVUELTO")
                .orElseThrow();

        var disponible = estadoRepository.findByNombreEstado("DISPONIBLE")
                .orElseThrow();

        var ahora = LocalDateTime.now();

        var devolucion = new Devolucion();
        devolucion.setPrestamo(prestamo);
        devolucion.setFechaDevolucionReal(ahora);
        devolucion.setObservacionesDevolucion(
                observacionesDevolucion.isEmpty() ? null : observacionesDevolucion);
        devolucion.setUsuarioAdministrador(administrador);
        devolucion.setEstado(devuelto);
        devolucionRepository.save(devolucion);

        prestamo.setEstado(devuelto);
        prestamo.setDevolucion(devolucion);
        prestamoRepository.save(prestamo);

        var equipo = prestamo.getEquipo();
        equipo.setEstado(disponible);
        equipoRepository.save(equipo);

        var movimiento = new Movimiento();
        movimiento.setPrestamo(prestamo);
        movimiento.setUsuario(administrador);
        movimiento.setTipoMovimiento("DEVOLUCION_REGISTRADA");
        movimiento.setDescripcionMovimiento(
                "El administrador registró la devolución del equipo.");
        movimiento.setEstado(devuelto);
        movimiento.setFechaMovimiento(ahora);
        movimientoRepository.save(movimiento);

        return devolucion;
    }

    // HU14 - Cancelar una solicitud pendiente
    @Transactional
    public Prestamo cancelarSolicitud(Integer idPrestamo, String username) {

        var prestamo = prestamoRepository
                .findByIdPrestamoAndUsuarioSolicitante_Username(
                        idPrestamo, username)
                .orElseThrow(() -> new IllegalStateException(
                "prestamo.error.noExiste"));

        if (!"PENDIENTE".equals(prestamo.getEstado().getNombreEstado())) {
            throw new IllegalStateException("solicitud.error.noPendiente");
        }

        var cancelado = estadoRepository.findByNombreEstado("CANCELADO")
                .orElseThrow();

        prestamo.setEstado(cancelado);

        var movimiento = new Movimiento();
        movimiento.setPrestamo(prestamo);
        movimiento.setUsuario(prestamo.getUsuarioSolicitante());
        movimiento.setTipoMovimiento("SOLICITUD_CANCELADA");
        movimiento.setDescripcionMovimiento(
                "El usuario canceló la solicitud de préstamo.");
        movimiento.setEstado(cancelado);
        movimiento.setFechaMovimiento(LocalDateTime.now());
        movimientoRepository.save(movimiento);

        return prestamoRepository.save(prestamo);
    }

    // HU15 - Consultar historial de préstamos finalizados
    @Transactional(readOnly = true)
    public List<Prestamo> getMiHistorial(String username) {
        return prestamoRepository
                .findByUsuarioSolicitante_UsernameAndEstado_NombreEstadoOrderByFechaInicioDesc(
                        username, "DEVUELTO");
    }
}
