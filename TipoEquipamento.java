package br.edu.ifsp.locadora;

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class TipoEquipamento {
    private final int id;
    private final String descricao;
    private final BigDecimal valorDiaria;
    private final List<ItemEquipamento> itens = new ArrayList<>();
    private final Deque<ItemEquipamento> filaDisponibilidade = new ArrayDeque<>();

    public TipoEquipamento(int id, String descricao, BigDecimal valorDiaria) {
        if (id <= 0 || descricao == null || descricao.isBlank() || valorDiaria == null || valorDiaria.signum() < 0) {
            throw new IllegalArgumentException("Dados inválidos para o tipo de equipamento.");
        }
        this.id = id;
        this.descricao = descricao.trim();
        this.valorDiaria = valorDiaria;
    }

    public void adicionarItem(ItemEquipamento item) {
        itens.add(item);
        if (!item.isAvariado()) filaDisponibilidade.addLast(item);
    }

    public ItemEquipamento retirarDisponivel() {
        ItemEquipamento item = filaDisponibilidade.pollFirst();
        if (item == null) throw new IllegalStateException("Não há item disponível e não avariado para este tipo.");
        return item;
    }

    public void devolver(ItemEquipamento item) {
        if (!item.isAvariado()) filaDisponibilidade.addLast(item);
    }

    public int getQuantidadeDisponivel() { return filaDisponibilidade.size(); }
    public int getId() { return id; }
    public String getDescricao() { return descricao; }
    public BigDecimal getValorDiaria() { return valorDiaria; }
    public List<ItemEquipamento> getItens() { return Collections.unmodifiableList(itens); }

    @Override public String toString() {
        return "%d - %s | diária R$ %.2f | disponíveis: %d/%d".formatted(id, descricao, valorDiaria, getQuantidadeDisponivel(), itens.size());
    }
}
