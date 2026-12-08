using System.Globalization;

namespace LocacaoEquipamentos;

public sealed class EquipmentType
{
    public int Id { get; }
    public string Description { get; }
    public decimal DailyRate { get; }
    public List<EquipmentItem> Items { get; } = new();
    private readonly Queue<EquipmentItem> availability = new();
    public int AvailableCount => availability.Count;

    public EquipmentType(int id, string description, decimal dailyRate)
    {
        if (id <= 0 || string.IsNullOrWhiteSpace(description) || dailyRate < 0) throw new ArgumentException("Dados inválidos para o tipo.");
        Id = id; Description = description.Trim(); DailyRate = dailyRate;
    }
    public void AddItem(EquipmentItem item) { Items.Add(item); if (!item.IsDamaged) availability.Enqueue(item); }
    public EquipmentItem TakeAvailable() => availability.Count == 0 ? throw new InvalidOperationException("Não há item disponível para este tipo.") : availability.Dequeue();
    public void Return(EquipmentItem item) { if (!item.IsDamaged) availability.Enqueue(item); }
    public override string ToString() => $"{Id} - {Description} | diária R$ {DailyRate:F2} | disponíveis: {AvailableCount}/{Items.Count}";
}

public sealed class EquipmentItem
{
    public string AssetNumber { get; }
    public EquipmentType Type { get; }
    public bool IsDamaged { get; private set; }
    public EquipmentItem(string assetNumber, EquipmentType type, bool damaged)
    {
        if (string.IsNullOrWhiteSpace(assetNumber)) throw new ArgumentException("Patrimônio inválido.");
        AssetNumber = assetNumber.Trim(); Type = type; IsDamaged = damaged;
    }
    public void MarkDamaged() => IsDamaged = true;
    public void MarkGood() => IsDamaged = false;
    public override string ToString() => $"{AssetNumber} ({Type.Description}, {(IsDamaged ? "AVARIADO" : "disponível")})";
}

public enum ContractStatus { Requested, Released }

public sealed class RentalContract
{
    public int Number { get; }
    public string Client { get; }
    public DateTime StartDate { get; }
    public DateTime ReturnDate { get; }
    public Dictionary<EquipmentType, int> Requirements { get; } = new();
    public Stack<EquipmentItem> ReleasedItems { get; } = new();
    public ContractStatus Status { get; private set; } = ContractStatus.Requested;
    public decimal AmountDue { get; private set; }
    public int RentalDays => Math.Max(1, (ReturnDate.Date - StartDate.Date).Days);

    public RentalContract(int number, string client, DateTime start, DateTime end)
    {
        if (number <= 0 || string.IsNullOrWhiteSpace(client) || end.Date < start.Date) throw new ArgumentException("Dados inválidos para o contrato.");
        Number = number; Client = client.Trim(); StartDate = start.Date; ReturnDate = end.Date;
    }
    public void AddRequirement(EquipmentType type, int quantity)
    {
        if (Status != ContractStatus.Requested || quantity <= 0) throw new ArgumentException("Quantidade inválida.");
        Requirements[type] = Requirements.GetValueOrDefault(type) + quantity;
    }
    public decimal CalculateAmount() => Requirements.Sum(x => x.Key.DailyRate * x.Value) * RentalDays;
    public void MarkReleased() => Status = ContractStatus.Released;
    public void Finish() => AmountDue = CalculateAmount();
    public override string ToString() => $"Contrato #{Number} | cliente: {Client} | {StartDate:dd/MM/yyyy} a {ReturnDate:dd/MM/yyyy} | {Status} | itens: [{string.Join(", ", ReleasedItems.Select(x => x.AssetNumber))}]";
}

public sealed class RentalSystem
{
    private readonly Dictionary<int, EquipmentType> types = new();
    private readonly Dictionary<int, RentalContract> contracts = new();
    private int nextTypeId = 1, nextContractNumber = 1;
    public IReadOnlyCollection<EquipmentType> Types => types.Values;
    public IReadOnlyCollection<RentalContract> Contracts => contracts.Values;
    public IEnumerable<RentalContract> ReleasedContracts => contracts.Values.Where(c => c.Status == ContractStatus.Released);

