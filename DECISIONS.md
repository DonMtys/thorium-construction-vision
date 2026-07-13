# DECISIONS.md — WallMeter Brasil

Registro de decisões técnicas. Formato: número, decisão, justificativa, status.

| # | Decisão | Justificativa | Status |
|---|---------|---------------|--------|
| D1 | Módulo único `:app` com pacotes `core/`, `data/`, `domain/`, `feature/` | Estrutura pedida sem custo de multi-módulo; migração futura direta | Ativa |
| D2 | Valores derivados (áreas, litros, embalagens, PaintEstimate) são recalculados ao abrir; o banco persiste apenas entradas do usuário (coats e wastePercentage ficam em `materials`) | Fonte única de verdade; evita inconsistência entre dado salvo e regra de cálculo. Por isso NÃO existe EstimateEntity — a relação Project→Wall→Opening/Material cobre o agregado | Ativa |
| D3 | Preço modelado como preço por litro (`pricePerLiter`) em vez de `pricePerPackage` | UI tem um único campo de preço e as embalagens variam; custo = litros comprados × R$/L | Ativa |
| D4 | `minSdk = 26` | Ícone adaptativo 100% vetorial; cobre a grande maioria dos aparelhos | Ativa |
| D5 | DI via `AppGraph` (service locator) | Hilt/Koin desnecessários por ora | Ativa |
| D6 | `EditorViewModel` compartilhado entre as telas do assistente | Fluxo é um wizard sobre o mesmo rascunho | Ativa |
| D7 | Strings pt-BR no código; `app_name` em resources | App monolíngue; extração é melhoria futura | Ativa |
| D8 | Sugestão de embalagens por busca exaustiva em mililitros inteiros; menor desperdício, empate → menos embalagens | Sem erro de ponto flutuante; espaço de busca minúsculo | Ativa |
| D9 | Room com `onDelete = CASCADE` | Excluir projeto limpa parede, aberturas e material | Ativa |
| D10 | PDF em `filesDir/reports/` + FileProvider (`files-path`) | Pasta privada, sem permissões de armazenamento | Ativa |
| D11 | Testes de Repository na JVM com `FakeProjectDao` (implementa a interface real do DAO; herda a transação `saveFullProject` de produção) | Testa a lógica real sem emulador; teste instrumentado com Room fica para marco de qualidade | Ativa |
| D12 | Duplicar projeto = reabrir agregado + salvar com id 0 e nome "Cópia de X" | Reusa o caminho de salvamento já testado; cópia totalmente independente | Ativa |
| D13 | `exportSchema = true` com esquemas em `app/schemas/` + array `MIGRATIONS` vazio na v1 | Base para migrations reais a partir da v2, testáveis com MigrationTestHelper | Ativa |
| D14 | Ícones do app restritos ao conjunto core do material-icons (menu ⋮ para Duplicar/Excluir) | Evita a dependência pesada material-icons-extended | Ativa |
| D15 | Compilação/lint/testes Gradle não executáveis no sandbox desta sessão (sem Android SDK/root); verificação por porta executável fiel (Python/Java) dos mesmos cenários dos testes JUnit | Transparência: comandos `gradlew` devem rodar no Android Studio do desenvolvedor | Ativa |
