package SGEP_G4.repository;

import SGEP_G4.domain.Devolucion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DevolucionRepository extends JpaRepository<Devolucion, Integer> {

    boolean existsByPrestamo_IdPrestamo(Integer idPrestamo);
}
