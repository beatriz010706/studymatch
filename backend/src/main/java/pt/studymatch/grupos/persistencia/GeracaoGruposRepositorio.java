package pt.studymatch.grupos.persistencia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GeracaoGruposRepositorio extends JpaRepository<GeracaoGrupos, Long> {

    List<GeracaoGrupos> findByContextoIdOrderByDataGeracaoDesc(Long contextoId);
}
