package auth;

import dao.DAO;
import model.Usuario;

public class Autenticador {
    
    /**
     * Autentica um usuário pelo username e password
     */
    public static Usuario autenticar(String username, String password) {
        if (username == null || password == null || username.trim().isEmpty()) {
            return null;
        }
        
        try {
            String jpql = "SELECT u FROM Usuario u WHERE u.username = :username AND u.password = :password AND u.ativo = true";
            
            Usuario usuario = new DAO<>(Usuario.class).getEntityManager()
                    .createQuery(jpql, Usuario.class)
                    .setParameter("username", username.trim())
                    .setParameter("password", password) // Em produção, usar hash!
                    .getSingleResult();
            
            return usuario;
            
        } catch (Exception e) {
            // Log mais detalhado
            System.out.println("Erro na autenticação para usuário '" + username + "': " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Cria um usuário admin padrão se não existir nenhum
     */
    public static void criarUsuarioPadrao() {
        try {
            // Verifica se já existe algum usuário
            String jpql = "SELECT COUNT(u) FROM Usuario u";
            Long count = new DAO<>(Usuario.class).getEntityManager()
                    .createQuery(jpql, Long.class)
                    .getSingleResult();
            
            if (count == 0) {
                System.out.println("Criando usuário admin padrão...");
                Usuario admin = new Usuario("admin", "admin123", "Administrador", "admin@divinecalcados.com");
                new DAO<>(Usuario.class).incluirTransacional(admin);
                System.out.println("✅ Usuário admin criado: admin / admin123");
            } else {
                System.out.println("✅ Usuários já existem no banco: " + count + " usuário(s)");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Erro ao criar usuário padrão: " + e.getMessage());
            e.printStackTrace();
        }
    }
}