package br.edu.ifmg.poo04.repository.mysql;

import br.edu.ifmg.poo04.exception.PersistenciaException;
import br.edu.ifmg.poo04.model.Pet;
import br.edu.ifmg.poo04.model.Servico;
import br.edu.ifmg.poo04.model.ServicoPrestado;
import br.edu.ifmg.poo04.repository.Repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;

/*
Repository de servicos prestados que guarda os dados no MySQL (tabela servico_prestado)
Assina o mesmo contrato (interface Repository) que o ServicoPrestadoRepository do ArrayList,
por isso o resto do sistema (service, controller e visao) nao percebe a troca
Os filtros (por periodo, por cliente, maior valor e bichos por dono) NAO ficam aqui:
eles estao no ServicoPrestadoService e usam o listar() deste repository

RELACIONAMENTOS: a tabela guarda so o id_pet e o id_servico (chaves estrangeiras),
mas o objeto ServicoPrestado precisa do objeto Pet e do objeto Servico inteiros.
Por isso este repository recebe no construtor os repositories de pets e de servicos
e usa o buscarPorId deles para montar cada servico prestado
(mesma ideia do carregarDados do .txt, que recebia o PetRepository e o ServicoRepository)

CONVERSAO DE DATA: LocalDate <-> DATE: grava com Date.valueOf(localDate) e le com getDate(...).toLocalDate()

A conexao e pega ANTES do try em todos os metodos, pelo mesmo motivo explicado no ClienteRepositoryMySql:
a Conexao e um singleton e nao pode ser fechada no final de cada metodo.
Aqui isso e ainda mais importante: o listar() chama o buscarPorId do pet, que por sua vez chama o
buscarPorId do cliente, tudo DENTRO do while e usando a mesma conexao
*/
public class ServicoPrestadoRepositoryMySql implements Repository<ServicoPrestado> {

    //Repository de pets, usado para buscar o pet atendido pelo id_pet
    private Repository<Pet> petRepository;
    //Repository de servicos, usado para buscar o servico realizado pelo id_servico
    private Repository<Servico> servicoRepository;

    /*
    Construtor recebe os repositories de pets e de servicos por injecao de dependencia
    Os tipos sao a interface, entao funciona com qualquer implementacao
    (no Main serao o PetRepositoryMySql e o ServicoRepositoryMySql)
    */
    public ServicoPrestadoRepositoryMySql(Repository<Pet> petRepository, Repository<Servico> servicoRepository) {
        this.petRepository = petRepository;
        this.servicoRepository = servicoRepository;
    }

    //Insere um novo servico prestado na tabela
    @Override
    public void adicionar(ServicoPrestado servicoPrestado) {
        //O id ficou por ultimo para a ordem dos ? ser a mesma do UPDATE do alterar (assim os dois usam o preencherCampos)
        String sql = """
            INSERT INTO servico_prestado
            (id_pet, id_servico, valor_cobrado, data, id)
            VALUES (?, ?, ?, ?, ?)
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherCampos(comando, servicoPrestado);  //Preenche do 1º ao 4º ?
            comando.setInt(5, servicoPrestado.getId()); //5º ? recebe o id
            comando.executeUpdate(); //executeUpdate: usado em comandos que alteram a tabela (INSERT, UPDATE, DELETE)
        } catch (SQLIntegrityConstraintViolationException e) {
            //Violacao de restricao no INSERT: o id (chave primaria) ja existe ou o id_pet/id_servico nao existe
            throw new PersistenciaException("Não foi possível cadastrar: já existe um serviço prestado com o id " + servicoPrestado.getId() + " ou o pet/serviço informado não existe.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir servico prestado.", e);
        }
    }

    //Busca um servico prestado pelo id. Retorna null se nao encontrar
    @Override
    public ServicoPrestado buscarPorId(int id) {
        String sql = """
            SELECT id, id_pet, id_servico, valor_cobrado, data
            FROM servico_prestado
            WHERE id = ?
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            ResultSet resultado = comando.executeQuery(); //Fechado junto com o PreparedStatement no final do try

            if (resultado.next()) { //Encontrou a linha com esse id
                return montarServicoPrestado(resultado); //Transforma a linha em um objeto ServicoPrestado
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar servico prestado.", e);
        }
        return null; //Nenhuma linha com esse id
    }

