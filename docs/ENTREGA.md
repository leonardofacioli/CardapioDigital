# Entregar a final no GitHub

O professor deve receber o link de um repositório com o **código descompactado**, o README na raiz e o Gradle Wrapper. Não coloque só o ZIP ou APK no GitHub.

## Opção recomendada: o mesmo repositório, com o histórico da parcial

1. Confira que a parcial está salva no repositório, sem alterações locais pendentes (`git status`). Se necessário, salve primeiro seu trabalho. Anote o branch padrão (normalmente main). Opcionalmente, marque o commit entregue como `parcial-views` para poder consultá-lo depois.
2. Na pasta do repositório, crie um branch: `git switch -c final-compose`. Extraia o ZIP da final em **outra pasta**.
3. Dentro do repositório, substitua a pasta **app** da parcial pela **app** da final **por inteiro**. Copiar por cima deixaria Activities e layouts antigos. Copie também o conteúdo da raiz da final: gradle/, gradlew, gradlew.bat, arquivos .gradle.kts, gradle.properties, docs/, README.md, .gitignore, .gitattributes e .github/. Se existir o antigo LEIA-ME.md com instruções de Views, remova-o dessa nova versão. **Preserve .git do seu repositório** e mantenha quaisquer trabalhos seus que não façam parte desta migração.
4. Confira o app e os testes pelo README. No Git Bash, na raiz do repositório, revise o que será publicado:

   ```sh
   git status --short
   git add -A
   git update-index --chmod=+x gradlew
   git diff --cached --stat
   ```

   Verifique os nomes e o conteúdo dos arquivos antes do commit. Não inclua arquivos locais, credenciais, chaves de assinatura ou dados de terceiros. O .gitignore não retira arquivos que já tenham sido versionados em commits anteriores.
5. Faça o commit e publique o branch:

   ```sh
   git commit -m "Migra o cardápio para Compose e Navigation 3"
   git push -u origin final-compose
   ```

6. No GitHub, abra um pull request de final-compose para o branch padrão. Na aba Actions, o fluxo **Verificar Android** compila o app e roda os testes. Ele requer permissão do GitHub Actions no repositório. Quando os testes passarem, faça o merge para que o professor encontre a final diretamente na página inicial do repositório. Confirme também que ele tem acesso de leitura.
7. Clone o repositório em outra pasta e siga o README como o professor faria. No Google Classroom, envie a **URL real do repositório**, não a URL do ZIP nem a do repositório do exemplo da aula. Este aplicativo não precisa de arquivo secreto separado.

Se a sua cópia no GitHub já contém mudanças após a parcial, compare o branch e preserve suas alterações antes de substituir a pasta app.
