# Medicao de parede com ArUco e IA

## Objetivo

O Thorium usa CameraX, OpenCV e um marcador ArUco para obter a escala em pixels por metro. Um SegFormer-B0 quantizado, treinado no ADE20K, executa segmentacao semantica local para identificar parede, piso, teto, janela e porta. A IA sugere o quadrilatero inicial da parede, que permanece editavel.

O fluxo nao usa ARCore e nao substitui o editor existente. As medidas confirmadas continuam sendo enviadas a `EditorViewModel.applyCameraMeasurement`.

## Marcador

- Dicionario: `DICT_4X4_50`.
- ID esperado: `0`.
- Tamanho externo impresso: `15 cm x 15 cm`.
- Imprimir sem redimensionamento, em papel plano e com margem branca.
- Conferir os 15 cm com regua depois da impressao.
- Fixar no mesmo plano da parede, sem dobras ou inclinacao.

## Arquitetura

- `CameraMeasurementScreen`: preview, mascara da IA, quadrilatero, marcador, estados e confirmacao.
- `CameraAnalyzer`: converte YUV para `Mat`, corrige rotacao, limita frames e sempre fecha o `ImageProxy`.
- `ArucoDetector`: detecta o ID configurado e produz cantos, centro, dimensoes, orientacao e qualidade.
- `MeasurementScaleCalculator`: calcula pixels por metro e medidas do quadrilatero.
- `PerspectiveCalculator`: ordena cantos TL/TR/BR/BL e valida geometria.
- `MarkerStabilizer`: mediana de cinco amostras, rejeicao de outlier e retencao breve.
- `SegformerSceneSegmenter`: executa o ONNX localmente e classifica cada pixel em 150 classes ADE20K.
- `WallMaskGeometry`: seleciona o maior componente de parede, rejeita ruido e sugere quatro cantos.
- `CameraMeasurementViewModel`: expoe deteccao ArUco e segmentacao por `StateFlow`.

## Dependencias

- OpenCV oficial `org.opencv:opencv:4.12.0`.
- ONNX Runtime `com.microsoft.onnxruntime:onnxruntime-android:1.23.2`.
- Modelo quantizado derivado de `nvidia/segformer-b0-finetuned-ade-512-512`.
- SHA-256 do modelo: `9a98d6daf3d926869ab8cc4c2ed7374a2bc23b889bb7ca3b0915d15e3c4756bb`.

A inferencia usa duas threads e ocorre a cada 1,5 segundo. O ArUco continua sendo analisado em frequencia maior. Todo o processamento ocorre no celular, sem enviar imagens a um servidor.

## Uso

1. Fixe o marcador de 15 cm na parede.
2. Abra a medicao pela camera e enquadre a parede e o marcador.
3. Aguarde o contorno amarelo e a escala estabilizada.
4. Aguarde a mascara colorida e a sugestao automatica da parede.
5. Corrija os quatro pontos verdes quando necessario.
6. Revise ou edite largura e altura.
7. Toque em **Confirmar e usar medidas**.

Sem marcador, os campos continuam editaveis como contingencia manual. O botao **Reaplicar sugestao da IA** recupera o ultimo quadrilatero sugerido.

## Limitacoes

A medicao por camera e uma estimativa. Para maior precisao, mantenha o marcador no mesmo plano da parede, fotografe de frente e confirme as medidas antes de gerar o orcamento.

A IA reconhece portas e janelas como classes visuais e as destaca, mas ainda nao desconta automaticamente suas areas. Rachaduras, manchas, qualidade da pintura e comparacao antes/depois exigem modelos e validacoes especificos e nao fazem parte desta etapa.
