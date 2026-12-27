package org.generation.blogPessoal.model;

import java.util.List;

import org.springframework.data.domain.Page;

/** Uma página de resultados, só com o que o front-end usa. */
public class Pagina<T> {

	private final List<T> itens;
	private final int pagina;
	private final long total;
	private final boolean ultima;

	public Pagina(Page<T> page) {
		this.itens = page.getContent();
		this.pagina = page.getNumber();
		this.total = page.getTotalElements();
		this.ultima = page.isLast();
	}

	public List<T> getItens() {
		return itens;
	}

	public int getPagina() {
		return pagina;
	}

	public long getTotal() {
		return total;
	}

	public boolean isUltima() {
		return ultima;
	}

}
