/**
 * Acesso ao banco para Paciente (o CRUD fica em UsuarioRepository).
 */
public class PacienteRepository extends UsuarioRepository<Paciente>
{
    public PacienteRepository(Database database) {
        super(database, Paciente.class);
    }
}
