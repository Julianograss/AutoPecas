package model;

public class ItemVenda {
    private int    id;
    private int    qtd;
    private double precoUnitario;
    private double subtotal;
    private int    idVenda;
    private int    idProduto;
    private String nomeProduto;
    private String codigoProduto;

    public ItemVenda() {}

    public int    getId()                           { return id; }
    public void   setId(int id)                     { this.id = id; }

    public int    getQtd()                          { return qtd; }
    public void   setQtd(int qtd)                   { this.qtd = qtd; }

    public double getPrecoUnitario()                        { return precoUnitario; }
    public void   setPrecoUnitario(double precoUnitario)    { this.precoUnitario = precoUnitario; }

    public double getSubtotal()                     { return subtotal; }
    public void   setSubtotal(double subtotal)      { this.subtotal = subtotal; }

    public int    getIdVenda()                      { return idVenda; }
    public void   setIdVenda(int idVenda)           { this.idVenda = idVenda; }

    public int    getIdProduto()                    { return idProduto; }
    public void   setIdProduto(int idProduto)       { this.idProduto = idProduto; }

    public String getNomeProduto()                          { return nomeProduto; }
    public void   setNomeProduto(String nomeProduto)        { this.nomeProduto = nomeProduto; }

    public String getCodigoProduto()                          { return codigoProduto; }
    public void   setCodigoProduto(String codigoProduto)        { this.codigoProduto = codigoProduto; }
}
