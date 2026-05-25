package model;

import java.util.Date;

public class Comissao {
    private int    id;
    private double valor;
    private Date   data;
    private int    idVendedor;
    private int    idVenda;
    private String nomeVendedor; // campo auxiliar para exibição

    public Comissao() {}

    public int    getId()                       { return id; }
    public void   setId(int id)                 { this.id = id; }

    public double getValor()                    { return valor; }
    public void   setValor(double valor)        { this.valor = valor; }

    public Date   getData()                     { return data; }
    public void   setData(Date data)            { this.data = data; }

    public int    getIdVendedor()               { return idVendedor; }
    public void   setIdVendedor(int idVendedor) { this.idVendedor = idVendedor; }

    public int    getIdVenda()                  { return idVenda; }
    public void   setIdVenda(int idVenda)       { this.idVenda = idVenda; }

    public String getNomeVendedor()                         { return nomeVendedor; }
    public void   setNomeVendedor(String nomeVendedor)      { this.nomeVendedor = nomeVendedor; }
}
