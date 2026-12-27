package org.generation.blogPessoal.model;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@Entity
@Table(name = "tb_postagens") 
public class Postagem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) 
	private Long id; 

	@NotBlank(message = "O atributo título é Obrigatório e não pode utilizar espaços em branco!") 
	@Size(min = 5, max = 100, message = "O atributo título deve conter no mínimo 05 e no máximo 100 caracteres")
	private String titulo; 

	@NotNull(message = "O atributo texto é Obrigatório!")
	@Size(min = 10, max = 20000, message = "O atributo texto deve conter no mínimo 10 e no máximo 20000 caracteres")
	@Column(columnDefinition = "TEXT")
	private String texto;

	/** Quando foi publicada; editar não muda */
	@CreationTimestamp
	private LocalDateTime data;

	/** Nula enquanto a postagem nunca foi editada */
	private LocalDateTime editadaEm;

	/** Título e texto sem acentos e em minúsculas, para a busca */
	@JsonIgnore
	@Column(columnDefinition = "TEXT")
	private String busca;

	@ManyToOne
	@JsonIgnoreProperties("postagem")
	private Tema tema;

	@ManyToOne
	@JsonIgnoreProperties({ "postagem", "usuario" }) // sem o e-mail: a leitura é pública
	private Usuario usuario;

	/** Fotos e vídeos (opcionais), na ordem escolhida pela autora */
	@OneToMany(mappedBy = "postagem", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("ordem")
	@BatchSize(size = 50)
	private List<Midia> midias;

	/** Preenchidos pelo PostagemService */
	@Transient
	private long curtidas;

	@Transient
	private long comentarios;

	@Transient
	private boolean curtiu;

	@PrePersist
	@PreUpdate
	void atualizarBusca() {
		this.busca = normalizar(titulo + " " + texto);
	}

	public static String normalizar(String texto) {
		return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getTexto() {
		return texto;
	}

	public void setTexto(String texto) {
		this.texto = texto;
	}

	public LocalDateTime getData() {
		return data;
	}

	public void setData(LocalDateTime data) {
		this.data = data;
	}

	public Tema getTema() {
		return this.tema;
	}

	public void setTema(Tema tema) {
		this.tema = tema;
	}

	public Usuario getUsuario() {
		return this.usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public List<Midia> getMidias() {
		return this.midias;
	}

	public void setMidias(List<Midia> midias) {
		this.midias = midias;
	}

	public LocalDateTime getEditadaEm() {
		return editadaEm;
	}

	public void setEditadaEm(LocalDateTime editadaEm) {
		this.editadaEm = editadaEm;
	}

	public String getBusca() {
		return busca;
	}

	public long getCurtidas() {
		return curtidas;
	}

	public void setCurtidas(long curtidas) {
		this.curtidas = curtidas;
	}

	public long getComentarios() {
		return comentarios;
	}

	public void setComentarios(long comentarios) {
		this.comentarios = comentarios;
	}

	public boolean isCurtiu() {
		return curtiu;
	}

	public void setCurtiu(boolean curtiu) {
		this.curtiu = curtiu;
	}

}
