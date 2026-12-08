package br.edu.ifmg.poo04.repository.mysql;

import br.edu.ifmg.poo04.exception.PersistenciaException;
import br.edu.ifmg.poo04.model.Servico;
import br.edu.ifmg.poo04.model.ServicoExterno;
import br.edu.ifmg.poo04.model.ServicoInterno;
import br.edu.ifmg.poo04.repository.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Types;
import java.util.ArrayList;

/*
Repository de servicos que guarda os dados no MySQL (tabela servico)
Assina o mesmo contrato (interface Repository) que o ServicoRepository do ArrayList,
por isso o resto do sistema (service, controller e visao) nao percebe a troca

HERANCA NO BANCO: banco relacional nao tem heranca, entao Servico (abstrata), ServicoInterno e ServicoExterno
ficam em UMA tabela so. A coluna tipo ('INTERNO' ou 'EXTERNO') diz qual classe filha cada linha representa:
- crmv so e preenchido no INTERNO
- valor_terceirizado so e preenchido no EXTERNO
- a coluna que nao pertence ao tipo fica NULL
Para nao repetir esse "se for interno... se for externo..." em varios metodos, ele fica em dois metodos auxiliares:
- preencherCampos: objeto Java -> colunas da tabela (usado no adicionar e no alterar)
- montarServico:   linha da tabela -> objeto Java  (usado no buscarPorId e no listar)

A conexao e pega ANTES do try em todos os metodos, pelo mesmo motivo explicado no ClienteRepositoryMySql:
a Conexao e um singleton e nao pode ser fechada no final de cada metodo
*/
public class ServicoRepositoryMySql implements Repository<Servico> {

    //Insere um novo servico (interno ou externo) na tabela
    @Override
    public void adicionar(Servico servico) {
        //O id ficou por ultimo para a ordem dos ? ser a mesma do UPDATE do alterar (assim os dois usam o preencherCampos)
        String sql = """
            INSERT INTO servico
            (descricao, valor, tipo, crmv, valor_terceirizado, id)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherCampos(comando, servico); //Preenche do 1º ao 5º ? conforme o tipo do servico
            comando.setInt(6, servico.getId()); //6º ? recebe o id
            comando.executeUpdate(); //executeUpdate: usado em comandos que alteram a tabela (INSERT, UPDATE, DELETE)
        } catch (SQLIntegrityConstraintViolationException e) {
            //Violacao de restricao no INSERT: o id (chave primaria) ja existe na tabela
            throw new PersistenciaException("Não foi possível cadastrar: já existe um serviço com o id " + servico.getId() + ".", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir servico.", e);
        }
    }

    //Busca um servico pelo id. Retorna null se nao encontrar
    @Override
    public Servico buscarPorId(int id) {
        String sql = """
            SELECT id, descricao, valor, tipo, crmv, valor_terceirizado
            FROM servico
            WHERE id = ?
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            ResultSet resultado = comando.executeQuery(); //Fechado junto com o PreparedStatement no final do try

            if (resultado.next()) { //Encontrou a linha com esse id
                return montarServico(resultado); //Transforma a linha em ServicoInterno ou ServicoExterno
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar servico.", e);
        }
        return null; //Nenhuma linha com esse id
    }

