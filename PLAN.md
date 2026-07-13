# PLAN.md — WallMeter Brasil, Marco 1

## Objetivo
Aplicativo Android offline para estimar tinta a partir de medidas manuais de parede,
com portas/janelas, cálculo de área líquida, litros necessários, sugestão de embalagens,
persistência local (Room) e relatório em PDF compartilhável.

## Escopo do Marco 1
Somente entrada manual. **Sem** ARCore, câmera, visão computacional, IA, backend, login ou nuvem.

## Etapas
1. **Etapa 1** — Projeto Android, Gradle Kotlin DSL, Compose, Material 3, navegação, tema.
2. **Etapa 2** — Modelos de domínio, cálculos, validações, sugestão de embalagens, testes unitários.
3. **Etapa 3** — Telas (projetos, cadastro, medição, aberturas, material, resultado), ViewModels, StateFlow.
4. **Etapa 4** — Room: entidades, DAOs, repository, salvar/listar/abrir/excluir projetos.
5. **Etapa 5** — PDF (PdfDocument), FileProvider, compartilhamento, fluxo completo.

## Decisões técnicas
| # | Decisão | Justificativa |
|---|---------|---------------|
| D1 | Módulo único `:app` com pacotes `core/`, `data/`, `domain/`, `feature/` | Espelha a estrutura pedida sem a complexidade de multi-módulo Gradle ("não complique excessivamente"). Migração futura para módulos é direta. |
| D2 | Valores derivados (áreas, litros, embalagens) são **recalculados** ao abrir um projeto; o banco persiste apenas as entradas do usuário | Fonte única de verdade; evita inconsistência entre dados salvos e regras de cálculo. |
| D3 | Campo de preço modelado como **preço por litro** (`pricePerLiter`) em vez de `pricePerPackage` | A UI tem um único campo de preço e as embalagens sugeridas variam em tamanho; custo = litros comprados × preço/litro é inequívoco. Desvio consciente e documentado da especificação. |
| D4 | `minSdk = 26` (Android 8.0) | Permite ícone adaptativo 100% vetorial (sem PNGs binários no repositório) e cobre a grande maioria dos aparelhos ativos. |
| D5 | Injeção de dependência via `AppGraph` (service locator simples) | Hilt/Koin seriam dependências desnecessárias para o Marco 1. |
| D6 | Um `EditorViewModel` compartilhado entre as telas do fluxo (escopo da Activity) | O fluxo é um assistente (wizard) sobre o mesmo rascunho de projeto; evita passar dados por argumentos de navegação. |
| D7 | Strings de UI em pt-BR direto no código; `app_name` em `strings.xml` | App monolíngue no Marco 1; extração para resources é melhoria futura. |
| D8 | Sugestão de embalagens por busca exaustiva em mililitros (inteiros) | Evita erros de ponto flutuante; espaço de busca minúsculo (3 tamanhos). Critério: menor desperdício; empate → menos embalagens. |
| D9 | Room com `onDelete = CASCADE` | Excluir projeto remove parede, aberturas e material automaticamente. |
| D10 | PDF salvo em `filesDir/reports/` e compartilhado via FileProvider (`files-path`) | Pasta privada segura; nenhuma permissão de armazenamento necessária. |

## Riscos
| Risco | Mitigação |
|-------|-----------|
| Ambiente desta sessão não possui Android SDK/Gradle — compilação completa não pôde ser executada aqui | Lógica de cálculo verificada numericamente no sandbox (porta fiel em Python dos mesmos algoritmos e casos de teste). Compilar e rodar `./gradlew test` no Android Studio é o primeiro passo do usuário. |
| Versões de bibliotecas podem exigir ajuste menor no sync | Versões estáveis e amplamente usadas fixadas em `gradle/libs.versions.toml`. |
| Entrada decimal com separador de milhar ("1.234,56") não é suportada | Fora do escopo; medidas de parede raramente passam de dezenas de metros. Parser aceita vírgula OU ponto. |
| Arredondamento de litros pode divergir de expectativas | `BigDecimal HALF_UP` com 2 casas, coberto por teste. |

## Critérios de conclusão (Marco 1)
Compilar sem erros; testes verdes; criar/medir/aberturas/material; cálculos corretos;
salvar, listar, reabrir e excluir projeto; gerar e compartilhar PDF.
