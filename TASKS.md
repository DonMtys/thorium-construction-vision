# TASKS.md — WallMeter Brasil, Marco 1

## Planejamento
- [x] Examinar diretório (vazio)
- [x] PLAN.md, ARCHITECTURE.md, TASKS.md, README.md
- [x] Definir estrutura de pacotes, riscos e decisões

## Etapa 1 — Projeto e infraestrutura
- [x] settings.gradle.kts, build.gradle.kts (raiz e app), gradle.properties
- [x] Catálogo de versões (libs.versions.toml)
- [x] AndroidManifest, recursos, ícone adaptativo vetorial
- [x] Tema Material 3 (claro/escuro)
- [x] Navigation Compose (Routes + AppNavHost)
- [ ] Sync/compilação no Android Studio (requer Android SDK — fora deste ambiente)

## Etapa 2 — Domínio e cálculos
- [x] Modelos: Project, WallMeasurement, Opening, OpeningType, PaintMaterial, PaintEstimate
- [x] AreaCalculator, PaintCalculator (com arredondamento)
- [x] DecimalInput (vírgula/ponto)
- [x] Validators (mensagens pt-BR)
- [x] PackageSuggester (0,9 / 3,6 / 18 L)
- [x] EstimateCalculator (caso de uso)
- [x] Testes unitários (13 cenários exigidos)

## Etapa 3 — Telas e ViewModels
- [x] EditorViewModel (StateFlow, estado compartilhado do fluxo)
- [x] ProjectsViewModel
- [x] Tela inicial (lista, estado vazio, abrir, excluir com confirmação)
- [x] Tela de cadastro do projeto
- [x] Tela de medição manual (área bruta em tempo real)
- [x] Tela de portas e janelas (adicionar/editar/excluir, totais)
- [x] Tela de material (padrões: 2 demãos, 10%, 0,9/3,6/18 L)
- [x] Tela de resultado

## Etapa 4 — Persistência
- [x] Entidades + relações + CASCADE
- [x] ProjectDao (transação de salvamento completo)
- [x] AppDatabase
- [x] Mapeadores entidade ⇄ domínio
- [x] ProjectRepositoryImpl
- [x] Salvar / listar / abrir / excluir

## Etapa 5 — Relatório
- [x] PdfReportGenerator (PdfDocument, multipágina, observação obrigatória)
- [x] Salvamento em filesDir/reports
- [x] ReportSharer (FileProvider, ACTION_SEND)

## Verificação
- [x] Lógica de cálculo e embalagens verificada numericamente no sandbox (porta em Python)
- [ ] `./gradlew test` e `./gradlew lint` na máquina do usuário (requer Android SDK)
- [ ] Teste manual do fluxo completo em dispositivo/emulador

## Fora do escopo (Marco 2+)
ARCore, câmera, visão computacional, detecção de portas/janelas/rachaduras, backend, login, nuvem, IA.

## Verificação — 2ª sessão (12/07/2026)
- [x] Estrutura revisada: 64 arquivos, pacotes conferem com os caminhos, imports internos resolvem
- [x] Catálogo Gradle validado: todos os aliases usados existem em libs.versions.toml
- [x] Tentativa real de build no sandbox: `./gradlew build`, `gradle`, `apt-get install gradle`
      — indisponível (sem Gradle/Android SDK e sem root para instalar)
- [x] Compilação e execução REAL em Java 11 (porta 1:1 de core/math + domain):
      `java Verify.java` → compilou sem erros, 20/20 verificações, 13 cenários cobertos
- [x] Verificação numérica em Python: 27/27 verificações
- [!] Duplicata acidental `WallMeterBrasil/WallMeterBrasil/` (cópia idêntica) — remoção não
      autorizada nesta sessão; pode ser apagada manualmente sem risco
- [ ] `./gradlew test` e `lint` no Android Studio (primeiro passo na máquina do usuário)

## Marco 2 — Persistência (12/07/2026)
- [x] Entities, DAO, Database, Repository, Mappers — já criados no Marco 1, revisados
- [x] Persistência de Project, WallMeasurement, Opening e PaintMaterial confirmada
- [x] Fluxos: criar, salvar, atualizar, excluir, listar, abrir — cobertos pelo DAO/Repository
- [x] ViewModels com StateFlow (EditorViewModel, ProjectsViewModel) — já existentes, revisados
- [x] NOVO: FakeProjectDao (DAO em memória que simula ids, ordenação e CASCADE do Room)
- [x] NOVO: ProjectRepositoryImplTest — 5 testes cobrindo todos os fluxos
- [x] NOVO: MappersTest — 4 testes (encode/decode de embalagens, enum desconhecido, ida e volta)
- [x] NOVO: dependência kotlinx-coroutines-test 1.9.0 (libs.versions.toml + app/build.gradle.kts)
- [x] Verificação executável no sandbox: 14/14 fluxos de persistência conferem (porta em Python
      da transação saveFullProject de produção, cascata e mapeadores)
- [ ] `./gradlew test` no Android Studio (sandbox sem Gradle/Android SDK — mesma limitação anterior)
- [ ] Teste instrumentado com Room real em dispositivo (opcional, Marco 3)

## Marco 2 — conclusão (12/07/2026, plano mestre)
- [x] Fluxo DUPLICAR projeto: ProjectRepository.duplicateProject + impl + menu ⋮ na tela inicial
- [x] Estados de ViewModel: ProjectsUiState (carregando/conteúdo/vazio/erro) com Snackbar;
      EditorViewModel com isLoading/isSaving e tratamento de erro em salvar/abrir
- [x] Base de migrations: exportSchema = true, room.schemaLocation = app/schemas,
      AppDatabase.MIGRATIONS (vazio na v1) + addMigrations
- [x] Relações Project→Wall→Opening / Project→Material já corretas; PaintEstimate derivado (D2)
- [x] Testes novos: duplicação (2) e ProjectsViewModel (3) — total 20 testes JUnit no projeto
- [x] Docs: DECISIONS.md e THIRD_PARTY_NOTICES.md criados; README atualizado
- [x] Verificação executável no sandbox: 10/10 (duplicar + máquina de estados)
- [ ] `gradlew.bat test` / `assembleDebug` / `lint` no Android Studio (sandbox sem SDK — D15)
- [ ] Persistência real após fechar o app: validar em emulador/aparelho (critério do marco)