    //Lista todos os servicos prestados da tabela, em ordem de data (e de id, quando a data e igual)
    @Override
    public ArrayList<ServicoPrestado> listar() {
        ArrayList<ServicoPrestado> servicosPrestados = new ArrayList<>();
        String sql = """
            SELECT id, id_pet, id_servico, valor_cobrado, data
            FROM servico_prestado
            ORDER BY data, id
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) { //Percorre linha por linha ate acabar
                servicosPrestados.add(montarServicoPrestado(resultado)); //Cada linha vira um objeto ServicoPrestado
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar servicos prestados.", e);
        }
        return servicosPrestados; //Se a tabela estiver vazia, retorna a lista vazia
    }

    //Altera o servico prestado com o id informado. Retorna false se o id nao existir
    @Override
    public boolean alterar(int id, ServicoPrestado servicoPrestado) {
        String sql = """
            UPDATE servico_prestado
            SET id_pet = ?, id_servico = ?, valor_cobrado = ?, data = ?
            WHERE id = ?
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherCampos(comando, servicoPrestado); //Preenche do 1º ao 4º ?
            comando.setInt(5, id);                     //5º ? e o id do WHERE
            //executeUpdate retorna quantas linhas foram alteradas: 0 significa que o id nao existe
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar servico prestado.", e);
        }
    }

    //Remove o servico prestado com o id informado. Retorna false se o id nao existir
    @Override
    public boolean remover(int id) {
        String sql = """
            DELETE FROM servico_prestado
            WHERE id = ?
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            //executeUpdate retorna quantas linhas foram apagadas: 0 significa que o id nao existe
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover servico prestado.", e);
        }
    }

    /*
    ========================================
    METODOS AUXILIARES (private: so esta classe usa)
    ========================================
    */

    /*
    Objeto -> tabela: preenche os 4 primeiros ? (id_pet, id_servico, valor_cobrado, data)
    Do pet e do servico, o banco guarda apenas o id (chaves estrangeiras)
    */
    private void preencherCampos(PreparedStatement comando, ServicoPrestado servicoPrestado) throws SQLException {
        comando.setInt(1, servicoPrestado.getPet().getId());              //So o id do pet vai para a coluna id_pet
        comando.setInt(2, servicoPrestado.getServico().getId());          //So o id do servico vai para a coluna id_servico
        comando.setDouble(3, servicoPrestado.getValorCobrado());
        comando.setDate(4, Date.valueOf(servicoPrestado.getData()));      //Converte LocalDate para java.sql.Date
    }

    /*
    Tabela -> objeto: transforma a linha atual do ResultSet em um objeto ServicoPrestado
    O pet e o servico sao buscados pelos ids nos seus repositories
    (o pet, por sua vez, ja vem com o dono montado pelo PetRepositoryMySql)
    A coluna data e NOT NULL na tabela, por isso nao precisa testar null antes do toLocalDate()
    O throws repassa o SQLException para o metodo que chamou tratar
    */
    private ServicoPrestado montarServicoPrestado(ResultSet resultado) throws SQLException {
        int id              = resultado.getInt("id");
        Pet pet             = petRepository.buscarPorId(resultado.getInt("id_pet"));
        Servico servico     = servicoRepository.buscarPorId(resultado.getInt("id_servico"));
        double valorCobrado = resultado.getDouble("valor_cobrado");

        return new ServicoPrestado(id, pet, servico, valorCobrado, resultado.getDate("data").toLocalDate());
    }
}
