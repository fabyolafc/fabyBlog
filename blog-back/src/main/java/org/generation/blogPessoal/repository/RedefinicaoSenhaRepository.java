package org.generation.blogPessoal.repository;

import java.util.Optional;

import org.generation.blogPessoal.model.RedefinicaoSenha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RedefinicaoSenhaRepository extends JpaRepository<RedefinicaoSenha, Long> {

	public Optional<RedefinicaoSenha> findByUsuarioId(Long usuarioId);

	/** Conta a tentativa direto no banco, para o limite valer também com requisições simultâneas. */
	@Modifying
	@Query("update RedefinicaoSenha r set r.tentativas = r.tentativas + 1 where r.id = :id and r.tentativas < :limite")
	public int registrarTentativa(@Param("id") Long id, @Param("limite") int limite);

}
