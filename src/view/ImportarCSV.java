package view;

import dao.ProdutoDAO;
import model.Produto;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ImportarCSV {
    public static void main(String[] args) {
        String caminhoCSV = "/home/juliano/Downloads/planilhaDePrecos.csv"; 
        
        ProdutoDAO produtoDAO = new ProdutoDAO();
        String linha;
        String divisor = ",";
        int importados = 0;

        System.out.println("Iniciando a importação do CSV...");

        try (BufferedReader br = new BufferedReader(new FileReader(caminhoCSV))) {
            // Ler a primeira linha (cabeçalho) para descartá-la
            br.readLine();

            // Ler as linhas de dados
            while ((linha = br.readLine()) != null) {
                // Expressão regular para separar por vírgulas, ignorando as que estão dentro de aspas (como no preço "R$ 35,00")
                String[] dados = linha.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                if (dados.length >= 6) {
                    try {
                        String montadora = dados[1].trim();
                        String nomeProduto = dados[2].trim();
                        String codigoSku = dados[3].trim();
                        String aplicacao = dados[4].trim();
                        String precoStr = dados[5].trim();

                        // Limpar o preço: remove "R$", aspas e espaços, e troca a vírgula decimal por ponto
                        precoStr = precoStr.replace("\"", "").replace("R$", "").replace("(L)", "").replace(".", "").replace(",", ".").trim();
                        String precoLimpo = precoStr.replace("R$", "")
                               .replace("(L)", "") // <-- ADICIONE ISSO para remover o (L)
                               .replace(",", ".")
                               .trim();

                        float precoVenda = Float.parseFloat(precoLimpo);
                        double precoCompra = Double.parseDouble(precoStr);

                        // Montar a descrição combinando o nome, montadora e aplicação
                        String nomeCompleto = nomeProduto + " - " + montadora + " (" + aplicacao + ")";

                        // Criar o objeto Produto
                        Produto produto = new Produto();
                        produto.setCodigo(codigoSku);
                        produto.setNome(nomeCompleto);
                produto.setMontadora(montadora);
                        produto.setPrecoCompra(precoCompra);
                        
                        // O cálculo do preço de venda (+40%) já é feito internamente pelo seu ProdutoDAO ao salvar!
                        produto.setPrecoVenda(precoCompra * 1.40); 
                        
                        // Define uma quantidade inicial padrão para o autoatendimento ter estoque
                        produto.setQtdEstoque(10); 

                        // Salva no banco de dados usando o seu DAO existente
                        produtoDAO.salvar(produto);
                        importados++;
                        
                    } catch (Exception e) {
                        System.out.println("Erro ao processar a linha: " + linha + " -> Erro: " + e.getMessage());
                    }
                }
            }
            System.out.println("\n Sucesso! " + importados + " produtos foram importados para o banco de dados.");

        } catch (IOException e) {
            System.out.println("Erro ao abrir ou ler o arquivo CSV. Verifique o caminho especificado.");
            e.printStackTrace();
        }
    }
}
