# ARCHITECTURE.md — WallMeter Brasil

## Visão geral
MVVM + separação em camadas, módulo único, offline-first.

```
UI (Compose) ──▶ ViewModel (StateFlow) ──▶ Domain (use case) ──▶ Repository ──▶ Room
                                       └──▶ core/math (cálculos puros, testáveis)
```

## Estrutura de pacotes (`br.com.wallmeter`)
```
core/model      Project, WallMeasurement, Opening, OpeningType, PaintMaterial,
                PaintEstimate, PackageSuggestion, FullProjectData
core/math       AreaCalculator, PaintCalculator, PackageSuggester, DecimalInput, Validators
core/ui         Tema Material 3, Formatters (pt-BR), componentes comuns
data/local      Room: entidades, relações, ProjectDao, AppDatabase
data/repository ProjectRepositoryImpl + mapeadores entidade ⇄ domínio
domain          ProjectRepository (interface), EstimateCalculator (caso de uso)
feature/projects           Tela inicial (lista) + ProjectsViewModel
feature/projectform        Tela de cadastro do projeto
feature/manualmeasurement  Tela de medição manual
feature/openings           Tela de portas e janelas
feature/materials          Tela de material
feature/results            Tela de resultado
feature/report             PdfReportGenerator + ReportSharer (FileProvider)
navigation      Routes + AppNavHost
EditorViewModel Estado compartilhado do assistente (rascunho do projeto)
AppGraph        Service locator (database + repository)
```

## Fluxo de dados
1. Usuário digita → `EditorViewModel` guarda **texto bruto** no `EditorUiState` (StateFlow).
2. Propriedades derivadas convertem texto → número (`DecimalInput`, vírgula/ponto) e calculam
   áreas/estimativa em tempo real via `core/math` e `EstimateCalculator`.
3. **Salvar**: estado → `FullProjectData` → mapeadores → entidades Room, em transação única.
4. **Abrir**: DAO retorna relação completa (`@Transaction` + `@Relation`) → domínio → estado do editor.
   Derivados são recalculados (decisão D2 do PLAN.md).
5. **PDF**: `ReportData` (montado do estado) → `PdfReportGenerator` → `filesDir/reports/` →
   `ReportSharer` compartilha via FileProvider.

## Regras de cálculo (core/math)
- `grossArea = width × height`
- `openingsArea = Σ (opening.width × opening.height)`
- `netArea = max(grossArea − openingsArea, 0)`
- `requiredLiters = netArea × coats ÷ coverage`
- `requiredLitersWithWaste = requiredLiters × (1 + waste/100)`
- Embalagens: busca exaustiva em ml inteiros; minimiza desperdício; empate → menos embalagens.
- Arredondamento de exibição: `BigDecimal(HALF_UP, 2 casas)`.

## Esquema do banco (Room, versão 1)
```
projects  (id PK, clientName, projectName, roomName, createdAt)
walls     (id PK, projectId FK→projects CASCADE, widthMeters, heightMeters, createdAt)
openings  (id PK, wallMeasurementId FK→walls CASCADE, type, widthMeters, heightMeters)
materials (id PK, projectId FK→projects CASCADE, brand?, productName?,
           coverageSquareMetersPerLiter, packageSizesCsv, pricePerLiter?, coats, wastePercentage)
```
Áreas e litros não são persistidos (recalculados ao abrir).

## Testes
Unitários (JUnit 4, JVM puro) sobre `core/math` e `domain` — sem dependência de Android.
