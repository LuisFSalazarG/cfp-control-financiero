package com.cfp.controlfinanciero.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import com.cfp.controlfinanciero.domain.Categoria;
import com.cfp.controlfinanciero.domain.PresupuestoCategoria;
import com.cfp.controlfinanciero.domain.Usuario;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;

public interface PresupuestoCategoriaRepository extends JpaRepository<PresupuestoCategoria, Long> {
    @EntityGraph(attributePaths = "categoria")
    List<PresupuestoCategoria> findByUsuarioAndAnioAndMesOrderByCategoriaCodigo(
            Usuario usuario, int anio, int mes);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PresupuestoCategoria> findByUsuarioAndCategoriaAndAnioAndMes(
            Usuario usuario, Categoria categoria, int anio, int mes);
}
