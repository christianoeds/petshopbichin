package br.edu.ifmg.poo04.repository.mysql;

import br.edu.ifmg.poo04.exception.PersistenciaException;
import br.edu.ifmg.poo04.model.Cliente;
import br.edu.ifmg.poo04.model.Especie;
import br.edu.ifmg.poo04.model.Pet;
import br.edu.ifmg.poo04.repository.Repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;

/*
Repository de pets que guarda os dados no MySQL (tabela pet)
Assina o mesmo contrato (interface Repository) que o PetRepository do ArrayList,
por isso o resto do sistema (service, controller e visao) nao percebe a troca

RELACIONAMENTO COM O DONO: a tabela pet guarda so o id_cliente (chave estrangeira),
mas o objeto Pet precisa do objeto Cliente inteiro. Por isso este repository recebe no construtor
um Repository<Cliente> e usa o buscarPorId dele para montar o dono de cada pet
(mesma ideia do carregarDados do .txt, que recebia o ClienteRepository)

CONVERSOES ENTRE JAVA E BANCO:
- Especie (enum)  <-> VARCHAR: grava com name() ("CAO") e le com Especie.valueOf("CAO")
- LocalDate       <-> DATE:    grava com Date.valueOf(localDate) e le com getDate(...).toLocalDate()
  (java.sql.Date e a classe de data que o JDBC entende)

A conexao e pega ANTES do try em todos os metodos, pelo mesmo motivo explicado no ClienteRepositoryMySql:
a Conexao e um singleton e nao pode ser fechada no final de cada metodo.
Isso e essencial aqui: o listar() chama o buscarPorId do cliente DENTRO do while, usando a mesma conexao
*/
public class PetRepositoryMySql implements Repository<Pet> {

    //Repository de clientes, usado para buscar o dono do pet pelo id_cliente
    private Repository<Cliente> clienteRepository;

    /*
    Construtor recebe o repository de clientes por injecao de dependencia
    O tipo e a interface, entao funciona com qualquer implementacao (no Main sera o ClienteRepositoryMySql)
    */
    public PetRepositoryMySql(Repository<Cliente> clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    //Insere um novo pet na tabela
    @Override
    public void adicionar(Pet pet) {
        //O id ficou por ultimo para a ordem dos ? ser a mesma do UPDATE do alterar (assim os dois usam o preencherCampos)
        String sql = """
            INSERT INTO pet
            (nome, especie, raca, nascimento, id_cliente, id)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherCampos(comando, pet);  //Preenche do 1º ao 5º ?
            comando.setInt(6, pet.getId()); //6º ? recebe o id
            comando.executeUpdate(); //executeUpdate: usado em comandos que alteram a tabela (INSERT, UPDATE, DELETE)
        } catch (SQLIntegrityConstraintViolationException e) {
            //Violacao de restricao no INSERT: o id (chave primaria) ja existe ou o id_cliente nao existe na tabela cliente
            throw new PersistenciaException("Não foi possível cadastrar: já existe um pet com o id " + pet.getId() + " ou o dono informado não existe.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir pet.", e);
        }
    }

    //Busca um pet pelo id. Retorna null se nao encontrar
    @Override
    public Pet buscarPorId(int id) {
        String sql = """
            SELECT id, nome, especie, raca, nascimento, id_cliente
            FROM pet
            WHERE id = ?
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            ResultSet resultado = comando.executeQuery(); //Fechado junto com o PreparedStatement no final do try

            if (resultado.next()) { //Encontrou a linha com esse id
                return montarPet(resultado); //Transforma a linha em um objeto Pet (com o dono)
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar pet.", e);
        }
        return null; //Nenhuma linha com esse id
    }

    //Lista todos os pets da tabela
    @Override
    public ArrayList<Pet> listar() {
        ArrayList<Pet> pets = new ArrayList<>();
        String sql = """
            SELECT id, nome, especie, raca, nascimento, id_cliente
            FROM pet
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) { //Percorre linha por linha ate acabar
                pets.add(montarPet(resultado)); //Cada linha vira um objeto Pet na lista
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar pets.", e);
        }
        return pets; //Se a tabela estiver vazia, retorna a lista vazia
    }

    //Altera o pet com o id informado. Retorna false se o id nao existir
    @Override
    public boolean alterar(int id, Pet pet) {
        String sql = """
            UPDATE pet
            SET nome = ?, especie = ?, raca = ?, nascimento = ?, id_cliente = ?
            WHERE id = ?
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherCampos(comando, pet); //Preenche do 1º ao 5º ?
            comando.setInt(6, id);         //6º ? e o id do WHERE
            //executeUpdate retorna quantas linhas foram alteradas: 0 significa que o id nao existe
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar pet.", e);
        }
    }

    //Remove o pet com o id informado. Retorna false se o id nao existir
    @Override
    public boolean remover(int id) {
        String sql = """
            DELETE FROM pet
            WHERE id = ?
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            //executeUpdate retorna quantas linhas foram apagadas: 0 significa que o id nao existe
            return comando.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            //Violacao de chave estrangeira: algum servico prestado aponta para este pet (id_pet), entao o banco recusa o DELETE
            throw new PersistenciaException("Não é possível apagar o pet: ele possui serviços prestados.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover pet.", e);
        }
    }

    /*
    ========================================
    METODOS AUXILIARES (private: so esta classe usa)
    ========================================
    */

    /*
    Objeto -> tabela: preenche os 5 primeiros ? (nome, especie, raca, nascimento, id_cliente)
    Do dono, o banco guarda apenas o id (chave estrangeira)
    */
    private void preencherCampos(PreparedStatement comando, Pet pet) throws SQLException {
        comando.setString(1, pet.getNome());
        comando.setString(2, pet.getEspecie().name()); //name() devolve o nome da constante do enum: CAO, GATO...
        comando.setString(3, pet.getRaca());

        if (pet.getNascimento() != null) {
            comando.setDate(4, Date.valueOf(pet.getNascimento())); //Converte LocalDate para java.sql.Date
        } else {
            comando.setNull(4, Types.DATE); //Data de nascimento desconhecida: grava NULL
        }

        comando.setInt(5, pet.getCliente().getId()); //So o id do dono vai para a coluna id_cliente
    }

    /*
    Tabela -> objeto: transforma a linha atual do ResultSet em um objeto Pet
    O dono e buscado pelo id_cliente no repository de clientes
    O throws repassa o SQLException para o metodo que chamou tratar
    */
    private Pet montarPet(ResultSet resultado) throws SQLException {
        int id          = resultado.getInt("id");
        String nome     = resultado.getString("nome");
        Especie especie = Especie.valueOf(resultado.getString("especie")); //Converte o texto ("CAO") para a constante do enum
        String raca     = resultado.getString("raca");

        //getDate devolve null se a coluna estiver NULL, por isso o teste antes de converter para LocalDate
        Date data            = resultado.getDate("nascimento");
        LocalDate nascimento = null;
        if (data != null) {
            nascimento = data.toLocalDate(); //Converte java.sql.Date para LocalDate
        }

        //Busca o dono usando a mesma conexao (por isso ela nao pode ser fechada no buscarPorId do cliente)
        Cliente dono = clienteRepository.buscarPorId(resultado.getInt("id_cliente"));

        return new Pet(id, nome, especie, raca, nascimento, dono);
    }
}
