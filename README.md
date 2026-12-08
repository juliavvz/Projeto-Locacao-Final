# Sistema de Locação de Equipamentos

Aplicação console em **C#/.NET 8** para o controle de tipos de equipamentos, itens patrimoniais, contratos de locação, liberação e devolução.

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

Requisito: .NET 8 SDK.

```bash
dotnet run --project LocacaoEquipamentos.csproj
```

As datas devem ser informadas no formato `dd/MM/yyyy`. A interface escolhida foi console, conforme permitido no enunciado.

## Diagrama

O diagrama editável está em [`diagrama-classes-csharp.puml`](diagrama-classes-csharp.puml).
