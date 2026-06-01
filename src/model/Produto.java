package model;

public class Produto {
    private int id;
    private String codigo;
    private String nome;
    private double precoCompra;
    private double precoVenda;
    private int qtdEstoque;
    private String montadora;

    public Produto() {}

    public int    getId()                           { return id; }
    public void   setId(int id)                     { this.id = id; }

    public String getCodigo()                       { return codigo; }
    public void   setCodigo(String codigo)          { this.codigo = codigo; }

    public String getNome()                         { return nome; }
    public void   setNome(String nome)              { this.nome = nome; }

    public double getPrecoCompra()                  { return precoCompra; }
    public void   setPrecoCompra(double precoCompra){ this.precoCompra = precoCompra; }

    public double getPrecoVenda()                   { return precoVenda; }
    public void   setPrecoVenda(double precoVenda)  { this.precoVenda = precoVenda; }

    public int    getQtdEstoque()                   { return qtdEstoque; }
    public void   setQtdEstoque(int qtdEstoque)     { this.qtdEstoque = qtdEstoque; }

    public String    getMontadora()                      { return montadora; }
    public void   setMontadora(String montadora)           { this.montadora = montadora; }

    @Override
    public String toString() { return "[" + codigo + "] " + nome; }
}
