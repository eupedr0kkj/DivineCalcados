package crud_colmeia;

import java.time.LocalDate;

import dao.DAO;
import model.Colmeia;

public class ValidadorEstoque {
    
    /**
     * Valida se já existe um modelo com o mesmo nome
     */
    public static boolean modeloJaExiste(String modelo, Long idIgnorar) {
        if (modelo == null || modelo.trim().isEmpty()) {
            return false;
        }
        
        String jpql = "SELECT COUNT(c) FROM Colmeia c WHERE LOWER(c.identificacao) = LOWER(:modelo)";
        if (idIgnorar != null) {
            jpql += " AND c.id != :idIgnorar";
        }
        
        Long count;
        if (idIgnorar != null) {
            count = new DAO<>(Colmeia.class).getEntityManager()
                    .createQuery(jpql, Long.class)
                    .setParameter("modelo", modelo.trim())
                    .setParameter("idIgnorar", idIgnorar)
                    .getSingleResult();
        } else {
            count = new DAO<>(Colmeia.class).getEntityManager()
                    .createQuery(jpql, Long.class)
                    .setParameter("modelo", modelo.trim())
                    .getSingleResult();
        }
        
        return count > 0;
    }
    
    /**
     * Valida se a data não é futura
     */
    public static boolean dataEhFutura(LocalDate data) {
        return data != null && data.isAfter(LocalDate.now());
    }
    
    /**
     * Valida quantidade mínima e máxima
     */
    public static boolean quantidadeValida(int quantidade) {
        return quantidade >= 0 && quantidade <= 1000; // Ajuste os limites conforme necessário
    }
    
    /**
     * Valida valor unitário
     */
    public static boolean valorValido(Double valor) {
        return valor == null || (valor >= 0 && valor <= 100000); // Ajuste os limites
    }
    
    /**
     * Valida se o texto não excede o limite
     */
    public static boolean textoValido(String texto, int limite) {
        return texto == null || texto.length() <= limite;
    }
}