package org.generation.blogPessoal.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Pedaço de um arquivo: ler um por vez evita carregar vídeos inteiros na memória. */
@Entity
@Table(name = "tb_midia_partes", uniqueConstraints = @UniqueConstraint(columnNames = { "midia_id", "numero" }))
public class MidiaParte {

	public static final int TAMANHO = 1024 * 1024;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** O próprio banco apaga as partes junto com a mídia */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@OnDelete(action = OnDeleteAction.CASCADE)
	private Midia midia;

	private int numero;

	@Column(nullable = false, length = TAMANHO)
	private byte[] dados;

	public MidiaParte() {	}

	public MidiaParte(Midia midia, int numero, byte[] dados) {
		this.midia = midia;
		this.numero = numero;
		this.dados = dados;
	}

	public Long getId() {
		return id;
	}

	public Midia getMidia() {
		return midia;
	}

	public int getNumero() {
		return numero;
	}

	public byte[] getDados() {
		return dados;
	}

}
