# Windows 11 Mobile

Projeto Android Studio (Kotlin) de launcher inspirado no Windows 11.

## O que funciona
- Pode ser escolhido como aplicativo de tela inicial (launcher).
- Menu Iniciar com a lista de aplicativos que declaram uma atividade de inicialização.
- Abre aplicativos instalados pelo Android.
- Atalhos para arquivos e configurações.
- Janela flutuante interna de exemplo, arrastável.

## Limitação importante
O Android não permite que um launcher force qualquer aplicativo instalado a rodar dentro de uma janela própria. Apps externos são abertos pelo Android. Janelas reais de apps dependem do suporte do fabricante/Android a modo livre (freeform) ou de recursos específicos de cada app. O projeto não usa permissões de sobreposição nem tenta contornar as proteções do sistema.

## Como compilar
1. Extraia o ZIP.
2. Abra a pasta `Windows11Mobile` no Android Studio.
3. Aguarde a sincronização do Gradle.
4. Se solicitado, instale Android SDK Platform 35.
5. Use Build > Build Bundle(s) / APK(s) > Build APK(s).
6. Instale o APK gerado no celular.
7. Pressione Home e escolha **Windows 11 Mobile** como aplicativo de tela inicial.

Requer Android 6.0 ou superior. Foi configurado para compilar com Android Gradle Plugin 8.7.3 e JDK 17.

## Gerar APK sem Android Studio (pelo celular)
1. Crie uma conta no GitHub e um repositório novo chamado `Windows11Mobile`.
2. Envie todos os arquivos e pastas deste projeto para o repositório, mantendo a estrutura.
3. Abra a aba **Actions** do repositório e permita workflows, se solicitado.
4. Abra **Build Windows 11 Mobile APK** e toque em **Run workflow**. Um envio para a branch `main` também inicia a compilação.
5. Quando a execução terminar com sucesso, abra a execução e baixe o artefato **Windows11Mobile-debug**.
6. Extraia o ZIP baixado e instale `app-debug.apk` no Android.

O workflow compila usando JDK 17, Gradle 8.9 e Android SDK 35.
