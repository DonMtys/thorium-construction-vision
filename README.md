# WallMeter Brasil — Marco 1

Aplicativo Android **offline** para estimar tinta a partir de medidas manuais:
área bruta, aberturas (portas/janelas), área líquida, litros com margem de desperdício,
sugestão de embalagens (0,9 / 3,6 / 18 L), persistência local e relatório em PDF compartilhável.

## Requisitos
- Android Studio (Ladybug ou mais recente)
- JDK 17 (embutido no Android Studio)
- Android SDK 35

++






+
## Como abrir e rodar
1. Abra a pasta `WallMeterBrasil` no Android Studio (**File → Open**).
2. Aguarde o sync do Gradle. O Android Studio usa `gradle/wrapper/gradle-wrapper.properties`
   e baixa o Gradle 8.9 automaticamente.
   - Para usar a linha de comando, gere o wrapper uma vez: `gradle wrapper --gradle-version 8.9`
     (ou deixe o Android Studio criá-lo).
3. Rode no emulador/dispositivo (API 26+).

## Testes
```
./gradlew test        # testes unitários (cálculos, validações, embalagens)
./gradlew lint        # análise estática
```

## Fluxo do app
Projetos (novo, abrir, duplicar, excluir) → Cadastro (cliente/obra/ambiente) →
Medição da parede → Portas e janelas → Material (rendimento, demãos, desperdício, preço) →
Resultado (salvar, gerar PDF, compartilhar PDF, editar, voltar ao início).
A tela inicial possui estados de carregamento, vazio e erro; salvar/abrir mostram progresso.

## Estrutura e documentação
Veja `ARCHITECTURE.md` (camadas), `PLAN.md` (plano e riscos), `TASKS.md` (progresso),
`DECISIONS.md` (decisões técnicas) e `THIRD_PARTY_NOTICES.md` (licenças).
Os esquemas do Room são exportados em `app/schemas/` (commitar junto — base das migrations).

## Limitações do Marco 1
- Uma parede por projeto (o modelo de dados já suporta várias — evolução natural do Marco 2).
- Sem ARCore, câmera, IA, nuvem ou login (proibidos neste marco).
- Preço tratado como **por litro** (decisão D3 no PLAN.md).
