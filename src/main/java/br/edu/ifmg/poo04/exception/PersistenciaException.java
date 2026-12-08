package br.edu.ifmg.poo04.exception;

/*
Excecao customizada lancada quando da erro ao guardar ou buscar dados no banco (camada repository)
Ex.: MySQL desligado, apagar um cliente que ainda tem pets, cadastrar um id que ja existe

Por que herda de RuntimeException (UNCHECKED) e nao de Exception (checked) como a RegraNegocioException?
- Os metodos dos repositories seguem a interface Repository<T>, que nao declara "throws".
  Uma excecao checked obrigaria a mudar a assinatura do contrato e de todas as classes que o usam
  (inclusive as de ArrayList, que nunca lancam esse erro)
- E um erro de infraestrutura, e nao de regra de negocio: as camadas do meio (service e controller)
  nao tem o que fazer com ele, entao ele so "atravessa" essas camadas ate a visao, que mostra a mensagem ao usuario

O SQLException original (a causa) e guardado dentro desta excecao, para nao perder o detalhe tecnico do erro
*/
public class PersistenciaException extends RuntimeException {

    /*
    mensagem: texto amigavel para mostrar ao usuario (recuperado com getMessage())
    causa:    a excecao original do banco (recuperada com getCause())
    */
    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
