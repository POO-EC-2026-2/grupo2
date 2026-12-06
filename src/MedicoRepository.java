/**
 * Acesso ao banco para Medico (o CRUD fica em UsuarioRepository).
 */
public class MedicoRepository extends UsuarioRepository<Medico>
{
    public MedicoRepository(Database database) {
        super(database, Medico.class);
    }
}
