package model.persistencia;

import model.entidades.*;

public class DiretorRepository extends UsuarioRepository<Diretor>
{
    public DiretorRepository(Database database) {
        super(database, Diretor.class);
    }
}
