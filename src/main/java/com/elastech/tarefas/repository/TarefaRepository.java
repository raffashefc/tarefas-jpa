package com.elastech.tarefas.repository;

import com.elastech.tarefas.model.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;

// <tipo da entidade, tipo do id>. Sem corpo: save, findAll, findById e deleteById já vêm prontos.
public interface TarefaRepository extends JpaRepository<Tarefa, Long> {
}
