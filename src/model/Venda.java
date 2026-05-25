package model;

import java.util.Date;

public class Venda {
    private int    id;
    private String formaPagamento;
    private double valorTotal;
    private double desconto;
    private double valorFinal;
    private String status;
    private Date   dataVenda;
    private Date   dataFinalizacao;
    private int    idVendedor;
    private int    idCaixa;
    private String nomeVendedor;

    public Venda() {}

    public int    getId()                               { return id; }
    public void   setId(int id)                         { this.id = id; }

    public String getFormaPagamento()                           { return formaPagamento; }
    public void   setFormaPagamento(String formaPagamento)      { this.formaPagamento = formaPagamento; }

    public double getValorTotal()                       { return valorTotal; }
    public void   setValorTotal(double valorTotal)      { this.valorTotal = valorTotal; }

    public double getDesconto()                         { return desconto; }
    public void   setDesconto(double desconto)          { this.desconto = desconto; }

    public double getValorFinal()                       { return valorFinal; }
    public void   setValorFinal(double valorFinal)      { this.valorFinal = valorFinal; }

    public String getStatus()                           { return status; }
    public void   setStatus(String status)              { this.status = status; }

    public Date   getDataVenda()                        { return dataVenda; }
    public void   setDataVenda(Date dataVenda)          { this.dataVenda = dataVenda; }

    public Date   getDataFinalizacao()                      { return dataFinalizacao; }
    public void   setDataFinalizacao(Date dataFinalizacao)  { this.dataFinalizacao = dataFinalizacao; }

    public int    getIdVendedor()                       { return idVendedor; }
    public void   setIdVendedor(int idVendedor)         { this.idVendedor = idVendedor; }

    public int    getIdCaixa()                          { return idCaixa; }
    public void   setIdCaixa(int idCaixa)               { this.idCaixa = idCaixa; }

    public String getNomeVendedor() { return nomeVendedor; }
    public void setNomeVendedor(String nomeVendedor) { this.nomeVendedor = nomeVendedor; }
}