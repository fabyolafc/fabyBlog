package org.generation.blogPessoal.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.generation.blogPessoal.model.Midia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MidiaRepository extends JpaRepository<Midia, String> {

	/** Arquivos enviados que nunca chegaram a ser publicados */
	List<Midia> findAllByAutorIdAndPostagemIsNullAndCriadaEmBefore(Long autorId, LocalDateTime limite);

	List<Midia> findAllByAutorIdAndPostagemIsNull(Long autorId);

	@Query("select coalesce(sum(m.tamanho), 0) from Midia m where m.autorId = :autorId")
	long espacoUsado(@Param("autorId") Long autorId);

	@Query("select p.dados from MidiaParte p where p.midia.id = :id and p.numero = :numero")
	byte[] lerParte(@Param("id") String id, @Param("numero") int numero);

}
