# J.A.R.V.I.S. AI — protótipo Android

Este é um projeto inicial Android nativo em Kotlin, com:
- interface escura e esfera azul;
- reconhecimento de fala em português (`pt-BR`);
- resposta falada usando a voz TTS instalada no Android;
- detecção básica da palavra "JARVIS" enquanto o aplicativo está aberto.

## Como gerar o APK
1. Instale o Android Studio em um computador.
2. Abra a pasta `JARVIS_AI_Android` no Android Studio.
3. Aguarde a sincronização do Gradle e instale o SDK Android 35 quando solicitado.
4. Conecte um celular Android com depuração USB ativada ou use um emulador.
5. Escolha **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. O APK de teste será gerado em `app/build/outputs/apk/debug/app-debug.apk`.

## Limitações desta primeira versão
- Este projeto ainda não contém um modelo de IA conectado. Para respostas abertas, será necessário integrar um serviço de IA por meio de um backend seguro.
- A detecção de "JARVIS" funciona com o app aberto e usando o reconhecimento de voz do Android. Não é uma escuta permanente com a tela desligada.
- A voz é a voz TTS disponível no aparelho, configurada para português do Brasil. Não reproduz a voz original dos filmes.
- A qualidade e disponibilidade do reconhecimento de voz dependem dos serviços de fala instalados no aparelho e, em alguns casos, de conexão à internet.

## Segurança
Não coloque chaves secretas de API diretamente no aplicativo. Use um backend para proteger credenciais.
