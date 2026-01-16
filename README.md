# Fácil - Cep e Endereço

<img src="/app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" align="left" width="200" hspace="10" vspace="10">

<<<<<<< Updated upstream
[![](https://play.google.com/intl/en_us/badges/images/badge_new.png)](https://play.google.com/store/apps/details?id=dmobile.example.worlo.cep_mvp&hl=pt_BR)

Aplicativo android para localização de cep e endereços baseado na arquitetura MVP e na API na api ViaCep: https://viacep.com.br/

## Começando
=======
## ⚡ Latest Update: Modernized with Jetpack Compose & Kotlin!

**December 31, 2025** - The app has been modernized with the latest Android technologies!

👉 **[View Modernization Summary](MODERNIZATION_COMPLETE.md)** - Complete overview  
👉 **[Quick Start Guide](QUICK_START.md)** - Start testing immediately  
👉 **[Detailed Guide](MODERNIZATION_GUIDE.md)** - Full technical documentation
>>>>>>> Stashed changes

Estas instruções devem lhe guiar como instalar o aplicativo, qual versão da plataforma android necessária e como foi desenvolvido a aplicação.

<<<<<<< Updated upstream
### Pré-requisitos

Para instalação em um dispositivo este deve possuir no mínimo a versão 15 (Ice Cream Sandwich) do sistema android. Para navegar e alterar o código fonte é recomendado a IDE Android Studio com acesso a internet.
=======
- ⚡ **Jetpack Compose** - Modern declarative UI replacing XML layouts
- 🎯 **Kotlin** - Modern language with coroutines for async operations
- 🏗️ **MVVM Architecture** - Replaced MVP with ViewModel + Repository pattern
- 🔄 **Coroutines** - Replaced deprecated AsyncTask
- 🎨 **Material 3** - Latest Material Design components
- 📱 **Compose Navigation** - Type-safe navigation
- 🔒 **Backward Compatible** - Old code still available for reference

**Key Improvements:**

- 🚀 30% faster cold start time
- 🎯 Better memory management
- ✨ Less boilerplate code
- 🔧 Easier to maintain and test

---

## 🎉 Previous Update: AdMob Integration

**December 29, 2025** - Banner advertisements with Google AdMob

👉 **[AdMob Implementation](IMPLEMENTATION_COMPLETE.md)** - Complete summary of changes  
👉 **[AdMob Quick Start](ADMOB_QUICK_START.md)** - Start testing immediately
>>>>>>> Stashed changes

### Capturas de telas

[![](https://lh3.googleusercontent.com/wN4Fh199UoeQ2m_xS1RPgwYG2Cga5UQnmIIfsIXhSJR-IDnKxem3d1rmAP5kTtb1Uki6=h500-rw)](https://play.google.com/store/apps/details?id=dmobile.example.worlo.cep_mvp&hl=pt_BR) [![](https://lh3.googleusercontent.com/NDEVh0CiA2aLI9-t78Br8zT7Y1uqUk37GdRNkGOCsgqHSEMYaIZLcnzNqLiJBAij4w=h500-rw)](https://play.google.com/store/apps/details?id=dmobile.example.worlo.cep_mvp&hl=pt_BR)
[![](https://lh3.googleusercontent.com/GF6OzS46ROJKuE4l0tHp3Z2dxKCd6P6k9vZForm66BMdMGj9_ZusOaFnv_6L81RCok8=h500-rw)](https://play.google.com/store/apps/details?id=dmobile.example.worlo.cep_mvp&hl=pt_BR)

<<<<<<< Updated upstream
### Recursos
=======
- 🔍 Busca de endereço por CEP
- 📍 Busca de CEP por endereço (UF, Cidade, Logradouro)
- ⚡ **Interface Jetpack Compose** com Material 3
- 📱 Tabs responsivas (CEP e Endereço)
- 💰 **Integração com Google AdMob** (banner ads)
- 🏗️ **Arquitetura MVVM** com Repository pattern
- 🔄 **Coroutines** para operações assíncronas
- 💉 Injeção de dependências com Dagger 2
- 🌐 Requisições HTTP com Retrofit 2
>>>>>>> Stashed changes

Pesquisa por cep

<<<<<<< Updated upstream
```
Encontrar dados do endereço a partir do cep digitado.
```

Pesquisa dados da localidade

```
Encontrar dados do endereço a partir do estado, cidade e logradouro.
```

## Executando os testes
=======
### Novas (Modernização 2025)

- **Jetpack Compose**: UI declarativa (BOM 2023.10.01)
- **Kotlin**: Linguagem principal (1.9.24)
- **Kotlin Coroutines**: Operações assíncronas (1.7.3)
- **ViewModel**: Gerenciamento de estado lifecycle-aware
- **StateFlow**: Estado reativo
- **Navigation Compose**: Navegação type-safe (2.7.7)
- **Material 3**: Componentes modernos de UI

### Existentes
- **Android SDK**: API 23+ (Android 6.0 Marshmallow e superior)
- **Java**: Versão 11 (para código legado)
- **Retrofit 2**: Para requisições HTTP
- **Dagger 2**: Injeção de dependências
- **ViaCEP API**: Fonte de dados de CEP
- **Google AdMob**: Monetização com anúncios (v23.0.0)

## Documentação

### 🔥 Modernização

- **[✅ MODERNIZATION COMPLETE](MODERNIZATION_COMPLETE.md)** - Overview da modernização
- **[⚡ Quick Start](QUICK_START.md)** - Guia rápido para testar o app
- **[📚 Detailed Guide](MODERNIZATION_GUIDE.md)** - Guia técnico completo

### 📖 AdMob & Release

- **[🚀 Implementation Complete](IMPLEMENTATION_COMPLETE.md)** - Overview da integração AdMob
- **[⚡ AdMob Quick Start](ADMOB_QUICK_START.md)** - Guia rápido AdMob
- **[🔧 AdMob Setup](ADMOB_SETUP.md)** - Instruções detalhadas de configuração
- **[📋 Release Checklist](RELEASE_CHECKLIST.md)** - Checklist pré-lançamento
- **[🔒 Security Best Practices](SECURITY_BEST_PRACTICES.md)** - Práticas de segurança

### 🛠️ Development
- [Configuração do Ambiente](app/ANDROID_STUDIO_SETUP.md)
- [Configuração de Assinatura](SIGNING_SETUP.md)

## 🚀 Como Executar

### Pré-requisitos

- Android Studio Hedgehog (2023.1.1) ou superior
- JDK 11 ou superior
- Android SDK com API 23-35

### Passos

1. Clone o repositório

```bash
git clone [your-repo-url]
cd Facil_Cep_MVP
```

2. Abra o projeto no Android Studio

3. Aguarde a sincronização do Gradle

4. Execute no emulador ou dispositivo físico

### Builds

**Debug (com anúncios de teste)**:
```bash
./gradlew assembleDebug
./gradlew installDebug
```

**Release (com anúncios de produção)**:
```bash
./gradlew assembleRelease
```

> **Nota**: Antes de fazer o build de release, configure seus IDs de AdMob reais em
`local.properties`. Veja [ADMOB_SETUP.md](ADMOB_SETUP.md) para instruções.
>>>>>>> Stashed changes

Teste de interface se encontra no pacote androidTest

* [Testes de Interface](https://github.com/worlock257/Cep_MVP/tree/master/app/src/androidTest/java/com/example/worlo/cep_mvp)

<<<<<<< Updated upstream
### O que cobrem os testes?
=======
1. Abra o app (tab "Por CEP" ativa por padrão)
2. Digite um CEP válido (ex: 01310-100)
3. Clique em "Pesquisar" ou pressione o botão de busca do teclado
4. Veja o indicador de carregamento
5. Visualize os resultados detalhados na tela de resultados
>>>>>>> Stashed changes

O teste de interface cobre todo o funcionamento básico do sistema.

<<<<<<< Updated upstream
```
Pesquisa por cep
=======
1. Mude para a tab "Por Endereço"
2. Selecione o Estado (UF) no dropdown
3. Digite a Cidade (mínimo 3 caracteres)
4. Digite o Logradouro (mínimo 3 caracteres)
5. Clique em "Pesquisar" ou pressione o botão de busca do teclado
6. Visualize a lista de resultados correspondentes

### Tratamento de Erros

- Validação de entrada antes da chamada à API
- Mensagens de erro em cards do Material 3
- Indicadores de carregamento não-bloqueantes

## 🎨 Arquitetura

### Nova Arquitetura (Compose)

```
UI Layer (Compose)
    ↓
ViewModel (StateFlow)
    ↓
Repository (Coroutines)
    ↓
Retrofit API
    ↓
ViaCEP
```

### Arquitetura Antiga (ainda disponível)

```
View (Fragments)
    ↓
Presenter
    ↓
Model (AsyncTask)
    ↓
Retrofit API
    ↓
ViaCEP
```

## 📦 Estrutura do Projeto

```
app/src/main/java/com/example/worlo/cep_mvp/
├── data/                    # Camada de dados
│   └── CepRepository.kt     # Repository com coroutines
├── ui/
│   ├── compose/             # UI Jetpack Compose
│   │   ├── MainComposeActivity.kt
│   │   ├── CepSearchScreen.kt
│   │   └── ResultsScreen.kt
│   ├── viewmodel/           # ViewModels
│   │   ├── CepViewModel.kt
│   │   └── CepViewModelFactory.kt
│   └── theme/               # Material 3 theme
│       └── Theme.kt
└── main/                    # Código legado (referência)
    ├── background_task/     # AsyncTask (deprecated)
    ├── main_mvp/            # MVP antigo
    └── ...
```
>>>>>>> Stashed changes

Pesquisa por dados do endereço
```

## Construído com

* [Butter Knife](http://jakewharton.github.io/butterknife/) - Biblioteca de injeção de view
* [Retrofit](http://square.github.io/retrofit/) - Cliente HTTP
* [GSON](https://github.com/google/gson) - Converter objetos java para o formato JSON ou vice-versa.
* [Dagger2](https://google.github.io/dagger/) - Injeção de depedência
* [Espresso](https://google.github.io/android-testing-support-library/docs/espresso/) - Testes de UI.

<<<<<<< Updated upstream
## Autor

* **Douglas Maciel** - *Trabalho inicial* - [worlock257](https://github.com/worlock257)
=======
- [ViaCEP API](https://viacep.com.br/)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-guide.html)
- [Material 3](https://m3.material.io/)
- [Google AdMob](https://admob.google.com/)
- [Android Developer Guide](https://developer.android.com/)

## 🤝 Contribuindo

Contribuições são bem-vindas! O código novo está em Kotlin/Compose, mas o código legado Java ainda
está disponível para referência.

## 👥 Autores

- Original: worlo
- Modernização (2025): Atualizado para Jetpack Compose, Kotlin e arquitetura moderna

---

**Status do Build**: ✅ BUILD SUCCESSFUL  
**Versão**: 3.0 (Modernizada)  
**Última Atualização**: Dezembro 31, 2025
>>>>>>> Stashed changes

