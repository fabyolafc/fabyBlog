package org.generation.blogPessoal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.generation.blogPessoal.model.Tema;

@Repository
public interface TemaRepository extends JpaRepository<Tema, Long>{
    
    public List <Tema> findAllByDescricaoContainingIgnoreCase (@Param("descricao") String descricao);

    @Query("select t from Tema t where exists (select p.id from Postagem p where p.tema = t) order by t.descricao")
    public List<Tema> findAllComPostagens();

    /** Os temas ficam quando a conta é excluída, porque outras postagens podem usá-los */
    @Modifying
    @Query("update Tema t set t.usuario = null where t.usuario.id = :usuarioId")
    public void retirarDona(@Param("usuarioId") Long usuarioId);

}