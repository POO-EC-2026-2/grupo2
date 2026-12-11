package model.persistencia;

import model.entidades.Paciente;

public class PacienteRepository extends UsuarioRepository<Paciente>
{
    public PacienteRepository(Database database) {
        super(database, Paciente.class);
        adicionarColuna("enfermidade", "VARCHAR");
        adicionarColuna("admissao", "TIMESTAMP");
        adicionarColuna("retorno", "TIMESTAMP");
    }
}