    public EquipmentType RegisterType(string description, decimal dailyRate) { var type = new EquipmentType(nextTypeId++, description, dailyRate); types.Add(type.Id, type); return type; }
    public EquipmentItem RegisterItem(int typeId, string assetNumber, bool damaged)
    {
        var type = GetType(typeId);
        if (types.Values.SelectMany(x => x.Items).Any(x => x.AssetNumber.Equals(assetNumber, StringComparison.OrdinalIgnoreCase))) throw new InvalidOperationException("Patrimônio já cadastrado.");
        var item = new EquipmentItem(assetNumber, type, damaged); type.AddItem(item); return item;
    }
    public RentalContract RegisterContract(string client, DateTime start, DateTime end, IDictionary<int, int> requirements)
    {
        var contract = new RentalContract(nextContractNumber++, client, start, end);
        foreach (var (typeId, quantity) in requirements) contract.AddRequirement(GetType(typeId), quantity);
        if (contract.Requirements.Count == 0) throw new InvalidOperationException("O contrato precisa de equipamentos.");
        contracts.Add(contract.Number, contract); return contract;
    }
    public RentalContract ReleaseContract(int number)
    {
        var contract = GetContract(number);
        if (contract.Status != ContractStatus.Requested) throw new InvalidOperationException("Contrato já liberado.");
        foreach (var (type, quantity) in contract.Requirements) if (type.AvailableCount < quantity) throw new InvalidOperationException($"Estoque insuficiente para {type.Description}.");
        foreach (var (type, quantity) in contract.Requirements) for (var i = 0; i < quantity; i++) contract.ReleasedItems.Push(type.TakeAvailable());
        contract.MarkReleased(); return contract;
    }
    public decimal ReturnContract(int number, IDictionary<string, bool> damages)
    {
        var contract = GetContract(number);
        if (contract.Status != ContractStatus.Released) throw new InvalidOperationException("Contrato ainda não foi liberado.");
        while (contract.ReleasedItems.Count > 0)
        {
            var item = contract.ReleasedItems.Pop();
            if (damages.GetValueOrDefault(item.AssetNumber)) item.MarkDamaged(); else item.MarkGood();
            item.Type.Return(item);
        }
        contract.Finish(); contracts.Remove(number); return contract.AmountDue;
    }
    public EquipmentType GetType(int id) => types.TryGetValue(id, out var type) ? type : throw new KeyNotFoundException("Tipo não encontrado.");
    public RentalContract GetContract(int number) => contracts.TryGetValue(number, out var contract) ? contract : throw new KeyNotFoundException("Contrato não encontrado.");
}

public static class Program
{
    private static readonly RentalSystem System = new();
    private static readonly CultureInfo PtBr = CultureInfo.GetCultureInfo("pt-BR");
    public static void Main()
    {
        Console.WriteLine("=== SISTEMA DE LOCAÇÃO DE EQUIPAMENTOS ===");
        int option;
        do { PrintMenu(); option = ReadInt("Escolha: "); try { Execute(option); } catch (Exception ex) { Console.WriteLine($"Operação não realizada: {ex.Message}"); } } while (option != 0);
    }
    private static void PrintMenu() => Console.WriteLine("\n1. Cadastrar tipo\n2. Consultar tipos e itens\n3. Cadastrar equipamento\n4. Registrar contrato\n5. Consultar contratos\n6. Liberar contrato\n7. Consultar contratos liberados\n8. Devolver equipamentos\n0. Sair");
    private static void Execute(int option)
    {
        switch (option)
        {
            case 1: RegisterType(); break; case 2: ListTypes(); break; case 3: RegisterItem(); break; case 4: RegisterContract(); break;
            case 5: ListContracts(); break; case 6: Release(); break; case 7: ListReleased(); break; case 8: Return(); break; case 0: Console.WriteLine("Até logo!"); break; default: Console.WriteLine("Opção inválida."); break;
        }
    }
    private static void RegisterType() { var t = System.RegisterType(Read("Descrição: "), ReadDecimal("Valor da diária: R$ ")); Console.WriteLine($"Cadastrado: {t}"); }
    private static void ListTypes() { if (!System.Types.Any()) { Console.WriteLine("Nenhum tipo cadastrado."); return; } foreach (var t in System.Types) { Console.WriteLine(t); foreach (var i in t.Items) Console.WriteLine($"  - {i}"); } }
    private static void RegisterItem() { var i = System.RegisterItem(ReadInt("ID do tipo: "), Read("Patrimônio: "), Yes("Está avariado? (s/n): ")); Console.WriteLine($"Cadastrado: {i}"); }
    private static void RegisterContract() { var requirements = new Dictionary<int, int>(); for (var i = 0; i < ReadInt("Quantidade de tipos diferentes: "); i++) requirements[ReadInt("ID do tipo: ")] = ReadInt("Quantidade: "); var c = System.RegisterContract(Read("Cliente: "), ReadDate("Data de saída (dd/MM/yyyy): "), ReadDate("Data de retorno (dd/MM/yyyy): "), requirements); Console.WriteLine($"Registrado: {c}"); }
    private static void ListContracts() { if (!System.Contracts.Any()) Console.WriteLine("Nenhum contrato em aberto."); else foreach (var c in System.Contracts) Console.WriteLine(c); }
    private static void Release() => Console.WriteLine($"Liberado: {System.ReleaseContract(ReadInt("Número do contrato: "))}");
    private static void ListReleased() { var list = System.ReleasedContracts.ToList(); if (list.Count == 0) Console.WriteLine("Nenhum contrato liberado."); else list.ForEach(c => Console.WriteLine(c)); }
    private static void Return() { var n = ReadInt("Número do contrato: "); var c = System.GetContract(n); var damages = new Dictionary<string, bool>(); Console.WriteLine("A devolução segue a pilha: último item liberado primeiro."); foreach (var item in c.ReleasedItems) damages[item.AssetNumber] = Yes($"Item {item.AssetNumber} voltou avariado? (s/n): "); Console.WriteLine($"Valor devido: R$ {System.ReturnContract(n, damages):F2}"); }
    private static string Read(string prompt) { Console.Write(prompt); return Console.ReadLine()?.Trim() ?? ""; }
    private static int ReadInt(string prompt) => int.Parse(Read(prompt));
    private static decimal ReadDecimal(string prompt) => decimal.Parse(Read(prompt).Replace(',', '.'), CultureInfo.InvariantCulture);
    private static bool Yes(string prompt) => Read(prompt).Equals("s", StringComparison.OrdinalIgnoreCase);
    private static DateTime ReadDate(string prompt) => DateTime.ParseExact(Read(prompt), "dd/MM/yyyy", CultureInfo.InvariantCulture);
}
