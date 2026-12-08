package br.edu.ifsp.locadora;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Deque;

public class ContratoLocacao {
    public enum Status { SOLICITADO, LIBERADO }
    private final int numero;
    private final String cliente;
    private final LocalDate dataSaida;
    private final LocalDate dataRetorno;
    private final Map<TipoEquipamento, Integer> necessidades = new LinkedHashMap<>();
    private final Deque<ItemEquipamento> pilhaItens = new ArrayDeque<>();
    private Status status = Status.SOLICITADO;
    private BigDecimal valorDevido;

    public ContratoLocacao(int numero, String cliente, LocalDate dataSaida, LocalDate dataRetorno) {
        if (numero <= 0 || cliente == null || cliente.isBlank() || dataSaida == null || dataRetorno == null || dataRetorno.isBefore(dataSaida))
            throw new IllegalArgumentException("Dados inválidos para o contrato.");
        this.numero = numero; this.cliente = cliente.trim(); this.dataSaida = dataSaida; this.dataRetorno = dataRetorno;
    }

    public void adicionarNecessidade(TipoEquipamento tipo, int quantidade) {
        if (status != Status.SOLICITADO || tipo == null || quantidade <= 0) throw new IllegalArgumentException("Necessidade inválida.");
        necessidades.merge(tipo, quantidade, Integer::sum);
    }

    public void empilharItem(ItemEquipamento item) { pilhaItens.push(item); }
    public ItemEquipamento retirarItemDaPilha() { return pilhaItens.pop(); }
    public long quantidadeDeDias() { return Math.max(1, ChronoUnit.DAYS.between(dataSaida, dataRetorno)); }
    public BigDecimal calcularValor() {
        return necessidades.entrySet().stream().map(e -> e.getKey().getValorDiaria().multiply(BigDecimal.valueOf(e.getValue())))
                .reduce(BigDecimal.ZERO, BigDecimal::add).multiply(BigDecimal.valueOf(quantidadeDeDias()));
    }
    public void liberar() { status = Status.LIBERADO; }
    public void finalizar(BigDecimal valor) { valorDevido = valor; }
    public int getNumero() { return numero; }
    public String getCliente() { return cliente; }
    public LocalDate getDataSaida() { return dataSaida; }
    public LocalDate getDataRetorno() { return dataRetorno; }
    public Map<TipoEquipamento, Integer> getNecessidades() { return Collections.unmodifiableMap(necessidades); }
    public Deque<ItemEquipamento> getPilhaItens() { return pilhaItens; }
    public Status getStatus() { return status; }
    public BigDecimal getValorDevido() { return valorDevido; }

    @Override public String toString() {
        String itens = pilhaItens.isEmpty() ? "nenhum" : pilhaItens.stream().map(ItemEquipamento::getPatrimonio).toList().toString();
        return "Contrato #%d | cliente: %s | %s a %s | status: %s | itens: %s".formatted(numero, cliente, dataSaida, dataRetorno, status, itens);
    }
}
