package pt.studymatch.grupos.perfis;

import java.util.List;
import pt.studymatch.grupos.EstudanteParaMatching;

/**
 * Ponte entre o módulo de grupos e o código do Sprint 2 (estudantes, perfil, cold start).
 * O serviço de grupos só conhece esta interface; a implementação liga ao teu código.
 */
public interface PerfilEstudanteProvider {

    /** Devolve, dos ids recebidos, os que NÃO existem na base de dados. */
    List<Long> filtrarInexistentes(List<Long> ids);

    /** Constrói a vista de matching de cada estudante (já com cold start resolvido). */
    List<EstudanteParaMatching> obterParaMatching(List<Long> ids);
}
