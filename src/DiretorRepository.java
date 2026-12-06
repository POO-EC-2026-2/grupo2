/**
 * Acesso ao banco para Diretor (o CRUD fica em UsuarioRepository).
 */
public class DiretorRepository extends UsuarioRepository<Diretor>
{
    public DiretorRepository(Database database) {
        super(database, Diretor.class);
    }
}
