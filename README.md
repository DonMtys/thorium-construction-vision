# Thorium Construction Vision

Aplicativo Android offline para medicao e inspecao visual de paredes. O Thorium combina CameraX, OpenCV, marcadores ArUco e segmentacao semantica com SegFormer para sugerir os limites de uma parede e calcular largura, altura e area.

## Funcionalidades atuais

- Camera ao vivo com quatro cantos ajustaveis.
- Deteccao visual de parede, piso, teto, portas e janelas.
- Sugestao automatica dos limites da parede por IA.
- Escala metrica por marcador ArUco de 15 x 15 cm (`DICT_4X4_50`, ID 0).
- Calculo de largura, altura e area da parede.
- Medicao manual como alternativa.
- Cadastro de projetos, aberturas e materiais.
- Estimativa de tinta, embalagens e custo.
- Persistencia local com Room e relatorio em PDF.

## Tecnologias

- Kotlin e Jetpack Compose
- CameraX
- OpenCV 4.12.0
- ONNX Runtime Android 1.23.2
- SegFormer-B0 treinado no ADE20K
- Room

## Como executar

1. Abra esta pasta no Android Studio.
2. Use JDK 17 e Android SDK 35.
3. Aguarde a sincronizacao do Gradle.
4. Execute em um dispositivo Android API 26 ou superior com camera traseira.

Para a medicao automatica, imprima o marcador ArUco no tamanho exato de 15 x 15 cm, fixe-o no mesmo plano da parede e mantenha todo o contorno visivel na camera.

## Testes

O projeto possui 64 testes unitarios cobrindo calculos, persistencia, escala ArUco, perspectiva, estabilizacao e geometria da mascara da parede.

## Limitacoes atuais

- Portas e janelas sao identificadas visualmente, mas ainda nao sao descontadas automaticamente da area.
- Deteccao de rachaduras, manchas e falhas de pintura ainda nao foi implementada.
- Comparacao antes/depois e reconstrucao 3D ainda nao foram implementadas.
- A precisao final depende da impressao correta do marcador, enquadramento, iluminacao e ajuste dos cantos.
- A inferencia da IA precisa ser validada em dispositivos fisicos representativos.

## Licenca dos pesos de IA

O prototipo inclui pesos SegFormer derivados do modelo NVIDIA treinado no ADE20K. Esses pesos devem ser tratados como destinados a pesquisa e avaliacao, nao como liberados para uso comercial. Antes de distribuir comercialmente, substitua-os por pesos com licenca comercial clara ou obtenha autorizacao. Consulte `THIRD_PARTY_NOTICES.md`.

## Documentacao

- `ARCHITECTURE.md`: arquitetura do aplicativo.
- `PLAN.md`: plano, riscos e evolucao prevista.
- `TASKS.md`: acompanhamento das entregas.
- `DECISIONS.md`: decisoes tecnicas.
- `docs/ARUCO_CAMERA_MEASUREMENT.md`: fluxo de medicao com camera e ArUco.
- `THIRD_PARTY_NOTICES.md`: dependencias, modelos e licencas.
