package model;

import java.util.Date;

public class Encomenda {
    private int    id;
    private String status;
    private String observacao;
    private Date   dataSolicitacao;
    private int    qtd;
    private Date   dataAtualizacao;
    private int    idProduto;
    private int    idSolicitante;
    private String nomeProduto; 

    public Encomenda() {}

    public int    getId()                               { return id; }
    public void   setId(int id)                         { this.id = id; }

    public String getStatus()                           { return status; }
    public void   setStatus(String status)              { this.status = status; }

    public String getObservacao()                           { return observacao; }
    public void   setObservacao(String observacao)          { this.observacao = observacao; }

    public Date   getDataSolicitacao()                          { return dataSolicitacao; }
    public void   setDataSolicitacao(Date dataSolicitacao)      { this.dataSolicitacao = dataSolicitacao; }

    public int    getQtd()                              { return qtd; }
    public void   setQtd(int qtd)                       { this.qtd = qtd; }

    public Date   getDataAtualizacao()                          { return dataAtualizacao; }
    public void   setDataAtualizacao(Date dataAtualizacao)      { this.dataAtualizacao = dataAtualizacao; }

    public int    getIdProduto()                        { return idProduto; }
    public void   setIdProduto(int idProduto)           { this.idProduto = idProduto; }

    public int    getIdSolicitante()                            { return idSolicitante; }
    public void   setIdSolicitante(int idSolicitante)           { this.idSolicitante = idSolicitante; }

    public String getNomeProduto()                          { return nomeProduto; }
    public void   setNomeProduto(String nomeProduto)        { this.nomeProduto = nomeProduto; }
}
