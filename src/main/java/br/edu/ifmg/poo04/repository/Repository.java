package br.edu.ifmg.poo04.repository;

import java.util.ArrayList;

public interface Repository<T> {
    void adicionar(T objeto);

    T buscarPorId(int id);

    ArrayList<T> listar();

    boolean alterar(int id, T objeto);

    boolean remover(int id);
}
