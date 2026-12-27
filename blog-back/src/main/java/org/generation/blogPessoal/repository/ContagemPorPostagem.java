package org.generation.blogPessoal.repository;

/** Resultado das consultas que contam curtidas e comentários de várias postagens de uma vez. */
public interface ContagemPorPostagem {

	Long getPostagemId();

	long getTotal();

}