    //Lista todos os servicos da tabela (internos e externos misturados, como no ArrayList)
    @Override
    public ArrayList<Servico> listar() {
        ArrayList<Servico> servicos = new ArrayList<>(); //Lista do tipo da mae: aceita as duas classes filhas
        String sql = """
            SELECT id, descricao, valor, tipo, crmv, valor_terceirizado
            FROM servico
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) { //Percorre linha por linha ate acabar
                Servico servico = montarServico(resultado); //Cada linha vira um ServicoInterno ou ServicoExterno
                if (servico != null) { //Se a linha tiver um tipo desconhecido, ela e ignorada
                    servicos.add(servico);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar servicos.", e);
        }
        return servicos; //Se a tabela estiver vazia, retorna a lista vazia
    }

    /*
    Altera o servico com o id informado. Retorna false se o id nao existir
    O tipo tambem e atualizado: um servico pode deixar de ser interno e passar a ser externo (e vice-versa)
    */
    @Override
    public boolean alterar(int id, Servico servico) {
        String sql = """
            UPDATE servico
            SET descricao = ?, valor = ?, tipo = ?, crmv = ?, valor_terceirizado = ?
            WHERE id = ?
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            preencherCampos(comando, servico); //Preenche do 1º ao 5º ? conforme o tipo do servico
            comando.setInt(6, id);              //6º ? e o id do WHERE
            //executeUpdate retorna quantas linhas foram alteradas: 0 significa que o id nao existe
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar servico.", e);
        }
    }

    //Remove o servico com o id informado. Retorna false se o id nao existir
    @Override
    public boolean remover(int id) {
        String sql = """
            DELETE FROM servico
            WHERE id = ?
            """;

        Connection conexao = Conexao.getConexao(); //Pega a conexao unica do singleton (fica fora do try para nao ser fechada)
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            //executeUpdate retorna quantas linhas foram apagadas: 0 significa que o id nao existe
            return comando.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            //Violacao de chave estrangeira: algum servico prestado aponta para este servico (id_servico), entao o banco recusa o DELETE
            throw new PersistenciaException("Não é possível apagar o serviço: ele já consta em serviços prestados.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover servico.", e);
        }
    }

    /*
    ========================================
    METODOS AUXILIARES (private: so esta classe usa)
    ========================================
    */

    /*
    Objeto -> tabela: preenche os 5 primeiros ? (descricao, valor, tipo, crmv, valor_terceirizado)
    O parametro e do tipo da mae (Servico), entao o objeto pode ser um ServicoInterno ou um ServicoExterno.
    O instanceof pergunta qual e a classe filha de verdade do objeto. Depois o cast (ServicoInterno) servico
    permite chamar os metodos que so a filha tem (getCrmv ou getValorTerceirizado)
    O setNull grava NULL na coluna que nao pertence ao tipo (informando o tipo SQL da coluna)
    */
    private void preencherCampos(PreparedStatement comando, Servico servico) throws SQLException {
        //Colunas comuns aos dois tipos: os getters estao na classe mae
        comando.setString(1, servico.getDescricao());
        comando.setDouble(2, servico.getValor());

        if (servico instanceof ServicoInterno) {
            ServicoInterno interno = (ServicoInterno) servico; //Cast: agora da para chamar getCrmv()
            comando.setString(3, "INTERNO");
            comando.setString(4, interno.getCrmv());
            comando.setNull(5, Types.DECIMAL); //Servico interno nao tem valor terceirizado
        } else {
            ServicoExterno externo = (ServicoExterno) servico; //Cast: agora da para chamar getValorTerceirizado()
            comando.setString(3, "EXTERNO");
            comando.setNull(4, Types.VARCHAR); //Servico externo nao tem CRMV
            comando.setDouble(5, externo.getValorTerceirizado());
        }
    }

    /*
    Tabela -> objeto: transforma a linha atual do ResultSet em um ServicoInterno ou ServicoExterno
    Servico e abstrata (nao pode ter new), entao a coluna tipo decide qual classe filha criar
    Retorna null se o tipo for desconhecido. O throws repassa o SQLException para o metodo que chamou tratar
    */
    private Servico montarServico(ResultSet resultado) throws SQLException {
        int id           = resultado.getInt("id");
        String descricao = resultado.getString("descricao");
        double valor     = resultado.getDouble("valor");
        String tipo      = resultado.getString("tipo");

        if (tipo.equalsIgnoreCase("INTERNO")) {
            return new ServicoInterno(id, descricao, valor, resultado.getString("crmv"));
        } else if (tipo.equalsIgnoreCase("EXTERNO")) {
            return new ServicoExterno(id, descricao, valor, resultado.getDouble("valor_terceirizado"));
        }
        return null; //Tipo desconhecido (o CHECK da tabela ja impede, mas o codigo se protege mesmo assim)
    }
}
