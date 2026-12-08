# Sistema de Locação de Equipamentos

Aplicação console em Java 17 para o controle de tipos de equipamentos, itens patrimoniais, contratos de locação, liberação e devolução.

## Regras implementadas

- Cada tipo possui descrição, valor de locação diária e uma fila de disponibilidade.
- Itens avariados não entram na fila e não podem ser liberados.
- Contratos recebem numeração sequencial, cliente, datas e quantidades por tipo.
- Na liberação, os itens são retirados da frente da fila e empilhados no contrato.
- Na devolução, o último item liberado é conferido primeiro, seguindo a pilha.
- Itens conservados retornam ao final da fila do respectivo tipo, garantindo rodízio.
- O valor devido é calculado por `quantidade de dias × valor diário × quantidade contratada`.
- Depois da devolução de todos os itens, o contrato é removido dos controles abertos.

## Executar

Requisitos: Java 17+ e Maven 3.8+.

```bash
mvn clean compile
mvn exec:java
```

As datas devem ser informadas no formato `dd/MM/yyyy`. Para a atividade, a interface escolhida foi console, sem dependências externas.

## Diagrama

O diagrama editável está em [`docs/diagrama-classes.puml`](docs/diagrama-classes.puml). Ele pode ser renderizado com PlantUML.
