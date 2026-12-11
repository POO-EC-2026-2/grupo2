package model.persistencia;

import model.entidades.Diretor;

public class DiretorRepository extends UsuarioRepository<Diretor>
{
    public DiretorRepository(Database database) {
        super(database, Diretor.class);
        adicionarColuna("cargo", "VARCHAR");
    }
}
