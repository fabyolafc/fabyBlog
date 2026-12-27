package org.generation.blogPessoal.model;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

/** Foto ou vídeo de uma postagem. Os bytes ficam em MidiaParte, para não pesar nas listagens. */
@Entity
@Table(name = "tb_midias")
public class Midia {

	/** UUID aleatório: é o que protege o link, já que a leitura não exige login */
	@Id
	@Column(length = 36)
	private String id;

	/** Ex.: image/jpeg, video/mp4 */
	@Column(nullable = false, length = 50)
	private String tipo;

	/** Descrição opcional, também lida por leitores de tela */
	@Column(length = 150)
	private String legenda;

	@JsonIgnore
	private long tamanho;

	@JsonIgnore
	private int ordem;

	@JsonIgnore
	@Column(nullable = false)
	private Long autorId;

	@JsonIgnore
	@CreationTimestamp
	private LocalDateTime criadaEm;

	/** Fica nula entre o envio do arquivo e a publicação */
	@JsonIgnore
	@ManyToOne(fetch = FetchType.LAZY)
	private Postagem postagem;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public String getLegenda() {
		return legenda;
	}

	public void setLegenda(String legenda) {
		this.legenda = legenda;
	}

	public long getTamanho() {
		return tamanho;
	}

	public void setTamanho(long tamanho) {
		this.tamanho = tamanho;
	}

	public int getOrdem() {
		return ordem;
	}

	public void setOrdem(int ordem) {
		this.ordem = ordem;
	}

	public Long getAutorId() {
		return autorId;
	}

	public void setAutorId(Long autorId) {
		this.autorId = autorId;
	}

	public LocalDateTime getCriadaEm() {
		return criadaEm;
	}

	public void setCriadaEm(LocalDateTime criadaEm) {
		this.criadaEm = criadaEm;
	}

	public Postagem getPostagem() {
		return postagem;
	}

	public void setPostagem(Postagem postagem) {
		this.postagem = postagem;
	}

}
