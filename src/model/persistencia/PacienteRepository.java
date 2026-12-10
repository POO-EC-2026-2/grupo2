package model.persistencia;

import model.entidades.Paciente;

public class PacienteRepository extends UsuarioRepository<Paciente>
{
    public PacienteRepository(Database database) {
        super(database, Paciente.class);
    }
}
