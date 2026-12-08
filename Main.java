package br.edu.ifsp.locadora;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner IN = new Scanner(System.in);
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final SistemaLocacao SISTEMA = new SistemaLocacao();

    public static void main(String[] args) {
        System.out.println("=== SISTEMA DE LOCAÇÃO DE EQUIPAMENTOS ===");
        int opcao;
        do { menu(); opcao = inteiro("Escolha: "); try { executar(opcao); } catch (RuntimeException e) { System.out.println("Operação não realizada: " + e.getMessage()); } } while (opcao != 0);
    }
    private static void menu() { System.out.println("\n1. Cadastrar tipo\n2. Consultar tipos e itens\n3. Cadastrar equipamento\n4. Registrar contrato\n5. Consultar contratos\n6. Liberar contrato\n7. Consultar contratos liberados\n8. Devolver equipamentos\n0. Sair"); }
    private static void executar(int o) { switch (o) { case 1 -> cadastrarTipo(); case 2 -> consultarTipos(); case 3 -> cadastrarItem(); case 4 -> registrarContrato(); case 5 -> consultarContratos(); case 6 -> liberar(); case 7 -> consultarLiberados(); case 8 -> devolver(); case 0 -> System.out.println("Até logo!"); default -> System.out.println("Opção inválida."); } }
    private static void cadastrarTipo() { TipoEquipamento t = SISTEMA.cadastrarTipo(texto("Descrição: "), decimal("Valor da diária: R$ ")); System.out.println("Cadastrado: " + t); }
    private static void consultarTipos() { if (SISTEMA.listarTipos().isEmpty()) { System.out.println("Nenhum tipo cadastrado."); return; } SISTEMA.listarTipos().forEach(t -> { System.out.println(t); t.getItens().forEach(i -> System.out.println("  - " + i)); }); }
    private static void cadastrarItem() { ItemEquipamento i = SISTEMA.cadastrarItem(inteiro("ID do tipo: "), texto("Patrimônio: "), simNao("Está avariado? (s/n): ")); System.out.println("Cadastrado: " + i); }
    private static void registrarContrato() { Map<Integer,Integer> pedidos = new LinkedHashMap<>(); ContratoLocacao c = SISTEMA.registrarContrato(texto("Cliente: "), data("Data de saída (dd/MM/yyyy): "), data("Data de retorno (dd/MM/yyyy): "), pedidosDigitados(pedidos)); System.out.println("Registrado: " + c); }
    private static Map<Integer,Integer> pedidosDigitados(Map<Integer,Integer> p) { int n = inteiro("Quantidade de tipos diferentes: "); for (int i=0;i<n;i++) p.put(inteiro("ID do tipo: "), inteiro("Quantidade: ")); return p; }
    private static void consultarContratos() { if (SISTEMA.listarContratos().isEmpty()) System.out.println("Nenhum contrato em aberto."); else SISTEMA.listarContratos().forEach(System.out::println); }
    private static void liberar() { System.out.println("Liberado: " + SISTEMA.liberarContrato(inteiro("Número do contrato: "))); }
    private static void consultarLiberados() { if (SISTEMA.listarContratosLiberados().isEmpty()) System.out.println("Nenhum contrato liberado."); else SISTEMA.listarContratosLiberados().forEach(System.out::println); }
    private static void devolver() { int n=inteiro("Número do contrato: "); ContratoLocacao c=SISTEMA.exigirContrato(n); Map<String,Boolean> avarias=new LinkedHashMap<>(); System.out.println("A devolução segue a pilha (último item liberado primeiro)."); for (ItemEquipamento item : c.getPilhaItens()) avarias.put(item.getPatrimonio(), simNao("Item " + item.getPatrimonio() + " voltou avariado? (s/n): ")); System.out.println("Valor devido: R$ " + SISTEMA.devolverContrato(n, avarias)); }
    private static String texto(String p) { System.out.print(p); return IN.nextLine().trim(); }
    private static int inteiro(String p) { return Integer.parseInt(texto(p)); }
    private static BigDecimal decimal(String p) { return new BigDecimal(texto(p).replace(',', '.')); }
    private static boolean simNao(String p) { return texto(p).equalsIgnoreCase("s"); }
    private static LocalDate data(String p) { return LocalDate.parse(texto(p), DATA); }
}
