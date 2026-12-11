package com.elastech.tarefas.service;

import com.elastech.tarefas.model.Tarefa;
import com.elastech.tarefas.repository.TarefaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TarefaService {

    private final TarefaRepository repository;

    // injeção pelo construtor: o Spring entrega o repository pronto, sem "new"
    public TarefaService(TarefaRepository repository) {
        this.repository = repository;
    }

    public List<Tarefa> listar() {
        return repository.findAll();
    }

    public Tarefa cadastrar(Tarefa tarefa) {
        return repository.save(tarefa);
    }
}
