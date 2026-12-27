package org.generation.blogPessoal.repository;

import java.util.List;

import org.generation.blogPessoal.model.Notificacao;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

	@EntityGraph(attributePaths = { "autor", "postagem", "comentario" })
	List<Notificacao> findTop30ByDestinatarioIdOrderByIdDesc(Long destinatarioId);

	long countByDestinatarioIdAndLidaFalse(Long destinatarioId);

	@Modifying
	@Transactional
	@Query("update Notificacao n set n.lida = true where n.destinatario.id = :id and n.lida = false")
	void marcarLidas(@Param("id") Long destinatarioId);

	@Modifying
	@Transactional
	@Query("delete from Notificacao n where n.postagem.id = :postagemId and n.autor.id = :autorId and n.tipo = :tipo")
	void apagar(@Param("postagemId") Long postagemId, @Param("autorId") Long autorId,
			@Param("tipo") Notificacao.Tipo tipo);

}
