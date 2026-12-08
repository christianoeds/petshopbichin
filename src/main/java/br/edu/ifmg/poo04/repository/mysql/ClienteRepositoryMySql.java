package br.edu.ifmg.poo04.repository.mysql;

import br.edu.ifmg.poo04.exception.PersistenciaException;
import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.repository.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;

/*
Repository de clientes que guarda os dados no MySQL (tabela cliente)
Assina o mesmo contrato (interface Repository) que o ClienteRepository do ArrayList,
por isso o resto do sistema (service, controller e visao) nao percebe a troca

IMPORTANTE sobre a conexao: em todos os metodos a conexao e pega ANTES do try, e nao dentro dos parenteses dele.
Tudo o que fica dentro dos parenteses do try e fechado automaticamente no final do bloco.
Como a Conexao e um singleton (uma unica conexao para o sistema todo), se ela fosse fechada aqui,
quem estivesse usando a mesma conexao ao mesmo tempo perderia o acesso. Exemplo: o PetRepositoryMysql
percorre os pets e, para cada um, chama o buscarPorId daqui para montar o dono
Por isso so o PreparedStatement (e o ResultSet) ficam no try: eles sao de cada consulta e podem ser fechados
*/
public class ClienteRepositoryMySql implements Repository<Cliente> {

    //Insere um novo cliente na tabela
    @Override
    public void adicionar(Cliente cliente) {
        //Cada ? sera trocado por um valor com os metodos set do PreparedStatement
        String sql = """
            INSERT INTO cliente
            (id, nome, telefone)
            VALUES (?, ?, ?)
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, cliente.getId());          //1º ? recebe o id
            comando.setString(2, cliente.getNome());     //2º ? recebe o nome
            comando.setString(3, cliente.getTelefone()); //3º ? recebe o telefone
            comando.executeUpdate(); //executeUpdate: usado em comandos que alteram a tabela (INSERT, UPDATE, DELETE)
        } catch (SQLIntegrityConstraintViolationException e) {
            //Violacao de restricao no INSERT: o id (chave primaria) ja existe na tabela
            throw new PersistenciaException("Não foi possível cadastrar: já existe um cliente com o id " + cliente.getId() + ".", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir cliente.", e);
        }
    }

    //Busca um cliente pelo id. Retorna null se nao encontrar
    @Override
    public Cliente buscarPorId(int id) {
        String sql = """
            SELECT id, nome, telefone
            FROM cliente
            WHERE id = ?
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            //executeQuery: usado no SELECT, devolve as linhas encontradas em um ResultSet
            //O ResultSet e fechado junto com o PreparedStatement que o criou, no final do try
            ResultSet resultado = comando.executeQuery();

            if (resultado.next()) { //next() avanca para a proxima linha e retorna false se nao houver nenhuma
                //Monta o objeto Cliente com as colunas da linha encontrada
                return new Cliente(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        resultado.getString("telefone")
                );
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar cliente.", e);
        }
        return null; //Nenhuma linha com esse id
    }

    //Lista todos os clientes da tabela
    @Override
    public ArrayList<Cliente> listar() {
        ArrayList<Cliente> clientes = new ArrayList<>();
        String sql = """
            SELECT id, nome, telefone
            FROM cliente
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        //Aqui o try tem dois recursos, separados por ponto e virgula: os dois sao fechados no final, na ordem inversa
        try (PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) { //Percorre linha por linha ate acabar
                //Cada linha da tabela vira um objeto Cliente na lista
                Cliente cliente = new Cliente(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        resultado.getString("telefone")
                );
                clientes.add(cliente);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar clientes.", e);
        }
        return clientes; //Se a tabela estiver vazia, retorna a lista vazia
    }

    //Altera o nome e o telefone do cliente com o id informado. Retorna false se o id nao existir
    @Override
    public boolean alterar(int id, Cliente cliente) {
        String sql = """
            UPDATE cliente
            SET nome = ?, telefone = ?
            WHERE id = ?
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, cliente.getNome());
            comando.setString(2, cliente.getTelefone());
            comando.setInt(3, id);
            //executeUpdate retorna quantas linhas foram alteradas: 0 significa que o id nao existe
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar cliente.", e);
        }
    }

    //Remove o cliente com o id informado. Retorna false se o id nao existir
    @Override
    public boolean remover(int id) {
        String sql = """
            DELETE FROM cliente
            WHERE id = ?
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            //executeUpdate retorna quantas linhas foram apagadas: 0 significa que o id nao existe
            return comando.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            //Violacao de chave estrangeira: algum pet aponta para este cliente (id_cliente), entao o banco recusa o DELETE
            throw new PersistenciaException("Não é possível apagar o cliente: ele possui pets cadastrados. Apague ou troque o dono dos pets primeiro.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover cliente.", e);
        }
    }
}
