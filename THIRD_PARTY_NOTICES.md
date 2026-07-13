# Third-party notices - Thorium

| Componente | Versao | Licenca/uso |
|---|---:|---|
| Kotlin | 2.0.21 | Apache-2.0 |
| AndroidX / Jetpack Compose | catalogo do projeto | Apache-2.0 |
| Room | 2.6.1 | Apache-2.0 |
| CameraX | 1.5.3 | Apache-2.0 |
| OpenCV Android | 4.12.0 | Apache-2.0 |
| ONNX Runtime Android | 1.23.2 | MIT |
| JUnit 4 | 4.13.2 | EPL-1.0 |
| SegFormer-B0 ADE20K weights | quantizado ONNX | Avaliacao/prototipo; verificar ou obter licenca comercial antes de distribuir |

## Modelo de segmentacao

O arquivo `segformer_b0_ade20k_quantized.onnx` e derivado de `nvidia/segformer-b0-finetuned-ade-512-512`, convertido para ONNX e quantizado pelo repositorio `Xenova/segformer-b0-finetuned-ade-512-512`.

O cartao do modelo classifica a licenca como `other`, e o repositorio oficial NVlabs/SegFormer informa uso nao comercial para pesquisa/avaliacao. Portanto, o APK atual com IA deve ser tratado como prototipo de avaliacao. Antes de publicar, vender ou operar comercialmente, substituir os pesos por um modelo com licenca comercial clara ou obter autorizacao do titular.

SHA-256 do modelo embarcado:

`9a98d6daf3d926869ab8cc4c2ed7374a2bc23b889bb7ca3b0915d15e3c4756bb`
