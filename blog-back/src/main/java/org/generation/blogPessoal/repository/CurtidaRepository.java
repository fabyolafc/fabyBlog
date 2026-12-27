package org.generation.blogPessoal.repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.generation.blogPessoal.model.Curtida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface CurtidaRepository extends JpaRepository<Curtida, Long> {

	boolean existsByPostagemIdAndUsuarioId(Long postagemId, Long usuarioId);

	@Modifying
	@Transactional
	@Query("delete from Curtida c where c.postagem.id = :postagemId and c.usuario.id = :usuarioId")
	void descurtir(@Param("postagemId") Long postagemId, @Param("usuarioId") Long usuarioId);

	@Query("select c.postagem.id as postagemId, count(c) as total from Curtida c "
			+ "where c.postagem.id in :ids group by c.postagem.id")
	List<ContagemPorPostagem> contar(@Param("ids") Collection<Long> ids);

	@Query("select c.postagem.id from Curtida c where c.postagem.id in :ids and c.usuario.usuario = :email")
	Set<Long> curtidasPor(@Param("email") String email, @Param("ids") Collection<Long> ids);

}
