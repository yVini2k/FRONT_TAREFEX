# Tarefex: front-end (Jetpack Compose + MVVM)

Copie a pasta `app/src/main/java/com/tarefex/app/` para o seu projeto (ajuste o `package` se o seu for outro).

## 1. Dependências (app/build.gradle.kts)
```kotlin
implementation(platform("androidx.compose:compose-bom:2024.09.03"))
implementation("androidx.compose.ui:ui")
implementation("androidx.compose.material3:material3")
implementation("androidx.compose.material:material-icons-extended")
implementation("androidx.activity:activity-compose:1.9.2")
implementation("androidx.navigation:navigation-compose:2.8.2")
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
implementation("com.squareup.retrofit2:retrofit:2.11.0")
implementation("com.squareup.retrofit2:converter-gson:2.11.0")
implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
```

## 2. AndroidManifest.xml
```xml
<uses-permission android:name="android.permission.INTERNET" />
<application
    android:name=".TarefexApp"
    android:usesCleartextTraffic="true"  <!-- só em desenvolvimento (http) -->
    ...>
```

## 3. Como unir com a API
1. Em `data/remote/Network.kt`: ajuste `BASE_URL` e mude `USAR_DADOS_FALSOS` para `false`.
2. Em `data/remote/TarefexApi.kt`: ajuste os endpoints.
3. Em `data/model/Models.kt`: ajuste os nomes dos campos ao JSON (ou use `@SerializedName`).
4. Nada nas telas muda: elas só conhecem os repositórios (`data/repository`).

## Pendências
- Logo e ícones: exportar do Figma (SVG) e trocar na Splash/Login.
- Fonte (parece Inter): adicionar em `res/font` e configurar `Typography`.
- Botão "+" da barra inferior: definir a ação.
- Tela "Criar conta": o repositório já tem `cadastrar`, falta a tela.
- Saldo na tela de Recompensas está fixo (1250): ligar ao usuário real.

## Área do administrador
- Para testar sem API: no login, use qualquer e-mail que contenha "admin" (ex.: admin@empresa.com) para entrar como administrador.
- Com a API: o login deve devolver `usuario.papel = "admin"` (ou "aprendiz"). É esse campo que decide qual área abre.
- Telas: Dashboard, Usuários (lista, busca, filtro, perfil), Criar usuário (+ concluído), Cursos, Tarefas, Mais (Relatórios, Notificações, Configurações).
- Endpoints provisórios em `TarefexApi.kt` (prefixo `admin/`).
- Pendências: telas de criar curso, criar tarefa e editar perfil não vieram no Figma (os botões existem, sem ação).
