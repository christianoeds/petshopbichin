package br.edu.ifmg.poo04.exception;

/*
Excecao customizada lancada quando um dado viola uma regra de negocio do petshop
Ex.: servico prestado com data no passado ou com valor cobrado negativo

Herda de Exception, portanto e uma excecao CHECKED: o compilador obriga quem chama um metodo que pode
lança-la a tratar (try/catch) ou repassar (throws). Assim, nenhuma camada consegue ignorar a recusa sem perceber

Fica em um pacote proprio (exception) porque e usada por varias camadas: o service lanca, o controller repassa
e a visao trata
*/
public class RegraNegocioException extends Exception {

    /*
    Recebe a mensagem que explica qual regra foi violada e a repassa ao construtor da classe mae (Exception)
    Quem capturar a excecao recupera essa mensagem com o metodo getMessage()
    */
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
