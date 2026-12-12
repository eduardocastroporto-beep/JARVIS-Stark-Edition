# JARVIS – Stark Edition

Projeto Android inicial em Kotlin + Jetpack Compose.

## O que esta versão contém
- Interface visual estilo Stark/JARVIS.
- Entrada de texto.
- Reconhecimento de voz do Android (pt-BR), quando disponível no aparelho.
- Respostas demonstrativas e voz sintetizada em português.
- Atalho para abrir o Waze quando instalado.
- Compilação automática do APK pelo GitHub Actions.

## Limitações importantes
Esta é uma base funcional de interface, não um assistente autônomo completo. Ainda não inclui modelo de IA, memória semântica, operação offline inteligente, integração interna com Waze ou integração com o Tripper da Royal Enfield.

## Gerar APK pelo GitHub
1. Envie todos os arquivos deste projeto para a raiz do repositório GitHub.
2. Abra a aba **Actions**.
3. Selecione **Build Android APK** e clique em **Run workflow** (ou aguarde o build após enviar para `main`).
4. Quando terminar, abra a execução e baixe o artefato **JARVIS-Stark-Edition-APK**.
