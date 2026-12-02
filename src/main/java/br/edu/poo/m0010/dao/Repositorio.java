package br.edu.poo.m0010.dao;

import java.util.List;

public interface Repositorio<T> {
    T inserir(T entidade);
    T buscarPorId(int id);
    List<T> listarTodos();
    boolean atualizar(T entidade);
    boolean deletar(int id);
}
