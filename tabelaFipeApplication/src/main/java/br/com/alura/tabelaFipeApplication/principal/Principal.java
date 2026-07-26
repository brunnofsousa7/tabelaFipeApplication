package br.com.alura.tabelaFipeApplication.principal;

import br.com.alura.tabelaFipeApplication.model.DadosVeiculo;
import br.com.alura.tabelaFipeApplication.model.Modelos;
import br.com.alura.tabelaFipeApplication.model.Veiculo;
import br.com.alura.tabelaFipeApplication.service.ConsumoApi;
import br.com.alura.tabelaFipeApplication.service.ConverteDados;

import java.util.*;
import java.util.stream.Collectors;


public class Principal {

    private Scanner leitura = new Scanner(System.in);
    private ConsumoApi consumo = new ConsumoApi();
    private ConverteDados conversor = new ConverteDados();

    private final String ENDERECO = "https://parallelum.com.br/fipe/api/v1/";


    public void exibeMenu() {
        var menu = """
                **** OPÇÕES ****
                Carro
                Moto
                Caminhão
                \nDigite uma das opções para consultar valores:
                """;

        System.out.println(menu);
        var nomeVeiculo = leitura.nextLine();
        String endereco;
        if (nomeVeiculo.toLowerCase().contains("carr")) {
            endereco = ENDERECO + "carros/marcas";
        } else if (nomeVeiculo.toLowerCase().contains("mot")) {
            endereco = ENDERECO + "motos/marcas";
        } else {
            endereco = ENDERECO + "caminhoes/marcas";
        }

        var json = consumo.obterDados(endereco);
        var marcas = conversor.obterLista(json, DadosVeiculo.class);
        marcas.stream()
                .sorted(Comparator.comparing(DadosVeiculo::codigo))
                .forEach(System.out::println);


        System.out.println("\nDigite o código do veiculo da marca desejada:");
        var marcaDesejada = leitura.nextLine();

        endereco = endereco + "/" +marcaDesejada+"/" + "modelos";
        json = consumo.obterDados(endereco);
        var modeloLista = conversor.obterDados(json, Modelos.class);
        System.out.println("\nModelos dessa marca: ");
        modeloLista.modelos().stream()
                        .sorted(Comparator.comparing(DadosVeiculo::codigo))
                        .forEach(System.out::println);


        System.out.println("\nDigite um trecho do nome do veiculo para consulta:");
        var trecho = leitura.nextLine();

        List<DadosVeiculo> veiculoBusca = modeloLista.modelos().stream()
                .filter(d -> d.nome().toLowerCase().contains(trecho.toLowerCase()))
                        .collect(Collectors.toList());

        System.out.println("\nModelos filtrados");
        veiculoBusca.forEach(System.out::println);

        System.out.println("\nDigite por favor o código do modelo para bucar os valore de avaliação:");
        var codigoModelo = leitura.nextLine();

        endereco = endereco + "/" + codigoModelo + "/anos";
        json = consumo.obterDados(endereco);
        List<DadosVeiculo> anos = conversor.obterLista(json, DadosVeiculo.class);
        List<Veiculo> veiculos = new ArrayList<>();

        for (int i = 0; i < anos.size(); i++) {
            var enderecoAnos = endereco + "/" + anos.get(i).codigo();
            json = consumo.obterDados(enderecoAnos);
            Veiculo veiculo = conversor.obterDados(json, Veiculo.class);
            veiculos.add(veiculo);

        }

        System.out.println("\nTodos os veículos filtrado com avaliação por ano: ");
        veiculos.forEach(System.out::println);



















    }


}
