package com.elastech.tarefas.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity // vira a tabela TAREFA no banco
public class Tarefa {

    @Id                                                 // chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY) // quem gera o valor é o banco
    private Long id;

    private String titulo;

    private boolean feita;

    // o JPA precisa do construtor vazio pra montar os objetos que lê do banco
    public Tarefa() {
    }

    public Tarefa(String titulo, boolean feita) {
        this.titulo = titulo;
        this.feita = feita;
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

    // boolean tem getter com "is", não "get": o JSON continua saindo como "feita"
    public boolean isFeita() {
        return feita;
    }

    public void setFeita(boolean feita) {
        this.feita = feita;
    }
}
