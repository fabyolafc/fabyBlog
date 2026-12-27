package org.generation.blogPessoal.repository;

import java.util.Collection;
import java.util.List;

import org.generation.blogPessoal.model.Comentario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

	@EntityGraph(attributePaths = "usuario")
	List<Comentario> findAllByPostagemIdOrderByIdAsc(Long postagemId);

	@Query("select c.postagem.id as postagemId, count(c) as total from Comentario c "
			+ "where c.postagem.id in :ids group by c.postagem.id")
	List<ContagemPorPostagem> contar(@Param("ids") Collection<Long> ids);

}
