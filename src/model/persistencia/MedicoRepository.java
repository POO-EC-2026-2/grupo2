package model.persistencia;

import model.entidades.*;
public class MedicoRepository extends UsuarioRepository<Medico>
{
    public MedicoRepository(Database database) {
        super(database, Medico.class);
    }
}
